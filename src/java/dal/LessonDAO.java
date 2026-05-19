package dal;

import model.Lesson;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Chapter;

public class LessonDAO {

    public List<Lesson> selectAll() {
        List<Lesson> lessons = new ArrayList<>();
        String sql = "SELECT * FROM Lesson";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Lesson lesson = new Lesson(
                        rs.getInt("lesson_id"),
                        rs.getString("lesson_name"),
                        rs.getInt("chapter_id"),
                        rs.getString("content_text"),
                        rs.getString("file_url"),
                        rs.getString("status"),
                        rs.getTimestamp("inactive_date"),
                        rs.getString("image_url"));
                lessons.add(lesson);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lessons;
    }

    public void insert(Lesson lesson) {
        String sql = "INSERT INTO Lesson (lesson_name, chapter_id, content_text, file_url, status, inactive_date) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, lesson.getLessonName());
            stmt.setInt(2, lesson.getChapterId());
            stmt.setString(3, lesson.getContentText());
            stmt.setString(4, lesson.getFileUrl());
            stmt.setString(5, lesson.getStatus());
            stmt.setTimestamp(6, lesson.getInactiveDate());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(Lesson lesson) throws SQLException {
        String sql = "UPDATE Lesson SET lesson_name = ?, chapter_id = ?, content_text = ?, file_url = ?, status = ?, inactive_date = ? WHERE lesson_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, lesson.getLessonName());
            stmt.setInt(2, lesson.getChapterId());
            stmt.setString(3, lesson.getContentText());
            stmt.setString(4, lesson.getFileUrl());
            stmt.setString(5, lesson.getStatus());
            stmt.setTimestamp(6, lesson.getInactiveDate());
            stmt.setInt(7, lesson.getLessonId());
            stmt.executeUpdate();
        }
    }

    public void setInactive(int lessonId) throws SQLException {
        String sql = "UPDATE Lesson SET status = 'Inactive', inactive_date = GETDATE() WHERE lesson_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            stmt.executeUpdate();
        }
    }

    public void recover(int lessonId) throws SQLException {
        String sql = "UPDATE Lesson SET status = 'Active', inactive_date = NULL WHERE lesson_id = ? AND status = 'Inactive'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            stmt.executeUpdate();
        }
    }

    public void delete(int lessonId) throws SQLException {
        String deleteTestQuestionSql = "DELETE FROM TestQuestion WHERE test_id IN (SELECT test_id FROM Test WHERE lesson_id = ?)";
        String deleteTestSql = "DELETE FROM Test WHERE lesson_id = ?";
        String deleteLessonSql = "DELETE FROM Lesson WHERE lesson_id = ? AND status = 'Inactive'";

        try (Connection conn = DBContext.getConnection()) {
            // Xóa TestQuestion
            try (PreparedStatement stmt = conn.prepareStatement(deleteTestQuestionSql)) {
                stmt.setInt(1, lessonId);
                stmt.executeUpdate();
            }
            // Xóa Test
            try (PreparedStatement stmt = conn.prepareStatement(deleteTestSql)) {
                stmt.setInt(1, lessonId);
                stmt.executeUpdate();
            }
            // Xóa Lesson
            try (PreparedStatement stmt = conn.prepareStatement(deleteLessonSql)) {
                stmt.setInt(1, lessonId);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected == 0) {
                    System.out.println("No rows deleted for lessonId: " + lessonId);
                } else {
                    System.out.println("Deleted " + rowsAffected + " rows for lessonId: " + lessonId);
                }
            }
        }
    }

    public Lesson getById(int lessonId) throws SQLException {
        String sql = "SELECT * FROM Lesson WHERE lesson_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Lesson(rs.getInt("lesson_id"), rs.getString("lesson_name"), rs.getInt("chapter_id"),
                        rs.getString("content_text"), rs.getString("file_url"), rs.getString("status"),
                        rs.getTimestamp("inactive_date"), rs.getString("image_url"));

            }
            return null;
        }
    }

    public int countQuestions(int lessonId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Question WHERE lesson_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    public int countTests(int lessonId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Test WHERE lesson_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    public List<Lesson> searchLessons(String searchName, Integer chapterId, String status) throws SQLException {
        List<Lesson> lessons = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Lesson WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND lesson_name LIKE ?");
            params.add("%" + searchName.trim() + "%");
        }

        if (chapterId != null) {
            sql.append(" AND chapter_id = ?");
            params.add(chapterId);
        }

        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Lesson lesson = new Lesson(
                            rs.getInt("lesson_id"),
                            rs.getString("lesson_name"),
                            rs.getInt("chapter_id"),
                            rs.getString("content_text"),
                            rs.getString("file_url"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getString("image_url")
                    );
                    lessons.add(lesson);
                }
            }
        }

        return lessons;
    }

    public boolean isLessonNameExists(String lessonName, int chapterId, int excludeLessonId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Lesson WHERE LOWER(lesson_name) = LOWER(?) AND chapter_id = ? AND lesson_id != ? AND deleted_date IS NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, lessonName.trim());
            stmt.setInt(2, chapterId);
            stmt.setInt(3, excludeLessonId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Lấy lesson_id mới nhất
    public int getLatestLessonId() throws SQLException {
        String sql = "SELECT MAX(lesson_id) AS latest_id FROM Lesson";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("latest_id");
            }
        } catch (SQLException e) {
            System.err.println("Error in getLatestLessonId: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        return 0; // Trả về 0 nếu không có bài học nào
    }

    public List<Lesson> selectByChapterId(int chapterId) throws SQLException {
        List<Lesson> lessons = new ArrayList<>();
        String sql = "SELECT * FROM Lesson WHERE chapter_id = ? AND status = 'Active' ORDER BY lesson_id ASC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, chapterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lessons.add(new Lesson(
                            rs.getInt("lesson_id"),
                            rs.getString("lesson_name"),
                            rs.getInt("chapter_id"),
                            rs.getString("content_text"),
                            rs.getString("file_url"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getString("image_url")
                    ));
                }
            }
        }
        return lessons;
    }

    public String getChapterDeletionError(int chapterId) throws SQLException {
        // Check for active lessons
        String activeSql = "SELECT COUNT(*) FROM Lesson WHERE chapter_id = ? AND status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(activeSql)) {
            stmt.setInt(1, chapterId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return "Cannot delete chapter. Active lessons exist.";
                }
            }
        }

        // Check for lessons not deleted
        String existingSql = "SELECT COUNT(*) FROM Lesson WHERE chapter_id = ? AND (status = 'Inactive' AND inactive_date IS NOT NULL)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(existingSql)) {
            stmt.setInt(1, chapterId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    // Check if any inactive lessons are less than 30 days old
                    String recentInactiveSql = "SELECT COUNT(*) FROM Lesson WHERE chapter_id = ? AND status = 'Inactive' AND inactive_date > DATEADD(day, -30, GETDATE())";
                    try (PreparedStatement recentStmt = conn.prepareStatement(recentInactiveSql)) {
                        recentStmt.setInt(1, chapterId);
                        try (ResultSet recentRs = recentStmt.executeQuery()) {
                            if (recentRs.next() && recentRs.getInt(1) > 0) {
                                return "Cannot delete chapter. Some lessons have been inactive for less than 30 days.";
                            }
                        }
                    }
                    return "Cannot delete chapter. All lessons must be deleted.";
                }
            }
        }

        return null; // No issues, deletion is allowed
    }

    public int countLessons(int chapterId, String searchName, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Lesson WHERE deleted_date IS NULL");
        List<Object> params = new ArrayList<>();

        sql.append(" AND chapter_id = ?");
        params.add(chapterId);
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND lesson_name LIKE ?");
            params.add("%" + searchName.trim() + "%");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Lesson> searchLessons(String searchName, Integer chapterId, String status, int page, int pageSize) throws SQLException {
        List<Lesson> lessons = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Lesson WHERE deleted_date IS NULL");
        List<Object> params = new ArrayList<>();

        if (chapterId != null) {
            sql.append(" AND chapter_id = ?");
            params.add(chapterId);
        }
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND lesson_name LIKE ?");
            params.add("%" + searchName.trim() + "%");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        sql.append(" ORDER BY lesson_id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lessons.add(newLesson(rs));
                }
            }
        }
        return lessons;
    }

    private Lesson newLesson(ResultSet rs) throws SQLException {
        return new Lesson(
                rs.getInt("lesson_id"),
                rs.getString("lesson_name"),
                rs.getInt("chapter_id"),
                rs.getString("content_text"),
                rs.getString("file_url"),
                rs.getString("status"),
                rs.getTimestamp("inactive_date"),
                rs.getString("image_url"));
    }

    public List<Lesson> searchLessons(String searchName, Integer gradeId, Integer subjectId, Integer chapterId, String status, int page, int pageSize) throws SQLException {
        List<Lesson> lessons = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT l.* FROM Lesson l "
                + "JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "JOIN Subject s ON c.subject_id = s.subject_id "
                + "JOIN Grade g ON s.grade_id = g.grade_id WHERE l.deleted_date IS NULL"
        );
        List<Object> params = new ArrayList<>();

        if (gradeId != null) {
            sql.append(" AND g.grade_id = ?");
            params.add(gradeId);
        }
        if (subjectId != null) {
            sql.append(" AND s.subject_id = ?");
            params.add(subjectId);
        }
        if (chapterId != null) {
            sql.append(" AND c.chapter_id = ?");
            params.add(chapterId);
        }
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND l.lesson_name LIKE ?");
            params.add("%" + searchName.trim() + "%");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND l.status = ?");
            params.add(status);
        }

        sql.append(" ORDER BY l.lesson_id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lessons.add(newLesson(rs));
                }
            }
        }
        return lessons;
    }

    public int countLessons(String searchName, Integer gradeId, Integer subjectId, Integer chapterId, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM Lesson l "
                + "JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "JOIN Subject s ON c.subject_id = s.subject_id "
                + "JOIN Grade g ON s.grade_id = g.grade_id WHERE l.deleted_date IS NULL"
        );
        List<Object> params = new ArrayList<>();

        if (gradeId != null) {
            sql.append(" AND g.grade_id = ?");
            params.add(gradeId);
        }
        if (subjectId != null) {
            sql.append(" AND s.subject_id = ?");
            params.add(subjectId);
        }
        if (chapterId != null) {
            sql.append(" AND c.chapter_id = ?");
            params.add(chapterId);
        }
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND l.lesson_name LIKE ?");
            params.add("%" + searchName.trim() + "%");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND l.status = ?");
            params.add(status);
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Lesson> getActiveLessonsBySubjectId(int subjectId) throws SQLException {
        List<Lesson> lessons = new ArrayList<>();
        String sql = "SELECT l.* FROM Lesson l "
                + "JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE c.subject_id = ? AND l.status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lessons.add(new Lesson(
                            rs.getInt("lesson_id"),
                            rs.getString("lesson_name"),
                            rs.getInt("chapter_id"),
                            rs.getString("content_text"),
                            rs.getString("file_url"),
                            rs.getString("status"),
                            rs.getTimestamp("inactive_date"),
                            rs.getString("image_url")
                    ));
                }
            }
        }
        return lessons;
    }
    
    
    // Thêm vào cuối file LessonDAO.java
public boolean isValidLessonId(int lessonId) throws SQLException {
    String sql = "SELECT COUNT(*) FROM Lesson WHERE lesson_id = ?";
    try (Connection conn = DBContext.getConnection(); 
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, lessonId);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
    }
    return false;
}

    public static void main(String[] args) throws SQLException {
        LessonDAO lessonDAO = new LessonDAO();
        ChapterDAO chapterDAO = new ChapterDAO();
        List<Lesson> lessons = new ArrayList<>();
        List<Chapter> chapters = chapterDAO.selectBySubjectId(6);
        for (Chapter chapter : chapters) {
            lessons.addAll(lessonDAO.selectByChapterId(chapter.getChapterId()));
        }
        System.out.println("List of lesson Detail:");
        for (Lesson l : lessons) {
            if (l.getContentText().isEmpty() || l.getContentText().equals(null)) {
                System.out.println(l.getContentText());
                System.out.println("------------======================");
            }
        }
    }
}
