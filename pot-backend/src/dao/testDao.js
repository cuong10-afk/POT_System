/**
 * testDao.js — Migrate từ TestDAO.java (916 dòng)
 * Table: Test (test_id, test_name, lesson_id, duration, status, types, subject_id)
 * types: 'Quiz lesson' | 'Test Subject'
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  testId:    row.test_id,
  testName:  row.test_name,
  lessonId:  row.lesson_id != null ? row.lesson_id : null,
  duration:  row.duration,
  status:    row.status,
  types:     row.types    || null,
  subjectId: row.subject_id || null,
});

// Helper: xây WHERE clause động cho các filter completion
const buildCompletionFilter = (request, filter, userId) => {
  if (filter === 'completed') {
    request.input('userId', sql.Int, userId);
    return ' AND EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = @userId AND ta.status = \'Completed\')';
  }
  if (filter === 'not_taken') {
    request.input('userId', sql.Int, userId);
    return ' AND NOT EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = @userId AND ta.status = \'Completed\')';
  }
  return '';
};

const testDao = {

  // ── BASIC CRUD ────────────────────────────────────────────────────────────

  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM Test');
    return result.recordset.map(mapRow);
  },

  async getById(testId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testId', sql.Int, testId)
      .query('SELECT * FROM Test WHERE test_id = @testId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  async insert(test) {
    const pool = await getPool();
    await pool.request()
      .input('testName', sql.NVarChar, test.testName)
      .input('lessonId', sql.Int,      test.lessonId || null)
      .input('duration', sql.Int,      test.duration)
      .input('status',   sql.NVarChar, test.status)
      .query('INSERT INTO Test (test_name, lesson_id, duration, status) VALUES (@testName, @lessonId, @duration, @status)');
  },

  async update(test) {
    const pool = await getPool();
    await pool.request()
      .input('testName', sql.NVarChar, test.testName)
      .input('lessonId', sql.Int,      test.lessonId || null)
      .input('duration', sql.Int,      test.duration)
      .input('status',   sql.NVarChar, test.status)
      .input('testId',   sql.Int,      test.testId)
      .query('UPDATE Test SET test_name=@testName, lesson_id=@lessonId, duration=@duration, status=@status WHERE test_id=@testId');
  },

  async delete(testId) {
    const pool = await getPool();
    await pool.request()
      .input('testId', sql.Int, testId)
      .query('DELETE FROM Test WHERE test_id = @testId');
  },

  // ── SUBJECT-LEVEL CRUD ────────────────────────────────────────────────────

  /** Java: insertForSubject — có types + subject_id */
  async insertForSubject(test) {
    const pool = await getPool();
    await pool.request()
      .input('testName',  sql.NVarChar, test.testName)
      .input('lessonId',  sql.Int,      test.lessonId  || null)
      .input('duration',  sql.Int,      test.duration)
      .input('status',    sql.NVarChar, test.status)
      .input('types',     sql.NVarChar, test.types)
      .input('subjectId', sql.Int,      test.subjectId)
      .query('INSERT INTO Test (test_name, lesson_id, duration, status, types, subject_id) VALUES (@testName, @lessonId, @duration, @status, @types, @subjectId)');
  },

  /** Java: updateForSubject */
  async updateForSubject(test) {
    const pool = await getPool();
    await pool.request()
      .input('testName',  sql.NVarChar, test.testName)
      .input('lessonId',  sql.Int,      test.lessonId  || null)
      .input('duration',  sql.Int,      test.duration)
      .input('status',    sql.NVarChar, test.status)
      .input('types',     sql.NVarChar, test.types)
      .input('subjectId', sql.Int,      test.subjectId)
      .input('testId',    sql.Int,      test.testId)
      .query('UPDATE Test SET test_name=@testName, lesson_id=@lessonId, duration=@duration, status=@status, types=@types, subject_id=@subjectId WHERE test_id=@testId');
  },

  /** Java: updateApr — update cơ bản, lesson_id có thể NULL */
  async updateApr(test) {
    const pool = await getPool();
    await pool.request()
      .input('testName', sql.NVarChar, test.testName)
      .input('lessonId', sql.Int,      test.lessonId || null)
      .input('duration', sql.Int,      test.duration)
      .input('status',   sql.NVarChar, test.status)
      .input('testId',   sql.Int,      test.testId)
      .query('UPDATE Test SET test_name=@testName, lesson_id=@lessonId, duration=@duration, status=@status WHERE test_id=@testId');
  },

  /** Java: insertForAi — INSERT + trả về generated test_id */
  async insertForAi(test) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testName',  sql.NVarChar, test.testName)
      .input('subjectId', sql.Int,      test.subjectId)
      .input('duration',  sql.Int,      test.duration)
      .input('status',    sql.NVarChar, test.status)
      .input('types',     sql.NVarChar, test.types)
      .query(`INSERT INTO Test (test_name, subject_id, duration, status, types)
              OUTPUT INSERTED.test_id
              VALUES (@testName, @subjectId, @duration, @status, @types)`);
    return result.recordset[0].test_id;
  },

  /** Java: updateWithDynamicSubject — tự look up subject_id nếu thiếu */
  async updateWithDynamicSubject(test) {
    const pool = await getPool();
    let subjectId = test.subjectId;
    if (!subjectId || subjectId <= 0) {
      const r = await pool.request()
        .input('testId', sql.Int, test.testId)
        .query('SELECT subject_id FROM Test WHERE test_id = @testId');
      if (r.recordset.length === 0) throw new Error('Test not found: ' + test.testId);
      subjectId = r.recordset[0].subject_id;
      if (!subjectId || subjectId <= 0) {
        const d = await pool.request().query('SELECT MIN(subject_id) AS sid FROM Subject WHERE subject_id > 0');
        subjectId = d.recordset[0].sid;
        if (!subjectId) throw new Error('No valid subject_id found');
      }
    }
    const result = await pool.request()
      .input('testName',  sql.NVarChar, test.testName)
      .input('lessonId',  sql.Int,      test.lessonId  || null)
      .input('duration',  sql.Int,      test.duration)
      .input('status',    sql.NVarChar, test.status)
      .input('types',     sql.NVarChar, test.types || '')
      .input('subjectId', sql.Int,      subjectId)
      .input('testId',    sql.Int,      test.testId)
      .query('UPDATE Test SET test_name=@testName, lesson_id=@lessonId, duration=@duration, status=@status, types=@types, subject_id=@subjectId WHERE test_id=@testId');
    if (result.rowsAffected[0] === 0) throw new Error('Cannot update test_id: ' + test.testId);
  },

  // ── SELECT BY SUBJECT ─────────────────────────────────────────────────────

  async selectBySubjectId(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query(`SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status
              FROM Test t JOIN Lesson l ON t.lesson_id = l.lesson_id
              JOIN Chapter c ON l.chapter_id = c.chapter_id WHERE c.subject_id = @subjectId`);
    return result.recordset.map(mapRow);
  },

  async selectBySubjectIdWithPagination(subjectId, offset, pageSize) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .input('offset',    sql.Int, offset)
      .input('pageSize',  sql.Int, pageSize)
      .query(`SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id
              FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId) AND t.types = 'Test Subject'
              ORDER BY t.test_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  async countTestsBySubjectId(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query(`SELECT COUNT(*) AS cnt FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId) AND t.types = 'Test Subject'`);
    return result.recordset[0].cnt;
  },

  async getTestsBySubjectId(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query(`SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id
              FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId) AND t.status = 'Active'`);
    return result.recordset.map(mapRow);
  },

  // ── SEARCH + PAGINATE ─────────────────────────────────────────────────────

  async searchBySubjectIdAndName(subjectId, search, offset, pageSize) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`)
      .input('offset',    sql.Int,      offset)
      .input('pageSize',  sql.Int,      pageSize)
      .query(`SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id
              FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
              AND t.test_name LIKE @search AND t.types = 'Test Subject'
              ORDER BY t.test_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  async countTestsBySubjectIdAndName(subjectId, search) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`)
      .query(`SELECT COUNT(*) AS cnt FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
              AND t.test_name LIKE @search AND t.types = 'Test Subject'`);
    return result.recordset[0].cnt;
  },

  async searchBySubjectIdNameAndType(subjectId, search, type, offset, pageSize) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`)
      .input('type',      sql.NVarChar, type)
      .input('offset',    sql.Int,      offset)
      .input('pageSize',  sql.Int,      pageSize)
      .query(`SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id
              FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
              AND t.test_name LIKE @search AND t.types = @type
              ORDER BY t.test_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  async countTestsBySubjectIdNameAndType(subjectId, search, type) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`)
      .input('type',      sql.NVarChar, type)
      .query(`SELECT COUNT(*) AS cnt FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
              AND t.test_name LIKE @search AND t.types = @type`);
    return result.recordset[0].cnt;
  },

  // ── SEARCH WITH COMPLETION FILTER ─────────────────────────────────────────

  /** Java: searchBySubjectIdNameTypeAndCompletion(..., filter, userId, ...) */
  async searchBySubjectIdNameTypeAndCompletion(subjectId, search, type, filter, userId, offset, pageSize) {
    const pool = await getPool();
    const request = pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`)
      .input('type',      sql.NVarChar, type)
      .input('offset',    sql.Int,      offset)
      .input('pageSize',  sql.Int,      pageSize);
    const completionWhere = buildCompletionFilter(request, filter, userId);
    const result = await request.query(`
      SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id
      FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
      LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
      WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
      AND t.test_name LIKE @search AND t.types = @type
      ${completionWhere}
      ORDER BY t.test_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  async countTestsBySubjectIdNameTypeAndCompletion(subjectId, search, type, filter, userId) {
    const pool = await getPool();
    const request = pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`)
      .input('type',      sql.NVarChar, type);
    const completionWhere = buildCompletionFilter(request, filter, userId);
    const result = await request.query(`
      SELECT COUNT(*) AS cnt FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
      LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
      WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
      AND t.test_name LIKE @search AND t.types = @type ${completionWhere}`);
    return result.recordset[0].cnt;
  },

  /** Java: searchActiveTestSubjectsBySubjectIdNameTypeAndCompletion — chỉ Active */
  async searchActiveTestSubjects(subjectId, search, filter, userId, offset, pageSize) {
    const pool = await getPool();
    const request = pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`)
      .input('offset',    sql.Int,      offset)
      .input('pageSize',  sql.Int,      pageSize);
    const completionWhere = buildCompletionFilter(request, filter, userId);
    const result = await request.query(`
      SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id
      FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
      LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
      WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
      AND t.test_name LIKE @search AND t.types = 'Test Subject' AND t.status = 'Active'
      ${completionWhere}
      ORDER BY t.test_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  async countActiveTestSubjects(subjectId, search, filter, userId) {
    const pool = await getPool();
    const request = pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('search',    sql.NVarChar, `%${search}%`);
    const completionWhere = buildCompletionFilter(request, filter, userId);
    const result = await request.query(`
      SELECT COUNT(*) AS cnt FROM Test t LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
      LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
      WHERE (c.subject_id = @subjectId OR t.subject_id = @subjectId)
      AND t.test_name LIKE @search AND t.types = 'Test Subject' AND t.status = 'Active'
      ${completionWhere}`);
    return result.recordset[0].cnt;
  },

  // ── ADMIN FILTER ──────────────────────────────────────────────────────────

  async selectAllFiltered(searchName, status, page, pageSize) {
    const pool = await getPool();
    const request = pool.request()
      .input('offset',   sql.Int, (page - 1) * pageSize)
      .input('pageSize', sql.Int, pageSize);
    let where = "WHERE types = 'Test Subject'";
    if (searchName) { where += ' AND test_name LIKE @search'; request.input('search', sql.NVarChar, `%${searchName}%`); }
    if (status)     { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    const result = await request.query(
      `SELECT * FROM Test ${where} ORDER BY test_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  async countFilteredTests(searchName, status) {
    const pool = await getPool();
    const request = pool.request();
    let where = "WHERE types = 'Test Subject'";
    if (searchName) { where += ' AND test_name LIKE @search'; request.input('search', sql.NVarChar, `%${searchName}%`); }
    if (status)     { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM Test ${where}`);
    return result.recordset[0].cnt;
  },

  // ── QUIZ LESSON MANAGEMENT ────────────────────────────────────────────────

  /** Java: getQuizTestForLesson — types='Quiz lesson' */
  async getQuizTestForLesson(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query("SELECT * FROM Test WHERE lesson_id = @lessonId AND types = 'Quiz lesson'");
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: getActiveQuizLessonByLessonId */
  async getActiveQuizLessonByLessonId(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query("SELECT * FROM Test WHERE lesson_id = @lessonId AND types = 'Quiz lesson' AND status = 'Active'");
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /**
   * Java: createQuizTestForLesson — tạo mới nếu chưa tồn tại, trả về Test object
   */
  async createQuizTestForLesson(lessonId) {
    const existing = await this.getQuizTestForLesson(lessonId);
    if (existing) return existing;
    const pool = await getPool();
    const result = await pool.request()
      .input('testName', sql.NVarChar, `Quiz for Lesson ${lessonId}`)
      .input('lessonId', sql.Int,      lessonId)
      .query(`INSERT INTO Test (test_name, lesson_id, duration, status, types)
              OUTPUT INSERTED.test_id
              VALUES (@testName, @lessonId, 0, 'Active', 'Quiz lesson')`);
    if (!result.recordset.length) throw new Error('Cannot create quiz for lesson ' + lessonId);
    return { testId: result.recordset[0].test_id, testName: `Quiz for Lesson ${lessonId}`, lessonId, duration: 0, status: 'Active', types: 'Quiz lesson' };
  },

  // ── VALIDATION ────────────────────────────────────────────────────────────

  async checkTestNameExists(testName, subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('testName',  sql.NVarChar, testName.trim())
      .input('subjectId', sql.Int,      subjectId)
      .query(`SELECT COUNT(*) AS cnt FROM Test t
              JOIN Lesson l ON t.lesson_id = l.lesson_id
              JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE t.test_name = @testName AND c.subject_id = @subjectId AND t.status = 'Active'`);
    return result.recordset[0].cnt > 0;
  },

  async isTestNameExistsForSubject(testName, subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('testName',  sql.NVarChar, testName)
      .query(`SELECT COUNT(*) AS cnt FROM Test t
              JOIN Lesson l ON t.lesson_id = l.lesson_id
              JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE c.subject_id = @subjectId AND LOWER(t.test_name) = LOWER(@testName)`);
    return result.recordset[0].cnt > 0;
  },

  async isTestNameExistsForSubjectExcludingId(testName, subjectId, excludeTestId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId',     sql.Int,      subjectId)
      .input('testName',      sql.NVarChar, testName.trim())
      .input('excludeTestId', sql.Int,      excludeTestId)
      .query(`SELECT COUNT(*) AS cnt FROM Test
              WHERE subject_id = @subjectId AND LOWER(test_name) = LOWER(@testName)
              AND test_id != @excludeTestId AND status = 'Active'`);
    return result.recordset[0].cnt > 0;
  },

  async checkTestNameForSubject(testName, subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int,      subjectId)
      .input('testName',  sql.NVarChar, testName.trim())
      .query(`SELECT COUNT(*) AS cnt FROM Test t
              LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE (t.subject_id = @subjectId OR c.subject_id = @subjectId)
              AND LOWER(t.test_name) = LOWER(@testName) AND t.status = 'Active'`);
    return result.recordset[0].cnt > 0;
  },

  // ── MISC ──────────────────────────────────────────────────────────────────

  async getLatestTestId() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT MAX(test_id) AS latest FROM Test');
    return result.recordset[0].latest || 0;
  },

  /** Java: getTestQuestionResultsWithQuestionsByAttemptId — JOIN tqr + q */
  async getTestQuestionResultsWithQuestions(attemptId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('attemptId', sql.Int, attemptId)
      .query(`SELECT tqr.*, q.question_content, q.correct_answer
              FROM TestQuestionResult tqr
              JOIN TestQuestion tq ON tqr.test_question_id = tq.test_question_id
              JOIN Question q ON tq.question_id = q.question_id
              WHERE tqr.attempt_id = @attemptId`);
    return result.recordset.map(r => ({
      testResultId:    r.testResultId,
      attemptId:       r.attempt_id,
      testQuestionId:  r.test_question_id,
      answerText:      r.answer_text,
      isCorrect:       r.is_correct,
      questionContent: r.question_content,
      correctAnswer:   r.correct_answer,
    }));
  },

  /** Java: addQuestionsToTest — link tất cả question của lesson vào test (nếu chưa có) */
  async addQuestionsToTest(testId, lessonId) {
    const pool = await getPool();
    const questions = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query("SELECT question_id FROM Question WHERE lesson_id = @lessonId AND status = 'active' AND userID IS NULL");
    for (const row of questions.recordset) {
      const check = await pool.request()
        .input('testId',     sql.Int, testId)
        .input('questionId', sql.Int, row.question_id)
        .query('SELECT COUNT(*) AS cnt FROM TestQuestion WHERE test_id = @testId AND question_id = @questionId');
      if (check.recordset[0].cnt === 0) {
        await pool.request()
          .input('testId',     sql.Int, testId)
          .input('questionId', sql.Int, row.question_id)
          .query("INSERT INTO TestQuestion (test_id, question_id, status) VALUES (@testId, @questionId, 'Active')");
      }
    }
  },
};

module.exports = testDao;
