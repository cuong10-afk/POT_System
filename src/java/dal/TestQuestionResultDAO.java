package dal;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestQuestionResultDAO {

    // Thêm một TestQuestionResult
    public void addTestQuestionResult(TestQuestionResult result) throws SQLException {
        String sql = "INSERT INTO TestQuestionResult (attempt_id, test_question_id, answer_text, is_correct, numberQues, correct, numberWrong) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, result.getAttemptId());
            stmt.setInt(2, result.getTestQuestionId());
            stmt.setString(3, result.getAnswerText());
            stmt.setBoolean(4, result.isCorrect());
            stmt.setInt(5, result.getNumberQues());
            stmt.setInt(6, result.getCorrect());
            stmt.setInt(7, result.getNumberWrong());
            stmt.executeUpdate();
        }
    }

    // Lấy TestQuestionResult theo ID
    public TestQuestionResult getTestQuestionResultById(int testResultId) throws SQLException {
        String sql = "SELECT * FROM TestQuestionResult WHERE testResultId = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testResultId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                TestQuestionResult result = new TestQuestionResult();
                result.setTestResultId(rs.getInt("testResultId"));
                result.setAttemptId(rs.getInt("attempt_id"));
                result.setTestQuestionId(rs.getInt("test_question_id"));
                result.setAnswerText(rs.getString("answer_text"));
                result.setIsCorrect(rs.getBoolean("is_correct"));
                result.setNumberQues(rs.getInt("numberQues"));
                result.setCorrect(rs.getInt("correct"));
                result.setNumberWrong(rs.getInt("numberWrong"));
                return result;
            }
            return null;
        }
    }

    // Lấy tất cả TestQuestionResult của một attempt
    public List<TestQuestionResult> getTestQuestionResultsByAttemptId(int attemptId) throws SQLException {
        List<TestQuestionResult> results = new ArrayList<>();
        String sql = "SELECT * FROM TestQuestionResult WHERE attempt_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                TestQuestionResult result = new TestQuestionResult();
                result.setTestResultId(rs.getInt("testResultId"));
                result.setAttemptId(rs.getInt("attempt_id"));
                result.setTestQuestionId(rs.getInt("test_question_id"));
                result.setAnswerText(rs.getString("answer_text"));
                result.setIsCorrect(rs.getBoolean("is_correct"));
                result.setNumberQues(rs.getInt("numberQues"));
                result.setCorrect(rs.getInt("correct"));
                result.setNumberWrong(rs.getInt("numberWrong"));
                results.add(result);
            }
        }
        return results;
    }

    // Cập nhật TestQuestionResult
    public void updateTestQuestionResult(TestQuestionResult result) throws SQLException {
        String sql = "UPDATE TestQuestionResult SET attempt_id = ?, test_question_id = ?, answer_text = ?, is_correct = ?, numberQues = ?, correct = ?, numberWrong = ? WHERE testResultId = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, result.getAttemptId());
            stmt.setInt(2, result.getTestQuestionId());
            stmt.setString(3, result.getAnswerText());
            stmt.setBoolean(4, result.isCorrect());
            stmt.setInt(5, result.getNumberQues());
            stmt.setInt(6, result.getCorrect());
            stmt.setInt(7, result.getNumberWrong());
            stmt.setInt(8, result.getTestResultId());
            stmt.executeUpdate();
        }
    }

    // Xóa TestQuestionResult
    public void deleteTestQuestionResult(int testResultId) throws SQLException {
        String sql = "DELETE FROM TestQuestionResult WHERE testResultId = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testResultId);
            stmt.executeUpdate();
        }
    }
}
