/**
 * subjectDao.js — Data Access Layer cho Subject
 * Migrate từ: SubjectDAO.java (339 dòng)
 * SQL queries giữ NGUYÊN 100% từ Java
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  subjectId:    row.subject_id,
  subjectName:  row.subject_name,
  gradeId:      row.grade_id,
  status:       row.status,
  inactiveDate: row.inactive_date,
  deletedDate:  row.deleted_date,
  image:        row.image,
});

// Helper tạo dynamic WHERE clause (dùng lại ở nhiều method)
const buildWhereClause = (request, searchName, gradeId, status) => {
  let where = 'WHERE 1=1';
  if (searchName) { where += ' AND subject_name LIKE @searchName'; request.input('searchName', sql.NVarChar, `%${searchName}%`); }
  if (gradeId)    { where += ' AND grade_id = @gradeId';           request.input('gradeId',    sql.Int,      parseInt(gradeId)); }
  if (status)     { where += ' AND status = @status';              request.input('status',     sql.NVarChar, status); }
  return where;
};

const subjectDao = {

  /** Java: selectAll() — SELECT * FROM Subject */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM Subject');
    return result.recordset.map(mapRow);
  },

  /** Java: getSubjectById / getById */
  async getById(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query('SELECT * FROM Subject WHERE subject_id = @subjectId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: getSubjectNameById */
  async getSubjectNameById(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query('SELECT subject_name FROM Subject WHERE subject_id = @subjectId');
    return result.recordset.length > 0 ? result.recordset[0].subject_name : null;
  },

  /** Java: getSubjectIdsByGradeId — dùng khi mua package */
  async getSubjectIdsByGradeId(gradeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('gradeId', sql.Int, gradeId)
      .query("SELECT subject_id FROM [Subject] WHERE grade_id = @gradeId AND status = 'Active'");
    return result.recordset.map(r => r.subject_id);
  },

  /** Java: selectAllFiltered */
  async selectAllFiltered(searchName = '', gradeId = '', status = '') {
    const pool = await getPool();
    const request = pool.request();
    const where = buildWhereClause(request, searchName, gradeId, status);
    const result = await request.query(`SELECT * FROM Subject ${where}`);
    return result.recordset.map(mapRow);
  },

  /** Java: selectAllFilteredWithPagination */
  async selectAllFilteredPaged(searchName = '', gradeId = '', status = '', page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    const where = buildWhereClause(request, searchName, gradeId, status);
    request.input('offset',   sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT * FROM Subject ${where} ORDER BY subject_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  /** Java: countFilteredSubjects */
  async countFiltered(searchName = '', gradeId = '', status = '') {
    const pool = await getPool();
    const request = pool.request();
    const where = buildWhereClause(request, searchName, gradeId, status);
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM Subject ${where}`);
    return result.recordset[0].cnt;
  },

  /** Java: checkSubjectNameExists(String subjectName, int gradeId) */
  async checkSubjectNameExists(subjectName, gradeId, excludeSubjectId = null) {
    const pool = await getPool();
    const request = pool.request()
      .input('subjectName', sql.NVarChar, subjectName)
      .input('gradeId',     sql.Int,      gradeId);
    let query = 'SELECT COUNT(*) AS cnt FROM Subject WHERE subject_name = @subjectName AND grade_id = @gradeId AND deleted_date IS NULL';
    if (excludeSubjectId !== null) {
      query += ' AND subject_id != @excludeId';
      request.input('excludeId', sql.Int, excludeSubjectId);
    }
    const result = await request.query(query);
    return result.recordset[0].cnt > 0;
  },

  /** Java: insert(Subject subject) — có transaction + duplicate check */
  async insert(subjectName, gradeId, image = null) {
    const pool = await getPool();
    const transaction = new sql.Transaction(pool);
    await transaction.begin();
    try {
      const check = await transaction.request()
        .input('subjectName', sql.NVarChar, subjectName)
        .input('gradeId',     sql.Int,      gradeId)
        .query('SELECT COUNT(*) AS cnt FROM Subject WHERE subject_name = @subjectName AND grade_id = @gradeId AND deleted_date IS NULL');
      if (check.recordset[0].cnt > 0) {
        await transaction.rollback();
        throw new Error('Tên môn học đã tồn tại trong khối lớp này!');
      }
      await transaction.request()
        .input('subjectName', sql.NVarChar, subjectName)
        .input('gradeId',     sql.Int,      gradeId)
        .input('image',       sql.NVarChar, image || null)
        .query("INSERT INTO Subject (subject_name, grade_id, status, image) VALUES (@subjectName, @gradeId, 'Active', @image)");
      await transaction.commit();
    } catch (err) {
      await transaction.rollback();
      throw err;
    }
  },

  /** Java: update(Subject subject) */
  async update(subject) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectName', sql.NVarChar, subject.subjectName)
      .input('gradeId',     sql.Int,      subject.gradeId)
      .input('status',      sql.NVarChar, subject.status)
      .input('image',       sql.NVarChar, subject.image || null)
      .input('subjectId',   sql.Int,      subject.subjectId)
      .query(`UPDATE Subject SET
        subject_name = @subjectName, grade_id = @gradeId, status = @status, image = @image,
        inactive_date = CASE WHEN @status = 'Inactive' THEN GETDATE() ELSE NULL END
        WHERE subject_id = @subjectId`);
    if (result.rowsAffected[0] === 0) throw new Error('Không thể cập nhật môn học với ID: ' + subject.subjectId);
  },

  /** Java: delete(int subjectId) */
  async delete(subjectId) {
    const pool = await getPool();
    await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query('DELETE FROM Subject WHERE subject_id = @subjectId');
  },

  /** Java: countChapters(int subjectId) — kiểm tra trước khi xoá */
  async countChapters(subjectId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('subjectId', sql.Int, subjectId)
      .query('SELECT COUNT(*) AS cnt FROM Chapter WHERE subject_id = @subjectId AND deleted_date IS NULL');
    return result.recordset[0].cnt;
  },

  /**
   * Java: deleteAllRelatedData(int subjectId)
   * Xoá cascading: Test → Lesson → Chapter
   */
  async deleteAllRelatedData(subjectId) {
    const pool = await getPool();
    const req = () => pool.request().input('subjectId', sql.Int, subjectId);
    await req().query(`DELETE FROM Test WHERE lesson_id IN
      (SELECT lesson_id FROM Lesson WHERE chapter_id IN
        (SELECT chapter_id FROM Chapter WHERE subject_id = @subjectId))`);
    await req().query(`DELETE FROM Lesson WHERE chapter_id IN
      (SELECT chapter_id FROM Chapter WHERE subject_id = @subjectId)`);
    await req().query('DELETE FROM Chapter WHERE subject_id = @subjectId');
  },
};

module.exports = subjectDao;
