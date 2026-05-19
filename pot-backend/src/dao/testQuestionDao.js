/**
 * testQuestionDao.js — Migrate từ TestQuestionDAO.java (210 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  testQuestionId: row.test_question_id,
  testId:         row.test_id,
  questionId:     row.question_id,
  status:         row.status,
});

const testQuestionDao = {

  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM TestQuestion');
    return result.recordset.map(mapRow);
  },

  async getById(testQuestionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testQuestionId', sql.Int, testQuestionId)
      .query('SELECT * FROM TestQuestion WHERE test_question_id = @testQuestionId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  async getByTestId(testId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testId', sql.Int, testId)
      .query('SELECT * FROM TestQuestion WHERE test_id = @testId');
    return result.recordset.map(mapRow);
  },

  async isQuestionInTest(testId, questionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testId',     sql.Int, testId)
      .input('questionId', sql.Int, questionId)
      .query('SELECT COUNT(*) AS cnt FROM TestQuestion WHERE test_id = @testId AND question_id = @questionId');
    return result.recordset[0].cnt > 0;
  },

  async getTestQuestionId(testId, questionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testId',     sql.Int, testId)
      .input('questionId', sql.Int, questionId)
      .query('SELECT test_question_id FROM TestQuestion WHERE test_id = @testId AND question_id = @questionId');
    return result.recordset.length > 0 ? result.recordset[0].test_question_id : -1;
  },

  async insert(testId, questionId) {
    const pool = await getPool();
    await pool.request()
      .input('testId',     sql.Int,      testId)
      .input('questionId', sql.Int,      questionId)
      .query("INSERT INTO TestQuestion (test_id, question_id, status) VALUES (@testId, @questionId, 'Active')");
  },

  async delete(testQuestionId) {
    const pool = await getPool();
    await pool.request()
      .input('testQuestionId', sql.Int, testQuestionId)
      .query('DELETE FROM TestQuestion WHERE test_question_id = @testQuestionId');
  },

  /** Java: deleteWithRelatedResults — cascade xoá TestQuestionResult trước */
  async deleteWithRelatedResults(testQuestionId) {
    const pool = await getPool();
    const transaction = new sql.Transaction(pool);
    await transaction.begin();
    try {
      await transaction.request()
        .input('testQuestionId', sql.Int, testQuestionId)
        .query('DELETE FROM TestQuestionResult WHERE test_question_id = @testQuestionId');
      await transaction.request()
        .input('testQuestionId', sql.Int, testQuestionId)
        .query('DELETE FROM TestQuestion WHERE test_question_id = @testQuestionId');
      await transaction.commit();
    } catch (err) {
      await transaction.rollback();
      throw err;
    }
  },

  /** Từ TestQuestionDAO: insertTestQuestionResult */
  async insertTestQuestionResult(attemptId, testQuestionId, answerText, isCorrect) {
    const pool = await getPool();
    await pool.request()
      .input('attemptId',     sql.Int,     attemptId)
      .input('testQuestionId',sql.Int,     testQuestionId)
      .input('answerText',    sql.NVarChar,answerText)
      .input('isCorrect',     sql.Bit,     isCorrect ? 1 : 0)
      .query('INSERT INTO TestQuestionResult (attempt_id, test_question_id, answer_text, is_correct) VALUES (@attemptId, @testQuestionId, @answerText, @isCorrect)');
  },
};

module.exports = testQuestionDao;
