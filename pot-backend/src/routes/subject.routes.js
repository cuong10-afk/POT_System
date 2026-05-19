/**
 * subject.routes.js — Thay thế SubjectServlet + SubjectListByGradeServlet
 */
const express     = require('express');
const router      = express.Router();
const subjectDao  = require('../dao/subjectDao');
const { isContentStaff } = require('../middleware/roles');

// GET /api/subjects?gradeId=&search=&status=&page=&pageSize=
router.get('/', async (req, res, next) => {
  try {
    const { gradeId = '', search = '', status = '', page = 1, pageSize = 10 } = req.query;
    const [subjects, total] = await Promise.all([
      subjectDao.selectAllFilteredPaged(search, gradeId, status, +page, +pageSize),
      subjectDao.countFiltered(search, gradeId, status),
    ]);
    res.json({ data: subjects, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/subjects/by-grade/:gradeId — active subjects
router.get('/by-grade/:gradeId', async (req, res, next) => {
  try {
    const ids = await subjectDao.getSubjectIdsByGradeId(parseInt(req.params.gradeId));
    res.json({ data: ids });
  } catch (err) { next(err); }
});

// GET /api/subjects/all — full list no filter
router.get('/all', async (req, res, next) => {
  try {
    const subjects = await subjectDao.selectAll();
    res.json({ data: subjects });
  } catch (err) { next(err); }
});

// GET /api/subjects/:id
router.get('/:id', async (req, res, next) => {
  try {
    const subject = await subjectDao.getById(parseInt(req.params.id));
    if (!subject) return res.status(404).json({ message: 'Không tìm thấy môn học' });
    res.json(subject);
  } catch (err) { next(err); }
});

// POST /api/subjects
router.post('/', ...isContentStaff, async (req, res, next) => {
  try {
    const { subjectName, gradeId, imageUrl, status = 'Active' } = req.body;
    if (!subjectName || !gradeId) return res.status(400).json({ message: 'Thiếu thông tin bắt buộc' });
    const exists = await subjectDao.checkSubjectNameExists(subjectName, parseInt(gradeId));
    if (exists) return res.status(409).json({ message: 'Tên môn học đã tồn tại trong lớp này' });
    await subjectDao.insert(subjectName, parseInt(gradeId), imageUrl || null);
    res.status(201).json({ message: 'Thêm môn học thành công' });
  } catch (err) { next(err); }
});

// PUT /api/subjects/:id
router.put('/:id', ...isContentStaff, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { subjectName, gradeId, imageUrl, status } = req.body;
    if (!subjectName || !gradeId) return res.status(400).json({ message: 'Thiếu thông tin bắt buộc' });
    const exists = await subjectDao.checkSubjectNameExists(subjectName, parseInt(gradeId), id);
    if (exists) return res.status(409).json({ message: 'Tên môn học đã tồn tại trong lớp này' });
    await subjectDao.update({ subjectId: id, subjectName, gradeId: parseInt(gradeId), image: imageUrl, status });
    res.json({ message: 'Cập nhật môn học thành công' });
  } catch (err) { next(err); }
});

// DELETE /api/subjects/:id
router.delete('/:id', ...isContentStaff, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const count = await subjectDao.countChapters(id);
    if (count > 0) return res.status(400).json({ message: `Không thể xóa: môn có ${count} chương` });
    await subjectDao.delete(id);
    res.json({ message: 'Xóa môn học thành công' });
  } catch (err) { next(err); }
});

module.exports = router;
