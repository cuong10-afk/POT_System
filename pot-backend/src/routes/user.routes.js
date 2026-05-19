/**
 * user.routes.js — Thay thế UserServlet / AdminUserServlet
 */
const express   = require('express');
const router    = express.Router();
const bcrypt    = require('bcryptjs');
const userDao   = require('../dao/userDao');
const { auth }  = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');

const isAdmin = [auth, requireRole('Admin')];
const isAuth  = [auth];

// GET /api/users — Admin
router.get('/', ...isAdmin, async (req, res, next) => {
  try {
    const { search = '', role, status, page = 1, pageSize = 10 } = req.query;
    const [users, total] = await Promise.all([
      userDao.searchUsers(search, role || null, status || null, +page, +pageSize),
      userDao.getTotalUsers(search, role || null, status || null),
    ]);
    res.json({ data: users, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/users/mentors
router.get('/mentors', ...isAuth, async (req, res, next) => {
  try {
    const mentors = await userDao.searchUsers('', 'Mentor', 'Active', 1, 100);
    res.json({ data: mentors });
  } catch (err) { next(err); }
});

// GET /api/users/search-student?email= — Parent tìm học sinh (CheckEmail + link flow)
router.get('/search-student', isAuth[0], async (req, res, next) => {
  try {
    if (req.user.role !== 'Parent' && req.user.role !== 'Admin') {
      return res.status(403).json({ message: 'Không có quyền tìm học sinh' });
    }
    const email = (req.query.email || '').trim().toLowerCase();
    if (!email) return res.status(400).json({ message: 'Thiếu email' });
    const student = await userDao.getUserByEmail(email);
    if (!student || student.role !== 'Student') {
      return res.status(404).json({ message: 'Không tìm thấy học sinh với email này' });
    }
    const { password: _, ...safe } = student;
    res.json(safe);
  } catch (err) { next(err); }
});

// GET /api/users/my-students — students linked to parent
router.get('/my-students', ...isAuth, async (req, res, next) => {
  try {
    const students = await userDao.getLinkedStudents(req.user.userId);
    res.json({ data: students });
  } catch (err) { next(err); }
});

// GET /api/users/:id
router.get('/:id', ...isAuth, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    if (req.user.role !== 'Admin' && req.user.userId !== id)
      return res.status(403).json({ message: 'Không có quyền truy cập' });
    const user = await userDao.getUserById(id);
    if (!user) return res.status(404).json({ message: 'Không tìm thấy người dùng' });
    const { password: _, ...safeUser } = user;
    res.json(safeUser);
  } catch (err) { next(err); }
});

// PUT /api/users/:id
router.put('/:id', ...isAuth, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    if (req.user.role !== 'Admin' && req.user.userId !== id)
      return res.status(403).json({ message: 'Không có quyền truy cập' });
    const { fullName, phone, imagePath, dob, specialization } = req.body;
    await userDao.updateProfile(id, { fullName, phone, imagePath, dob, specialization });
    res.json({ message: 'Cập nhật thông tin thành công' });
  } catch (err) { next(err); }
});

// PATCH /api/users/:id/status
router.patch('/:id/status', ...isAdmin, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id);
    const { status } = req.body;
    const user = await userDao.getUserById(id);
    if (!user) return res.status(404).json({ message: 'Không tìm thấy người dùng' });
    await userDao.updateUser({ ...user, status });
    res.json({ message: 'Cập nhật trạng thái thành công' });
  } catch (err) { next(err); }
});

// POST /api/users — Admin tạo user
router.post('/', ...isAdmin, async (req, res, next) => {
  try {
    const { fullName, email, password, phone, role, status = 'Active' } = req.body;
    if (!fullName || !email || !password || !role)
      return res.status(400).json({ message: 'Thiếu thông tin bắt buộc' });
    const exists = await userDao.getUserByEmail(email.trim());
    if (exists) return res.status(409).json({ message: 'Email đã được sử dụng' });
    const hashed = await bcrypt.hash(password, 12);
    await userDao.insertUser({ fullName, email: email.trim(), password: hashed, phone, role, status });
    res.status(201).json({ message: 'Tạo người dùng thành công' });
  } catch (err) { next(err); }
});

// POST /api/users/link-student — Parent liên kết học sinh
router.post('/link-student', isAuth[0], async (req, res, next) => {
  try {
    const { parentId, studentId } = req.body;
    if (!parentId || !studentId)
      return res.status(400).json({ message: 'Thiếu parentId hoặc studentId' });
    // Chỉ parent hoặc admin mới được liên kết
    if (req.user.role !== 'Admin' && req.user.userId !== parseInt(parentId))
      return res.status(403).json({ message: 'Không có quyền thực hiện' });
    const student = await userDao.getUserById(parseInt(studentId));
    if (!student || student.role !== 'Student')
      return res.status(404).json({ message: 'Không tìm thấy học sinh' });
    if (student.parentId)
      return res.status(409).json({ message: 'Học sinh này đã được liên kết với phụ huynh khác' });
    await userDao.linkStudent(parseInt(parentId), parseInt(studentId));
    res.json({ message: 'Liên kết thành công' });
  } catch (err) { next(err); }
});

// DELETE /api/users/:id — Admin xóa mềm user (DeleteUserServlet)
router.delete('/:id', ...isAdmin, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id, 10);
    if (id === req.user.userId) {
      return res.status(400).json({ message: 'Không thể xóa chính mình' });
    }
    const user = await userDao.getUserById(id);
    if (!user) return res.status(404).json({ message: 'Không tìm thấy người dùng' });
    await userDao.deleteUser(id);
    res.json({ message: 'Đã xóa người dùng' });
  } catch (err) { next(err); }
});

// DELETE /api/users/link-student/:studentId — Hủy liên kết
router.delete('/link-student/:studentId', isAuth[0], async (req, res, next) => {
  try {
    const studentId = parseInt(req.params.studentId);
    const student = await userDao.getUserById(studentId);
    if (!student) return res.status(404).json({ message: 'Không tìm thấy học sinh' });
    if (req.user.role !== 'Admin' && req.user.userId !== student.parentId)
      return res.status(403).json({ message: 'Không có quyền thực hiện' });
    await userDao.unlinkStudent(studentId);
    res.json({ message: 'Đã hủy liên kết' });
  } catch (err) { next(err); }
});

module.exports = router;
