/**
 * test.routes.js — Admin + Content Manager + Content Approver
 */
const express         = require('express');
const router          = express.Router();
const testDao         = require('../dao/testDao');
const testAttemptDao  = require('../dao/testAttemptDao');
const testQuestionDao = require('../dao/testQuestionDao');
const testQuestionResultDao = require('../dao/testQuestionResultDao');
const { auth }        = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');
const { requireStudentPackageAccess } = require('../middleware/packageAccess');

const isAdminCM  = [auth, requireRole('Admin', 'Content Manager')];
const isApprover = [auth, requireRole('Admin', 'Content Approver')];
const isAuth     = [auth];

// GET /api/tests
router.get('/', async (req, res, next) => {
  try {
    const { search = '', status, page = 1, pageSize = 10 } = req.query;
    const [tests, total] = await Promise.all([
      testDao.selectAllFiltered(search, status || null, +page, +pageSize),
      testDao.countFilteredTests(search, status || null),
    ]);
    res.json({ data: tests, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/tests/pending — Content Approver
router.get('/pending', ...isApprover, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10 } = req.query;
    const [tests, total] = await Promise.all([
      testDao.selectAllFiltered('', 'Pending', +page, +pageSize),
      testDao.countFilteredTests('', 'Pending'),
    ]);
    res.json({ data: tests, total, page: +page });
  } catch (err) { next(err); }
});

// GET /api/tests/subject/:subjectId
router.get('/subject/:subjectId', isAuth[0], requireStudentPackageAccess, async (req, res, next) => {
  try {
    const { search = '', type, page = 1, pageSize = 10 } = req.query;
    const subjectId = parseInt(req.params.subjectId);
    if (type) {
      const [tests, total] = await Promise.all([
        testDao.searchBySubjectIdNameAndType(subjectId, search, type, (+page-1)*+pageSize, +pageSize),
        testDao.countTestsBySubjectIdNameAndType(subjectId, search, type),
      ]);
      return res.json({ data: tests, total, page: +page });
    }
    const [tests, total] = await Promise.all([
      testDao.searchBySubjectIdAndName(subjectId, search, (+page-1)*+pageSize, +pageSize),
      testDao.countTestsBySubjectIdAndName(subjectId, search),
    ]);
    res.json({ data: tests, total, page: +page });
  } catch (err) { next(err); }
});

// GET /api/tests/lesson/:lessonId/quiz
router.get('/lesson/:lessonId/quiz', isAuth[0], async (req, res, next) => {
  try {
    const test = await testDao.getActiveQuizLessonByLessonId(parseInt(req.params.lessonId));
    res.json(test || null);
  } catch (err) { next(err); }
});

// GET /api/tests/my-history
router.get('/my-history', isAuth[0], async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10 } = req.query;
    const [data, total] = await Promise.all([
      testAttemptDao.getLearningStatsByUserIdWithPaging(req.user.userId, +page, +pageSize),
      testAttemptDao.getTotalLearningStats(req.user.userId),
    ]);
    res.json({ data, total, page: +page });
  } catch (err) { next(err); }
});

// GET /api/tests/stats/learning
router.get('/stats/learning', isAuth[0], async (req, res, next) => {
  try {
    const stats = await testAttemptDao.getLearningStatsByUserId(req.user.userId);
    res.json({ data: stats });
  } catch (err) { next(err); }
});

// GET /api/tests/stats/by-grade — LearningStatsStd5Servlet
router.get('/stats/by-grade', isAuth[0], async (req, res, next) => {
  try {
    const studentPackageDao = require('../dao/studentPackageDao');
    const gradeDao = require('../dao/gradeDao');
    const gradeIds = await studentPackageDao.getAccessibleGradeIds(req.user.userId);
    const stats = await testAttemptDao.getStatsByGrade(req.user.userId);
    const grades = await Promise.all(gradeIds.map(async (gid) => {
      const g = await gradeDao.getById(gid);
      const stat = stats.find(s => s.gradeId === gid);
      return {
        gradeId: gid,
        gradeName: g?.gradeName || `Lớp ${gid}`,
        attemptCount: stat?.attemptCount || 0,
        avgScore: stat?.avgScore || 0,
      };
    }));
    res.json({ data: grades });
  } catch (err) { next(err); }
});

// GET /api/tests/stats/by-subject?gradeId=
router.get('/stats/by-subject', isAuth[0], async (req, res, next) => {
  try {
    const gradeId = parseInt(req.query.gradeId, 10);
    if (!gradeId) return res.status(400).json({ message: 'Thiếu gradeId' });
    const studentPackageDao = require('../dao/studentPackageDao');
    const subjects = await studentPackageDao.getAccessibleSubjectIds(req.user.userId, gradeId);
    const stats = await testAttemptDao.getStatsBySubject(req.user.userId, gradeId);
    const data = subjects.map(sid => {
      const stat = stats.find(s => s.subjectId === sid);
      return {
        subjectId: sid,
        subjectName: stat?.subjectName || `Môn ${sid}`,
        attemptCount: stat?.attemptCount || 0,
        avgScore: stat?.avgScore || 0,
      };
    });
    res.json({ data });
  } catch (err) { next(err); }
});

// GET /api/tests/attempts/:attemptId — đặt TRƯỚC /:id
router.get('/attempts/:attemptId', isAuth[0], async (req, res, next) => {
  try {
    const attemptId = parseInt(req.params.attemptId);
    const [attempt, results] = await Promise.all([
      testAttemptDao.getById(attemptId),
      testQuestionResultDao.getByAttemptId(attemptId),
    ]);
    if (!attempt) return res.status(404).json({ message: 'Không tìm thấy kết quả' });
    if (attempt.userId !== req.user.userId && req.user.role !== 'Admin') {
      return res.status(403).json({ success: false, message: 'Không có quyền xem kết quả này' });
    }
    res.json({ attempt, results });
  } catch (err) { next(err); }
});

router.post('/attempts/:attemptId/submit', isAuth[0], async (req, res, next) => {
  try {
    const attemptId = parseInt(req.params.attemptId);
    const { answers = [], totalScore = 0 } = req.body;
    const attempt = await testAttemptDao.getById(attemptId);
    if (!attempt) return res.status(404).json({ message: 'Không tìm thấy bài làm' });
    if (attempt.userId !== req.user.userId) {
      return res.status(403).json({ success: false, message: 'Không có quyền nộp bài này' });
    }
    for (const ans of answers) {
      await testQuestionResultDao.insert({
        attemptId,
        testQuestionId: ans.testQuestionId,
        answerText: ans.answerText || '',
        isCorrect: ans.isCorrect ? 1 : 0,
      });
    }
    await testAttemptDao.updateTestAttempt({
      ...attempt,
      endTime: new Date(),
      totalScore: +totalScore,
      status: 'Completed',
    });
    res.json({ message: 'Nộp bài thành công', attemptId, totalScore });
  } catch (err) { next(err); }
});

// GET /api/tests/:id
router.get('/:id', async (req, res, next) => {
  try {
    const test = await testDao.getById(parseInt(req.params.id));
    if (!test) return res.status(404).json({ message: 'Không tìm thấy bài kiểm tra' });
    res.json(test);
  } catch (err) { next(err); }
});

// GET /api/tests/:id/questions
router.get('/:id/questions', isAuth[0], async (req, res, next) => {
  try {
    const testId = parseInt(req.params.id, 10);
    const links = await testQuestionDao.getByTestId(testId);
    const questionDao = require('../dao/questionDao');
    const data = await Promise.all(links.map(async (l) => {
      const q = await questionDao.getById(l.questionId);
      return { ...l, questionContent: q?.questionContent || '' };
    }));
    res.json({ data });
  } catch (err) { next(err); }
});

// POST /api/tests — Admin + Content Manager
router.post('/', ...isAdminCM, async (req, res, next) => {
  try {
    const { testName, subjectId, lessonId, type, duration, status } = req.body;
    if (!testName || !type) return res.status(400).json({ message: 'Thiếu testName hoặc type' });
    const finalStatus = req.user.role === 'Content Manager' ? 'Pending' : (status || 'Active');
    await testDao.insert({
      testName, type,
      subjectId: subjectId ? +subjectId : null,
      lessonId:  lessonId  ? +lessonId  : null,
      duration:  +duration || 30,
      status:    finalStatus,
    });
    const allTests = await testDao.selectAllFiltered(testName, null, 1, 1);
    res.status(201).json({ message: 'Tạo đề thi thành công', testId: allTests[0]?.testId });
  } catch (err) { next(err); }
});

// PUT /api/tests/:id
router.put('/:id', ...isAdminCM, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { testName, subjectId, lessonId, type, duration, status } = req.body;
    await testDao.update({ testId: id, testName, type, subjectId: subjectId ? +subjectId : null, lessonId: lessonId ? +lessonId : null, duration: +duration || 30, status: status || 'Active' });
    res.json({ message: 'Cập nhật đề thi thành công' });
  } catch (err) { next(err); }
});

// PATCH /api/tests/:id/status — Content Approver duyệt/từ chối
router.patch('/:id/status', ...isApprover, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { status } = req.body;
    if (!['Active', 'Inactive', 'Pending', 'Rejected'].includes(status))
      return res.status(400).json({ message: 'Trạng thái không hợp lệ' });
    const test = await testDao.getById(id);
    if (!test) return res.status(404).json({ message: 'Không tìm thấy bài thi' });
    await testDao.update({ ...test, status });
    res.json({ message: `Đã ${status === 'Active' ? 'duyệt' : 'từ chối'} bài thi` });
  } catch (err) { next(err); }
});

// DELETE /api/tests/:id
router.delete('/:id', ...isAdminCM, async (req, res, next) => {
  try {
    await testDao.delete(parseInt(req.params.id));
    res.json({ message: 'Xóa đề thi thành công' });
  } catch (err) { next(err); }
});

// POST /api/tests/:id/questions — thêm câu hỏi vào đề
router.post('/:id/questions', ...isAdminCM, async (req, res, next) => {
  try {
    const testId = parseInt(req.params.id);
    const { questionId } = req.body;
    if (!questionId) return res.status(400).json({ message: 'Thiếu questionId' });
    await testQuestionDao.insert(testId, +questionId);
    res.status(201).json({ message: 'Đã thêm câu hỏi vào đề thi' });
  } catch (err) { next(err); }
});

// DELETE /api/tests/:id/questions/:tqId — xóa câu hỏi khỏi đề
router.delete('/:id/questions/:tqId', ...isAdminCM, async (req, res, next) => {
  try {
    await testQuestionDao.deleteById(parseInt(req.params.tqId));
    res.json({ message: 'Đã xóa câu hỏi khỏi đề thi' });
  } catch (err) { next(err); }
});

// POST /api/tests/:id/start
router.post('/:id/start', isAuth[0], async (req, res, next) => {
  try {
    const testId = parseInt(req.params.id);
    const userId = req.user.userId;
    const ongoing = await testAttemptDao.getOngoingAttempt(userId, testId);
    if (ongoing) return res.json({ attemptId: ongoing.attemptId, resumed: true, attempt: ongoing });
    await testAttemptDao.addTestAttempt({ userId, testId, startTime: new Date(), status: 'Ongoing' });
    const attempt = await testAttemptDao.getOngoingAttempt(userId, testId);
    res.status(201).json({ attemptId: attempt.attemptId, attempt });
  } catch (err) { next(err); }
});

module.exports = router;
