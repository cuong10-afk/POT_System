/**
 * cvDao.js — Migrate từ CVDAO.java (37 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  cvId:       row.cv_id,
  userId:     row.user_id,
  filePath:   row.file_path,
  uploadDate: row.upload_date,
  status:     row.status,
});

const cvDao = {
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM CV');
    return result.recordset.map(mapRow);
  },

  async getByUserId(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query('SELECT * FROM CV WHERE user_id = @userId ORDER BY upload_date DESC');
    return result.recordset.map(mapRow);
  },

  async insert(userId, filePath) {
    const pool = await getPool();
    await pool.request()
      .input('userId',   sql.Int,      userId)
      .input('filePath', sql.NVarChar, filePath)
      .query("INSERT INTO CV (user_id, file_path, upload_date, status) VALUES (@userId, @filePath, GETDATE(), 'Pending')");
  },

  async updateStatus(cvId, status) {
    const pool = await getPool();
    await pool.request()
      .input('status', sql.NVarChar, status)
      .input('cvId',   sql.Int,      cvId)
      .query('UPDATE CV SET status = @status WHERE cv_id = @cvId');
  },
};

module.exports = cvDao;
