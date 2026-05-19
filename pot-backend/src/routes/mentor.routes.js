/**
 * mentor.routes.js — Mentor assignments, progress, schedule, chat
 */
const express = require('express');
const router = express.Router();
const mentorAssignmentDao = require('../dao/mentorAssignmentDao');
const mentorProgressDao = require('../dao/mentorProgressDao');
const scheduleDao = require('../dao/scheduleDao');
const chatDao = require('../dao/chatDao');
const userDao = require('../dao/userDao');
const { auth } = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');
const { ok, fail, created } = require('../utils/apiResponse');

const isMentor = [auth, requireRole('Mentor')];
const isAdmin = [auth, requireRole('Admin')];
const isAuth = [auth];

async function getAssignmentOrFail(req, res, assignmentId) {
  const assignment = await mentorAssignmentDao.getById(assignmentId);
  if (!assignment) {
    fail(res, 'Không tìm thấy phân công', 404);
    return null;
  }
  const uid = req.user.userId;
  if (req.user.role === 'Admin') return assignment;
  if (req.user.role === 'Mentor' && assignment.mentorId === uid) return assignment;
  if (req.user.role === 'Student' && assignment.menteeId === uid) return assignment;
  fail(res, 'Không có quyền truy cập phân công này', 403);
  return null;
}

// GET /api/mentor/my-mentees
router.get('/my-mentees', ...isMentor, async (req, res, next) => {
  try {
    const assignments = await mentorAssignmentDao.getByMentorId(req.user.userId);
    const menteeNames = await mentorAssignmentDao.getMenteesForMentor(req.user.userId);
    ok(res, { assignments, menteeNames });
  } catch (err) { next(err); }
});

// GET /api/mentor/assignments — Admin
router.get('/assignments', ...isAdmin, async (req, res, next) => {
  try {
    const list = await mentorAssignmentDao.selectAll();
    ok(res, list);
  } catch (err) { next(err); }
});

// POST /api/mentor/assignments — Admin gán mentor
router.post('/assignments', ...isAdmin, async (req, res, next) => {
  try {
    const { mentorId, menteeId, subjectId, startDate, endDate } = req.body;
    if (!mentorId || !menteeId || !subjectId) {
      return fail(res, 'Thiếu mentorId, menteeId hoặc subjectId', 400);
    }
    const mentor = await userDao.getUserById(+mentorId);
    if (!mentor || mentor.role !== 'Mentor') {
      return fail(res, 'Mentor không hợp lệ', 400);
    }
    await mentorAssignmentDao.insert({
      mentorId: +mentorId,
      menteeId: +menteeId,
      subjectId: +subjectId,
      startDate: startDate || new Date(),
      endDate: endDate || null,
      status: 'Active',
    });
    created(res, null, 'Gán mentor thành công');
  } catch (err) { next(err); }
});

// GET /api/mentor/assignments/:assignmentId — chi tiết (mentor/admin/mentee)
router.get('/assignments/:assignmentId', ...isAuth, async (req, res, next) => {
  try {
    const assignmentId = parseInt(req.params.assignmentId, 10);
    const assignment = await getAssignmentOrFail(req, res, assignmentId);
    if (!assignment) return;
    const [progress, schedules, messages] = await Promise.all([
      mentorProgressDao.getByAssignmentId(assignmentId),
      scheduleDao.getByAssignmentId(assignmentId),
      chatDao.getByAssignmentId(assignmentId),
    ]);
    ok(res, { assignment, progress, schedules, messages });
  } catch (err) { next(err); }
});

// POST /api/mentor/assignments/:assignmentId/progress
router.post('/assignments/:assignmentId/progress', ...isMentor, async (req, res, next) => {
  try {
    const assignmentId = parseInt(req.params.assignmentId, 10);
    const assignment = await getAssignmentOrFail(req, res, assignmentId);
    if (!assignment) return;
    const { progressNote } = req.body;
    if (!progressNote?.trim()) return fail(res, 'Thiếu ghi chú tiến độ', 400);
    await mentorProgressDao.insert(assignmentId, progressNote.trim());
    created(res, null, 'Đã cập nhật tiến độ');
  } catch (err) { next(err); }
});

// POST /api/mentor/assignments/:assignmentId/schedules
router.post('/assignments/:assignmentId/schedules', ...isMentor, async (req, res, next) => {
  try {
    const assignmentId = parseInt(req.params.assignmentId, 10);
    const assignment = await getAssignmentOrFail(req, res, assignmentId);
    if (!assignment) return;
    const { sessionDate, startTime, endTime, status } = req.body;
    if (!sessionDate || !startTime || !endTime) {
      return fail(res, 'Thiếu ngày hoặc giờ buổi học', 400);
    }
    await scheduleDao.insert({ assignmentId, sessionDate, startTime, endTime, status: status || 'Scheduled' });
    created(res, null, 'Đã thêm lịch học');
  } catch (err) { next(err); }
});

// PATCH /api/mentor/schedules/:scheduleId/status
router.patch('/schedules/:scheduleId/status', ...isMentor, async (req, res, next) => {
  try {
    const { status } = req.body;
    if (!status) return fail(res, 'Thiếu status', 400);
    await scheduleDao.updateStatus(parseInt(req.params.scheduleId, 10), status);
    ok(res, null, 'Cập nhật lịch thành công');
  } catch (err) { next(err); }
});

// GET /api/mentor/assignments/:assignmentId/chat
router.get('/assignments/:assignmentId/chat', ...isAuth, async (req, res, next) => {
  try {
    const assignmentId = parseInt(req.params.assignmentId, 10);
    const assignment = await getAssignmentOrFail(req, res, assignmentId);
    if (!assignment) return;
    const messages = await chatDao.getByAssignmentId(assignmentId);
    ok(res, messages);
  } catch (err) { next(err); }
});

// POST /api/mentor/assignments/:assignmentId/chat
router.post('/assignments/:assignmentId/chat', ...isAuth, async (req, res, next) => {
  try {
    const assignmentId = parseInt(req.params.assignmentId, 10);
    const assignment = await getAssignmentOrFail(req, res, assignmentId);
    if (!assignment) return;
    const { message } = req.body;
    if (!message?.trim()) return fail(res, 'Tin nhắn trống', 400);
    const chatId = await chatDao.insert(assignmentId, req.user.userId, message.trim());
    created(res, { chatId }, 'Đã gửi tin nhắn');
  } catch (err) { next(err); }
});

module.exports = router;
