package dal;

import model.Grade;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {
    // Thêm phương thức getGradeNameById

    public String getGradeNameById(int gradeId) throws SQLException {
        String sql = "SELECT grade_name FROM Grade WHERE grade_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("grade_name");
                }
            }
        }
        return null;
    }

    public Grade getGradeById(int gradeId) throws SQLException {
        String sql = "SELECT * FROM [Grade] WHERE grade_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Grade grade = new Grade();
                    grade.setGradeId(rs.getInt("grade_id"));
                    grade.setGradeName(rs.getString("grade_name"));
                    return grade;
                }
            }
        }
        return null;
    }

    public List<Grade> getActiveGrades() throws SQLException {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT grade_id, grade_name FROM [Grade] WHERE status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Grade grade = new Grade();
                grade.setGradeId(rs.getInt("grade_id"));
                grade.setGradeName(rs.getString("grade_name"));
                grades.add(grade);
            }
        }
        return grades;
    }

    public List<Grade> selectAll() throws SQLException {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM Grade";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                grades.add(new Grade(
                        rs.getInt("grade_id"),
                        rs.getString("grade_name"),
                        rs.getString("status"),
                        rs.getTimestamp("inactive_date"),
                        rs.getTimestamp("deleted_date"),
                        rs.getString("image_Url")
                ));
            }
        }
        return grades;
    }

    public List<Grade> selectAllFiltered(String searchName, String status) throws SQLException {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM Grade WHERE 1=1";
        if (!searchName.isEmpty()) {
            sql += " AND grade_name LIKE ?";
        }
        if (!status.isEmpty()) {
            sql += " AND status = ?";
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!status.isEmpty()) {
                stmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    grades.add(new Grade(
                            rs.getInt("grade_id"),
                            rs.getString("grade_name"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date"),
                            rs.getString("image_Url")
                    ));
                }
            }
        }
        return grades;
    }

    public Grade getById(int gradeId) throws SQLException {
        String sql = "SELECT * FROM Grade WHERE grade_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Grade(
                            rs.getInt("grade_id"),
                            rs.getString("grade_name"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date"),
                            rs.getString("image_Url")
                    );
                }
            }
        }
        return null;
    }

    public void insert(Grade grade) throws SQLException {
        Connection conn = DBContext.getConnection();
        conn.setAutoCommit(false);
        try {
            String checkSql = "SELECT COUNT(*) FROM Grade WHERE grade_name = ? AND deleted_date IS NULL";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, grade.getGradeName());
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Tên khối lớp đã tồn tại!");
                }
            }

            String sql = "INSERT INTO Grade (grade_name, status) VALUES (?, 'Active')";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, grade.getGradeName());
                stmt.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public boolean checkGradeNameExists(String gradeName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Grade WHERE grade_name = ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, gradeName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean checkGradeNameExists(String gradeName, int excludeGradeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Grade WHERE grade_name = ? AND deleted_date IS NULL AND grade_id != ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, gradeName);
            stmt.setInt(2, excludeGradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public void update(Grade grade) throws SQLException {
        String sql = "UPDATE Grade SET grade_name = ?, status = ?, inactive_date = "
                + "CASE WHEN status = 'Active' THEN GETDATE() ELSE NULL END WHERE grade_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, grade.getGradeName());
            stmt.setString(2, grade.getStatus());
            stmt.setInt(3, grade.getGradeId());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Không thể cập nhật khối lớp với ID: " + grade.getGradeId());
            }
        }
    }

    public void delete(int gradeId) throws SQLException {
        String sql = "DELETE FROM Grade WHERE grade_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, gradeId);
            stmt.executeUpdate();
        }
    }

    public int countSubjects(int gradeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Subject WHERE grade_id = ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public static void main(String[] args) {
        GradeDAO gradeDAO = new GradeDAO();

        try {
            List<Grade> gradeList = gradeDAO.selectAll();
            System.out.println("Danh sách các khối lớp:");
            for (Grade grade : gradeList) {
                System.out.println("ID: " + grade.getGradeId()
                        + ", Tên: " + grade.getGradeName()
                        + ", Trạng thái: " + grade.getStatus()
                        + ", Ngày ngừng hoạt động: " + grade.getInactiveDate()
                        + ", Ngày xóa: " + grade.getDeletedDate());
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi lấy danh sách khối lớp: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
