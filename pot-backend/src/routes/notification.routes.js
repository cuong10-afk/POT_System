/**
 * notification.routes.js — Thay thế NotificationServlet, MarkNotificationReadServlet
 */
const express = require('express');
const router = express.Router();
const notificationDao = require('../dao/notificationDao');
const { auth } = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');
const { fail } = require('../utils/apiResponse');

const isAuth = [auth];
const isAdmin = [auth, requireRole('Admin')];

router.get('/', isAuth[0], async (req, res, next) => {
  try {
    const notifications = await notificationDao.getByUserId(req.user.userId);
    res.json({ data: notifications });
  } catch (err) { next(err); }
});

router.get('/unread-count', isAuth[0], async (req, res, next) => {
  try {
    const count = await notificationDao.countUnread(req.user.userId);
    res.json({ count });
  } catch (err) { next(err); }
});

// PATCH /read-all — đặt TRƯỚC /:id/read
router.patch('/read-all', isAuth[0], async (req, res, next) => {
  try {
    await notificationDao.markAllAsRead(req.user.userId);
    res.json({ message: 'Đã đánh dấu tất cả đã đọc' });
  } catch (err) { next(err); }
});

router.patch('/:id/read', isAuth[0], async (req, res, next) => {
  try {
    const updated = await notificationDao.markAsRead(parseInt(req.params.id), req.user.userId);
    if (!updated) return fail(res, 'Không tìm thấy thông báo', 404);
    res.json({ message: 'Đã đánh dấu đã đọc' });
  } catch (err) { next(err); }
});

router.post('/', ...isAdmin, async (req, res, next) => {
  try {
    const { userId, title, message } = req.body;
    if (!userId || !message) return res.status(400).json({ message: 'Thiếu thông tin' });
    await notificationDao.insert({ userId: +userId, title, message, status: 'Unread' });
    res.status(201).json({ message: 'Đã gửi thông báo' });
  } catch (err) { next(err); }
});

router.delete('/:id', ...isAdmin, async (req, res, next) => {
  try {
    await notificationDao.delete(parseInt(req.params.id));
    res.json({ message: 'Đã xóa thông báo' });
  } catch (err) { next(err); }
});

module.exports = router;
