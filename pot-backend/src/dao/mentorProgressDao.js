/**
 * mentorProgressDao.js — Migrate từ MentorProgressDAO.java (43 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  progressId:   row.progress_id,
  assignmentId: row.assignment_id,
  progressNote: row.progress_note,
  updateDate:   row.update_date,
});

const mentorProgressDao = {
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM MentorProgress');
    return result.recordset.map(mapRow);
  },

  async getByAssignmentId(assignmentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('assignmentId', sql.Int, assignmentId)
      .query('SELECT * FROM MentorProgress WHERE assignment_id = @assignmentId ORDER BY update_date DESC');
    return result.recordset.map(mapRow);
  },

  async insert(assignmentId, progressNote) {
    const pool = await getPool();
    await pool.request()
      .input('assignmentId', sql.Int,      assignmentId)
      .input('progressNote', sql.NVarChar, progressNote)
      .query("INSERT INTO MentorProgress (assignment_id, progress_note, update_date) VALUES (@assignmentId, @progressNote, GETDATE())");
  },
};

module.exports = mentorProgressDao;
