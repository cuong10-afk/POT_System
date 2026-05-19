/**
 * testAttemptDao.js — Migrate chính xác từ TestAttemptDAO.java (405 dòng)
 *
 * Phân tích Java:
 * - Table: TestAttempt (attempt_id, test_id, user_id, start_time, end_time, status, total_score)
 * - status values: 'InProgress', 'Completed', 'active' (lowercase!)
 * - getLearningStatsByUserId() → complex JOIN 6 bảng, xử lý nested rows (attempt → tqr list)
 * - getLearningStatsByUserIdWithPaging() → tương tự + OFFSET/FETCH
 * - addTestAttempt() → INSERT + trả về generated key
 * - getOngoingAttempt() → WHERE status='InProgress'
 * - getLatestCompletedAttemptId() → SELECT TOP 1 … ORDER BY end_time DESC
 */
const { sql, getPool } = require('../config/db');

// ─── mappers ────────────────────────────────────────────────────────────────
const mapAttempt = (row) => ({
  attemptId:  row.attempt_id,
  testId:     row.test_id,
  userId:     row.user_id,
  startTime:  row.start_time,
  endTime:    row.end_time,
  status:     row.status,
  totalScore: row.total_score,
});

const mapTqr = (row) => ({
  testResultId:   row.testResultId,
  attemptId:      row.attempt_id,
  testQuestionId: row.test_question_id,
  answerText:     row.answer_text,
  isCorrect:      row.is_correct,
  numberQues:     row.numberQues,
  correct:        row.correct,
  numberWrong:    row.numberWrong,
  question: row.question_id ? {
    questionId:      row.question_id,
    questionContent: row.question_content,
    lessonId:        row.q_lesson_id,
    status:          row.q_status,
    isAiGenerated:   row.is_ai_generated,
    answer:          row.q_answer,
    correctAnswer:   row.correct_answer,
    lesson: row.lesson_name ? {
      lessonId:    row.q_lesson_id,
      lessonName:  row.lesson_name,
      chapterId:   row.chapter_id,
      contentText: row.content_text,
      fileUrl:     row.file_url,
      status:      row.l_status,
      inactiveDate:row.inactive_date,
    } : null,
  } : null,
});

// SQL phức tạp dùng chung cho getLearningStats
const LEARNING_STATS_SQL = `
  SELECT ta.attempt_id, ta.test_id, ta.user_id, ta.start_time, ta.end_time, ta.status, ta.total_score,
         tqr.testResultId, tqr.test_question_id, tqr.answer_text, tqr.is_correct,
         tqr.numberQues, tqr.correct, tqr.numberWrong,
         t.test_name, t.lesson_id, t.duration, t.status AS test_status,
         q.question_id, q.question_content, q.lesson_id AS q_lesson_id, q.status AS q_status,
         q.is_ai_generated, q.answer AS q_answer, q.correct_answer,
         l.lesson_name, l.chapter_id, l.content_text, l.file_url, l.status AS l_status, l.inactive_date
  FROM TestAttempt ta
  LEFT JOIN TestQuestionResult tqr ON ta.attempt_id = tqr.attempt_id
  LEFT JOIN Test t ON ta.test_id = t.test_id
  LEFT JOIN TestQuestion tq ON t.test_id = tq.test_id
  LEFT JOIN Question q ON tq.question_id = q.question_id
  LEFT JOIN Lesson l ON q.lesson_id = l.lesson_id
  WHERE ta.user_id = @userId
    AND (ta.status = 'active' OR ta.status IS NULL)
    AND (t.status = 'active' OR t.status IS NULL)
    AND (q.status = 'active' OR q.status IS NULL)
    AND (l.status IN ('active', 'inactive') OR l.status IS NULL)`;

// Helper: gom rows thành list attempt (mỗi attempt có list tqr)
const aggregateAttempts = (rows) => {
  const attemptMap = new Map();
  for (const row of rows) {
    const id = row.attempt_id;
    if (!attemptMap.has(id)) {
      const attempt = mapAttempt(row);
      attempt.test = {
        testId:   row.test_id,
        testName: row.test_name,
        lessonId: row.lesson_id,
        duration: row.duration,
        status:   row.test_status,
      };
      attempt.testQuestionResults = [];
      attemptMap.set(id, attempt);
    }
    attemptMap.get(id).testQuestionResults.push(mapTqr(row));
  }
  return Array.from(attemptMap.values());
};

const testAttemptDao = {

  // ── GET BY ID ─────────────────────────────────────────────────────────────

  /** Java: getTestAttemptById(int attemptId) */
  async getById(attemptId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('attemptId', sql.Int, attemptId)
      .query('SELECT * FROM TestAttempt WHERE attempt_id = @attemptId');
    return result.recordset.length > 0 ? mapAttempt(result.recordset[0]) : null;
  },

  /** Java: getTestAttemptsByUserId(int userId) */
  async getByUserId(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query('SELECT * FROM TestAttempt WHERE user_id = @userId');
    return result.recordset.map(mapAttempt);
  },

  // ── STATUS CHECKS ─────────────────────────────────────────────────────────

  /** Java: getOngoingAttempt(int userId, int testId) — WHERE status='InProgress' */
  async getOngoingAttempt(userId, testId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .input('testId', sql.Int, testId)
      .query("SELECT * FROM TestAttempt WHERE user_id = @userId AND test_id = @testId AND status = 'InProgress'");
    return result.recordset.length > 0 ? mapAttempt(result.recordset[0]) : null;
  },

  /** Java: hasCompletedQuiz(int userId, int testId) */
  async hasCompletedQuiz(userId, testId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .input('testId', sql.Int, testId)
      .query("SELECT TOP 1 attempt_id FROM TestAttempt WHERE user_id = @userId AND test_id = @testId AND status = 'Completed'");
    return result.recordset.length > 0;
  },

  /**
   * Java: getLatestCompletedAttemptId(int userId, int testId) → int (-1 nếu không có)
   */
  async getLatestCompletedAttemptId(userId, testId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .input('testId', sql.Int, testId)
      .query("SELECT TOP 1 attempt_id FROM TestAttempt WHERE user_id = @userId AND test_id = @testId AND status = 'Completed' ORDER BY end_time DESC");
    return result.recordset.length > 0 ? result.recordset[0].attempt_id : -1;
  },

  /**
   * Java: getLatestCompletedAttempt_std5(int userId, int testId) → TestAttempt object
   */
  async getLatestCompletedAttempt(userId, testId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .input('testId', sql.Int, testId)
      .query("SELECT TOP 1 * FROM TestAttempt WHERE user_id = @userId AND test_id = @testId AND status = 'Completed' ORDER BY end_time DESC");
    return result.recordset.length > 0 ? mapAttempt(result.recordset[0]) : null;
  },

  // ── INSERT / UPDATE / DELETE ──────────────────────────────────────────────

  /**
   * Java: addTestAttempt(TestAttempt attempt) → int attemptId
   * Trả về attempt_id vừa tạo
   */
  async addTestAttempt(attempt) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testId',     sql.Int,      attempt.testId)
      .input('userId',     sql.Int,      attempt.userId)
      .input('startTime',  sql.DateTime, attempt.startTime || new Date())
      .input('endTime',    sql.DateTime, attempt.endTime   || null)
      .input('status',     sql.NVarChar, attempt.status)
      .input('totalScore', sql.Float,    attempt.totalScore || 0)
      .query(`INSERT INTO TestAttempt (test_id, user_id, start_time, end_time, status, total_score)
              OUTPUT INSERTED.attempt_id
              VALUES (@testId, @userId, @startTime, @endTime, @status, @totalScore)`);
    if (result.recordset.length > 0) return result.recordset[0].attempt_id;
    throw new Error('Không thể thêm lần làm bài');
  },

  /** Java: updateTestAttempt(TestAttempt attempt) */
  async updateTestAttempt(attempt) {
    const pool = await getPool();
    await pool.request()
      .input('testId',     sql.Int,      attempt.testId)
      .input('userId',     sql.Int,      attempt.userId)
      .input('startTime',  sql.DateTime, attempt.startTime)
      .input('endTime',    sql.DateTime, attempt.endTime)
      .input('status',     sql.NVarChar, attempt.status)
      .input('totalScore', sql.Float,    attempt.totalScore)
      .input('attemptId',  sql.Int,      attempt.attemptId)
      .query(`UPDATE TestAttempt SET
              test_id=@testId, user_id=@userId, start_time=@startTime, end_time=@endTime,
              status=@status, total_score=@totalScore
              WHERE attempt_id=@attemptId`);
  },

  /** Java: deleteTestAttempt(int attemptId) */
  async deleteTestAttempt(attemptId) {
    const pool = await getPool();
    await pool.request()
      .input('attemptId', sql.Int, attemptId)
      .query('DELETE FROM TestAttempt WHERE attempt_id = @attemptId');
  },

  // ── LEARNING STATS (complex JOIN) ─────────────────────────────────────────

  /**
   * Java: getLearningStatsByUserId(int userId)
   * JOIN 6 bảng — gom rows thành cấu trúc attempt → tqr list
   */
  async getLearningStatsByUserId(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query(LEARNING_STATS_SQL + ' ORDER BY ta.attempt_id');
    return aggregateAttempts(result.recordset);
  },

  /**
   * Java: getLearningStatsByUserIdWithPaging(int userId, int page, int pageSize)
   */
  async getLearningStatsByUserIdWithPaging(userId, page = 1, pageSize = 10) {
    const pool = await getPool();
    const offset = Math.max(0, (page - 1) * pageSize);
    const result = await pool.request()
      .input('userId',   sql.Int, userId)
      .input('offset',   sql.Int, offset)
      .input('pageSize', sql.Int, pageSize)
      .query(LEARNING_STATS_SQL + ' ORDER BY ta.attempt_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY');
    return aggregateAttempts(result.recordset);
  },

  /**
   * Java: getTotalLearningStatsByUserId(int userId)
   */
  async getTotalLearningStats(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query("SELECT COUNT(*) AS cnt FROM TestAttempt WHERE user_id = @userId AND (status = 'active' OR status IS NULL)");
    return result.recordset[0].cnt;
  },

  /** LearningStatsStd5Servlet — thống kê theo lớp */
  async getStatsByGrade(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query(`
        SELECT g.grade_id AS gradeId, g.grade_name AS gradeName,
          COUNT(DISTINCT ta.attempt_id) AS attemptCount,
          AVG(CAST(ta.total_score AS FLOAT)) AS avgScore
        FROM TestAttempt ta
        INNER JOIN Test t ON ta.test_id = t.test_id
        INNER JOIN Subject s ON t.subject_id = s.subject_id
        INNER JOIN Grade g ON s.grade_id = g.grade_id
        WHERE ta.user_id = @userId AND ta.status = 'Completed'
        GROUP BY g.grade_id, g.grade_name
        ORDER BY g.grade_name`);
    return result.recordset.map(r => ({
      gradeId: r.gradeId,
      gradeName: r.gradeName,
      attemptCount: r.attemptCount,
      avgScore: r.avgScore != null ? Math.round(r.avgScore * 10) / 10 : 0,
    }));
  },

  /** LearningStatsStd5Servlet — thống kê theo môn trong lớp */
  async getStatsBySubject(userId, gradeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .input('gradeId', sql.Int, gradeId)
      .query(`
        SELECT s.subject_id AS subjectId, s.subject_name AS subjectName,
          COUNT(DISTINCT ta.attempt_id) AS attemptCount,
          AVG(CAST(ta.total_score AS FLOAT)) AS avgScore
        FROM TestAttempt ta
        INNER JOIN Test t ON ta.test_id = t.test_id
        INNER JOIN Subject s ON t.subject_id = s.subject_id
        WHERE ta.user_id = @userId AND s.grade_id = @gradeId AND ta.status = 'Completed'
        GROUP BY s.subject_id, s.subject_name
        ORDER BY s.subject_name`);
    return result.recordset.map(r => ({
      subjectId: r.subjectId,
      subjectName: r.subjectName,
      attemptCount: r.attemptCount,
      avgScore: r.avgScore != null ? Math.round(r.avgScore * 10) / 10 : 0,
    }));
  },
};

module.exports = testAttemptDao;
