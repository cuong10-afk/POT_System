/**
 * mentorAssignmentDao.js — Migrate từ MentorAssignmentDAO.java (78 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  assignmentId: row.assignment_id,
  mentorId:     row.mentor_id,
  menteeId:     row.mentee_id,
  subjectId:    row.subject_id,
  startDate:    row.start_date,
  endDate:      row.end_date,
  status:       row.status,
});

const mentorAssignmentDao = {
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM MentorAssignment');
    return result.recordset.map(mapRow);
  },

  async getById(assignmentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('assignmentId', sql.Int, assignmentId)
      .query('SELECT * FROM MentorAssignment WHERE assignment_id = @assignmentId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: getSubjectsForMentee(int menteeId) */
  async getSubjectsForMentee(menteeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('menteeId', sql.Int, menteeId)
      .query(`SELECT s.subject_name FROM Subject s
              JOIN MentorAssignment ma ON s.subject_id = ma.subject_id
              WHERE ma.mentee_id = @menteeId`);
    return result.recordset.map(r => r.subject_name);
  },

  /** Java: getMenteesForMentor(int mentorId) */
  async getMenteesForMentor(mentorId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('mentorId', sql.Int, mentorId)
      .query(`SELECT u.full_name FROM [User] u
              JOIN MentorAssignment ma ON u.user_id = ma.mentee_id
              WHERE ma.mentor_id = @mentorId`);
    return result.recordset.map(r => r.full_name);
  },

  async getByMentorId(mentorId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('mentorId', sql.Int, mentorId)
      .query("SELECT * FROM MentorAssignment WHERE mentor_id = @mentorId AND status = 'Active'");
    return result.recordset.map(mapRow);
  },

  async insert(assignment) {
    const pool = await getPool();
    await pool.request()
      .input('mentorId',  sql.Int,      assignment.mentorId)
      .input('menteeId',  sql.Int,      assignment.menteeId)
      .input('subjectId', sql.Int,      assignment.subjectId)
      .input('startDate', sql.Date,     assignment.startDate)
      .input('endDate',   sql.Date,     assignment.endDate)
      .input('status',    sql.NVarChar, assignment.status || 'Active')
      .query(`INSERT INTO MentorAssignment (mentor_id, mentee_id, subject_id, start_date, end_date, status)
              VALUES (@mentorId, @menteeId, @subjectId, @startDate, @endDate, @status)`);
  },
};

module.exports = mentorAssignmentDao;
