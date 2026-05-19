/**
 * notificationDao.js — Migrate từ NotificationDAO.java
 * Table: Notification (notification_id, user_id, report_id, title, message, created_date, status)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  notificationId: row.notification_id,
  userId:         row.user_id,
  reportId:       row.report_id  || null,
  title:          row.title      || null,
  message:        row.message,
  createdDate:    row.created_date,
  status:         row.status,
});

const notificationDao = {

  /** Lấy tất cả thông báo của user, sắp xếp mới nhất trước */
  async getByUserId(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query(`SELECT * FROM Notification WHERE user_id = @userId ORDER BY created_date DESC`);
    return result.recordset.map(mapRow);
  },

  /** Java: updateNotificationStatus — dùng report_id */
  async updateStatus(reportId, status) {
    const pool = await getPool();
    await pool.request()
      .input('status',   sql.NVarChar, status)
      .input('reportId', sql.Int,      reportId)
      .query('UPDATE Notification SET status = @status WHERE report_id = @reportId');
  },

  /** Đánh dấu notification_id cụ thể đã đọc */
  async markAsRead(notificationId, userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('notificationId', sql.Int, notificationId)
      .input('userId', sql.Int, userId)
      .query("UPDATE Notification SET status = 'Read' WHERE notification_id = @notificationId AND user_id = @userId");
    return result.rowsAffected[0] > 0;
  },

  /** Đánh dấu tất cả thông báo của user đã đọc */
  async markAllAsRead(userId) {
    const pool = await getPool();
    await pool.request()
      .input('userId', sql.Int, userId)
      .query("UPDATE Notification SET status = 'Read' WHERE user_id = @userId AND status != 'Read'");
  },

  /** Admin gửi thông báo cho user */
  async insert(notification) {
    const pool = await getPool();
    await pool.request()
      .input('userId',   sql.Int,      notification.userId)
      .input('reportId', sql.Int,      notification.reportId  || null)
      .input('title',    sql.NVarChar, notification.title     || null)
      .input('message',  sql.NVarChar, notification.message)
      .input('status',   sql.NVarChar, notification.status    || 'Unread')
      .query(`INSERT INTO Notification (user_id, report_id, title, message, created_date, status)
              VALUES (@userId, @reportId, @title, @message, GETDATE(), @status)`);
  },

  /** Xóa notification_id */
  async delete(notificationId) {
    const pool = await getPool();
    await pool.request()
      .input('notificationId', sql.Int, notificationId)
      .query('DELETE FROM Notification WHERE notification_id = @notificationId');
  },

  /** Đếm thông báo chưa đọc của user */
  async countUnread(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query("SELECT COUNT(*) AS cnt FROM Notification WHERE user_id = @userId AND status = 'Unread'");
    return result.recordset[0].cnt;
  },
};

module.exports = notificationDao;
