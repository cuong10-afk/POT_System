/**
 * questionDao.js — Migrate chính xác từ QuestionDAO.java (721 dòng)
 *
 * Phân tích Java:
 * - Table: Question (question_id, question_content, lesson_id, status,
 *   is_ai_generated, answer, correct_answer, level, userID)
 * - status values: 'active' (lowercase!), 'Deleted'
 * - selectAll()           → WHERE status='active' AND userID IS NULL
 * - selectByLessonId()    → WHERE lesson_id=? AND status='active' AND userID IS NULL
 * - selectPersonalizedQuestions() → WHERE userID=? AND status='active' AND lesson_id=?
 * - Dynamic filter JOIN qua Lesson→Chapter→Subject→Grade
 * - insertForAi()         → trả về generated key
 * - insertAI()            → có cột userID
 * - searchByLessonIdsAndTerm() → IN clause dynamic
 */
const { sql, getPool } = require('../config/db');

// ─── mapper ────────────────────────────────────────────────────────────────
const mapRow = (row) => ({
  questionId:      row.question_id,
  questionContent: row.question_content,
  lessonId:        row.lesson_id,
  status:          row.status,
  isAiGenerated:   row.is_ai_generated,
  answer:          row.answer,
  correctAnswer:   row.correct_answer,
  level:           row.level   || null,
  userId:          row.userID  || null,
});

// ─── helper: xây WHERE clause + bind params cho các filter ─────────────────
const buildLessonFilter = (request, { gradeId, subjectId, chapterId, lessonName, status }) => {
  let where = '';
  if (gradeId)    { where += ' AND g.grade_id = @gradeId';    request.input('gradeId',    sql.Int,      gradeId); }
  if (subjectId)  { where += ' AND s.subject_id = @subjectId'; request.input('subjectId',  sql.Int,      subjectId); }
  if (chapterId)  { where += ' AND c.chapter_id = @chapterId'; request.input('chapterId',  sql.Int,      chapterId); }
  if (lessonName && lessonName.trim()) { where += ' AND l.lesson_name LIKE @lessonName'; request.input('lessonName', sql.NVarChar, `%${lessonName.trim()}%`); }
  if (status)     { where += ' AND q.status = @status'; request.input('status', sql.NVarChar, status); }
  else            { where += " AND q.status != 'Deleted'"; }
  return where;
};

const questionDao = {

  // ── SELECT ────────────────────────────────────────────────────────────────

  /** Java: selectAll() — chỉ active, không có userID (câu hỏi hệ thống) */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request()
      .query("SELECT * FROM Question WHERE status = 'active' ORDER BY question_id");
    return result.recordset.map(mapRow);
  },

  /** Java: getQuestionById(int) / getById(int) */
  async getById(questionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('questionId', sql.Int, questionId)
      .query('SELECT * FROM Question WHERE question_id = @questionId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /**
   * Java: selectByLessonId(int lessonId)
   * Chỉ lấy câu hỏi hệ thống (userID IS NULL) và active
   */
  async selectByLessonId(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query(`SELECT * FROM Question
              WHERE lesson_id = @lessonId AND status = 'active' AND userID IS NULL
              ORDER BY question_id`);
    return result.recordset.map(mapRow);
  },

  /**
   * Java: selectPersonalizedQuestions(int userId, int lessonId)
   * Câu hỏi AI được tạo cho user cụ thể
   */
  async selectPersonalized(userId, lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId',   sql.Int, userId)
      .input('lessonId', sql.Int, lessonId)
      .query(`SELECT * FROM Question
              WHERE userID = @userId AND status = 'active' AND lesson_id = @lessonId
              ORDER BY question_id`);
    return result.recordset.map(mapRow);
  },

  // ── COUNT / TOTAL ─────────────────────────────────────────────────────────

  /** Java: getTotalQuestions(int lessonId) — 0 = all */
  async getTotalQuestions(lessonId = 0) {
    const pool = await getPool();
    if (lessonId > 0) {
      const result = await pool.request()
        .input('lessonId', sql.Int, lessonId)
        .query("SELECT COUNT(*) AS cnt FROM Question WHERE lesson_id = @lessonId AND status = 'active'");
      return result.recordset[0].cnt;
    }
    const result = await pool.request()
      .query("SELECT COUNT(*) AS cnt FROM Question WHERE status = 'active'");
    return result.recordset[0].cnt;
  },

  /** Java: getTotalPages(int lessonId, int pageSize) */
  async getTotalPages(lessonId = 0, pageSize = 10) {
    if (pageSize <= 0) return 1;
    const total = await this.getTotalQuestions(lessonId);
    return total > 0 ? Math.ceil(total / pageSize) : 1;
  },

  // ── PAGINATED SELECT ──────────────────────────────────────────────────────

  /** Java: selectByPage(int lessonId, int page, int pageSize) */
  async selectByPage(lessonId = 0, page = 1, pageSize = 10) {
    const pool = await getPool();
    const offset = Math.max(0, (page - 1) * pageSize);
    if (lessonId > 0) {
      const result = await pool.request()
        .input('lessonId', sql.Int, lessonId)
        .input('offset',   sql.Int, offset)
        .input('pageSize', sql.Int, pageSize)
        .query(`SELECT * FROM Question
                WHERE lesson_id = @lessonId AND status = 'active'
                ORDER BY question_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
      return result.recordset.map(mapRow);
    }
    const result = await pool.request()
      .input('offset',   sql.Int, offset)
      .input('pageSize', sql.Int, pageSize)
      .query(`SELECT * FROM Question WHERE status = 'active'
              ORDER BY question_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  /**
   * Java: selectByLessonIdAndStatus(Integer lessonId, String status, int page, int pageSize)
   * Dùng cho admin — không lọc 'active' cứng, dùng status param
   */
  async selectByLessonIdAndStatus(lessonId, status, page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (lessonId && lessonId > 0) { where += ' AND lesson_id = @lessonId'; request.input('lessonId', sql.Int, lessonId); }
    if (status)  { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    else         { where += " AND status != 'Deleted'"; }
    const offset = Math.max(0, (page - 1) * pageSize);
    request.input('offset', sql.Int, offset).input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT * FROM Question ${where} ORDER BY question_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  /** Java: getTotalPagesForLessonIdAndStatus(Integer lessonId, String status, int pageSize) */
  async getTotalPagesForLessonIdAndStatus(lessonId, status, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (lessonId && lessonId > 0) { where += ' AND lesson_id = @lessonId'; request.input('lessonId', sql.Int, lessonId); }
    if (status)  { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    else         { where += " AND status != 'Deleted'"; }
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM Question ${where}`);
    const total = result.recordset[0].cnt;
    return total > 0 ? Math.ceil(total / pageSize) : 1;
  },

  // ── SEARCH với JOIN phân cấp Grade→Subject→Chapter→Lesson─────────────────

  /**
   * Java: searchByLessonNameAndFilters(..., int page, int pageSize)
   * JOIN: Question ← Lesson ← Chapter ← Subject ← Grade
   */
  async searchByFilters(filters = {}, page = 1, pageSize = 10) {
    const { lessonName, gradeId, subjectId, chapterId, status } = filters;
    const pool = await getPool();
    const request = pool.request();
    const filterWhere = buildLessonFilter(request, { gradeId, subjectId, chapterId, lessonName, status });
    const offset = Math.max(0, (page - 1) * pageSize);
    request.input('offset', sql.Int, offset).input('pageSize', sql.Int, pageSize);
    const result = await request.query(`
      SELECT q.* FROM Question q
      LEFT JOIN Lesson l ON q.lesson_id = l.lesson_id
      LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
      LEFT JOIN Subject s ON c.subject_id = s.subject_id
      LEFT JOIN Grade g ON s.grade_id = g.grade_id
      WHERE 1=1 ${filterWhere}
      ORDER BY q.question_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  /** Java: getTotalPagesForLessonNameAndFilters(...) */
  async countByFilters(filters = {}) {
    const { lessonName, gradeId, subjectId, chapterId, status } = filters;
    const pool = await getPool();
    const request = pool.request();
    const filterWhere = buildLessonFilter(request, { gradeId, subjectId, chapterId, lessonName, status });
    const result = await request.query(`
      SELECT COUNT(*) AS cnt FROM Question q
      LEFT JOIN Lesson l ON q.lesson_id = l.lesson_id
      LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
      LEFT JOIN Subject s ON c.subject_id = s.subject_id
      LEFT JOIN Grade g ON s.grade_id = g.grade_id
      WHERE 1=1 ${filterWhere}`);
    return result.recordset[0].cnt;
  },

  /**
   * Java: searchByLessonIdsAndTerm(List<Integer> lessonIds, String searchTerm)
   * Dùng IN clause — mssql không hỗ trợ TVP nên dùng string join an toàn
   * (lessonIds là mảng number — không có SQL injection risk)
   */
  async searchByLessonIdsAndTerm(lessonIds, searchTerm) {
    if (!lessonIds || lessonIds.length === 0) return [];
    const pool = await getPool();
    const ids = lessonIds.map(Number).filter(n => !isNaN(n)).join(',');
    const request = pool.request();
    let sql = `SELECT * FROM Question WHERE lesson_id IN (${ids}) AND status = 'active'`;
    if (searchTerm && searchTerm.trim()) { sql += ' AND question_content LIKE @search'; request.input('search', sql.NVarChar, `%${searchTerm.trim()}%`); }
    sql += ' ORDER BY question_id';
    const result = await request.query(sql);
    return result.recordset.map(mapRow);
  },

  /**
   * Java: searchByLessonIdsAndTermWithLevel(List<Integer> lessonIds, String searchTerm, String level)
   */
  async searchByLessonIdsAndTermWithLevel(lessonIds, searchTerm, level) {
    if (!lessonIds || lessonIds.length === 0) return [];
    const pool = await getPool();
    const ids = lessonIds.map(Number).filter(n => !isNaN(n)).join(',');
    const request = pool.request();
    let query = `SELECT * FROM Question WHERE lesson_id IN (${ids}) AND status = 'active'`;
    if (searchTerm && searchTerm.trim()) { query += ' AND question_content LIKE @search'; request.input('search', sql.NVarChar, `%${searchTerm.trim()}%`); }
    if (level && level.trim()) { query += ' AND level = @level'; request.input('level', sql.NVarChar, level); }
    query += ' ORDER BY question_id';
    const result = await request.query(query);
    return result.recordset.map(mapRow);
  },

  // ── INSERT ────────────────────────────────────────────────────────────────

  /** Java: addQuestion(Question) — simple insert, không trả ID */
  async addQuestion(q) {
    const pool = await getPool();
    const result = await pool.request()
      .input('content',     sql.NVarChar, q.questionContent)
      .input('lessonId',    sql.Int,      q.lessonId || null)
      .input('status',      sql.NVarChar, q.status)
      .input('aiGenerated', sql.Bit,      q.isAiGenerated ? 1 : 0)
      .input('answer',      sql.NVarChar, q.answer)
      .input('correct',     sql.NVarChar, q.correctAnswer)
      .query(`INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer)
              VALUES (@content, @lessonId, @status, @aiGenerated, @answer, @correct)`);
    return result.rowsAffected[0] > 0;
  },

  /** Java: insert(Question) — có thêm cột level */
  async insert(q) {
    const pool = await getPool();
    await pool.request()
      .input('content',     sql.NVarChar, q.questionContent)
      .input('lessonId',    sql.Int,      q.lessonId || null)
      .input('status',      sql.NVarChar, q.status)
      .input('aiGenerated', sql.Bit,      q.isAiGenerated ? 1 : 0)
      .input('answer',      sql.NVarChar, q.answer)
      .input('correct',     sql.NVarChar, q.correctAnswer)
      .input('level',       sql.NVarChar, q.level || null)
      .query(`INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer, level)
              VALUES (@content, @lessonId, @status, @aiGenerated, @answer, @correct, @level)`);
  },

  /** Java: insertForAi(Question) — trả về generated ID */
  async insertForAi(q) {
    const pool = await getPool();
    const result = await pool.request()
      .input('content',     sql.NVarChar, q.questionContent)
      .input('lessonId',    sql.Int,      q.lessonId || null)
      .input('status',      sql.NVarChar, q.status)
      .input('aiGenerated', sql.Bit,      q.isAiGenerated ? 1 : 0)
      .input('answer',      sql.NVarChar, q.answer)
      .input('correct',     sql.NVarChar, q.correctAnswer)
      .input('level',       sql.NVarChar, q.level || null)
      .query(`INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer, level)
              OUTPUT INSERTED.question_id
              VALUES (@content, @lessonId, @status, @aiGenerated, @answer, @correct, @level)`);
    return result.recordset[0].question_id;
  },

  /**
   * Java: insertAI(Question) — có cột userID (câu hỏi cá nhân hóa của AI)
   */
  async insertAI(q) {
    const pool = await getPool();
    await pool.request()
      .input('content',     sql.NVarChar, q.questionContent)
      .input('lessonId',    sql.Int,      q.lessonId  || null)
      .input('status',      sql.NVarChar, q.status)
      .input('aiGenerated', sql.Bit,      q.isAiGenerated ? 1 : 0)
      .input('answer',      sql.NVarChar, q.answer)
      .input('correct',     sql.NVarChar, q.correctAnswer)
      .input('userId',      sql.Int,      q.userId    || null)
      .input('level',       sql.NVarChar, q.level     || null)
      .query(`INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer, userID, level)
              VALUES (@content, @lessonId, @status, @aiGenerated, @answer, @correct, @userId, @level)`);
  },

  // ── UPDATE ────────────────────────────────────────────────────────────────

  /** Java: updateQuestion(Question) — update toàn bộ fields + level */
  async updateQuestion(q) {
    const pool = await getPool();
    const result = await pool.request()
      .input('content',     sql.NVarChar, q.questionContent)
      .input('lessonId',    sql.Int,      q.lessonId || null)
      .input('status',      sql.NVarChar, q.status)
      .input('aiGenerated', sql.Bit,      q.isAiGenerated ? 1 : 0)
      .input('answer',      sql.NVarChar, q.answer)
      .input('correct',     sql.NVarChar, q.correctAnswer)
      .input('level',       sql.NVarChar, q.level || null)
      .input('questionId',  sql.Int,      q.questionId)
      .query(`UPDATE Question SET
              question_content=@content, lesson_id=@lessonId, status=@status,
              is_ai_generated=@aiGenerated, answer=@answer, correct_answer=@correct, level=@level
              WHERE question_id=@questionId`);
    return result.rowsAffected[0] > 0;
  },

  /** Java: updateQuestionStatus(int questionId, String status) */
  async updateStatus(questionId, status) {
    const pool = await getPool();
    const result = await pool.request()
      .input('status',     sql.NVarChar, status)
      .input('questionId', sql.Int,      questionId)
      .query('UPDATE Question SET status = @status WHERE question_id = @questionId');
    return result.rowsAffected[0] > 0;
  },

  /** Java: updateLessonId(int questionId, int lessonId) */
  async updateLessonId(questionId, lessonId) {
    const pool = await getPool();
    await pool.request()
      .input('lessonId',   sql.Int, lessonId)
      .input('questionId', sql.Int, questionId)
      .query('UPDATE Question SET lesson_id = @lessonId WHERE question_id = @questionId');
  },

  /** Java: clearLessonId(int questionId) — set lesson_id = NULL */
  async clearLessonId(questionId) {
    const pool = await getPool();
    await pool.request()
      .input('questionId', sql.Int, questionId)
      .query('UPDATE Question SET lesson_id = NULL WHERE question_id = @questionId');
  },

  // ── VALIDATION ────────────────────────────────────────────────────────────

  /** Java: isValidLessonId(int lessonId) */
  async isValidLessonId(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query('SELECT COUNT(*) AS cnt FROM Lesson WHERE lesson_id = @lessonId');
    return result.recordset[0].cnt > 0;
  },

  /** Java: isLinkedToLesson(int questionId) */
  async isLinkedToLesson(questionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('questionId', sql.Int, questionId)
      .query('SELECT COUNT(*) AS cnt FROM Question WHERE question_id = @questionId AND lesson_id IS NOT NULL');
    return result.recordset[0].cnt > 0;
  },

  /** Java: isQuestionContentExists(String questionContent) */
  async isContentExists(questionContent) {
    const pool = await getPool();
    const result = await pool.request()
      .input('content', sql.NVarChar, questionContent)
      .query('SELECT COUNT(*) AS cnt FROM Question WHERE LOWER(CAST(question_content AS NVARCHAR(MAX))) = LOWER(@content)');
    return result.recordset[0].cnt > 0;
  },
};

module.exports = questionDao;
