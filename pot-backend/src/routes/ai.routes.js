/**
 * ai.routes.js — Thay thế AiChat.java + AiGenerate.java
 * Sử dụng Google Gemini API
 * POST /api/ai/chat
 * POST /api/ai/generate-questions
 * POST /api/ai/generate-test
 */
const express  = require('express');
const fs       = require('fs');
const path     = require('path');
const router   = express.Router();
const { auth } = require('../middleware/auth');
const questionDao = require('../dao/questionDao');
const testDao     = require('../dao/testDao');
const testQuestionDao = require('../dao/testQuestionDao');

const { requireRole } = require('../middleware/roleCheck');
const { getPool } = require('../config/db');
const isAuth = [auth];
const isAdmin = [auth, requireRole('Admin')];
const isEditorAI = [auth, requireRole('Admin', 'Content Manager')];

// Helper: gọi Gemini API
const callGemini = async (prompt) => {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) throw new Error('GEMINI_API_KEY chưa được cấu hình');
  const url = `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=${apiKey}`;
  const response = await fetch(url, {
    method:  'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      contents: [{ parts: [{ text: prompt }] }],
      generationConfig: { temperature: 0.7, maxOutputTokens: 2048 },
    }),
  });
  if (!response.ok) {
    const err = await response.text();
    throw new Error('Gemini API error: ' + err);
  }
  const data = await response.json();
  return data.candidates?.[0]?.content?.parts?.[0]?.text || '';
};

// GET /api/ai/stats-summary — Admin: tóm tắt thống kê hệ thống (thay SystemStatsChatServlet)
router.get('/stats-summary', ...isAdmin, async (req, res, next) => {
  try {
    const transactionDao = require('../dao/transactionDao');
    const pool = await getPool();
    const [totalIncome, txns, userRow] = await Promise.all([
      transactionDao.getTotalIncome(),
      transactionDao.selectPaginated(1, 5),
      pool.request().query('SELECT COUNT(*) AS cnt FROM [User]'),
    ]);
    res.json({
      totalIncome,
      totalUsers: userRow.recordset[0].cnt,
      recentTransactions: txns,
    });
  } catch (err) { next(err); }
});

// ── POST /api/ai/system-chat — SystemStatsChatServlet ─────────────────────
router.post('/system-chat', ...isAdmin, async (req, res, next) => {
  try {
    const { message } = req.body;
    if (!message?.trim()) return res.status(400).json({ message: 'Tin nhắn trống' });

    const statsPaths = [
      path.join(__dirname, '../../docs/stats/system_stats.txt'),
      path.join(__dirname, '../../../POT_System/web/WEB-INF/stats/system_stats.txt'),
    ];
    let statsContent = '';
    for (const p of statsPaths) {
      if (fs.existsSync(p)) {
        statsContent = fs.readFileSync(p, 'utf8');
        break;
      }
    }
    if (!statsContent) {
      const transactionDao = require('../dao/transactionDao');
      const pool = await getPool();
      const [income, users] = await Promise.all([
        transactionDao.getTotalIncome(),
        pool.request().query('SELECT COUNT(*) AS cnt FROM [User]'),
      ]);
      statsContent = `Total income: ${income}. Total users: ${users.recordset[0].cnt}.`;
    }

    const prompt = `You are an AI assistant for the Online Learning System (POT/OLS).\nDocumentation:\n${statsContent}\n\nUser asked: ${message}\n\nAnswer concisely in Vietnamese based on the documentation when possible.`;
    const reply = await callGemini(prompt);
    res.json({ reply });
  } catch (err) { next(err); }
});

// ── POST /api/ai/chat ─────────────────────────────────────────────────────
router.post('/chat', ...isAuth, async (req, res, next) => {
  try {
    const { message, context } = req.body;
    if (!message) return res.status(400).json({ message: 'Tin nhắn không được để trống' });
    const prompt = context
      ? `Bạn là trợ lý học tập thông minh của POT System. Context: ${context}\n\nHọc sinh hỏi: ${message}\n\nHãy trả lời ngắn gọn, dễ hiểu bằng tiếng Việt.`
      : `Bạn là trợ lý học tập thông minh của POT System. Học sinh hỏi: ${message}\n\nHãy trả lời ngắn gọn, dễ hiểu bằng tiếng Việt.`;
    const reply = await callGemini(prompt);
    res.json({ reply });
  } catch (err) { next(err); }
});

// ── POST /api/ai/generate-questions ──────────────────────────────────────
// Tạo câu hỏi trắc nghiệm AI từ nội dung bài học, lưu vào DB
router.post('/generate-questions', ...isEditorAI, async (req, res, next) => {
  try {
    const { lessonId, lessonContent, count = 5, level = 'Medium' } = req.body;
    if (!lessonContent) return res.status(400).json({ message: 'Thiếu nội dung bài học' });

    const prompt = `Tạo ${count} câu hỏi trắc nghiệm mức độ ${level} cho bài học sau:
---
${lessonContent}
---
Trả về JSON array theo format sau (không thêm markdown):
[
  {
    "question": "Nội dung câu hỏi",
    "answer": "A. Đáp án A | B. Đáp án B | C. Đáp án C | D. Đáp án D",
    "correctAnswer": "A"
  }
]`;

    const raw = await callGemini(prompt);
    let questions;
    try {
      const cleaned = raw.replace(/```json|```/g, '').trim();
      questions = JSON.parse(cleaned);
    } catch {
      return res.status(422).json({ message: 'AI trả về định dạng không hợp lệ', raw });
    }

    const savedIds = [];
    for (const q of questions) {
      const id = await questionDao.insertForAi({
        questionContent: q.question,
        lessonId:        lessonId || null,
        answer:          q.answer,
        correctAnswer:   q.correctAnswer,
        level,
        status:          'active',
        isAiGenerated:   true,
      });
      savedIds.push(id);
    }

    res.status(201).json({ message: `Tạo ${savedIds.length} câu hỏi AI thành công`, questionIds: savedIds, questions });
  } catch (err) { next(err); }
});

// ── POST /api/ai/generate-test ────────────────────────────────────────────
// Tạo bộ đề hoàn chỉnh: Test + N câu hỏi AI, liên kết vào TestQuestion
router.post('/generate-test', ...isEditorAI, async (req, res, next) => {
  try {
    const { testName, subjectId, lessonContent, count = 10, level = 'Medium', duration = 30 } = req.body;
    if (!testName || !lessonContent)
      return res.status(400).json({ message: 'Thiếu tên bài kiểm tra hoặc nội dung' });

    // 1. Tạo Test
    const testId = await testDao.insertForAi({
      testName,
      subjectId: subjectId ? +subjectId : null,
      duration:  +duration,
      status:    'Active',
      types:     'Test Subject',
    });

    // 2. Gọi AI tạo câu hỏi
    const prompt = `Tạo ${count} câu hỏi trắc nghiệm mức độ ${level}:
---
${lessonContent}
---
JSON array (không markdown):
[{"question":"...","answer":"A. ... | B. ... | C. ... | D. ...","correctAnswer":"A"}]`;

    const raw = await callGemini(prompt);
    let questions;
    try {
      const cleaned = raw.replace(/```json|```/g, '').trim();
      questions = JSON.parse(cleaned);
    } catch {
      return res.status(422).json({ message: 'AI trả về định dạng không hợp lệ', raw });
    }

    // 3. Insert câu hỏi + link vào TestQuestion
    for (const q of questions) {
      const questionId = await questionDao.insertForAi({
        questionContent: q.question,
        lessonId:        null,
        answer:          q.answer,
        correctAnswer:   q.correctAnswer,
        level,
        status:          'active',
        isAiGenerated:   true,
      });
      await testQuestionDao.insert(testId, questionId);
    }

    res.status(201).json({ message: `Tạo bộ đề "${testName}" với ${questions.length} câu hỏi thành công`, testId });
  } catch (err) { next(err); }
});

// ── POST /api/ai/personalized-practice ───────────────────────────────────
// Tạo câu hỏi luyện tập cá nhân hóa cho user
router.post('/personalized-practice', ...isAuth, async (req, res, next) => {
  try {
    const { lessonId, lessonContent, weakAreas, count = 5 } = req.body;
    if (!lessonContent) return res.status(400).json({ message: 'Thiếu nội dung' });

    const weakContext = weakAreas ? `Người dùng yếu các mảng: ${weakAreas}.` : '';
    const prompt = `${weakContext} Tạo ${count} câu hỏi luyện tập cá nhân hóa cho bài học:
---
${lessonContent}
---
JSON array (không markdown):
[{"question":"...","answer":"A. ... | B. ... | C. ... | D. ...","correctAnswer":"A"}]`;

    const raw = await callGemini(prompt);
    let questions;
    try {
      const cleaned = raw.replace(/```json|```/g, '').trim();
      questions = JSON.parse(cleaned);
    } catch {
      return res.status(422).json({ message: 'AI trả về định dạng không hợp lệ' });
    }

    for (const q of questions) {
      await questionDao.insertAI({
        questionContent: q.question,
        lessonId:        lessonId || null,
        answer:          q.answer,
        correctAnswer:   q.correctAnswer,
        level:           'Medium',
        status:          'active',
        isAiGenerated:   true,
        userId:          req.user.userId,
      });
    }

    res.status(201).json({ message: `Tạo ${questions.length} câu luyện tập thành công`, questions });
  } catch (err) { next(err); }
});

module.exports = router;
