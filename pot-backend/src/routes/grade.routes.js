/**
 * grade.routes.js — Thay thế GradeServlet
 */
const express  = require('express');
const router   = express.Router();
const gradeDao = require('../dao/gradeDao');
const { isStaffAdmin } = require('../middleware/roles');

// GET /api/grades
router.get('/', async (req, res, next) => {
  try {
    const { search, status } = req.query;
    if (search || status) {
      const grades = await gradeDao.selectAllFiltered(search || '', status || '');
      return res.json({ data: grades });
    }
    const grades = await gradeDao.selectAll();
    res.json({ data: grades });
  } catch (err) { next(err); }
});

// GET /api/grades/active
router.get('/active', async (req, res, next) => {
  try {
    const grades = await gradeDao.getActiveGrades();
    res.json({ data: grades });
  } catch (err) { next(err); }
});

// GET /api/grades/:id
router.get('/:id', async (req, res, next) => {
  try {
    const grade = await gradeDao.getById(parseInt(req.params.id));
    if (!grade) return res.status(404).json({ message: 'Không tìm thấy lớp' });
    res.json(grade);
  } catch (err) { next(err); }
});

// POST /api/grades
router.post('/', ...isStaffAdmin, async (req, res, next) => {
  try {
    const { gradeName, imageUrl, status = 'Active' } = req.body;
    if (!gradeName) return res.status(400).json({ message: 'Tên lớp không được để trống' });
    const exists = await gradeDao.checkGradeNameExists(gradeName);
    if (exists) return res.status(409).json({ message: 'Tên lớp đã tồn tại' });
    await gradeDao.insert(gradeName, imageUrl || null);
    res.status(201).json({ message: 'Thêm lớp thành công' });
  } catch (err) { next(err); }
});

// PUT /api/grades/:id
router.put('/:id', ...isStaffAdmin, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { gradeName, imageUrl, status } = req.body;
    if (!gradeName) return res.status(400).json({ message: 'Tên lớp không được để trống' });
    const exists = await gradeDao.checkGradeNameExists(gradeName, id);
    if (exists) return res.status(409).json({ message: 'Tên lớp đã tồn tại' });
    await gradeDao.update({ gradeId: id, gradeName, imageUrl, status });
    res.json({ message: 'Cập nhật lớp thành công' });
  } catch (err) { next(err); }
});

// DELETE /api/grades/:id
router.delete('/:id', ...isStaffAdmin, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const count = await gradeDao.countSubjects(id);
    if (count > 0) return res.status(400).json({ message: `Không thể xóa: lớp có ${count} môn học` });
    await gradeDao.delete(id);
    res.json({ message: 'Xóa lớp thành công' });
  } catch (err) { next(err); }
});

module.exports = router;
