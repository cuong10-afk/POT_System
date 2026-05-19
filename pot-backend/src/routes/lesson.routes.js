/**
 * lesson.routes.js — Lesson CRUD + duyệt nội dung (Content Approver)
 */
const express = require('express');
const router = express.Router();
const lessonDao = require('../dao/lessonDao');
const { isAuth, isEditor, isReviewer, isContentStaff } = require('../middleware/roles');
const { requireStudentPackageAccess } = require('../middleware/packageAccess');
const { ROLES } = require('../constants/roles');
const { ok, created, fail } = require('../utils/apiResponse');

// GET /api/lessons
router.get('/', ...isAuth, requireStudentPackageAccess, async (req, res, next) => {
  try {
    const { gradeId, subjectId, chapterId, search = '', status, page = 1, pageSize = 10 } = req.query;
    const [lessons, total] = await Promise.all([
      lessonDao.searchLessonsFullPaged(search, gradeId || null, subjectId || null, chapterId || null, status || null, +page, +pageSize),
      lessonDao.countLessonsFiltered(search, gradeId || null, subjectId || null, chapterId || null, status || null),
    ]);
    res.json({ data: lessons, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/lessons/pending — Content Approver
router.get('/pending', ...isReviewer, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10, search = '' } = req.query;
    const [lessons, total] = await Promise.all([
      lessonDao.searchLessonsFullPaged(search, null, null, null, 'Pending', +page, +pageSize),
      lessonDao.countLessonsFiltered(search, null, null, null, 'Pending'),
    ]);
    res.json({ data: lessons, total, page: +page });
  } catch (err) { next(err); }
});

router.get('/chapter/:chapterId', ...isAuth, async (req, res, next) => {
  try {
    const chapterId = parseInt(req.params.chapterId, 10);
    if (req.user.role === ROLES.STUDENT) {
      const chapterDao = require('../dao/chapterDao');
      const subjectDao = require('../dao/subjectDao');
      const studentPackageDao = require('../dao/studentPackageDao');
      const chapter = await chapterDao.getById(chapterId);
      if (!chapter) return fail(res, 'Không tìm thấy chương', 404);
      const subject = await subjectDao.getById(chapter.subjectId);
      if (!subject) return fail(res, 'Không tìm thấy môn', 404);
      const grades = await studentPackageDao.getAccessibleGradeIds(req.user.userId);
      if (!grades.includes(subject.gradeId)) {
        return fail(res, 'Bạn chưa mua gói học cho lớp này.', 403);
      }
    }
    const lessons = await lessonDao.selectByChapterId(chapterId);
    ok(res, lessons);
  } catch (err) { next(err); }
});

router.get('/subject/:subjectId', ...isAuth, async (req, res, next) => {
  try {
    const subjectId = parseInt(req.params.subjectId, 10);
    if (req.user.role === ROLES.STUDENT) {
      const subjectDao = require('../dao/subjectDao');
      const studentPackageDao = require('../dao/studentPackageDao');
      const subject = await subjectDao.getById(subjectId);
      if (!subject) return fail(res, 'Không tìm thấy môn', 404);
      const grades = await studentPackageDao.getAccessibleGradeIds(req.user.userId);
      if (!grades.includes(subject.gradeId)) {
        return fail(res, 'Bạn chưa mua gói học cho lớp này.', 403);
      }
    }
    const lessons = await lessonDao.getActiveLessonsBySubjectId(subjectId);
    ok(res, lessons);
  } catch (err) { next(err); }
});

router.get('/:id', ...isAuth, async (req, res, next) => {
  try {
    const lesson = await lessonDao.getById(parseInt(req.params.id));
    if (!lesson) return fail(res, 'Không tìm thấy bài học', 404);

    if (req.user?.role === ROLES.STUDENT && lesson.gradeId) {
      const studentPackageDao = require('../dao/studentPackageDao');
      const grades = await studentPackageDao.getAccessibleGradeIds(req.user.userId);
      if (!grades.includes(lesson.gradeId)) {
        return fail(res, 'Bạn chưa mua gói học cho lớp của bài học này.', 403);
      }
    }

    ok(res, lesson);
  } catch (err) { next(err); }
});

router.post('/', ...isEditor, async (req, res, next) => {
  try {
    const { lessonName, chapterId, contentText, fileUrl, videoUrl, status } = req.body;
    if (!lessonName || !chapterId) return fail(res, 'Thiếu thông tin bắt buộc', 400);
    const exists = await lessonDao.isLessonNameExists(lessonName, parseInt(chapterId));
    if (exists) return fail(res, 'Tên bài học đã tồn tại trong chương này', 409);

    let finalStatus = status || 'Active';
    if (req.user.role === ROLES.CONTENT_MANAGER) finalStatus = 'Pending';

    await lessonDao.insert({
      lessonName,
      chapterId: parseInt(chapterId),
      contentText,
      fileUrl,
      videoUrl,
      status: finalStatus,
    });
    created(res, null, finalStatus === 'Pending' ? 'Thêm bài học — chờ duyệt' : 'Thêm bài học thành công');
  } catch (err) { next(err); }
});

router.put('/:id', ...isContentStaff, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { lessonName, chapterId, contentText, fileUrl, videoUrl, status } = req.body;
    if (!lessonName || !chapterId) return fail(res, 'Thiếu thông tin bắt buộc', 400);
    const exists = await lessonDao.isLessonNameExists(lessonName, parseInt(chapterId), id);
    if (exists) return fail(res, 'Tên bài học đã tồn tại trong chương này', 409);

    let finalStatus = status;
    if (req.user.role === ROLES.CONTENT_MANAGER && status === 'Active') {
      finalStatus = 'Pending';
    }

    await lessonDao.update({
      lessonId: id,
      lessonName,
      chapterId: parseInt(chapterId),
      contentText,
      fileUrl,
      videoUrl,
      status: finalStatus,
    });
    ok(res, null, 'Cập nhật bài học thành công');
  } catch (err) { next(err); }
});

// PATCH /api/lessons/:id/status — Approver duyệt / từ chối
router.patch('/:id/status', ...isReviewer, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { status } = req.body;
    if (!['Active', 'Inactive', 'Pending', 'Rejected'].includes(status)) {
      return fail(res, 'Trạng thái không hợp lệ', 400);
    }
    const lesson = await lessonDao.getById(id);
    if (!lesson) return fail(res, 'Không tìm thấy bài học', 404);

    await lessonDao.updateStatus(id, status);

    const msg = status === 'Active' ? 'Đã duyệt bài học' : status === 'Rejected' ? 'Đã từ chối bài học' : 'Đã cập nhật trạng thái';
    ok(res, null, msg);
  } catch (err) { next(err); }
});

router.patch('/:id/inactive', ...isEditor, async (req, res, next) => {
  try {
    await lessonDao.setInactive(parseInt(req.params.id));
    ok(res, null, 'Đã vô hiệu hóa bài học');
  } catch (err) { next(err); }
});

router.patch('/:id/recover', ...isEditor, async (req, res, next) => {
  try {
    await lessonDao.recover(parseInt(req.params.id));
    ok(res, null, 'Đã khôi phục bài học');
  } catch (err) { next(err); }
});

router.delete('/:id', ...isEditor, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const [qCount, tCount] = await Promise.all([
      lessonDao.countQuestions(id),
      lessonDao.countTests(id),
    ]);
    if (qCount > 0 || tCount > 0) {
      return fail(res, `Không thể xóa: bài học có ${qCount} câu hỏi, ${tCount} bài kiểm tra`, 400);
    }
    await lessonDao.delete(id);
    ok(res, null, 'Xóa bài học thành công');
  } catch (err) { next(err); }
});

module.exports = router;
