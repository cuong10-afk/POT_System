package dal;

import model.Subject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    public List<Subject> selectAll() throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM Subject";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                subjects.add(new Subject(
                        rs.getInt("subject_id"),
                        rs.getString("subject_name"),
                        rs.getInt("grade_id"),
                        rs.getString("status"),
                        rs.getTimestamp("inactive_date"),
                        rs.getTimestamp("deleted_date"),
                        rs.getString("image")
                ));
            }
        }
        return subjects;
    }

    public List<Integer> getSubjectIdsByGradeId(int gradeId) throws SQLException {
        List<Integer> subjectIds = new ArrayList<>();
        String sql = "SELECT subject_id FROM [Subject] WHERE grade_id = ? AND status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjectIds.add(rs.getInt("subject_id"));
                }
            }
        }
        return subjectIds;
    }

    public Subject getSubjectById(int subjectId) throws SQLException {
        String sql = "SELECT * FROM Subject WHERE subject_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Subject(
                            rs.getInt("subject_id"),
                            rs.getString("subject_name"),
                            rs.getInt("grade_id"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date"),
                            rs.getString("image")
                    );
                }
            }
        }
        return null;
    }

    public List<Subject> selectAllFiltered(String searchName, String gradeId, String status) throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM Subject WHERE 1=1";
        if (!searchName.isEmpty()) {
            sql += " AND subject_name LIKE ?";
        }
        if (!gradeId.isEmpty()) {
            sql += " AND grade_id = ?";
        }
        if (!status.isEmpty()) {
            sql += " AND status = ?";
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!gradeId.isEmpty()) {
                stmt.setInt(paramIndex++, Integer.parseInt(gradeId));
            }
            if (!status.isEmpty()) {
                stmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjects.add(new Subject(
                            rs.getInt("subject_id"),
                            rs.getString("subject_name"),
                            rs.getInt("grade_id"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date"),
                            rs.getString("image")
                    ));
                }
            }
        }
        return subjects;
    }

    public List<Subject> selectAllFilteredWithPagination(String searchName, String gradeId, String status, int page, int pageSize) throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM Subject WHERE 1=1";
        if (!searchName.isEmpty()) {
            sql += " AND subject_name LIKE ?";
        }
        if (!gradeId.isEmpty()) {
            sql += " AND grade_id = ?";
        }
        if (!status.isEmpty()) {
            sql += " AND status = ?";
        }
        sql += " ORDER BY subject_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!gradeId.isEmpty()) {
                stmt.setInt(paramIndex++, Integer.parseInt(gradeId));
            }
            if (!status.isEmpty()) {
                stmt.setString(paramIndex++, status);
            }
            stmt.setInt(paramIndex++, (page - 1) * pageSize);
            stmt.setInt(paramIndex++, pageSize);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjects.add(new Subject(
                            rs.getInt("subject_id"),
                            rs.getString("subject_name"),
                            rs.getInt("grade_id"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date"),
                            rs.getString("image")
                    ));
                }
            }
        }
        return subjects;
    }

    public int countFilteredSubjects(String searchName, String gradeId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Subject WHERE 1=1";
        if (!searchName.isEmpty()) {
            sql += " AND subject_name LIKE ?";
        }
        if (!gradeId.isEmpty()) {
            sql += " AND grade_id = ?";
        }
        if (!status.isEmpty()) {
            sql += " AND status = ?";
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!gradeId.isEmpty()) {
                stmt.setInt(paramIndex++, Integer.parseInt(gradeId));
            }
            if (!status.isEmpty()) {
                stmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void insert(Subject subject) throws SQLException {
        Connection conn = DBContext.getConnection();
        conn.setAutoCommit(false);
        try {
            String checkSql = "SELECT COUNT(*) FROM Subject WHERE subject_name = ? AND grade_id = ? AND deleted_date IS NULL";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, subject.getSubjectName());
                checkStmt.setInt(2, subject.getGradeId());
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Tên môn học đã tồn tại trong khối lớp này!");
                }
            }

            String sql = "INSERT INTO Subject (subject_name, grade_id, status, image) VALUES (?, ?, 'Active', ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, subject.getSubjectName());
                stmt.setInt(2, subject.getGradeId());
                stmt.setString(3, subject.getImage());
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

    public boolean checkSubjectNameExists(String subjectName, int gradeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Subject WHERE subject_name = ? AND grade_id = ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, subjectName);
            stmt.setInt(2, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean checkSubjectNameExists(String subjectName, int gradeId, int excludeSubjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Subject WHERE subject_name = ? AND grade_id = ? AND deleted_date IS NULL AND subject_id != ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, subjectName);
            stmt.setInt(2, gradeId);
            stmt.setInt(3, excludeSubjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public void update(Subject subject) throws SQLException {
        String sql = "UPDATE Subject SET subject_name = ?, grade_id = ?, status = ?, inactive_date = "
                + "CASE WHEN status = 'Inactive' THEN GETDATE() ELSE NULL END, image = ? WHERE subject_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, subject.getSubjectName());
            stmt.setInt(2, subject.getGradeId());
            stmt.setString(3, subject.getStatus());
            stmt.setString(4, subject.getImage());
            stmt.setInt(5, subject.getSubjectId());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Không thể cập nhật môn học với ID: " + subject.getSubjectId());
            }
        }
    }

    public void delete(int subjectId) throws SQLException {
        String sql = "DELETE FROM Subject WHERE subject_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.executeUpdate();
        }
    }

    public Subject getById(int subjectId) throws SQLException {
        String sql = "SELECT * FROM Subject WHERE subject_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Subject(
                            rs.getInt("subject_id"),
                            rs.getString("subject_name"),
                            rs.getInt("grade_id"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date"),
                            rs.getString("image")
                    );
                }
            }
        }
        return null;
    }

    public int countChapters(int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Chapter WHERE subject_id = ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void deleteAllRelatedData(int subjectId) throws SQLException {
        String deleteTests = "DELETE FROM Test WHERE lesson_id IN (SELECT lesson_id FROM Lesson WHERE chapter_id IN (SELECT chapter_id FROM Chapter WHERE subject_id = ?))";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(deleteTests)) {
            stmt.setInt(1, subjectId);
            stmt.executeUpdate();
        }

        String deleteLessons = "DELETE FROM Lesson WHERE chapter_id IN (SELECT chapter_id FROM Chapter WHERE subject_id = ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(deleteLessons)) {
            stmt.setInt(1, subjectId);
            stmt.executeUpdate();
        }

        String deleteChapters = "DELETE FROM Chapter WHERE subject_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(deleteChapters)) {
            stmt.setInt(1, subjectId);
            stmt.executeUpdate();
        }
    }
    
    // phuong thuc moi
    public String getSubjectNameById(int subjectId) throws SQLException {
        String sql = "SELECT subject_name FROM Subject WHERE subject_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("subject_name");
                }
            }
        }
        return null;
    }
}
