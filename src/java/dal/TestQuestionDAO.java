package dal;

import dal.DBContext;
import static dal.DBContext.getConnection;
import model.TestQuestion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TestQuestionDAO {

    // Retrieve all TestQuestion records
    public List<TestQuestion> selectAll() throws SQLException {
        List<TestQuestion> testQuestions = new ArrayList<>();
        String sql = "SELECT * FROM TestQuestion";

        Connection conn = DBContext.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            TestQuestion testQuestion = new TestQuestion();
            testQuestion.setTestQuestionId(rs.getInt("test_question_id"));
            testQuestion.setTestId(rs.getInt("test_id"));
            testQuestion.setQuestionId(rs.getInt("question_id"));
            testQuestions.add(testQuestion);
        }

        return testQuestions;
    }

    // Retrieve a single TestQuestion by its test_question_id
    public TestQuestion getById(int testQuestionId) throws SQLException {
        String sql = "SELECT * FROM TestQuestion WHERE test_question_id = ?";

        Connection conn = DBContext.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, testQuestionId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            TestQuestion testQuestion = new TestQuestion();
            testQuestion.setTestQuestionId(rs.getInt("test_question_id"));
            testQuestion.setTestId(rs.getInt("test_id"));
            testQuestion.setQuestionId(rs.getInt("question_id"));
            return testQuestion;
        }

        return null;
    }

    // Retrieve all TestQuestion records for a specific test_id
    public List<TestQuestion> getByTestId(int testId) throws SQLException {
        List<TestQuestion> testQuestions = new ArrayList<>();
        String sql = "SELECT * FROM TestQuestion WHERE test_id = ?";

        Connection conn = DBContext.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, testId);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            TestQuestion testQuestion = new TestQuestion();
            testQuestion.setTestQuestionId(rs.getInt("test_question_id"));
            testQuestion.setTestId(rs.getInt("test_id"));
            testQuestion.setQuestionId(rs.getInt("question_id"));
            testQuestions.add(testQuestion);
        }

        return testQuestions;
    }

    // Insert a new TestQuestion record
    public void insert(TestQuestion testQuestion) throws SQLException {
        String sql = "INSERT INTO TestQuestion (test_id, question_id, status) VALUES (?, ?, ?)";
        Connection conn = DBContext.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, testQuestion.getTestId());
        stmt.setInt(2, testQuestion.getQuestionId());
        stmt.setString(3, "Active"); // Default status
        stmt.executeUpdate();
    }

    // Delete a TestQuestion record by test_question_id
    public void delete(int testQuestionId) throws SQLException {
        String sql = "DELETE FROM TestQuestion WHERE test_question_id = ?";
        Connection conn = DBContext.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, testQuestionId);
        stmt.executeUpdate();
    }
    
    
     // Get test_question_id for a specific test_id and question_id
    public int getTestQuestionId(int testId, int questionId) throws SQLException {
        String sql = "SELECT test_question_id FROM TestQuestion WHERE test_id = ? AND question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testId);
            stmt.setInt(2, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("test_question_id");
                }
            }
        }
        return -1; // Return -1 if not found
    }
    
    
     // Insert a TestQuestionResult record
    public void insertTestQuestionResult(int attemptId, int testQuestionId, String answerText, boolean isCorrect) throws SQLException {
        String sql = "INSERT INTO TestQuestionResult (attempt_id, test_question_id, answer_text, is_correct) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            stmt.setInt(2, testQuestionId);
            stmt.setString(3, answerText);
            stmt.setBoolean(4, isCorrect);
            stmt.executeUpdate();
        }
    }

    // Main method for testing
    public static void main(String[] args) {
        TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
        try {
            // Test selectAll
            System.out.println("List of Test Questions:");
            List<TestQuestion> testQuestions = testQuestionDAO.selectAll();
            for (TestQuestion tq : testQuestions) {
                System.out.println(tq);
            }

            // Test getById
            System.out.println("\nTest Question with ID 1:");
            TestQuestion tq = testQuestionDAO.getById(1);
            System.out.println(tq != null ? tq : "Not found");

            // Test getByTestId
            System.out.println("\nTestQuestions for Test ID 1:");
            List<TestQuestion> tqList = testQuestionDAO.getByTestId(1);
            for (TestQuestion t : tqList) {
                System.out.println(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public boolean isQuestionInTest(int testId, int questionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM TestQuestion WHERE test_id = ? AND question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, testId);
            stmt.setInt(2, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    
    // Phương thức mới: Xóa các bản ghi liên quan trong TestQuestionResult trước khi xóa TestQuestion
    public void deleteWithRelatedResults(int testQuestionId) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction

            // Xóa các bản ghi trong TestQuestionResult trước
            String deleteResultSql = "DELETE FROM TestQuestionResult WHERE test_question_id = ?";
            try (PreparedStatement pstmtResult = conn.prepareStatement(deleteResultSql)) {
                pstmtResult.setInt(1, testQuestionId);
                pstmtResult.executeUpdate();
            }

            // Xóa bản ghi trong TestQuestion
            String deleteQuestionSql = "DELETE FROM TestQuestion WHERE test_question_id = ?";
            try (PreparedStatement pstmtQuestion = conn.prepareStatement(deleteQuestionSql)) {
                pstmtQuestion.setInt(1, testQuestionId);
                pstmtQuestion.executeUpdate();
            }

            conn.commit(); // Commit transaction
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback nếu có lỗi
                } catch (SQLException rollbackEx) {
                    
                }
            }

            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true); // Khôi phục auto-commit
                conn.close();
            }
        }
    }
}
