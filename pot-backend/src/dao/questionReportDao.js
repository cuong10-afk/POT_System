/**
 * questionReportDao.js — Migrate từ QuestionReportDAO.java (253 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  reportId:      row.report_id,
  questionId:    row.question_id,
  userId:        row.user_id,
  reportContent: row.report_content,
  reportDate:    row.report_date,
  status:        row.status,
});

const questionReportDao = {

  async getById(reportId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('reportId', sql.Int, reportId)
      .query('SELECT report_id, question_id, user_id, report_content, report_date, status FROM QuestionReport WHERE report_id = @reportId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  async getAll() {
    const pool = await getPool();
    const result = await pool.request()
      .query('SELECT report_id, question_id, user_id, report_content, report_date, status FROM QuestionReport');
    return result.recordset.map(mapRow);
  },

  async getPaginated(page = 1, pageSize = 10) {
    const pool = await getPool();
    const result = await pool.request()
      .input('offset',   sql.Int, (page - 1) * pageSize)
      .input('pageSize', sql.Int, pageSize)
      .query(`SELECT report_id, question_id, user_id, report_content, report_date, status
              FROM QuestionReport ORDER BY report_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  async getTotal() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT COUNT(*) AS cnt FROM QuestionReport');
    return result.recordset[0].cnt;
  },

  async getStatsByStatus() {
    const pool = await getPool();
    const result = await pool.request().query(
      `SELECT status, COUNT(*) AS cnt FROM QuestionReport GROUP BY status`
    );
    const stats = { Pending: 0, Resolved: 0, Rejected: 0, total: 0 };
    for (const row of result.recordset) {
      const key = row.status || 'Pending';
      stats[key] = row.cnt;
      stats.total += row.cnt;
    }
    return stats;
  },

  async insert(report) {
    const pool = await getPool();
    await pool.request()
      .input('questionId',    sql.Int,      report.questionId)
      .input('userId',        sql.Int,      report.userId)
      .input('reportContent', sql.NVarChar, report.reportContent)
      .input('reportDate',    sql.DateTime, report.reportDate || new Date())
      .input('status',        sql.NVarChar, report.status || 'Pending')
      .query('INSERT INTO QuestionReport (question_id, user_id, report_content, report_date, status) VALUES (@questionId, @userId, @reportContent, @reportDate, @status)');
  },

  async updateReportStatus(reportId, status) {
    const pool = await getPool();
    const result = await pool.request()
      .input('status',   sql.NVarChar, status)
      .input('reportId', sql.Int,      reportId)
      .query('UPDATE QuestionReport SET status = @status WHERE report_id = @reportId');
    return result.rowsAffected[0] > 0;
  },

  async getQuestionContentById(questionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('questionId', sql.Int, questionId)
      .query('SELECT question_content FROM Question WHERE question_id = @questionId');
    return result.recordset.length > 0 ? result.recordset[0].question_content : null;
  },

  async getQuestionDetailsById(questionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('questionId', sql.Int, questionId)
      .query('SELECT question_content, answer, correct_answer FROM Question WHERE question_id = @questionId');
    if (result.recordset.length > 0) {
      const r = result.recordset[0];
      return { content: r.question_content, answer: r.answer, correctAnswer: r.correct_answer };
    }
    return null;
  },

  async updateQuestionContent(questionId, newContent, newAnswer = null, newCorrectAnswer = null) {
    const pool = await getPool();
    let query = 'UPDATE Question SET question_content = @content';
    const request = pool.request()
      .input('content',    sql.NVarChar, newContent)
      .input('questionId', sql.Int,      questionId);
    if (newAnswer !== null) { query += ', answer = @answer'; request.input('answer', sql.NVarChar, newAnswer); }
    if (newCorrectAnswer !== null) { query += ', correct_answer = @correctAnswer'; request.input('correctAnswer', sql.NVarChar, newCorrectAnswer); }
    query += ' WHERE question_id = @questionId';
    const result = await request.query(query);
    return result.rowsAffected[0] > 0;
  },

  async updateQuestionStatus(questionId, status) {
    const pool = await getPool();
    const result = await pool.request()
      .input('status',     sql.NVarChar, status)
      .input('questionId', sql.Int,      questionId)
      .query('UPDATE Question SET status = @status WHERE question_id = @questionId');
    return result.rowsAffected[0] > 0;
  },

  /** Java: deleteQuestion — cascade xoá mềm question */
  async deleteQuestion(questionId) {
    const pool = await getPool();
    const transaction = new sql.Transaction(pool);
    await transaction.begin();
    try {
      const check = await transaction.request()
        .input('questionId', sql.Int, questionId)
        .query('SELECT COUNT(*) AS cnt FROM Question WHERE question_id = @questionId');
      if (check.recordset[0].cnt === 0) { await transaction.rollback(); return false; }
      const req = () => transaction.request().input('questionId', sql.Int, questionId);
      await req().query('DELETE FROM QuestionReport WHERE question_id = @questionId');
      await req().query('DELETE FROM TestQuestionResult WHERE test_question_id IN (SELECT test_question_id FROM TestQuestion WHERE question_id = @questionId)');
      await req().query('DELETE FROM TestQuestion WHERE question_id = @questionId');
      const result = await req().query("UPDATE Question SET status = 'Deleted' WHERE question_id = @questionId");
      await transaction.commit();
      return result.rowsAffected[0] > 0;
    } catch (err) {
      await transaction.rollback();
      throw err;
    }
  },
};

module.exports = questionReportDao;
