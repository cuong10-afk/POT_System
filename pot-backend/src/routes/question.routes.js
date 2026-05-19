/**
 * question.routes.js — Thay thế QuestionListServlet, AddQuestionServlet, EditQuestionServlet, ReportQuestionServlet
 */
const express = require('express');
const router = express.Router();
const questionDao = require('../dao/questionDao');
const questionReportDao = require('../dao/questionReportDao');
const { isEditor, isContentStaff, isAuth } = require('../middleware/roles');

// GET /api/questions?lessonId=&search=&status=&level=&page=&pageSize=
router.get('/', async (req, res, next) => {
  try {
    const { lessonId, search, status, level, gradeId, subjectId, chapterId, page = 1, pageSize = 10 } = req.query;
    const filters = {};
    if (lessonId) filters.lessonId = +lessonId;
    if (search) filters.search = search;
    if (status) filters.status = status;
    if (level) filters.level = level;
    if (gradeId) filters.gradeId = +gradeId;
    if (subjectId) filters.subjectId = +subjectId;
    if (chapterId) filters.chapterId = +chapterId;
    const [questions, total] = await Promise.all([
      questionDao.searchByFilters(filters, +page, +pageSize),
      questionDao.countByFilters(filters),
    ]);
    res.json({ data: questions, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/questions/lesson/:lessonId
router.get('/lesson/:lessonId', isAuth[0], async (req, res, next) => {
  try {
    const questions = await questionDao.selectByLessonId(parseInt(req.params.lessonId));
    res.json({ data: questions });
  } catch (err) { next(err); }
});

// GET /api/questions/personalized/:lessonId
router.get('/personalized/:lessonId', isAuth[0], async (req, res, next) => {
  try {
    const questions = await questionDao.selectPersonalized(req.user.userId, parseInt(req.params.lessonId));
    res.json({ data: questions });
  } catch (err) { next(err); }
});

// ── REPORTS (đặt TRƯỚC /:id để tránh conflict) ───────────────────────────────
router.get('/reports/list', ...isContentStaff, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10 } = req.query;
    const [reports, total] = await Promise.all([
      questionReportDao.getPaginated(+page, +pageSize),
      questionReportDao.getTotal(),
    ]);
    res.json({ data: reports, total, page: +page });
  } catch (err) { next(err); }
});

router.get('/reports/stats', ...isContentStaff, async (req, res, next) => {
  try {
    const stats = await questionReportDao.getStatsByStatus();
    res.json({ data: stats });
  } catch (err) { next(err); }
});

router.put('/reports/:reportId/resolve', ...isContentStaff, async (req, res, next) => {
  try {
    const { status, newContent, newAnswer, newCorrectAnswer } = req.body;
    const report = await questionReportDao.getById(parseInt(req.params.reportId));
    if (!report) return res.status(404).json({ message: 'Không tìm thấy báo cáo' });
    if (newContent) {
      await questionReportDao.updateQuestionContent(report.questionId, newContent, newAnswer, newCorrectAnswer);
    }
    await questionReportDao.updateReportStatus(parseInt(req.params.reportId), status || 'Resolved');
    res.json({ message: 'Đã xử lý báo cáo' });
  } catch (err) { next(err); }
});

// GET /api/questions/:id
router.get('/:id', async (req, res, next) => {
  try {
    const q = await questionDao.getById(parseInt(req.params.id));
    if (!q) return res.status(404).json({ message: 'Không tìm thấy câu hỏi' });
    res.json(q);
  } catch (err) { next(err); }
});

router.post('/', ...isEditor, async (req, res, next) => {
  try {
    const { questionContent, answer, correctAnswer, level, lessonId, status = 'Active' } = req.body;
    if (!questionContent || !correctAnswer) return res.status(400).json({ message: 'Thiếu thông tin bắt buộc' });
    const exists = await questionDao.isContentExists(questionContent.trim());
    if (exists) return res.status(409).json({ message: 'Nội dung câu hỏi đã tồn tại' });
    await questionDao.insert({ questionContent: questionContent.trim(), answer, correctAnswer, level, lessonId: lessonId ? +lessonId : null, status });
    res.status(201).json({ message: 'Thêm câu hỏi thành công' });
  } catch (err) { next(err); }
});

router.put('/:id', ...isEditor, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { questionContent, answer, correctAnswer, level, lessonId, status } = req.body;
    await questionDao.updateQuestion({ questionId: id, questionContent, answer, correctAnswer, level, lessonId: lessonId ? +lessonId : null, status });
    res.json({ message: 'Cập nhật câu hỏi thành công' });
  } catch (err) { next(err); }
});

router.patch('/:id/status', ...isEditor, async (req, res, next) => {
  try {
    const { status } = req.body;
    await questionDao.updateStatus(parseInt(req.params.id), status);
    res.json({ message: 'Cập nhật trạng thái thành công' });
  } catch (err) { next(err); }
});

router.delete('/:id', ...isEditor, async (req, res, next) => {
  try {
    const q = await questionDao.getById(parseInt(req.params.id));
    if (!q) return res.status(404).json({ message: 'Không tìm thấy câu hỏi' });
    await questionDao.updateQuestion({ ...q, status: 'Inactive' });
    res.json({ message: 'Xóa câu hỏi thành công' });
  } catch (err) { next(err); }
});

// POST /api/questions/:id/report — Student báo cáo câu hỏi sai
router.post('/:id/report', isAuth[0], async (req, res, next) => {
  try {
    const { reason } = req.body;
    if (!reason || !String(reason).trim()) {
      return res.status(400).json({ message: 'Vui lòng nhập lý do báo cáo' });
    }
    await questionReportDao.insert({
      questionId: parseInt(req.params.id),
      userId: req.user.userId,
      reportContent: String(reason).trim(),
    });
    res.status(201).json({ message: 'Báo cáo đã được gửi' });
  } catch (err) { next(err); }
});

module.exports = router;
