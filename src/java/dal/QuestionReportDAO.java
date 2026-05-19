package dal;

import model.QuestionReport;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionReportDAO {
    private Connection conn = null;

    public QuestionReport getQuestionReportById(int reportId) throws SQLException {
        QuestionReport report = null;
        String sql = "SELECT report_id, question_id, user_id, report_content, report_date, status " +
                     "FROM QuestionReport WHERE report_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reportId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    report = new QuestionReport();
                    report.setReportId(rs.getInt("report_id"));
                    report.setQuestionId(rs.getInt("question_id"));
                    report.setUserId(rs.getInt("user_id"));
                    report.setReportContent(rs.getString("report_content"));
                    report.setReportDate(rs.getTimestamp("report_date"));
                    report.setStatus(rs.getString("status"));
                }
            }
        }
        return report;
    }

    public List<QuestionReport> getAllReports() throws SQLException {
        List<QuestionReport> reports = new ArrayList<>();
        String sql = "SELECT report_id, question_id, user_id, report_content, report_date, status FROM QuestionReport";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                QuestionReport report = new QuestionReport();
                report.setReportId(rs.getInt("report_id"));
                report.setQuestionId(rs.getInt("question_id"));
                report.setUserId(rs.getInt("user_id"));
                report.setReportContent(rs.getString("report_content"));
                report.setReportDate(rs.getTimestamp("report_date"));
                report.setStatus(rs.getString("status"));
                reports.add(report);
            }
        }
        return reports;
    }

    public String getQuestionContentById(int questionId) throws SQLException {
        String questionContent = null;
        String sql = "SELECT question_content FROM Question WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    questionContent = rs.getString("question_content");
                }
            }
        }
        return questionContent;
    }

    public String getQuestionStatusById(int questionId) throws SQLException {
        String questionStatus = null;
        String sql = "SELECT status FROM Question WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    questionStatus = rs.getString("status");
                }
            }
        }
        return questionStatus;
    }

    public boolean updateQuestionContent(int questionId, String newContent) throws SQLException {
        String sql = "UPDATE Question SET question_content = ? WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newContent);
            stmt.setInt(2, questionId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean updateQuestionStatus(int questionId, String status) throws SQLException {
        String sql = "UPDATE Question SET status = ? WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, questionId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean deleteQuestion(int questionId) throws SQLException {
        String sqlCheckQuestion = "SELECT COUNT(*) FROM Question WHERE question_id = ?";
        String sqlDeleteQuestionReport = "DELETE FROM QuestionReport WHERE question_id = ?";
        String sqlDeleteTestQuestionResult = "DELETE FROM TestQuestionResult WHERE test_question_id IN (SELECT test_question_id FROM TestQuestion WHERE question_id = ?)";
        String sqlDeleteTestQuestion = "DELETE FROM TestQuestion WHERE question_id = ?";
        String sqlDeleteQuestion = "UPDATE Question SET status = 'Deleted' WHERE question_id = ?"; // Changed to soft delete

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try (
                PreparedStatement stmtCheck = conn.prepareStatement(sqlCheckQuestion);
                PreparedStatement stmt0 = conn.prepareStatement(sqlDeleteQuestionReport);
                PreparedStatement stmt1 = conn.prepareStatement(sqlDeleteTestQuestionResult);
                PreparedStatement stmt2 = conn.prepareStatement(sqlDeleteTestQuestion);
                PreparedStatement stmt3 = conn.prepareStatement(sqlDeleteQuestion)
            ) {
                // Check if the question exists
                stmtCheck.setInt(1, questionId);
                try (ResultSet rs = stmtCheck.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) == 0) {
                        conn.rollback();
                        System.out.println("deleteQuestion: No question found for questionId=" + questionId);
                        return false;
                    }
                }

                // Delete QuestionReport records
                stmt0.setInt(1, questionId);
                int reportsDeleted = stmt0.executeUpdate();
                System.out.println("deleteQuestion: Deleted " + reportsDeleted + " QuestionReport records for questionId=" + questionId);

                // Delete TestQuestionResult records
                stmt1.setInt(1, questionId);
                int resultsDeleted = stmt1.executeUpdate();
                System.out.println("deleteQuestion: Deleted " + resultsDeleted + " TestQuestionResult records for questionId=" + questionId);

                // Delete TestQuestion records
                stmt2.setInt(1, questionId);
                int testQuestionsDeleted = stmt2.executeUpdate();
                System.out.println("deleteQuestion: Deleted " + testQuestionsDeleted + " TestQuestion records for questionId=" + questionId);

                // Soft delete the Question record
                stmt3.setInt(1, questionId);
                int rowsAffected = stmt3.executeUpdate();
                System.out.println("deleteQuestion: Soft deleted questionId=" + questionId + ", rows affected=" + rowsAffected);

                conn.commit();
                return rowsAffected > 0;
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Error in deleteQuestion for questionId=" + questionId + ": " + e.getMessage());
                throw e;
            }
        }
    }

    public boolean updateReportStatus(int reportId, String status) throws SQLException {
    String sql = "UPDATE QuestionReport SET status = ? WHERE report_id = ?";
    try (Connection conn = DBContext.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, status);
        stmt.setInt(2, reportId);
        int rowsAffected = stmt.executeUpdate();
        System.out.println("updateReportStatus: Updated " + rowsAffected + " rows for reportId=" + reportId + ", status=" + status);
        return rowsAffected > 0;
    }
}

    public void insertReport(QuestionReport report) throws SQLException {
        String sql = "INSERT INTO QuestionReport (question_id, user_id, report_content, report_date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, report.getQuestionId());
            stmt.setInt(2, report.getUserId());
            stmt.setString(3, report.getReportContent());
            stmt.setTimestamp(4, report.getReportDate());
            stmt.setString(5, report.getStatus());
            stmt.executeUpdate();
        }
    }

    public String[] getQuestionDetailsById(int questionId) throws SQLException {
        String[] questionDetails = new String[3];
        String sql = "SELECT question_content, answer, correct_answer FROM Question WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    questionDetails[0] = rs.getString("question_content");
                    questionDetails[1] = rs.getString("answer");
                    questionDetails[2] = rs.getString("correct_answer");
                }
            }
        }
        return questionDetails;
    }

    public boolean updateQuestionContent(int questionId, String newContent, String newAnswer, String newCorrectAnswer) throws SQLException {
        String sql = "UPDATE Question SET question_content = ?, answer = ?, correct_answer = ? WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newContent);
            stmt.setString(2, newAnswer);
            stmt.setString(3, newCorrectAnswer);
            stmt.setInt(4, questionId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    public List<QuestionReport> getReportsPaginated(int page, int pageSize) throws SQLException {
        List<QuestionReport> reports = new ArrayList<>();
        String sql = "SELECT report_id, question_id, user_id, report_content, report_date, status " +
                     "FROM QuestionReport ORDER BY report_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (page - 1) * pageSize);
            stmt.setInt(2, pageSize);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    QuestionReport report = new QuestionReport();
                    report.setReportId(rs.getInt("report_id"));
                    report.setQuestionId(rs.getInt("question_id"));
                    report.setUserId(rs.getInt("user_id"));
                    report.setReportContent(rs.getString("report_content"));
                    report.setReportDate(rs.getTimestamp("report_date"));
                    report.setStatus(rs.getString("status"));
                    reports.add(report);
                }
            }
        }
        return reports;
    }

    public int getTotalReports() throws SQLException {
        String sql = "SELECT COUNT(*) FROM QuestionReport";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}