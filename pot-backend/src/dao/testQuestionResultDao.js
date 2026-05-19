/**
 * testQuestionResultDao.js — Migrate từ TestQuestionResultDAO.java (95 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  testResultId:   row.testResultId,
  attemptId:      row.attempt_id,
  testQuestionId: row.test_question_id,
  answerText:     row.answer_text,
  isCorrect:      row.is_correct,
  numberQues:     row.numberQues,
  correct:        row.correct,
  numberWrong:    row.numberWrong,
});

const testQuestionResultDao = {

  async getById(testResultId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testResultId', sql.Int, testResultId)
      .query('SELECT * FROM TestQuestionResult WHERE testResultId = @testResultId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  async getByAttemptId(attemptId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('attemptId', sql.Int, attemptId)
      .query('SELECT * FROM TestQuestionResult WHERE attempt_id = @attemptId');
    return result.recordset.map(mapRow);
  },

  async insert(r) {
    const pool = await getPool();
    await pool.request()
      .input('attemptId',     sql.Int,     r.attemptId)
      .input('testQuestionId',sql.Int,     r.testQuestionId)
      .input('answerText',    sql.NVarChar,r.answerText)
      .input('isCorrect',     sql.Bit,     r.isCorrect ? 1 : 0)
      .input('numberQues',    sql.Int,     r.numberQues  || 0)
      .input('correct',       sql.Int,     r.correct     || 0)
      .input('numberWrong',   sql.Int,     r.numberWrong || 0)
      .query(`INSERT INTO TestQuestionResult
              (attempt_id, test_question_id, answer_text, is_correct, numberQues, correct, numberWrong)
              VALUES (@attemptId, @testQuestionId, @answerText, @isCorrect, @numberQues, @correct, @numberWrong)`);
  },

  async update(r) {
    const pool = await getPool();
    await pool.request()
      .input('attemptId',     sql.Int,     r.attemptId)
      .input('testQuestionId',sql.Int,     r.testQuestionId)
      .input('answerText',    sql.NVarChar,r.answerText)
      .input('isCorrect',     sql.Bit,     r.isCorrect ? 1 : 0)
      .input('numberQues',    sql.Int,     r.numberQues)
      .input('correct',       sql.Int,     r.correct)
      .input('numberWrong',   sql.Int,     r.numberWrong)
      .input('testResultId',  sql.Int,     r.testResultId)
      .query(`UPDATE TestQuestionResult SET
              attempt_id=@attemptId, test_question_id=@testQuestionId,
              answer_text=@answerText, is_correct=@isCorrect,
              numberQues=@numberQues, correct=@correct, numberWrong=@numberWrong
              WHERE testResultId=@testResultId`);
  },

  async delete(testResultId) {
    const pool = await getPool();
    await pool.request()
      .input('testResultId', sql.Int, testResultId)
      .query('DELETE FROM TestQuestionResult WHERE testResultId = @testResultId');
  },
};

module.exports = testQuestionResultDao;
