/**
 * chatDao.js — Migrate từ ChatDAO.java (37 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  chatId:       row.chat_id,
  assignmentId: row.assignment_id,
  senderId:     row.sender_id,
  message:      row.message,
  sendTime:     row.send_time,
});

const chatDao = {
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM Chat');
    return result.recordset.map(mapRow);
  },

  async getByAssignmentId(assignmentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('assignmentId', sql.Int, assignmentId)
      .query('SELECT * FROM Chat WHERE assignment_id = @assignmentId ORDER BY send_time ASC');
    return result.recordset.map(mapRow);
  },

  async insert(assignmentId, senderId, message) {
    const pool = await getPool();
    const result = await pool.request()
      .input('assignmentId', sql.Int,      assignmentId)
      .input('senderId',     sql.Int,      senderId)
      .input('message',      sql.NVarChar, message)
      .query(`INSERT INTO Chat (assignment_id, sender_id, message, send_time)
              OUTPUT INSERTED.chat_id
              VALUES (@assignmentId, @senderId, @message, GETDATE())`);
    return result.recordset[0]?.chat_id;
  },
};

module.exports = chatDao;
