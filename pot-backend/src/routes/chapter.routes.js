/**
 * chapter.routes.js — Thay thế ChapterListServlet, AddChapterServlet, EditChapterServlet
 */
const express      = require('express');
const router       = express.Router();
const chapterDao   = require('../dao/chapterDao');
const { auth } = require('../middleware/auth');
const { requireStudentPackageAccess } = require('../middleware/packageAccess');
const { isEditor, isAuth } = require('../middleware/roles');

// GET /api/chapters?subjectId=&search=&status=&page=&pageSize=
router.get('/', async (req, res, next) => {
  try {
    const { subjectId = '', search = '', status = '', page = 1, pageSize = 10 } = req.query;
    const [chapters, total] = await Promise.all([
      chapterDao.selectAllFilteredPaged(search, subjectId, status, +page, +pageSize),
      chapterDao.countFiltered(search, subjectId, status),
    ]);
    res.json({ data: chapters, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/chapters/subject/:subjectId — active chapters
router.get('/subject/:subjectId', ...isAuth, requireStudentPackageAccess, async (req, res, next) => {
  try {
    const chapters = await chapterDao.selectBySubjectId(parseInt(req.params.subjectId));
    res.json({ data: chapters });
  } catch (err) { next(err); }
});

// GET /api/chapters/:id
router.get('/:id', async (req, res, next) => {
  try {
    const chapter = await chapterDao.getById(parseInt(req.params.id));
    if (!chapter) return res.status(404).json({ message: 'Không tìm thấy chương' });
    res.json(chapter);
  } catch (err) { next(err); }
});

// POST /api/chapters
router.post('/', ...isEditor, async (req, res, next) => {
  try {
    const { chapterName, subjectId } = req.body;
    if (!chapterName || !subjectId) return res.status(400).json({ message: 'Thiếu thông tin bắt buộc' });
    const exists = await chapterDao.checkChapterNameExists(chapterName, parseInt(subjectId));
    if (exists) return res.status(409).json({ message: 'Tên chương đã tồn tại trong môn học này' });
    await chapterDao.insert(chapterName, parseInt(subjectId));
    res.status(201).json({ message: 'Thêm chương thành công' });
  } catch (err) { next(err); }
});

// PUT /api/chapters/:id
router.put('/:id', ...isEditor, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { chapterName, subjectId } = req.body;
    if (!chapterName || !subjectId) return res.status(400).json({ message: 'Thiếu thông tin bắt buộc' });
    const exists = await chapterDao.checkChapterNameExists(chapterName, parseInt(subjectId), id);
    if (exists) return res.status(409).json({ message: 'Tên chương đã tồn tại trong môn học này' });
    await chapterDao.update({ chapterId: id, chapterName, subjectId: parseInt(subjectId) });
    res.json({ message: 'Cập nhật chương thành công' });
  } catch (err) { next(err); }
});

// PATCH /api/chapters/:id/inactive
router.patch('/:id/inactive', ...isEditor, async (req, res, next) => {
  try {
    await chapterDao.setInactive(parseInt(req.params.id));
    res.json({ message: 'Đã vô hiệu hóa chương' });
  } catch (err) { next(err); }
});

// PATCH /api/chapters/:id/recover
router.patch('/:id/recover', ...isEditor, async (req, res, next) => {
  try {
    await chapterDao.recover(parseInt(req.params.id));
    res.json({ message: 'Đã khôi phục chương' });
  } catch (err) { next(err); }
});

// DELETE /api/chapters/:id
router.delete('/:id', ...isEditor, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const count = await chapterDao.countLessons(id);
    if (count > 0) return res.status(400).json({ message: `Không thể xóa: chương có ${count} bài học` });
    await chapterDao.delete(id);
    res.json({ message: 'Xóa chương thành công' });
  } catch (err) { next(err); }
});

module.exports = router;
