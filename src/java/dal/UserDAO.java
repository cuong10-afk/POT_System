package dal;

import jakarta.servlet.ServletException;
import model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {
    // Cập nhật insert để mã hóa mật khẩu

    public void insertUser(User user) {
        String sql = "INSERT INTO [User] (username, password, email, role, grade_id, parent_id, full_name, dob, phone, status, image) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, BCrypt.hashpw(user.getPassword(), BCrypt.gensalt())); // Mã hóa mật khẩu
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getRole());
            pstmt.setObject(5, user.getGradeId(), java.sql.Types.INTEGER);
            pstmt.setObject(6, user.getParentId(), java.sql.Types.INTEGER);
            pstmt.setString(7, user.getFullName());
            pstmt.setDate(8, user.getDob());
            pstmt.setString(9, user.getPhone());
            pstmt.setString(10, user.getStatus());
            pstmt.setString(11, user.getImage());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Kiểm tra thông tin đăng nhập
    public User checkLogin(String username, String password) {
        String sql = "SELECT * FROM [User] WHERE username = ? AND status = 'active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setGradeId(rs.getInt("grade_id") != 0 ? rs.getInt("grade_id") : null);
                user.setParentId(rs.getInt("parent_id") != 0 ? rs.getInt("parent_id") : null);
                user.setFullName(rs.getString("full_name"));
                user.setDob(rs.getDate("dob"));
                user.setPhone(rs.getString("phone"));
                user.setSpecialization(rs.getString("specialization"));
                user.setWorkTime(rs.getString("work_time"));
                user.setStatus(rs.getString("status"));
                user.setImage(rs.getString("image"));
                // Kiểm tra mật khẩu bằng BCrypt
                if (BCrypt.checkpw(password, user.getPassword())) {
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM [User] WHERE username = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setGradeId(rs.getInt("grade_id") != 0 ? rs.getInt("grade_id") : null);
                user.setParentId(rs.getInt("parent_id") != 0 ? rs.getInt("parent_id") : null);
                user.setFullName(rs.getString("full_name"));
                user.setDob(rs.getDate("dob"));
                user.setPhone(rs.getString("phone"));
                user.setSpecialization(rs.getString("specialization"));
                user.setWorkTime(rs.getString("work_time"));
                user.setStatus(rs.getString("status"));
                user.setImage(rs.getString("image"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updatePassword(String email, String newPassword) {
        String sql = "UPDATE [User] SET password = ? WHERE email = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Mã hóa mật khẩu mới bằng BCrypt
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            pstmt.setString(1, hashedPassword);
            pstmt.setString(2, email);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0; // Trả về true nếu cập nhật thành công
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<User> selectAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM [User]";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setGradeId(rs.getInt("grade_id") != 0 ? rs.getInt("grade_id") : null);
                user.setParentId(rs.getInt("parent_id") != 0 ? rs.getInt("parent_id") : null);
                user.setFullName(rs.getString("full_name"));
                user.setDob(rs.getDate("dob"));
                user.setPhone(rs.getString("phone"));
                user.setSpecialization(rs.getString("specialization"));
                user.setWorkTime(rs.getString("work_time"));
                user.setStatus(rs.getString("status"));
                user.setImage(rs.getString("image"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM [User] WHERE username = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM [User] WHERE email = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean studentEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM [User] WHERE email = ? AND role = 'Student'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<User> getStudents() {
        List<User> students = new ArrayList<>();
        String sql = "SELECT user_id, full_name, email FROM [User] WHERE role = 'Student'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                User student = new User();
                student.setUserId(rs.getInt("user_id"));
                student.setFullName(rs.getString("full_name"));
                student.setEmail(rs.getString("email"));
                students.add(student);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    public void insert(User user) {
        String sql = "INSERT INTO [User] (username, password, email, role, grade_id, parent_id, full_name, dob, phone, status, image) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getRole());
            pstmt.setObject(5, user.getGradeId(), java.sql.Types.INTEGER);
            pstmt.setObject(6, user.getParentId(), java.sql.Types.INTEGER);
            pstmt.setString(7, user.getFullName());
            pstmt.setDate(8, user.getDob());
            pstmt.setString(9, user.getPhone());
            pstmt.setString(10, user.getStatus());
            pstmt.setString(11, user.getImage());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM [User] WHERE email = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setGradeId(rs.getInt("grade_id") != 0 ? rs.getInt("grade_id") : null);
                user.setParentId(rs.getInt("parent_id") != 0 ? rs.getInt("parent_id") : null);
                user.setFullName(rs.getString("full_name"));
                user.setDob(rs.getDate("dob"));
                user.setPhone(rs.getString("phone"));
                user.setSpecialization(rs.getString("specialization"));
                user.setWorkTime(rs.getString("work_time"));
                user.setStatus(rs.getString("status"));
                user.setImage(rs.getString("image"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

  public User getUserById(Integer userId) throws ServletException {
        String sql = "SELECT * FROM [User] WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setGradeId(rs.getInt("grade_id") != 0 ? rs.getInt("grade_id") : null);
                user.setParentId(rs.getInt("parent_id") != 0 ? rs.getInt("parent_id") : null);
                user.setFullName(rs.getString("full_name"));
                user.setDob(rs.getDate("dob"));
                user.setPhone(rs.getString("phone"));
                user.setSpecialization(rs.getString("specialization"));
                user.setWorkTime(rs.getString("work_time"));
                user.setStatus(rs.getString("status"));
                user.setImage(rs.getString("image"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Lỗi cơ sở dữ liệu", e);
        }
        return null;
    }

    public void updatePassword(User user) {
        String sql = "UPDATE [User] SET password = ? WHERE email = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getPassword());
            pstmt.setString(2, user.getEmail());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateUser(String fullName, String email, String imagePath, String phone, Date dob, String specialization, String workTime, int userId) {
        StringBuilder sql = new StringBuilder("UPDATE [User] SET full_name = ?, email = ?");
        List<Object> params = new ArrayList<>();
        params.add(fullName);
        params.add(email);

        if (imagePath != null) {
            sql.append(", image = ?");
            params.add(imagePath);
        }
        if (phone != null) {
            sql.append(", phone = ?");
            params.add(phone);
        }
        if (dob != null) {
            sql.append(", dob = ?");
            params.add(dob);
        }
        if (specialization != null) {
            sql.append(", specialization = ?");
            params.add(specialization);
        }
        if (workTime != null) {
            sql.append(", work_time = ?");
            params.add(workTime);
        }
        sql.append(" WHERE user_id = ?");
        params.add(userId);

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<User> getLinkedStudents(int parentId) throws SQLException {
    List<User> students = new ArrayList<>();
    String sql = "SELECT * FROM [User] WHERE parent_id = ? AND role = 'Student' AND status = 'active'";
    try (Connection conn = DBContext.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, parentId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User student = new User();
                student.setUserId(rs.getInt("user_id"));
                student.setUsername(rs.getString("username"));
                student.setPassword(rs.getString("password"));
                student.setEmail(rs.getString("email"));
                student.setRole(rs.getString("role"));
                student.setGradeId(rs.getInt("grade_id") != 0 ? rs.getInt("grade_id") : null);
                student.setParentId(rs.getInt("parent_id") != 0 ? rs.getInt("parent_id") : null);
                student.setFullName(rs.getString("full_name"));
                student.setDob(rs.getDate("dob"));
                student.setPhone(rs.getString("phone"));
                student.setSpecialization(rs.getString("specialization"));
                student.setWorkTime(rs.getString("work_time"));
                student.setStatus(rs.getString("status"));
                student.setImage(rs.getString("image"));
                students.add(student);
            }
        }
    } catch (SQLException e) {
        System.err.println("Lỗi khi lấy danh sách học sinh cho parentId=" + parentId + ": " + e.getMessage());
        throw e; // Ném ngoại lệ để servlet xử lý
    }
    return students;
}

    public void deleteUser(int userId) {
        String sql = "UPDATE [User] SET deleted = 1 WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<User> searchUsers(String searchTerm, String role, String status, int page, int pageSize) {
        List<User> users = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM [User] WHERE 1=1 AND deleted = 0");
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql.append(" AND (username LIKE ? OR email LIKE ?)");
        }
        if (role != null && !role.isEmpty()) {
            sql.append(" AND role = ?");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
        }
        sql.append(" ORDER BY user_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (searchTerm != null && !searchTerm.isEmpty()) {
                ps.setString(paramIndex++, "%" + searchTerm + "%");
                ps.setString(paramIndex++, "%" + searchTerm + "%");
            }
            if (role != null && !role.isEmpty()) {
                ps.setString(paramIndex++, role);
            }
            if (status != null && !status.isEmpty()) {
                ps.setString(paramIndex++, status);
            }
            ps.setInt(paramIndex++, (page - 1) * pageSize);
            ps.setInt(paramIndex, pageSize);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setFullName(rs.getString("full_name"));
                user.setStatus(rs.getString("status"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public void updateUser(User user) {
        String sql = "UPDATE [User] SET username = ?, password = ?, email = ?, role = ?, grade_id = ?, parent_id = ?, full_name = ?, dob = ?, phone = ?, specialization = ?, work_time = ?, status = ?, image = ? WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getRole());
            ps.setObject(5, user.getGradeId(), java.sql.Types.INTEGER);
            ps.setObject(6, user.getParentId(), java.sql.Types.INTEGER);
            ps.setString(7, user.getFullName());
            ps.setDate(8, user.getDob());
            ps.setString(9, user.getPhone());
            ps.setString(10, user.getSpecialization());
            ps.setString(11, user.getWorkTime());
            ps.setString(12, user.getStatus());
            ps.setString(13, user.getImage());
            ps.setInt(14, user.getUserId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getTotalUsers(String searchTerm, String role, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM [User] WHERE 1=1");
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql.append(" AND (username LIKE ? OR email LIKE ?)");
        }
        if (role != null && !role.isEmpty()) {
            sql.append(" AND role = ?");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
        }
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (searchTerm != null && !searchTerm.isEmpty()) {
                ps.setString(paramIndex++, "%" + searchTerm + "%");
                ps.setString(paramIndex++, "%" + searchTerm + "%");
            }
            if (role != null && !role.isEmpty()) {
                ps.setString(paramIndex++, role);
            }
            if (status != null && !status.isEmpty()) {
                ps.setString(paramIndex++, status);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<User> getLinkedStudents(int parentId, String searchQuery, String sortByStatus, int page, int pageSize) throws SQLException {
        List<User> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM [User] WHERE parent_id = ? AND role = 'Student' AND deleted = 0");
        List<Object> params = new ArrayList<>();
        params.add(parentId);

        if (searchQuery != null && !searchQuery.isEmpty()) {
            sql.append(" AND (email LIKE ? OR full_name LIKE ?)");
            params.add("%" + searchQuery + "%");
            params.add("%" + searchQuery + "%");
        }

        sql.append(" ORDER BY status ");
        if ("desc".equalsIgnoreCase(sortByStatus)) {
            sql.append("DESC");
        } else {
            sql.append("ASC");
        }
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User student = new User();
                student.setUserId(rs.getInt("user_id"));
                student.setUsername(rs.getString("username"));
                student.setEmail(rs.getString("email"));
                student.setRole(rs.getString("role"));
                student.setGradeId(rs.getInt("grade_id") != 0 ? rs.getInt("grade_id") : null);
                student.setParentId(rs.getInt("parent_id") != 0 ? rs.getInt("parent_id") : null);
                student.setFullName(rs.getString("full_name"));
                student.setDob(rs.getDate("dob"));
                student.setPhone(rs.getString("phone"));
                student.setSpecialization(rs.getString("specialization"));
                student.setWorkTime(rs.getString("work_time"));
                student.setStatus(rs.getString("status"));
                student.setImage(rs.getString("image"));
                students.add(student);
            }
        }
        return students;
    }

    public int getTotalLinkedStudents(int parentId, String searchQuery) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM [User] WHERE parent_id = ? AND role = 'Student' AND deleted = 0");
        List<Object> params = new ArrayList<>();
        params.add(parentId);

        if (searchQuery != null && !searchQuery.isEmpty()) {
            sql.append(" AND (email LIKE ? OR full_name LIKE ?)");
            params.add("%" + searchQuery + "%");
            params.add("%" + searchQuery + "%");
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    public List<Integer> getMentorIds() throws SQLException {
        List<Integer> mentorIds = new ArrayList<>();
        String sql = "SELECT user_id FROM [User] WHERE role = 'Content Manager' AND status = 'Active'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                mentorIds.add(rs.getInt("user_id"));
            }
        }
        return mentorIds;
    }

    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();
        List<User> users = userDAO.selectAll();
        System.out.println("List of Users:");
        for (User user : users) {
            System.out.println(user);
        }
    }

}
