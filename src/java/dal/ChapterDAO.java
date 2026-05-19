package dal;

import model.Chapter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChapterDAO {

    public List<Chapter> selectAll() throws SQLException {
        List<Chapter> chapters = new ArrayList<>();
        String sql = "SELECT * FROM Chapter";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                chapters.add(new Chapter(
                        rs.getInt("chapter_id"),
                        rs.getString("chapter_name"),
                        rs.getInt("subject_id"),
                        rs.getString("status"),
                        rs.getTimestamp("inactive_date"),
                        rs.getTimestamp("deleted_date")
                ));
            }
        }
        return chapters;
    }

    public List<Chapter> selectAllFiltered(String searchName, String subjectId, String status) throws SQLException {
        List<Chapter> chapters = new ArrayList<>();
        String sql = "SELECT * FROM Chapter WHERE 1=1";
        if (!searchName.isEmpty()) {
            sql += " AND chapter_name LIKE ?";
        }
        if (!subjectId.isEmpty()) {
            sql += " AND subject_id = ?";
        }
        if (!status.isEmpty()) {
            sql += " AND status = ?";
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!subjectId.isEmpty()) {
                stmt.setInt(paramIndex++, Integer.parseInt(subjectId));
            }
            if (!status.isEmpty()) {
                stmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chapters.add(new Chapter(
                            rs.getInt("chapter_id"),
                            rs.getString("chapter_name"),
                            rs.getInt("subject_id"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date")
                    ));
                }
            }
        }
        return chapters;
    }

    public void insert(Chapter chapter) throws SQLException {
        Connection conn = DBContext.getConnection();
        conn.setAutoCommit(false);
        try {
            String checkSql = "SELECT COUNT(*) FROM Chapter WHERE chapter_name = ? AND subject_id = ? AND deleted_date IS NULL";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, chapter.getChapterName());
                checkStmt.setInt(2, chapter.getSubjectId());
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Tên chương đã tồn tại trong môn học này!");
                }
            }

            String sql = "INSERT INTO Chapter (chapter_name, subject_id, status) VALUES (?, ?, 'Active')";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, chapter.getChapterName());
                stmt.setInt(2, chapter.getSubjectId());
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

    public boolean checkChapterNameExists(String chapterName, int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Chapter WHERE chapter_name = ? AND subject_id = ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, chapterName);
            stmt.setInt(2, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean checkChapterNameExists(String chapterName, int subjectId, int excludeChapterId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Chapter WHERE chapter_name = ? AND subject_id = ? AND deleted_date IS NULL AND chapter_id != ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, chapterName);
            stmt.setInt(2, subjectId);
            stmt.setInt(3, excludeChapterId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public void update(Chapter chapter) throws SQLException {
        String sql = "UPDATE Chapter SET chapter_name = ?, subject_id = ?, status = ?, inactive_date = "
                + "CASE WHEN status = 'Active' THEN GETDATE() ELSE NULL END WHERE chapter_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, chapter.getChapterName());
            stmt.setInt(2, chapter.getSubjectId());
            stmt.setString(3, chapter.getStatus());
            stmt.setInt(4, chapter.getChapterId());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Không thể cập nhật chương với ID: " + chapter.getChapterId());
            }
        }
    }

    public void setInactive(int chapterId) throws SQLException {
        String sql = "UPDATE Chapter SET status = 'Inactive', inactive_date = GETDATE() WHERE chapter_id = ? AND status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, chapterId);
            stmt.executeUpdate();
        }
    }

    public void recover(int chapterId) throws SQLException {
        String sql = "UPDATE Chapter SET status = 'Active', inactive_date = NULL WHERE chapter_id = ? AND status = 'Inactive' AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, chapterId);
            stmt.executeUpdate();
        }
    }

    public void delete(int chapterId) throws SQLException {
        String sql = "DELETE FROM Chapter WHERE chapter_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, chapterId);
            stmt.executeUpdate();
        }
    }

    public Chapter getById(int chapterId) throws SQLException {
        String sql = "SELECT * FROM Chapter WHERE chapter_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, chapterId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Chapter(rs.getInt("chapter_id"), rs.getString("chapter_name"), rs.getInt("subject_id"),
                            rs.getString("status"), rs.getTimestamp("inactive_date"), rs.getTimestamp("deleted_date"));
                }
            }
        }
        return null;
    }

    public int countLessons(int chapterId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Lesson WHERE chapter_id = ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, chapterId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
    
      // Phương thức mới
    public void updateInactiveDate(int chapterId, java.sql.Timestamp inactiveDate) throws SQLException {
        String sql = "UPDATE Chapter SET inactive_date = ? WHERE chapter_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, inactiveDate);
            stmt.setInt(2, chapterId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Không thể cập nhật inactive_date cho chương với ID: " + chapterId);
            }
        }
    }
    
    
     public String getChapterNameById(int chapterId) throws SQLException {
        String sql = "SELECT chapter_name FROM Chapter WHERE chapter_id = ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, chapterId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("chapter_name");
                }
            }
        }
        return null;
    }
     
     public int countFilteredChapters(String searchName, String subjectId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Chapter WHERE 1=1";
        if (!searchName.isEmpty()) {
            sql += " AND chapter_name LIKE ?";
        }
        if (!subjectId.isEmpty()) {
            sql += " AND subject_id = ?";
        }
        if (!status.isEmpty()) {
            sql += " AND status = ?";
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!subjectId.isEmpty()) {
                stmt.setInt(paramIndex++, Integer.parseInt(subjectId));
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
     
     
      public List<Chapter> selectAllFilteredWithPagination(String searchName, String subjectId, String status, int page, int pageSize) throws SQLException {
        List<Chapter> chapters = new ArrayList<>();
        String sql = "SELECT * FROM Chapter WHERE 1=1";
        if (!searchName.isEmpty()) {
            sql += " AND chapter_name LIKE ?";
        }
        if (!subjectId.isEmpty()) {
            sql += " AND subject_id = ?";
        }
        if (!status.isEmpty()) {
            sql += " AND status = ?";
        }
        sql += " ORDER BY chapter_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!subjectId.isEmpty()) {
                stmt.setInt(paramIndex++, Integer.parseInt(subjectId));
            }
            if (!status.isEmpty()) {
                stmt.setString(paramIndex++, status);
            }
            stmt.setInt(paramIndex++, (page - 1) * pageSize);
            stmt.setInt(paramIndex++, pageSize);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chapters.add(new Chapter(
                            rs.getInt("chapter_id"),
                            rs.getString("chapter_name"),
                            rs.getInt("subject_id"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getTimestamp("deleted_date")
                    ));
                }
            }
        }
        return chapters;
    }
      
      
      public List<Chapter> selectBySubjectId(int subjectId) throws SQLException {
        List<Chapter> chapters = new ArrayList<>();
        String sql = "SELECT chapter_id, chapter_name FROM Chapter WHERE subject_id = ? AND deleted_date IS NULL AND status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chapters.add(new Chapter(
                            rs.getInt("chapter_id"),
                            rs.getString("chapter_name"),
                            subjectId,
                            "Active",
                            null,
                            null
                    ));
                }
            }
        }
        return chapters;
    }
     
}
