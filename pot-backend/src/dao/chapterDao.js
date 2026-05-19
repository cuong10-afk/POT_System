/**
 * chapterDao.js — Data Access Layer cho Chapter
 * Migrate từ: ChapterDAO.java (325 dòng)
 * SQL queries giữ NGUYÊN 100% từ Java
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  chapterId:    row.chapter_id,
  chapterName:  row.chapter_name,
  subjectId:    row.subject_id,
  subjectName:  row.subject_name || null,
  status:       row.status,
  inactiveDate: row.inactive_date,
  deletedDate:  row.deleted_date,
});

const buildWhereClause = (request, searchName, subjectId, status) => {
  let where = 'WHERE 1=1';
  if (searchName) { where += ' AND chapter_name LIKE @searchName'; request.input('searchName', sql.NVarChar, `%${searchName}%`); }
  if (subjectId)  { where += ' AND subject_id = @subjectId';       request.input('subjectId',  sql.Int,      parseInt(subjectId)); }
  if (status)     { where += ' AND status = @status';              request.input('status',     sql.NVarChar, status); }
  return where;
};

const chapterDao = {

  /** Java: selectAll() */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM Chapter');
    return result.recordset.map(mapRow);
  },

  /** Java: getById(int chapterId) */
  async getById(chapterId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('chapterId', sql.Int, chapterId)
      .query('SELECT * FROM Chapter WHERE chapter_id = @chapterId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: getChapterNameById */
  async getChapterNameById(chapterId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('chapterId', sql.Int, chapterId)
      .query('SELECT chapter_name FROM Chapter WHERE chapter_id = @chapterId AND deleted_date IS NULL');
    return result.recordset.length > 0 ? result.recordset[0].chapter_name : null;
  },

  /** Java: selectBySubjectId — dùng cho dropdown */
  async selectBySubjectId(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query("SELECT chapter_id, chapter_name FROM Chapter WHERE subject_id = @subjectId AND deleted_date IS NULL AND status = 'Active'");
    return result.recordset.map(r => ({ chapterId: r.chapter_id, chapterName: r.chapter_name, subjectId }));
  },

  /** Java: selectAllFiltered */
  async selectAllFiltered(searchName = '', subjectId = '', status = '') {
    const pool = await getPool();
    const request = pool.request();
    const where = buildWhereClause(request, searchName, subjectId, status);
    const result = await request.query(`SELECT * FROM Chapter ${where}`);
    return result.recordset.map(mapRow);
  },

  /** Java: selectAllFilteredWithPagination */
  async selectAllFilteredPaged(searchName = '', subjectId = '', status = '', page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (searchName) { where += ' AND c.chapter_name LIKE @searchName'; request.input('searchName', sql.NVarChar, `%${searchName}%`); }
    if (subjectId)  { where += ' AND c.subject_id = @subjectId';        request.input('subjectId',  sql.Int,      parseInt(subjectId)); }
    if (status)     { where += ' AND c.status = @status';               request.input('status',     sql.NVarChar, status); }
    request.input('offset',   sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT c.*, s.subject_name FROM Chapter c
       LEFT JOIN Subject s ON c.subject_id = s.subject_id
       ${where} ORDER BY c.chapter_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  /** Java: countFilteredChapters */
  async countFiltered(searchName = '', subjectId = '', status = '') {
    const pool = await getPool();
    const request = pool.request();
    const where = buildWhereClause(request, searchName, subjectId, status);
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM Chapter ${where}`);
    return result.recordset[0].cnt;
  },

  /** Java: checkChapterNameExists */
  async checkChapterNameExists(chapterName, subjectId, excludeChapterId = null) {
    const pool = await getPool();
    const request = pool.request()
      .input('chapterName', sql.NVarChar, chapterName)
      .input('subjectId',   sql.Int,      subjectId);
    let query = 'SELECT COUNT(*) AS cnt FROM Chapter WHERE chapter_name = @chapterName AND subject_id = @subjectId AND deleted_date IS NULL';
    if (excludeChapterId !== null) {
      query += ' AND chapter_id != @excludeId';
      request.input('excludeId', sql.Int, excludeChapterId);
    }
    const result = await request.query(query);
    return result.recordset[0].cnt > 0;
  },

  /** Java: insert(Chapter chapter) — có transaction */
  async insert(chapterName, subjectId) {
    const pool = await getPool();
    const transaction = new sql.Transaction(pool);
    await transaction.begin();
    try {
      const check = await transaction.request()
        .input('chapterName', sql.NVarChar, chapterName)
        .input('subjectId',   sql.Int,      subjectId)
        .query('SELECT COUNT(*) AS cnt FROM Chapter WHERE chapter_name = @chapterName AND subject_id = @subjectId AND deleted_date IS NULL');
      if (check.recordset[0].cnt > 0) {
        await transaction.rollback();
        throw new Error('Tên chương đã tồn tại trong môn học này!');
      }
      await transaction.request()
        .input('chapterName', sql.NVarChar, chapterName)
        .input('subjectId',   sql.Int,      subjectId)
        .query("INSERT INTO Chapter (chapter_name, subject_id, status) VALUES (@chapterName, @subjectId, 'Active')");
      await transaction.commit();
    } catch (err) {
      await transaction.rollback();
      throw err;
    }
  },

  /** Java: update(Chapter chapter) */
  async update(chapter) {
    const pool = await getPool();
    const result = await pool.request()
      .input('chapterName', sql.NVarChar, chapter.chapterName)
      .input('subjectId',   sql.Int,      chapter.subjectId)
      .input('status',      sql.NVarChar, chapter.status)
      .input('chapterId',   sql.Int,      chapter.chapterId)
      .query(`UPDATE Chapter SET
        chapter_name = @chapterName, subject_id = @subjectId, status = @status,
        inactive_date = CASE WHEN @status = 'Active' THEN GETDATE() ELSE NULL END
        WHERE chapter_id = @chapterId`);
    if (result.rowsAffected[0] === 0) throw new Error('Không thể cập nhật chương với ID: ' + chapter.chapterId);
  },

  /** Java: setInactive(int chapterId) */
  async setInactive(chapterId) {
    const pool = await getPool();
    await pool.request()
      .input('chapterId', sql.Int, chapterId)
      .query("UPDATE Chapter SET status = 'Inactive', inactive_date = GETDATE() WHERE chapter_id = @chapterId AND status = 'Active'");
  },

  /** Java: recover(int chapterId) */
  async recover(chapterId) {
    const pool = await getPool();
    await pool.request()
      .input('chapterId', sql.Int, chapterId)
      .query("UPDATE Chapter SET status = 'Active', inactive_date = NULL WHERE chapter_id = @chapterId AND status = 'Inactive' AND deleted_date IS NULL");
  },

  /** Java: delete(int chapterId) */
  async delete(chapterId) {
    const pool = await getPool();
    await pool.request()
      .input('chapterId', sql.Int, chapterId)
      .query('DELETE FROM Chapter WHERE chapter_id = @chapterId');
  },

  /** Java: countLessons(int chapterId) — kiểm tra trước khi xoá */
  async countLessons(chapterId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('chapterId', sql.Int, chapterId)
      .query('SELECT COUNT(*) AS cnt FROM Lesson WHERE chapter_id = @chapterId AND deleted_date IS NULL');
    return result.recordset[0].cnt;
  },

  /** Java: updateInactiveDate */
  async updateInactiveDate(chapterId, inactiveDate) {
    const pool = await getPool();
    const result = await pool.request()
      .input('inactiveDate', sql.DateTime, inactiveDate)
      .input('chapterId',    sql.Int,      chapterId)
      .query('UPDATE Chapter SET inactive_date = @inactiveDate WHERE chapter_id = @chapterId');
    if (result.rowsAffected[0] === 0) throw new Error('Không thể cập nhật inactive_date cho chương với ID: ' + chapterId);
  },
};

module.exports = chapterDao;
