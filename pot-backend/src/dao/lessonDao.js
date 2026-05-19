/**
 * lessonDao.js — Data Access Layer cho Lesson
 * Migrate từ: LessonDAO.java (516 dòng)
 * SQL queries giữ NGUYÊN 100% từ Java
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  lessonId:     row.lesson_id,
  lessonName:   row.lesson_name,
  chapterId:    row.chapter_id,
  chapterName:  row.chapter_name  || null,
  subjectId:    row.subject_id    || null,
  subjectName:  row.subject_name  || null,
  gradeId:      row.grade_id      || null,
  gradeName:    row.grade_name    || null,
  contentText:  row.content_text,
  fileUrl:      row.file_url,
  videoUrl:     row.video_url     || null,
  status:       row.status,
  inactiveDate: row.inactive_date,
  imageUrl:     row.image_url,
});

const lessonDao = {

  /** Java: selectAll() */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM Lesson');
    return result.recordset.map(mapRow);
  },

  /** Java: getById(int lessonId) — with JOIN for chapterName, subjectName, gradeName */
  async getById(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query(`SELECT l.*,
                c.chapter_name, c.subject_id,
                s.subject_name, s.grade_id,
                g.grade_name
              FROM Lesson l
              LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id
              LEFT JOIN Subject s ON c.subject_id  = s.subject_id
              LEFT JOIN Grade   g ON s.grade_id    = g.grade_id
              WHERE l.lesson_id = @lessonId`);
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: selectByChapterId(int chapterId) */
  async selectByChapterId(chapterId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('chapterId', sql.Int, chapterId)
      .query("SELECT * FROM Lesson WHERE chapter_id = @chapterId AND status = 'Active' ORDER BY lesson_id ASC");
    return result.recordset.map(mapRow);
  },

  /** Java: getActiveLessonsBySubjectId(int subjectId) */
  async getActiveLessonsBySubjectId(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query(`SELECT l.* FROM Lesson l
              JOIN Chapter c ON l.chapter_id = c.chapter_id
              WHERE c.subject_id = @subjectId AND l.status = 'Active'`);
    return result.recordset.map(mapRow);
  },

  /** Java: isValidLessonId(int lessonId) */
  async isValidLessonId(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query('SELECT COUNT(*) AS cnt FROM Lesson WHERE lesson_id = @lessonId');
    return result.recordset[0].cnt > 0;
  },

  /** Java: isLessonNameExists(String lessonName, int chapterId, int excludeLessonId) */
  async isLessonNameExists(lessonName, chapterId, excludeLessonId = 0) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonName',     sql.NVarChar, lessonName.trim())
      .input('chapterId',      sql.Int,      chapterId)
      .input('excludeLessonId',sql.Int,      excludeLessonId)
      .query(`SELECT COUNT(*) AS cnt FROM Lesson
              WHERE LOWER(lesson_name) = LOWER(@lessonName)
              AND chapter_id = @chapterId
              AND lesson_id != @excludeLessonId
              AND deleted_date IS NULL`);
    return result.recordset[0].cnt > 0;
  },

  /** Java: getLatestLessonId() */
  async getLatestLessonId() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT MAX(lesson_id) AS latest_id FROM Lesson');
    return result.recordset[0].latest_id || 0;
  },

  /** Java: insert(Lesson lesson) */
  async insert(lesson) {
    const pool = await getPool();
    await pool.request()
      .input('lessonName',  sql.NVarChar, lesson.lessonName)
      .input('chapterId',   sql.Int,      lesson.chapterId)
      .input('contentText', sql.NVarChar, lesson.contentText || null)
      .input('fileUrl',     sql.NVarChar, lesson.fileUrl     || null)
      .input('videoUrl',    sql.NVarChar, lesson.videoUrl    || null)
      .input('status',      sql.NVarChar, lesson.status      || 'Active')
      .input('inactiveDate',sql.DateTime, lesson.inactiveDate|| null)
      .query(`INSERT INTO Lesson (lesson_name, chapter_id, content_text, file_url, video_url, status, inactive_date)
              VALUES (@lessonName, @chapterId, @contentText, @fileUrl, @videoUrl, @status, @inactiveDate)`);
  },

  /** Java: update(Lesson lesson) */
  async update(lesson) {
    const pool = await getPool();
    await pool.request()
      .input('lessonName',  sql.NVarChar, lesson.lessonName)
      .input('chapterId',   sql.Int,      lesson.chapterId)
      .input('contentText', sql.NVarChar, lesson.contentText || null)
      .input('fileUrl',     sql.NVarChar, lesson.fileUrl     || null)
      .input('videoUrl',    sql.NVarChar, lesson.videoUrl    || null)
      .input('status',      sql.NVarChar, lesson.status)
      .input('inactiveDate',sql.DateTime, lesson.inactiveDate|| null)
      .input('lessonId',    sql.Int,      lesson.lessonId)
      .query(`UPDATE Lesson SET
              lesson_name=@lessonName, chapter_id=@chapterId, content_text=@contentText,
              file_url=@fileUrl, video_url=@videoUrl, status=@status, inactive_date=@inactiveDate
              WHERE lesson_id=@lessonId`);
  },

  /** Java: setInactive(int lessonId) */
  async setInactive(lessonId) {
    const pool = await getPool();
    await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query("UPDATE Lesson SET status = 'Inactive', inactive_date = GETDATE() WHERE lesson_id = @lessonId");
  },

  async updateStatus(lessonId, status) {
    const pool = await getPool();
    await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .input('status', sql.NVarChar, status)
      .query(`UPDATE Lesson SET status = @status,
              inactive_date = CASE
                WHEN @status = 'Inactive' THEN GETDATE()
                WHEN @status = 'Active' THEN NULL
                ELSE inactive_date END
              WHERE lesson_id = @lessonId`);
  },

  /** Java: recover(int lessonId) */
  async recover(lessonId) {
    const pool = await getPool();
    await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query("UPDATE Lesson SET status = 'Active', inactive_date = NULL WHERE lesson_id = @lessonId AND status = 'Inactive'");
  },

  /**
   * Java: delete(int lessonId) — cascade xoá TestQuestion → Test → Lesson
   */
  async delete(lessonId) {
    const pool = await getPool();
    const req = () => pool.request().input('lessonId', sql.Int, lessonId);
    await req().query('DELETE FROM TestQuestion WHERE test_id IN (SELECT test_id FROM Test WHERE lesson_id = @lessonId)');
    await req().query('DELETE FROM Test WHERE lesson_id = @lessonId');
    const result = await req().query("DELETE FROM Lesson WHERE lesson_id = @lessonId AND status = 'Inactive'");
    return result.rowsAffected[0];
  },

  /** Java: countQuestions(int lessonId) */
  async countQuestions(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query('SELECT COUNT(*) AS cnt FROM Question WHERE lesson_id = @lessonId');
    return result.recordset[0].cnt;
  },

  /** Java: countTests(int lessonId) */
  async countTests(lessonId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('lessonId', sql.Int, lessonId)
      .query('SELECT COUNT(*) AS cnt FROM Test WHERE lesson_id = @lessonId');
    return result.recordset[0].cnt;
  },

  /**
   * Java: searchLessons(String, Integer chapterId, String status) — tìm kiếm đơn giản
   */
  async searchLessons(searchName, chapterId, status) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (searchName) { where += ' AND lesson_name LIKE @search'; request.input('search', sql.NVarChar, `%${searchName.trim()}%`); }
    if (chapterId)  { where += ' AND chapter_id = @chapterId'; request.input('chapterId', sql.Int, chapterId); }
    if (status)     { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    const result = await request.query(`SELECT * FROM Lesson ${where}`);
    return result.recordset.map(mapRow);
  },

  /**
   * Java: searchLessons(String, Integer chapterId, String status, int page, int pageSize) — có phân trang
   */
  async searchLessonsPaged(searchName, chapterId, status, page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE deleted_date IS NULL';
    if (chapterId)  { where += ' AND chapter_id = @chapterId'; request.input('chapterId', sql.Int, chapterId); }
    if (searchName) { where += ' AND lesson_name LIKE @search'; request.input('search', sql.NVarChar, `%${searchName.trim()}%`); }
    if (status)     { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    request.input('offset', sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT * FROM Lesson ${where} ORDER BY lesson_id DESC OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  /**
   * Java: searchLessons(String, Integer gradeId, Integer subjectId, Integer chapterId, String status, int page, int pageSize)
   * — tìm kiếm full với JOIN
   */
  async searchLessonsFullPaged(searchName, gradeId, subjectId, chapterId, status, page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE l.deleted_date IS NULL';
    if (gradeId)    { where += ' AND g.grade_id = @gradeId';   request.input('gradeId',   sql.Int,      gradeId); }
    if (subjectId)  { where += ' AND s.subject_id = @subjectId'; request.input('subjectId', sql.Int,      subjectId); }
    if (chapterId)  { where += ' AND c.chapter_id = @chapterId'; request.input('chapterId', sql.Int,      chapterId); }
    if (searchName) { where += ' AND l.lesson_name LIKE @search'; request.input('search',   sql.NVarChar, `%${searchName.trim()}%`); }
    if (status)     { where += ' AND l.status = @status'; request.input('status', sql.NVarChar, status); }
    request.input('offset', sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(`
      SELECT l.*, c.chapter_name, s.subject_id, s.subject_name, g.grade_id, g.grade_name
      FROM Lesson l
      JOIN Chapter c ON l.chapter_id = c.chapter_id
      JOIN Subject s ON c.subject_id = s.subject_id
      JOIN Grade   g ON s.grade_id   = g.grade_id
      ${where}
      ORDER BY l.lesson_id DESC OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  /** Java: countLessons(String, Integer gradeId, Integer subjectId, Integer chapterId, String status) — với JOIN */
  async countLessonsFiltered(searchName, gradeId, subjectId, chapterId, status) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE l.deleted_date IS NULL';
    if (gradeId)    { where += ' AND g.grade_id = @gradeId';    request.input('gradeId',   sql.Int,      gradeId); }
    if (subjectId)  { where += ' AND s.subject_id = @subjectId'; request.input('subjectId', sql.Int,      subjectId); }
    if (chapterId)  { where += ' AND c.chapter_id = @chapterId'; request.input('chapterId', sql.Int,      chapterId); }
    if (searchName) { where += ' AND l.lesson_name LIKE @search'; request.input('search',   sql.NVarChar, `%${searchName.trim()}%`); }
    if (status)     { where += ' AND l.status = @status'; request.input('status', sql.NVarChar, status); }
    const result = await request.query(`
      SELECT COUNT(*) AS cnt FROM Lesson l
      JOIN Chapter c ON l.chapter_id = c.chapter_id
      JOIN Subject s ON c.subject_id = s.subject_id
      JOIN Grade g ON s.grade_id = g.grade_id ${where}`);
    return result.recordset[0].cnt;
  },

  /** Java: getChapterDeletionError(int chapterId) */
  async getChapterDeletionError(chapterId) {
    const pool = await getPool();
    const req = () => pool.request().input('chapterId', sql.Int, chapterId);
    let r = await req().query("SELECT COUNT(*) AS cnt FROM Lesson WHERE chapter_id = @chapterId AND status = 'Active'");
    if (r.recordset[0].cnt > 0) return 'Cannot delete chapter. Active lessons exist.';
    r = await req().query("SELECT COUNT(*) AS cnt FROM Lesson WHERE chapter_id = @chapterId AND status = 'Inactive' AND inactive_date IS NOT NULL");
    if (r.recordset[0].cnt > 0) {
      const r2 = await req().query("SELECT COUNT(*) AS cnt FROM Lesson WHERE chapter_id = @chapterId AND status = 'Inactive' AND inactive_date > DATEADD(day, -30, GETDATE())");
      if (r2.recordset[0].cnt > 0) return 'Cannot delete chapter. Some lessons have been inactive for less than 30 days.';
      return 'Cannot delete chapter. All lessons must be deleted.';
    }
    return null;
  },

  /** Java: countLessons(int chapterId, String searchName, String status) — đơn giản */
  async countLessonsByChapter(chapterId, searchName, status) {
    const pool = await getPool();
    const request = pool.request().input('chapterId', sql.Int, chapterId);
    let where = 'WHERE deleted_date IS NULL AND chapter_id = @chapterId';
    if (searchName) { where += ' AND lesson_name LIKE @search'; request.input('search', sql.NVarChar, `%${searchName.trim()}%`); }
    if (status)     { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM Lesson ${where}`);
    return result.recordset[0].cnt;
  },
};

module.exports = lessonDao;
