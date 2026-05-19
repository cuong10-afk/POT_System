/**
 * userDao.js — Data Access Layer cho User
 * Migrate từ: UserDAO.java (571 dòng)
 *
 * SQL queries giữ NGUYÊN 100% từ Java
 * Chỉ đổi: JDBC syntax → mssql syntax
 */
const { sql, getPool } = require('../config/db');
const bcrypt = require('bcryptjs');

// Helper: map SQL row → user object (thay vì viết lại nhiều lần)
// Tương đương đoạn rs.getInt("user_id"), rs.getString("username")... lặp lại trong Java
const mapRowToUser = (row) => ({
  userId:         row.user_id,
  username:       row.username,
  password:       row.password,
  email:          row.email,
  role:           row.role,
  gradeId:        row.grade_id || null,
  parentId:       row.parent_id || null,
  fullName:       row.full_name,
  dob:            row.dob,
  phone:          row.phone,
  specialization: row.specialization,
  workTime:       row.work_time,
  status:         row.status,
  image:          row.image,
});

const userDao = {

  /**
   * Kiểm tra đăng nhập (dùng BCrypt)
   * Java: checkLogin(String username, String password)
   *   SELECT * FROM [User] WHERE username = ? AND status = 'active'
   *   BCrypt.checkpw(password, user.getPassword())
   */
  async checkLogin(username, password) {
    const pool = await getPool();
    const result = await pool.request()
      .input('username', sql.NVarChar, username)
      .query("SELECT * FROM [User] WHERE username = @username AND status = 'active'");

    if (result.recordset.length === 0) return null;
    const row = result.recordset[0];
    const isMatch = await bcrypt.compare(password, row.password);
    return isMatch ? mapRowToUser(row) : null;
  },

  /**
   * Lấy user theo ID
   * Java: getUserById(Integer userId)
   */
  async getUserById(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query('SELECT * FROM [User] WHERE user_id = @userId');
    return result.recordset.length > 0 ? mapRowToUser(result.recordset[0]) : null;
  },

  /**
   * Lấy user theo username
   * Java: getUserByUsername(String username)
   */
  async getUserByUsername(username) {
    const pool = await getPool();
    const result = await pool.request()
      .input('username', sql.NVarChar, username)
      .query('SELECT * FROM [User] WHERE username = @username');
    return result.recordset.length > 0 ? mapRowToUser(result.recordset[0]) : null;
  },

  /**
   * Lấy user theo email
   * Java: getUserByEmail(String email)
   */
  async getUserByEmail(email) {
    const pool = await getPool();
    const result = await pool.request()
      .input('email', sql.NVarChar, email)
      .query('SELECT * FROM [User] WHERE email = @email');
    return result.recordset.length > 0 ? mapRowToUser(result.recordset[0]) : null;
  },

  /**
   * Thêm user mới (có hash password BCrypt)
   * Java: insertUser(User user) — dùng BCrypt.hashpw()
   */
  async insertUser(user) {
    const pool = await getPool();
    const hashedPassword = await bcrypt.hash(user.password, 10);
    await pool.request()
      .input('username',  sql.NVarChar, user.username)
      .input('password',  sql.NVarChar, hashedPassword)
      .input('email',     sql.NVarChar, user.email)
      .input('role',      sql.NVarChar, user.role)
      .input('gradeId',   sql.Int,      user.gradeId   || null)
      .input('parentId',  sql.Int,      user.parentId  || null)
      .input('fullName',  sql.NVarChar, user.fullName)
      .input('dob',       sql.Date,     user.dob       || null)
      .input('phone',     sql.NVarChar, user.phone     || null)
      .input('status',    sql.NVarChar, user.status    || 'active')
      .input('image',     sql.NVarChar, user.image     || null)
      .query(`INSERT INTO [User]
        (username, password, email, role, grade_id, parent_id, full_name, dob, phone, status, image)
        VALUES
        (@username, @password, @email, @role, @gradeId, @parentId, @fullName, @dob, @phone, @status, @image)`);
  },

  /**
   * Cập nhật password (hash BCrypt)
   * Java: updatePassword(String email, String newPassword)
   */
  async updatePassword(email, newPassword) {
    const pool = await getPool();
    const hashedPassword = await bcrypt.hash(newPassword, 10);
    const result = await pool.request()
      .input('password', sql.NVarChar, hashedPassword)
      .input('email',    sql.NVarChar, email)
      .query('UPDATE [User] SET password = @password WHERE email = @email');
    return result.rowsAffected[0] > 0;
  },

  /**
   * Cập nhật thông tin profile
   * Java: updateUser(String fullName, String email, String imagePath, ...)
   */
  async updateProfile(userId, { fullName, email, imagePath, phone, dob, specialization, workTime }) {
    const pool = await getPool();
    // Build dynamic query như Java
    let setParts = ['full_name = @fullName', 'email = @email'];
    const request = pool.request()
      .input('fullName', sql.NVarChar, fullName)
      .input('email',    sql.NVarChar, email)
      .input('userId',   sql.Int,      userId);

    if (imagePath) { setParts.push('image = @image'); request.input('image', sql.NVarChar, imagePath); }
    if (phone)     { setParts.push('phone = @phone'); request.input('phone', sql.NVarChar, phone); }
    if (dob)       { setParts.push('dob = @dob');     request.input('dob', sql.Date, dob); }
    if (specialization) { setParts.push('specialization = @specialization'); request.input('specialization', sql.NVarChar, specialization); }
    if (workTime)  { setParts.push('work_time = @workTime'); request.input('workTime', sql.NVarChar, workTime); }

    await request.query(`UPDATE [User] SET ${setParts.join(', ')} WHERE user_id = @userId`);
  },

  /**
   * Cập nhật toàn bộ user (admin)
   * Java: updateUser(User user)
   */
  async updateUser(user) {
    const pool = await getPool();
    await pool.request()
      .input('username',       sql.NVarChar, user.username)
      .input('password',       sql.NVarChar, user.password)
      .input('email',          sql.NVarChar, user.email)
      .input('role',           sql.NVarChar, user.role)
      .input('gradeId',        sql.Int,      user.gradeId       || null)
      .input('parentId',       sql.Int,      user.parentId      || null)
      .input('fullName',       sql.NVarChar, user.fullName)
      .input('dob',            sql.Date,     user.dob           || null)
      .input('phone',          sql.NVarChar, user.phone         || null)
      .input('specialization', sql.NVarChar, user.specialization|| null)
      .input('workTime',       sql.NVarChar, user.workTime      || null)
      .input('status',         sql.NVarChar, user.status)
      .input('image',          sql.NVarChar, user.image         || null)
      .input('userId',         sql.Int,      user.userId)
      .query(`UPDATE [User] SET
        username=@username, password=@password, email=@email, role=@role,
        grade_id=@gradeId, parent_id=@parentId, full_name=@fullName,
        dob=@dob, phone=@phone, specialization=@specialization,
        work_time=@workTime, status=@status, image=@image
        WHERE user_id=@userId`);
  },

  /**
   * Xoá mềm user
   * Java: deleteUser(int userId) → UPDATE SET deleted = 1
   */
  async deleteUser(userId) {
    const pool = await getPool();
    await pool.request()
      .input('userId', sql.Int, userId)
      .query('UPDATE [User] SET deleted = 1 WHERE user_id = @userId');
  },

  /**
   * Lấy tất cả users (admin)
   * Java: selectAll()
   */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request()
      .query('SELECT * FROM [User]');
    return result.recordset.map(mapRowToUser);
  },

  /**
   * Tìm kiếm + phân trang users
   * Java: searchUsers(String searchTerm, String role, String status, int page, int pageSize)
   */
  async searchUsers(searchTerm, role, status, page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1 AND deleted = 0';

    if (searchTerm) {
      where += ' AND (username LIKE @search OR email LIKE @search)';
      request.input('search', sql.NVarChar, `%${searchTerm}%`);
    }
    if (role)   { where += ' AND role = @role';     request.input('role',   sql.NVarChar, role); }
    if (status) { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }

    request.input('offset',   sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);

    const result = await request.query(
      `SELECT * FROM [User] ${where} ORDER BY user_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRowToUser);
  },

  /**
   * Đếm tổng users (cho phân trang)
   * Java: getTotalUsers(...)
   */
  async getTotalUsers(searchTerm, role, status) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (searchTerm) {
      where += ' AND (username LIKE @search OR email LIKE @search)';
      request.input('search', sql.NVarChar, `%${searchTerm}%`);
    }
    if (role)   { where += ' AND role = @role';     request.input('role',   sql.NVarChar, role); }
    if (status) { where += ' AND status = @status'; request.input('status', sql.NVarChar, status); }
    const result = await request.query(`SELECT COUNT(*) AS total FROM [User] ${where}`);
    return result.recordset[0].total;
  },

  /**
   * Kiểm tra username đã tồn tại chưa
   * Java: usernameExists(String username)
   */
  async usernameExists(username) {
    const pool = await getPool();
    const result = await pool.request()
      .input('username', sql.NVarChar, username)
      .query('SELECT COUNT(*) AS cnt FROM [User] WHERE username = @username');
    return result.recordset[0].cnt > 0;
  },

  /**
   * Kiểm tra email đã tồn tại chưa
   * Java: emailExists(String email)
   */
  async emailExists(email) {
    const pool = await getPool();
    const result = await pool.request()
      .input('email', sql.NVarChar, email)
      .query('SELECT COUNT(*) AS cnt FROM [User] WHERE email = @email');
    return result.recordset[0].cnt > 0;
  },

  /**
   * Lấy danh sách học sinh theo parent
   * Java: getLinkedStudents(int parentId)
   */
  async getLinkedStudents(parentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('parentId', sql.Int, parentId)
      .query("SELECT * FROM [User] WHERE parent_id = @parentId AND role = 'Student' AND status = 'active'");
    return result.recordset.map(mapRowToUser);
  },

  /**
   * Lấy danh sách học sinh theo parent có filter + phân trang
   * Java: getLinkedStudents(int parentId, String searchQuery, String sortByStatus, int page, int pageSize)
   */
  async getLinkedStudentsPaged(parentId, searchQuery, sortByStatus = 'asc', page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request().input('parentId', sql.Int, parentId);
    let where = "WHERE parent_id = @parentId AND role = 'Student' AND deleted = 0";
    if (searchQuery) {
      where += ' AND (email LIKE @search OR full_name LIKE @search)';
      request.input('search', sql.NVarChar, `%${searchQuery}%`);
    }
    const order = sortByStatus === 'desc' ? 'DESC' : 'ASC';
    request.input('offset', sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT * FROM [User] ${where} ORDER BY status ${order} OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRowToUser);
  },

  /**
   * Lấy danh sách học sinh (tất cả)
   * Java: getStudents()
   */
  async getStudents() {
    const pool = await getPool();
    const result = await pool.request()
      .query("SELECT user_id, full_name, email FROM [User] WHERE role = 'Student'");
    return result.recordset.map(r => ({ userId: r.user_id, fullName: r.full_name, email: r.email }));
  },

  /**
   * Lấy danh sách mentor (Content Manager đang active)
   * Java: getMentorIds()
   */
  async getMentorIds() {
    const pool = await getPool();
    const result = await pool.request()
      .query("SELECT user_id FROM [User] WHERE role = 'Content Manager' AND status = 'Active'");
    return result.recordset.map(r => r.user_id);
  },

  /** Liên kết học sinh với phụ huynh: cập nhật parent_id */
  async linkStudent(parentId, studentId) {
    const pool = await getPool();
    await pool.request()
      .input('parentId',  sql.Int, parentId)
      .input('studentId', sql.Int, studentId)
      .query("UPDATE [User] SET parent_id = @parentId WHERE user_id = @studentId AND role = 'Student'");
  },

  /** Hủy liên kết */
  async unlinkStudent(studentId) {
    const pool = await getPool();
    await pool.request()
      .input('studentId', sql.Int, studentId)
      .query('UPDATE [User] SET parent_id = NULL WHERE user_id = @studentId');
  },
};

module.exports = userDao;
