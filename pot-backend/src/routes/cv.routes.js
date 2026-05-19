/**
 * cv.routes.js — CV mentor (CVDAO.java)
 */
const express = require('express');
const router = express.Router();
const cvDao = require('../dao/cvDao');
const { auth } = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');
const { ok, fail, created } = require('../utils/apiResponse');

const isAuth = [auth];
const isMentor = [auth, requireRole('Mentor')];
const isAdmin = [auth, requireRole('Admin')];

// GET /api/cv/my — Mentor xem CV của mình
router.get('/my', ...isMentor, async (req, res, next) => {
  try {
    const list = await cvDao.getByUserId(req.user.userId);
    ok(res, list);
  } catch (err) { next(err); }
});

// POST /api/cv/my — Mentor upload (filePath = URL hoặc path đã upload)
router.post('/my', ...isMentor, async (req, res, next) => {
  try {
    const { filePath } = req.body;
    if (!filePath?.trim()) return fail(res, 'Thiếu đường dẫn file CV', 400);
    await cvDao.insert(req.user.userId, filePath.trim());
    created(res, null, 'Đã gửi CV, chờ Admin duyệt');
  } catch (err) { next(err); }
});

// GET /api/cv — Admin xem tất cả
router.get('/', ...isAdmin, async (req, res, next) => {
  try {
    const list = await cvDao.selectAll();
    ok(res, list);
  } catch (err) { next(err); }
});

// PATCH /api/cv/:id/status — Admin duyệt CV
router.patch('/:id/status', ...isAdmin, async (req, res, next) => {
  try {
    const { status } = req.body;
    if (!['Pending', 'Approved', 'Rejected'].includes(status)) {
      return fail(res, 'Trạng thái không hợp lệ', 400);
    }
    await cvDao.updateStatus(parseInt(req.params.id, 10), status);
    ok(res, null, 'Cập nhật trạng thái CV thành công');
  } catch (err) { next(err); }
});

module.exports = router;
