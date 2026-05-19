package dal;

import model.Test;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Question;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class TestDAO {

    public List<Test> selectAll() {
        List<Test> tests = new ArrayList<>();
        String sql = "SELECT * FROM Test";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Test test = new Test();
                test.setTestId(rs.getInt("test_id"));
                test.setTestName(rs.getString("test_name"));
                test.setLessonId(rs.getInt("lesson_id"));
                test.setDuration(rs.getInt("duration"));
                test.setStatus(rs.getString("status"));
                tests.add(test);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tests;
    }

    public List<Test> selectBySubjectId(int subjectId) {
        List<Test> tests = new ArrayList<>();
        String sql = "SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status "
                + "FROM Test t "
                + "JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE c.subject_id = ?";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    tests.add(test);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tests;
    }

    public Test getById(int testId) {
        String sql = "SELECT * FROM Test WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    return test;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void insert(Test test) throws SQLException {
        String sql = "INSERT INTO Test (test_name, lesson_id, duration, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, test.getTestName());
            stmt.setInt(2, test.getLessonId());
            stmt.setInt(3, test.getDuration());
            stmt.setString(4, test.getStatus());
            stmt.executeUpdate();
        }
    }

    public void update(Test test) throws SQLException {
        String sql = "UPDATE Test SET test_name = ?, lesson_id = ?, duration = ?, status = ? WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, test.getTestName());
            stmt.setInt(2, test.getLessonId());
            stmt.setInt(3, test.getDuration());
            stmt.setString(4, test.getStatus());
            stmt.setInt(5, test.getTestId());
            stmt.executeUpdate();
        }
    }

    public void delete(int testId) throws SQLException {
        String sql = "DELETE FROM Test WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testId);
            stmt.executeUpdate();
        }
    }

    // Lấy bài quiz của bài học nếu tồn tại
    public Test getQuizTestForLesson(int lessonId) throws SQLException {
        String sql = "SELECT * FROM Test WHERE lesson_id = ? AND types = 'Quiz lesson'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    return test;
                }
            }
        }
        return null;
    }

    // Tạo bài quiz mới cho bài học nếu chưa tồn tại
    public Test createQuizTestForLesson(int lessonId) throws SQLException {
        Test existing = getQuizTestForLesson(lessonId);
        if (existing != null) {
            return existing;
        }
        String testName = "Quiz for Lesson " + lessonId;
        int duration = 0; // Quiz không có thời gian cố định
        String status = "Active";
        String types = "Quiz lesson";
        String sql = "INSERT INTO Test (test_name, lesson_id, duration, status, types) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, testName);
            stmt.setInt(2, lessonId);
            stmt.setInt(3, duration);
            stmt.setString(4, status);
            stmt.setString(5, types);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int testId = rs.getInt(1);
                    Test test = new Test();
                    test.setTestId(testId);
                    test.setTestName(testName);
                    test.setLessonId(lessonId);
                    test.setDuration(duration);
                    test.setStatus(status);
                    test.setTypes(types);
                    return test;
                }
            }
        }
        throw new SQLException("Không thể tạo bài quiz cho lesson " + lessonId);
    }

    // Liên kết tất cả câu hỏi của bài học với bài quiz
    public void addQuestionsToTest(int testId, int lessonId) throws SQLException {
        QuestionDAO questionDAO = new QuestionDAO();
        List<Question> questions = questionDAO.selectByLessonId(lessonId);
        for (Question question : questions) {
            String checkSql = "SELECT COUNT(*) FROM TestQuestion WHERE test_id = ? AND question_id = ?";
            try (Connection conn = DBContext.getConnection(); PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, testId);
                checkStmt.setInt(2, question.getQuestionId());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        String insertSql = "INSERT INTO TestQuestion (test_id, question_id, status) VALUES (?, ?, 'Active')";
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setInt(1, testId);
                            insertStmt.setInt(2, question.getQuestionId());
                            insertStmt.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    // Phương thức mới được thêm
    public int getLatestTestId() throws SQLException {
        String sql = "SELECT MAX(test_id) FROM Test";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0; // Trả về 0 nếu không có bài kiểm tra nào
    }

    // New method to check if test name exists for a subject
    public boolean checkTestNameExists(String testName, int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Test t "
                + "JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE t.test_name = ? AND c.subject_id = ? AND t.status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, testName.trim());
            stmt.setInt(2, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // New method to check if test name exists for a subject
    public boolean isTestNameExistsForSubject(String testName, int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Test t "
                + "JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE c.subject_id = ? AND LOWER(t.test_name) = LOWER(?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setString(2, testName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Test> searchBySubjectIdAndName(int subjectId, String search, int offset, int pageSize) throws SQLException {
        List<Test> tests = new ArrayList<>();
        String sql = "SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = 'Test Subject' "
                + "ORDER BY t.test_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setInt(2, subjectId);
            stmt.setString(3, "%" + search + "%");
            stmt.setInt(4, offset);
            stmt.setInt(5, pageSize);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    test.setSubjectId(rs.getInt("subject_id"));
                    tests.add(test);
                }
            }
        }
        return tests;
    }

    public int countTestsBySubjectIdAndName(int subjectId, String search) throws SQLException {
        String sql = "SELECT COUNT(*) "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = 'Test Subject'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setInt(2, subjectId);
            stmt.setString(3, "%" + search + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Test> selectBySubjectIdWithPagination(int subjectId, int offset, int pageSize) throws SQLException {
        List<Test> tests = new ArrayList<>();
        String sql = "SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.types = 'Test Subject' "
                + "ORDER BY t.test_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setInt(2, subjectId); // Handle direct subject_id in Test table
            stmt.setInt(3, offset);
            stmt.setInt(4, pageSize);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    test.setSubjectId(rs.getInt("subject_id"));
                    tests.add(test);
                }
            }
        }
        return tests;
    }

    public int countTestsBySubjectId(int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.types = 'Test Subject'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setInt(2, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void insertForSubject(Test test) throws SQLException {
        String sql = "INSERT INTO Test (test_name, lesson_id, duration, status, types, subject_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, test.getTestName());
            if (test.getLessonId() == null) {
                stmt.setNull(2, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(2, test.getLessonId());
            }
            stmt.setInt(3, test.getDuration());
            stmt.setString(4, test.getStatus());
            stmt.setString(5, test.getTypes());
            stmt.setInt(6, test.getSubjectId());
            stmt.executeUpdate();
        }
    }

    public void updateForSubject(Test test) throws SQLException {
        String sql = "UPDATE Test SET test_name = ?, lesson_id = ?, duration = ?, status = ?, types = ?, subject_id = ? WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, test.getTestName());
            if (test.getLessonId() == null) {
                stmt.setNull(2, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(2, test.getLessonId());
            }
            stmt.setInt(3, test.getDuration());
            stmt.setString(4, test.getStatus());
            stmt.setString(5, test.getTypes());
            stmt.setInt(6, test.getSubjectId());
            stmt.setInt(7, test.getTestId());
            stmt.executeUpdate();
        }
    }

    public int insertForAi(Test test) throws SQLException {
        String sql = "INSERT INTO Test (test_name, subject_id, duration, status, types) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, test.getTestName());
            stmt.setInt(2, test.getSubjectId());
            stmt.setInt(3, test.getDuration());
            stmt.setString(4, test.getStatus());
            stmt.setString(5, test.getTypes());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Insert failed, no rows affected.");
            }
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    throw new SQLException("Insert failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Error inserting test: " + e.getMessage(), e);
        }
    }

    public Test getActiveQuizLessonByLessonId(int lessonId) throws SQLException {
        String sql = "SELECT * FROM Test WHERE lesson_id = ? AND types = 'Quiz lesson' AND status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    return test;
                }
            }
        }
        return null;
    }

    // Phương thức mới để hỗ trợ lọc theo subjectId, search, và type
    public List<Test> searchBySubjectIdNameAndType(int subjectId, String search, String type, int offset, int pageSize) throws SQLException {
        List<Test> tests = new ArrayList<>();
        String sql = "SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = ? "
                + "ORDER BY t.test_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setInt(2, subjectId);
            stmt.setString(3, "%" + search + "%");
            stmt.setString(4, type);
            stmt.setInt(5, offset);
            stmt.setInt(6, pageSize);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    test.setSubjectId(rs.getInt("subject_id"));
                    tests.add(test);
                }
            }
        }
        return tests;
    }

    // Phương thức mới để đếm số bài kiểm tra theo subjectId, search, và type
    public int countTestsBySubjectIdNameAndType(int subjectId, String search, String type) throws SQLException {
        String sql = "SELECT COUNT(*) "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setInt(2, subjectId);
            stmt.setString(3, "%" + search + "%");
            stmt.setString(4, type);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public Test getByIdSubject(int testId) {
        String sql = "SELECT * FROM Test WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    test.setSubjectId(rs.getInt("subject_id")); // Thêm gán subject_id
                    return test;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Phương thức mới: Lấy danh sách bài kiểm tra với bộ lọc trạng thái hoàn thành
    public List<Test> searchBySubjectIdNameTypeAndCompletion(int subjectId, String search, String type, String filter, int userId, int offset, int pageSize) throws SQLException {
        List<Test> tests = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = ?"
        );

        if ("completed".equals(filter)) {
            sql.append(" AND EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        } else if ("not_taken".equals(filter)) {
            sql.append(" AND NOT EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        }

        sql.append(" ORDER BY t.test_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            stmt.setInt(paramIndex++, subjectId);
            stmt.setInt(paramIndex++, subjectId);
            stmt.setString(paramIndex++, "%" + search + "%");
            stmt.setString(paramIndex++, type);
            if ("completed".equals(filter) || "not_taken".equals(filter)) {
                stmt.setInt(paramIndex++, userId);
            }
            stmt.setInt(paramIndex++, offset);
            stmt.setInt(paramIndex++, pageSize);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    test.setSubjectId(rs.getInt("subject_id"));
                    tests.add(test);
                }
            }
        }
        return tests;
    }

    // Phương thức mới: Đếm số bài kiểm tra với bộ lọc trạng thái hoàn thành
    public int countTestsBySubjectIdNameTypeAndCompletion(int subjectId, String search, String type, String filter, int userId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = ?"
        );

        if ("completed".equals(filter)) {
            sql.append(" AND EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        } else if ("not_taken".equals(filter)) {
            sql.append(" AND NOT EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            stmt.setInt(paramIndex++, subjectId);
            stmt.setInt(paramIndex++, subjectId);
            stmt.setString(paramIndex++, "%" + search + "%");
            stmt.setString(paramIndex++, type);
            if ("completed".equals(filter) || "not_taken".equals(filter)) {
                stmt.setInt(paramIndex++, userId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Map<String, Object>> getTestQuestionResultsWithQuestionsByAttemptId(int attemptId) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT tqr.*, q.question_content, q.correct_answer "
                + "FROM TestQuestionResult tqr "
                + "JOIN TestQuestion tq ON tqr.test_question_id = tq.test_question_id "
                + "JOIN Question q ON tq.question_id = q.question_id "
                + "WHERE tqr.attempt_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("testResultId", rs.getInt("testResultId"));
                map.put("attemptId", rs.getInt("attempt_id"));
                map.put("testQuestionId", rs.getInt("test_question_id"));
                map.put("answerText", rs.getString("answer_text"));
                map.put("isCorrect", rs.getBoolean("is_correct"));
                map.put("questionContent", rs.getString("question_content"));
                map.put("correctAnswer", rs.getString("correct_answer"));
                results.add(map);
            }
        }
        return results;
    }

    // Phương thức mới để kiểm tra tên bài kiểm tra
    public boolean checkTestNameForSubject(String testName, int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (t.subject_id = ? OR c.subject_id = ?) AND LOWER(t.test_name) = LOWER(?) AND t.status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setInt(2, subjectId);
            stmt.setString(3, testName.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // New method: search for active Test Subject tests
    public List<Test> searchActiveTestSubjectsBySubjectIdNameTypeAndCompletion(int subjectId, String search, String type, String filter, int userId, int offset, int pageSize) throws SQLException {
        List<Test> tests = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT t.test_id, t.test_name, t.lesson_id, t.duration, t.status, t.types, t.subject_id "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = 'Test Subject' AND t.status = 'Active'"
        );
        if ("completed".equals(filter)) {
            sql.append(" AND EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        } else if ("not_taken".equals(filter)) {
            sql.append(" AND NOT EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        }
        sql.append(" ORDER BY t.test_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            stmt.setInt(paramIndex++, subjectId);
            stmt.setInt(paramIndex++, subjectId);
            stmt.setString(paramIndex++, "%" + search + "%");
            if ("completed".equals(filter) || "not_taken".equals(filter)) {
                stmt.setInt(paramIndex++, userId);
            }
            stmt.setInt(paramIndex++, offset);
            stmt.setInt(paramIndex++, pageSize);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    test.setSubjectId(rs.getInt("subject_id"));
                    tests.add(test);
                }
            }
        }
        return tests;
    }

    // New method: count active Test Subject tests
    public int countActiveTestSubjectsBySubjectIdNameTypeAndCompletion(int subjectId, String search, String type, String filter, int userId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) "
                + "FROM Test t "
                + "LEFT JOIN Lesson l ON t.lesson_id = l.lesson_id "
                + "LEFT JOIN Chapter c ON l.chapter_id = c.chapter_id "
                + "WHERE (c.subject_id = ? OR t.subject_id = ?) AND t.test_name LIKE ? AND t.types = 'Test Subject' AND t.status = 'Active'"
        );
        if ("completed".equals(filter)) {
            sql.append(" AND EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        } else if ("not_taken".equals(filter)) {
            sql.append(" AND NOT EXISTS (SELECT 1 FROM TestAttempt ta WHERE ta.test_id = t.test_id AND ta.user_id = ? AND ta.status = 'Completed')");
        }
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            stmt.setInt(paramIndex++, subjectId);
            stmt.setInt(paramIndex++, subjectId);
            stmt.setString(paramIndex++, "%" + search + "%");
            if ("completed".equals(filter) || "not_taken".equals(filter)) {
                stmt.setInt(paramIndex++, userId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Phương thức mới: Lọc bài kiểm tra theo tên, trạng thái, và type = 'Test Subject' với phân trang
    public List<Test> selectAllFiltered(String searchName, String status, int page, int pageSize) throws SQLException {
        List<Test> tests = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Test WHERE types = 'Test Subject'");
        if (!searchName.isEmpty()) {
            sql.append(" AND test_name LIKE ?");
        }
        if (!status.isEmpty()) {
            sql.append(" AND status = ?");
        }
        sql.append(" ORDER BY test_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!status.isEmpty()) {
                stmt.setString(paramIndex++, status);
            }
            stmt.setInt(paramIndex++, (page - 1) * pageSize);
            stmt.setInt(paramIndex++, pageSize);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    test.setLessonId(rs.getInt("lesson_id"));
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    test.setTypes(rs.getString("types"));
                    test.setSubjectId(rs.getInt("subject_id"));
                    tests.add(test);
                }
            }
        }
        return tests;
    }

    // Phương thức mới: Đếm tổng số bài kiểm tra phù hợp với bộ lọc và type = 'Test Subject'
    public int countFilteredTests(String searchName, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Test WHERE types = 'Test Subject'");
        if (!searchName.isEmpty()) {
            sql.append(" AND test_name LIKE ?");
        }
        if (!status.isEmpty()) {
            sql.append(" AND status = ?");
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchName + "%");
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

    public void updateApr(Test test) throws SQLException {
        String sql = "UPDATE Test SET test_name = ?, lesson_id = ?, duration = ?, status = ? WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, test.getTestName());
            if (test.getLessonId() == null) {
                stmt.setNull(2, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(2, test.getLessonId());
            }
            stmt.setInt(3, test.getDuration());
            stmt.setString(4, test.getStatus());
            stmt.setInt(5, test.getTestId());
            stmt.executeUpdate();
        }
    }

// Thêm vào cuối file TestDAO.java
    public Test getByIdWithNullCheck(int testId) {
        String sql = "SELECT * FROM Test WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Test test = new Test();
                    test.setTestId(rs.getInt("test_id"));
                    test.setTestName(rs.getString("test_name"));
                    // Kiểm tra NULL cho lesson_id
                    int lessonId = rs.getInt("lesson_id");
                    test.setLessonId(rs.wasNull() ? null : lessonId);
                    test.setDuration(rs.getInt("duration"));
                    test.setStatus(rs.getString("status"));
                    return test;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Thay thế phương thức updateWithDynamicSubject trong TestDAO.java
    public void updateWithDynamicSubject(Test test) throws SQLException {
        String sql = "UPDATE Test SET test_name = ?, lesson_id = ?, duration = ?, status = ?, types = ?, subject_id = ? WHERE test_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, test.getTestName());
            if (test.getLessonId() != null) {
                stmt.setInt(2, test.getLessonId());
            } else {
                stmt.setNull(2, java.sql.Types.INTEGER);
            }
            stmt.setInt(3, test.getDuration());
            stmt.setString(4, test.getStatus());
            stmt.setString(5, test.getTypes() != null ? test.getTypes() : ""); // Xử lý NULL cho types

            // Lấy subject_id hiện tại từ cơ sở dữ liệu nếu test.getSubjectId() không hợp lệ
            int subjectId = test.getSubjectId();
            if (subjectId <= 0) {
                // Lấy subject_id hiện tại của bài test từ cơ sở dữ liệu
                String currentSubjectSql = "SELECT subject_id FROM Test WHERE test_id = ?";
                try (PreparedStatement currentStmt = conn.prepareStatement(currentSubjectSql)) {
                    currentStmt.setInt(1, test.getTestId());
                    try (ResultSet rs = currentStmt.executeQuery()) {
                        if (rs.next()) {
                            subjectId = rs.getInt("subject_id");
                            if (rs.wasNull() || subjectId <= 0) {
                                // Nếu không có subject_id hợp lệ, lấy subject_id mặc định
                                String defaultSql = "SELECT MIN(subject_id) FROM Subject WHERE subject_id > 0";
                                try (PreparedStatement defaultStmt = conn.prepareStatement(defaultSql); ResultSet defaultRs = defaultStmt.executeQuery()) {
                                    if (defaultRs.next()) {
                                        subjectId = defaultRs.getInt(1);
                                        if (defaultRs.wasNull()) {
                                            throw new SQLException("Không tìm thấy subject_id hợp lệ trong bảng Subject.");
                                        }
                                    } else {
                                        throw new SQLException("Bảng Subject trống, không thể xác định subject_id mặc định.");
                                    }
                                }
                            }
                        } else {
                            throw new SQLException("Không tìm thấy bài kiểm tra với test_id: " + test.getTestId());
                        }
                    }
                }
            }
            stmt.setInt(6, subjectId);
            stmt.setInt(7, test.getTestId()); // Gán test_id cho điều kiện WHERE
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Không thể cập nhật bài kiểm tra với test_id: " + test.getTestId());
            }
        }
    }
    
    
    public boolean isTestNameExistsForSubjectExcludingId(String testName, int subjectId, int excludeTestId) throws SQLException {
    String sql = "SELECT COUNT(*) FROM Test WHERE subject_id = ? AND LOWER(test_name) = LOWER(?) AND test_id != ? AND status = 'Active'";
    try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, subjectId);
        stmt.setString(2, testName.trim());
        stmt.setInt(3, excludeTestId);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
    }
    return false;
}

    public static void main(String[] args) {
        TestDAO testDAO = new TestDAO();
        List<Test> tests = testDAO.selectAll();
        System.out.println("List of Tests:");
        for (Test test : tests) {
            System.out.println(test);
        }
    }

}
