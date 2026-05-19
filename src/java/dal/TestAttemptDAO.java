package dal;

import model.TestAttempt;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Lesson;
import model.Question;
import model.Test;
import model.TestQuestionResult;

public class TestAttemptDAO {
//    // Thêm một TestAttempt
//    public void addTestAttempt(TestAttempt attempt) throws SQLException {
//        String sql = "INSERT INTO TestAttempt (test_id, user_id, start_time, end_time, status, total_score) VALUES (?, ?, ?, ?, ?, ?)";
//        try (Connection conn = DBContext.getConnection();
//             PreparedStatement stmt = conn.prepareStatement(sql)) {
//            stmt.setInt(1, attempt.getTestId());
//            stmt.setInt(2, attempt.getUserId());
//            stmt.setTimestamp(3, attempt.getStartTime());
//            stmt.setTimestamp(4, attempt.getEndTime());
//            stmt.setString(5, attempt.getStatus());
//            stmt.setDouble(6, attempt.getTotalScore());
//            stmt.executeUpdate();
//        }
//    }

    // Lấy TestAttempt theo ID
    public TestAttempt getTestAttemptById(int attemptId) throws SQLException {
        String sql = "SELECT * FROM TestAttempt WHERE attempt_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                TestAttempt attempt = new TestAttempt();
                attempt.setAttemptId(rs.getInt("attempt_id"));
                attempt.setTestId(rs.getInt("test_id"));
                attempt.setUserId(rs.getInt("user_id"));
                attempt.setStartTime(rs.getTimestamp("start_time"));
                attempt.setEndTime(rs.getTimestamp("end_time"));
                attempt.setStatus(rs.getString("status"));
                attempt.setTotalScore(rs.getDouble("total_score"));
                return attempt;
            }
            return null;
        }
    }

    // Lấy tất cả TestAttempt của một user
    public List<TestAttempt> getTestAttemptsByUserId(int userId) throws SQLException {
        List<TestAttempt> attempts = new ArrayList<>();
        String sql = "SELECT * FROM TestAttempt WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                TestAttempt attempt = new TestAttempt();
                attempt.setAttemptId(rs.getInt("attempt_id"));
                attempt.setTestId(rs.getInt("test_id"));
                attempt.setUserId(rs.getInt("user_id"));
                attempt.setStartTime(rs.getTimestamp("start_time"));
                attempt.setEndTime(rs.getTimestamp("end_time"));
                attempt.setStatus(rs.getString("status"));
                attempt.setTotalScore(rs.getDouble("total_score"));
                attempts.add(attempt);
            }
        }
        return attempts;
    }

    // Cập nhật TestAttempt
    public void updateTestAttempt(TestAttempt attempt) throws SQLException {
        String sql = "UPDATE TestAttempt SET test_id = ?, user_id = ?, start_time = ?, end_time = ?, status = ?, total_score = ? WHERE attempt_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attempt.getTestId());
            stmt.setInt(2, attempt.getUserId());
            stmt.setTimestamp(3, attempt.getStartTime());
            stmt.setTimestamp(4, attempt.getEndTime());
            stmt.setString(5, attempt.getStatus());
            stmt.setDouble(6, attempt.getTotalScore());
            stmt.setInt(7, attempt.getAttemptId());
            stmt.executeUpdate();
        }
    }

    // Xóa TestAttempt
    public void deleteTestAttempt(int attemptId) throws SQLException {
        String sql = "DELETE FROM TestAttempt WHERE attempt_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            stmt.executeUpdate();
        }
    }
    
    
    // Thêm một TestAttempt và trả về attemptId
    public int addTestAttempt(TestAttempt attempt) throws SQLException {
        String sql = "INSERT INTO TestAttempt (test_id, user_id, start_time, end_time, status, total_score) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, attempt.getTestId());
            stmt.setInt(2, attempt.getUserId());
            stmt.setTimestamp(3, attempt.getStartTime());
            stmt.setTimestamp(4, attempt.getEndTime());
            stmt.setString(5, attempt.getStatus());
            stmt.setDouble(6, attempt.getTotalScore());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Không thể thêm lần làm bài");
    }
    
    
    
    // Get ongoing test attempt for a user and test
    public TestAttempt getOngoingAttempt(int userId, int testId) throws SQLException {
        String sql = "SELECT * FROM TestAttempt WHERE user_id = ? AND test_id = ? AND status = 'InProgress'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, testId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                TestAttempt attempt = new TestAttempt();
                attempt.setAttemptId(rs.getInt("attempt_id"));
                attempt.setTestId(rs.getInt("test_id"));
                attempt.setUserId(rs.getInt("user_id"));
                attempt.setStartTime(rs.getTimestamp("start_time"));
                attempt.setEndTime(rs.getTimestamp("end_time"));
                attempt.setStatus(rs.getString("status"));
                attempt.setTotalScore(rs.getDouble("total_score"));
                return attempt;
            }
            return null;
        }
    }
    
    
     // Kiểm tra và lấy ID của lần hoàn thành gần nhất
    public int getLatestCompletedAttemptId(int userId, int testId) throws SQLException {
        String sql = "SELECT TOP 1 attempt_id FROM TestAttempt WHERE user_id = ? AND test_id = ? AND status = 'Completed' ORDER BY end_time DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, testId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("attempt_id");
                }
            }
        } catch (SQLException e) {
           
            return -1;
        }
        return -1; // Không tìm thấy
    }
    
    
    public boolean hasCompletedQuiz(int userId, int testId) throws SQLException {
        String sql = "SELECT attempt_id FROM TestAttempt WHERE user_id = ? AND test_id = ? AND status = 'Completed'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, testId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // Return true if there is at least one completed attempt
            }
        }
    }
     public List<TestAttempt> getLearningStatsByUserId(int userId) {
    List<TestAttempt> stats = new ArrayList<>();
    String sql = "SELECT ta.attempt_id, ta.test_id, ta.user_id, ta.start_time, ta.end_time, ta.status, ta.total_score, " +
                 "tqr.testResultId, tqr.attempt_id, tqr.test_question_id, tqr.answer_text, tqr.is_correct, " +
                 "tqr.numberQues, tqr.correct, tqr.numberWrong, " +
                 "t.test_name, t.lesson_id, t.duration, t.status AS test_status, " +
                 "q.question_id, q.question_content, q.lesson_id AS q_lesson_id, q.status AS q_status, q.is_ai_generated, q.answer AS q_answer, q.correct_answer, " +
                 "l.lesson_name, l.chapter_id, l.content_text, l.file_url, l.status AS l_status, l.inactive_date " +
                 "FROM TestAttempt ta " +
                 "LEFT JOIN TestQuestionResult tqr ON ta.attempt_id = tqr.attempt_id " +
                 "LEFT JOIN Test t ON ta.test_id = t.test_id " +
                 "LEFT JOIN TestQuestion tq ON t.test_id = tq.test_id " +
                 "LEFT JOIN Question q ON tq.question_id = q.question_id " +
                 "LEFT JOIN Lesson l ON q.lesson_id = l.lesson_id " +
                 "WHERE ta.user_id = ? AND (ta.status = 'active' OR ta.status IS NULL) " +
                 "AND (t.status = 'active' OR t.status IS NULL) " +
                 "AND (q.status = 'active' OR q.status IS NULL) " +
                 "AND (l.status IN ('active', 'inactive') OR l.status IS NULL)";
    try (Connection conn = DBContext.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        TestAttempt currentAttempt = null;
        while (rs.next()) {
            int attemptId = rs.getInt("attempt_id");
            if (currentAttempt == null || currentAttempt.getAttemptId() != attemptId) {
                currentAttempt = new TestAttempt();
                currentAttempt.setAttemptId(attemptId);
                currentAttempt.setTestId(rs.getInt("test_id"));
                currentAttempt.setUserId(userId);
                currentAttempt.setStartTime(rs.getTimestamp("start_time"));
                currentAttempt.setEndTime(rs.getTimestamp("end_time"));
                currentAttempt.setStatus(rs.getString("status"));
                currentAttempt.setTotalScore(rs.getDouble("total_score"));
                currentAttempt.setTestQuestionResults(new ArrayList<>());
                Test test = new Test();
                test.setTestId(rs.getInt("test_id"));
                test.setTestName(rs.getString("test_name"));
                test.setLessonId(rs.getInt("lesson_id"));
                test.setDuration(rs.getInt("duration"));
                test.setStatus(rs.getString("test_status"));
                currentAttempt.setTest(test != null ? test : new Test());
                stats.add(currentAttempt);
            }
            TestQuestionResult tqr = new TestQuestionResult();
            tqr.setTestResultId(rs.getInt("testResultId"));
            tqr.setAttemptId(rs.getInt("attempt_id"));
            tqr.setTestQuestionId(rs.getInt("test_question_id"));
            tqr.setAnswerText(rs.getString("answer_text"));
            tqr.setIsCorrect(rs.getBoolean("is_correct")); // Đảm bảo ánh xạ đúng
            tqr.setNumberQues(rs.getInt("numberQues"));
            tqr.setCorrect(rs.getInt("correct"));
            tqr.setNumberWrong(rs.getInt("numberWrong"));

            Question question = new Question();
            question.setQuestionId(rs.getInt("question_id"));
            question.setQuestionContent(rs.getString("question_content"));
            question.setLessonId(rs.getInt("q_lesson_id"));
            question.setStatus(rs.getString("q_status"));
            question.setAiGenerated(rs.getBoolean("is_ai_generated"));
            question.setAnswer(rs.getString("q_answer"));
            question.setCorrectAnswer(rs.getString("correct_answer"));

            Lesson lesson = new Lesson();
            lesson.setLessonId(rs.getInt("q_lesson_id"));
            lesson.setLessonName(rs.getString("lesson_name"));
            lesson.setChapterId(rs.getInt("chapter_id"));
            lesson.setContentText(rs.getString("content_text"));
            lesson.setFileUrl(rs.getString("file_url"));
            lesson.setStatus(rs.getString("l_status"));
            lesson.setInactiveDate(rs.getTimestamp("inactive_date"));
            if (lesson.getLessonName() != null) {
                question.setLesson(lesson);
            }

            tqr.setQuestion(question);
            currentAttempt.getTestQuestionResults().add(tqr);
        }
    } catch (SQLException e) {
        System.err.println("Lỗi SQL trong getLearningStatsByUserId cho userId=" + userId + ": " + e.getMessage());
        e.printStackTrace();
    } catch (Exception e) {
        System.err.println("Lỗi khác trong getLearningStatsByUserId: " + e.getMessage());
        e.printStackTrace();
    }
    return stats;
}


   // Lấy danh sách TestAttempt với phân trang
public List<TestAttempt> getLearningStatsByUserIdWithPaging(int userId, int page, int pageSize) {
    List<TestAttempt> stats = new ArrayList<>();
    String sql = "SELECT ta.attempt_id, ta.test_id, ta.user_id, ta.start_time, ta.end_time, ta.status, ta.total_score, " +
                 "tqr.testResultId, tqr.attempt_id, tqr.test_question_id, tqr.answer_text, tqr.is_correct, " +
                 "tqr.numberQues, tqr.correct, tqr.numberWrong, " +
                 "t.test_name, t.lesson_id, t.duration, t.status AS test_status, " +
                 "q.question_id, q.question_content, q.lesson_id AS q_lesson_id, q.status AS q_status, q.is_ai_generated, q.answer AS q_answer, q.correct_answer, " +
                 "l.lesson_name, l.chapter_id, l.content_text, l.file_url, l.status AS l_status, l.inactive_date " +
                 "FROM TestAttempt ta " +
                 "LEFT JOIN TestQuestionResult tqr ON ta.attempt_id = tqr.attempt_id " +
                 "LEFT JOIN Test t ON ta.test_id = t.test_id " +
                 "LEFT JOIN TestQuestion tq ON t.test_id = tq.test_id " +
                 "LEFT JOIN Question q ON tq.question_id = q.question_id " +
                 "LEFT JOIN Lesson l ON q.lesson_id = l.lesson_id " +
                 "WHERE ta.user_id = ? AND (ta.status = 'active' OR ta.status IS NULL) " +
                 "AND (t.status = 'active' OR t.status IS NULL) " +
                 "AND (q.status = 'active' OR q.status IS NULL) " +
                 "AND (l.status IN ('active', 'inactive') OR l.status IS NULL) " +
                 "ORDER BY ta.attempt_id " +
                 "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

    try (Connection conn = DBContext.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, userId);
        ps.setInt(2, (page - 1) * pageSize);
        ps.setInt(3, pageSize);
        ResultSet rs = ps.executeQuery();
        TestAttempt currentAttempt = null;
        while (rs.next()) {
            int attemptId = rs.getInt("attempt_id");
            if (currentAttempt == null || currentAttempt.getAttemptId() != attemptId) {
                currentAttempt = new TestAttempt();
                currentAttempt.setAttemptId(attemptId);
                currentAttempt.setTestId(rs.getInt("test_id"));
                currentAttempt.setUserId(userId);
                currentAttempt.setStartTime(rs.getTimestamp("start_time"));
                currentAttempt.setEndTime(rs.getTimestamp("end_time"));
                currentAttempt.setStatus(rs.getString("status"));
                currentAttempt.setTotalScore(rs.getDouble("total_score"));
                currentAttempt.setTestQuestionResults(new ArrayList<>());
                Test test = new Test();
                test.setTestId(rs.getInt("test_id"));
                test.setTestName(rs.getString("test_name"));
                test.setLessonId(rs.getInt("lesson_id"));
                test.setDuration(rs.getInt("duration"));
                test.setStatus(rs.getString("test_status"));
                currentAttempt.setTest(test != null ? test : new Test());
                stats.add(currentAttempt);
            }
            TestQuestionResult tqr = new TestQuestionResult();
            tqr.setTestResultId(rs.getInt("testResultId"));
            tqr.setAttemptId(rs.getInt("attempt_id"));
            tqr.setTestQuestionId(rs.getInt("test_question_id"));
            tqr.setAnswerText(rs.getString("answer_text"));
            tqr.setIsCorrect(rs.getBoolean("is_correct"));
            tqr.setNumberQues(rs.getInt("numberQues"));
            tqr.setCorrect(rs.getInt("correct"));
            tqr.setNumberWrong(rs.getInt("numberWrong"));

            Question question = new Question();
            question.setQuestionId(rs.getInt("question_id"));
            question.setQuestionContent(rs.getString("question_content"));
            question.setLessonId(rs.getInt("q_lesson_id"));
            question.setStatus(rs.getString("q_status"));
            question.setAiGenerated(rs.getBoolean("is_ai_generated"));
            question.setAnswer(rs.getString("q_answer"));
            question.setCorrectAnswer(rs.getString("correct_answer"));

            Lesson lesson = new Lesson();
            lesson.setLessonId(rs.getInt("q_lesson_id"));
            lesson.setLessonName(rs.getString("lesson_name"));
            lesson.setChapterId(rs.getInt("chapter_id"));
            lesson.setContentText(rs.getString("content_text"));
            lesson.setFileUrl(rs.getString("file_url"));
            lesson.setStatus(rs.getString("l_status"));
            lesson.setInactiveDate(rs.getTimestamp("inactive_date"));
            if (lesson.getLessonName() != null) {
                question.setLesson(lesson);
            }

            tqr.setQuestion(question);
            currentAttempt.getTestQuestionResults().add(tqr);
        }
    } catch (SQLException e) {
        System.err.println("Lỗi SQL trong getLearningStatsByUserIdWithPaging: " + e.getMessage());
        e.printStackTrace();
    }
    return stats;
}

// Đếm tổng số TestAttempt
public int getTotalLearningStatsByUserId(int userId) {
    String sql = "SELECT COUNT(*) FROM TestAttempt ta " +
                 "WHERE ta.user_id = ? AND (ta.status = 'active' OR ta.status IS NULL)";
    try (Connection conn = DBContext.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1);
        }
    } catch (SQLException e) {
        System.err.println("Lỗi SQL trong getTotalLearningStatsByUserId: " + e.getMessage());
        e.printStackTrace();
    }
    return 0;
}
}

    
