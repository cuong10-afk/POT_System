/**
 * gradeDao.js — Data Access Layer cho Grade
 * Migrate từ: GradeDAO.java (240 dòng)
 *
 * SQL queries giữ NGUYÊN 100% từ Java
 */
const { sql, getPool } = require('../config/db');

// Helper map row → object (thay các dòng rs.getInt(), rs.getString() trong Java)
const mapRowToGrade = (row) => ({
  gradeId:      row.grade_id,
  gradeName:    row.grade_name,
  status:       row.status,
  inactiveDate: row.inactive_date,
  deletedDate:  row.deleted_date,
  imageUrl:     row.image_Url,
});

const gradeDao = {

  /**
   * Lấy tất cả grades
   * Java: selectAll()
   *   SELECT * FROM Grade
   */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM Grade');
    return result.recordset.map(mapRowToGrade);
  },

  /**
   * Lấy grades có lọc theo tên và status
   * Java: selectAllFiltered(String searchName, String status)
   */
  async selectAllFiltered(searchName = '', status = '') {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';

    if (searchName) {
      where += ' AND grade_name LIKE @searchName';
      request.input('searchName', sql.NVarChar, `%${searchName}%`);
    }
    if (status) {
      where += ' AND status = @status';
      request.input('status', sql.NVarChar, status);
    }

    const result = await request.query(`SELECT * FROM Grade ${where}`);
    return result.recordset.map(mapRowToGrade);
  },

  /**
   * Lấy grades đang Active (dùng cho dropdown)
   * Java: getActiveGrades()
   *   SELECT grade_id, grade_name FROM [Grade] WHERE status = 'Active'
   */
  async getActiveGrades() {
    const pool = await getPool();
    const result = await pool.request()
      .query("SELECT grade_id, grade_name FROM [Grade] WHERE status = 'Active'");
    return result.recordset.map(r => ({ gradeId: r.grade_id, gradeName: r.grade_name }));
  },

  /**
   * Lấy grade theo ID
   * Java: getById(int gradeId) / getGradeById(int gradeId)
   */
  async getById(gradeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('gradeId', sql.Int, gradeId)
      .query('SELECT * FROM [Grade] WHERE grade_id = @gradeId');
    return result.recordset.length > 0 ? mapRowToGrade(result.recordset[0]) : null;
  },

  /**
   * Lấy tên grade theo ID
   * Java: getGradeNameById(int gradeId)
   */
  async getGradeNameById(gradeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('gradeId', sql.Int, gradeId)
      .query('SELECT grade_name FROM Grade WHERE grade_id = @gradeId');
    return result.recordset.length > 0 ? result.recordset[0].grade_name : null;
  },

  /**
   * Kiểm tra tên grade đã tồn tại chưa
   * Java: checkGradeNameExists(String gradeName)
   *   SELECT COUNT(*) FROM Grade WHERE grade_name = ? AND deleted_date IS NULL
   */
  async checkGradeNameExists(gradeName, excludeGradeId = null) {
    const pool = await getPool();
    const request = pool.request().input('gradeName', sql.NVarChar, gradeName);
    let query = 'SELECT COUNT(*) AS cnt FROM Grade WHERE grade_name = @gradeName AND deleted_date IS NULL';
    if (excludeGradeId !== null) {
      query += ' AND grade_id != @excludeId';
      request.input('excludeId', sql.Int, excludeGradeId);
    }
    const result = await request.query(query);
    return result.recordset[0].cnt > 0;
  },

  /**
   * Thêm grade mới
   * Java: insert(Grade grade)
   *   INSERT INTO Grade (grade_name, status) VALUES (?, 'Active')
   */
  async insert(gradeName, imageUrl = null) {
    const pool = await getPool();
    const transaction = new sql.Transaction(pool);
    await transaction.begin();
    try {
      // Kiểm tra trùng tên (giống Java dùng transaction)
      const check = await transaction.request()
        .input('gradeName', sql.NVarChar, gradeName)
        .query("SELECT COUNT(*) AS cnt FROM Grade WHERE grade_name = @gradeName AND deleted_date IS NULL");
      if (check.recordset[0].cnt > 0) {
        await transaction.rollback();
        throw new Error('Tên khối lớp đã tồn tại!');
      }
      await transaction.request()
        .input('gradeName', sql.NVarChar, gradeName)
        .input('imageUrl',  sql.NVarChar, imageUrl || null)
        .query("INSERT INTO Grade (grade_name, status, image_Url) VALUES (@gradeName, 'Active', @imageUrl)");
      await transaction.commit();
    } catch (err) {
      await transaction.rollback();
      throw err;
    }
  },

  /**
   * Cập nhật grade
   * Java: update(Grade grade)
   */
  async update(grade) {
    const pool = await getPool();
    const result = await pool.request()
      .input('gradeName', sql.NVarChar, grade.gradeName)
      .input('status',    sql.NVarChar, grade.status)
      .input('imageUrl',  sql.NVarChar, grade.imageUrl || null)
      .input('gradeId',   sql.Int,      grade.gradeId)
      .query(`UPDATE Grade SET
        grade_name = @gradeName,
        status = @status,
        image_Url = @imageUrl,
        inactive_date = CASE WHEN @status = 'Inactive' THEN GETDATE() ELSE NULL END
        WHERE grade_id = @gradeId`);

    if (result.rowsAffected[0] === 0) {
      throw new Error('Không thể cập nhật khối lớp với ID: ' + grade.gradeId);
    }
  },

  /**
   * Xoá grade
   * Java: delete(int gradeId)
   */
  async delete(gradeId) {
    const pool = await getPool();
    await pool.request()
      .input('gradeId', sql.Int, gradeId)
      .query('DELETE FROM Grade WHERE grade_id = @gradeId');
  },

  /**
   * Đếm số subject trong grade (trước khi xoá)
   * Java: countSubjects(int gradeId)
   */
  async countSubjects(gradeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('gradeId', sql.Int, gradeId)
      .query('SELECT COUNT(*) AS cnt FROM Subject WHERE grade_id = @gradeId AND deleted_date IS NULL');
    return result.recordset[0].cnt;
  },
};

module.exports = gradeDao;
