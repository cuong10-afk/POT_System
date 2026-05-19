/**
 * studentPackageDao.js — Migrate từ StudentPackageDAO.java (160 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  studentPackageId: row.student_package_id,
  studentId:        row.student_id,
  packageId:        row.package_id,
  subjectId:        row.subject_id,
  gradeId:          row.grade_id,
  startDate:        row.start_date,
  endDate:          row.end_date,
  status:           row.status,
});

const studentPackageDao = {

  /** Java: getStudentPackagesByStudentId(int studentId) */
  async getByStudentId(studentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('studentId', sql.Int, studentId)
      .query("SELECT * FROM [StudentPackage] WHERE student_id = @studentId AND status = 'Active'");
    return result.recordset.map(mapRow);
  },

  /** Java: getStudentPackageById(int studentPackageId) */
  async getById(studentPackageId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('studentPackageId', sql.Int, studentPackageId)
      .query('SELECT * FROM [StudentPackage] WHERE student_package_id = @studentPackageId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /**
   * Java: hasActivePackageForGrade(int studentId, int packageId, int gradeId)
   * Kiểm tra học sinh đã mua gói này cho lớp này chưa
   */
  async hasActivePackageForGrade(studentId, packageId, gradeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('studentId', sql.Int, studentId)
      .input('packageId', sql.Int, packageId)
      .input('gradeId',   sql.Int, gradeId)
      .query(`SELECT COUNT(*) AS cnt FROM StudentPackage
              WHERE student_id = @studentId AND package_id = @packageId AND grade_id = @gradeId
              AND status = 'Active' AND end_date >= GETDATE()`);
    return result.recordset[0].cnt > 0;
  },

  /**
   * Java: insertStudentPackagesForGrade(...)
   * Insert nhiều dòng (1 dòng cho mỗi subject trong grade)
   * Trả về student_package_id đầu tiên
   */
  async insertStudentPackagesForGrade(studentId, packageId, gradeId, startDate, endDate, subjectIds) {
    const pool = await getPool();
    let firstId = 0;
    for (const subjectId of subjectIds) {
      const result = await pool.request()
        .input('studentId', sql.Int,  studentId)
        .input('packageId', sql.Int,  packageId)
        .input('subjectId', sql.Int,  subjectId)
        .input('gradeId',   sql.Int,  gradeId)
        .input('startDate', sql.Date, startDate)
        .input('endDate',   sql.Date, endDate)
        .query(`INSERT INTO StudentPackage (student_id, package_id, subject_id, grade_id, start_date, end_date, status)
                OUTPUT INSERTED.student_package_id
                VALUES (@studentId, @packageId, @subjectId, @gradeId, @startDate, @endDate, 'Active')`);
      if (firstId === 0 && result.recordset.length > 0) {
        firstId = result.recordset[0].student_package_id;
      }
    }
    return firstId;
  },

  /**
   * Java: getAccessibleSubjectIds(int studentId, int gradeId)
   * Lấy các subject học sinh được truy cập (còn hạn)
   */
  async getAccessibleSubjectIds(studentId, gradeId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('studentId', sql.Int, studentId)
      .input('gradeId',   sql.Int, gradeId)
      .query(`SELECT subject_id FROM StudentPackage
              WHERE student_id = @studentId AND grade_id = @gradeId
              AND status = 'Active' AND GETDATE() BETWEEN start_date AND end_date`);
    return result.recordset.map(r => r.subject_id);
  },

  /**
   * Java: getAccessibleGradeIds(int studentId)
   * Lấy các grade học sinh được truy cập
   */
  async getAccessibleGradeIds(studentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('studentId', sql.Int, studentId)
      .query(`SELECT DISTINCT grade_id FROM StudentPackage
              WHERE student_id = @studentId AND status = 'Active'
              AND GETDATE() BETWEEN start_date AND end_date`);
    return result.recordset.map(r => r.grade_id);
  },
};

module.exports = studentPackageDao;
