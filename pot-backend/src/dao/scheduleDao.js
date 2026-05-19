/**
 * scheduleDao.js — Migrate từ ScheduleDAO.java (46 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  scheduleId:   row.schedule_id,
  assignmentId: row.assignment_id,
  sessionDate:  row.session_date,
  startTime:    row.start_time,
  endTime:      row.end_time,
  status:       row.status,
});

const scheduleDao = {
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM Schedule');
    return result.recordset.map(mapRow);
  },

  async getByAssignmentId(assignmentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('assignmentId', sql.Int, assignmentId)
      .query('SELECT * FROM Schedule WHERE assignment_id = @assignmentId ORDER BY session_date ASC, start_time ASC');
    return result.recordset.map(mapRow);
  },

  async insert(schedule) {
    const pool = await getPool();
    await pool.request()
      .input('assignmentId', sql.Int,      schedule.assignmentId)
      .input('sessionDate',  sql.Date,     schedule.sessionDate)
      .input('startTime',    sql.NVarChar, schedule.startTime)
      .input('endTime',      sql.NVarChar, schedule.endTime)
      .input('status',       sql.NVarChar, schedule.status || 'Scheduled')
      .query(`INSERT INTO Schedule (assignment_id, session_date, start_time, end_time, status)
              VALUES (@assignmentId, @sessionDate, @startTime, @endTime, @status)`);
  },

  async updateStatus(scheduleId, status) {
    const pool = await getPool();
    await pool.request()
      .input('status',     sql.NVarChar, status)
      .input('scheduleId', sql.Int,      scheduleId)
      .query('UPDATE Schedule SET status = @status WHERE schedule_id = @scheduleId');
  },
};

module.exports = scheduleDao;
