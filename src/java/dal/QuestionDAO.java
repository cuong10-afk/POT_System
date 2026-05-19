package dal;

import model.Question;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

public class QuestionDAO {

    // Lấy tất cả câu hỏi
    public List<Question> selectAll() {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM Question WHERE status = 'active' ORDER BY question_id";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Question question = new Question();
                question.setQuestionId(rs.getInt("question_id"));
                question.setQuestionContent(rs.getString("question_content"));
                question.setLessonId(rs.getInt("lesson_id"));
                question.setStatus(rs.getString("status"));
                question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                question.setAnswer(rs.getString("answer"));
                question.setCorrectAnswer(rs.getString("correct_answer"));
                questions.add(question);
            }
            System.out.println("selectAll: Fetched " + questions.size() + " questions");
        } catch (SQLException e) {
            System.err.println("Error in selectAll: " + e.getMessage());
            e.printStackTrace();
        }
        return questions;
    }

public List<Question> selectPersonalizedQuestions(int userId, int lessonId) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM Question WHERE userID = ? AND status = 'active' AND lesson_id = ?  ORDER BY question_id";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, lessonId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    question.setUserID(rs.getInt("userID"));
                    question.setLevel(rs.getString("level"));
                    questions.add(question);
                }
                System.out.println("selectByUserId: Fetched " + questions.size() + " questions for userId=" + userId);
            }
        } catch (SQLException e) {
            System.err.println("Error in selectByUserId for userId=" + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return questions;
    }

    // Lấy câu hỏi theo Lesson ID
    public List<Question> selectByLessonId(int lessonId) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM Question \n"
                + "WHERE lesson_id = ? AND status = 'active' AND userID IS NULL \n"
                + "ORDER BY question_id;";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    questions.add(question);
                }
                System.out.println("selectByLessonId: Fetched " + questions.size() + " questions for lessonId=" + lessonId);
            }
        } catch (SQLException e) {
            System.err.println("Error in selectByLessonId for lessonId=" + lessonId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return questions;
    }

    // Đếm tổng số câu hỏi
    public int getTotalQuestions(int lessonId) {
        String sql = lessonId > 0
                ? "SELECT COUNT(*) FROM Question WHERE lesson_id = ? AND status = 'active'"
                : "SELECT COUNT(*) FROM Question WHERE status = 'active'";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (lessonId > 0) {
                stmt.setInt(1, lessonId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt(1);
                    System.out.println("getTotalQuestions: lessonId=" + lessonId + ", total=" + total);
                    return total;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in getTotalQuestions for lessonId=" + lessonId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // Kiểm tra lessonId hợp lệ
    public boolean isValidLessonId(int lessonId) {
        String sql = "SELECT COUNT(*) FROM Lesson WHERE lesson_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    boolean isValid = rs.getInt(1) > 0;
                    System.out.println("isValidLessonId: lessonId=" + lessonId + ", valid=" + isValid);
                    return isValid;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in isValidLessonId for lessonId=" + lessonId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Thêm câu hỏi mới
    public boolean addQuestion(Question question) {
        String sql = "INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, question.getQuestionContent());
            stmt.setInt(2, question.getLessonId());
            stmt.setString(3, question.getStatus());
            stmt.setBoolean(4, question.isAiGenerated());
            stmt.setString(5, question.getAnswer());
            stmt.setString(6, question.getCorrectAnswer());
            int rowsAffected = stmt.executeUpdate();
            System.out.println("addQuestion: Rows affected=" + rowsAffected + " for questionId=" + question.getQuestionId());
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error in addQuestion: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

     // Cập nhật câu hỏi
    public boolean updateQuestion(Question question) {
        String sql = "UPDATE Question SET question_content = ?, lesson_id = ?, status = ?, is_ai_generated = ?, answer = ?, correct_answer = ?, level = ? WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, question.getQuestionContent());
            stmt.setInt(2, question.getLessonId());
            stmt.setString(3, question.getStatus());
            stmt.setBoolean(4, question.isAiGenerated());
            stmt.setString(5, question.getAnswer());
            stmt.setString(6, question.getCorrectAnswer());
            stmt.setString(7, question.getLevel()); // Thêm cột level
            stmt.setInt(8, question.getQuestionId());
            int rowsAffected = stmt.executeUpdate();
            System.out.println("updateQuestion: Rows affected=" + rowsAffected + " for questionId=" + question.getQuestionId() + ", new level=" + question.getLevel());
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error in updateQuestion for questionId=" + question.getQuestionId() + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Lấy câu hỏi theo ID
    public Question getQuestionById(int questionId) {
        String sql = "SELECT * FROM Question WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    question.setLevel(rs.getString("level"));
                    System.out.println("getQuestionById: Found questionId=" + questionId);
                    return question;
                } else {
                    System.out.println("getQuestionById: No question found for questionId=" + questionId);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in getQuestionById for questionId=" + questionId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Lấy danh sách câu hỏi theo trang (Sửa cho SQL Server)
    public List<Question> selectByPage(int lessonId, int page, int pageSize) {
        List<Question> questions = new ArrayList<>();
        String sql = lessonId > 0
                ? "SELECT * FROM Question WHERE lesson_id = ? AND status = 'active' ORDER BY question_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY"
                : "SELECT * FROM Question WHERE status = 'active' ORDER BY question_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int offset = (page - 1) * pageSize;
            if (offset < 0) {
                offset = 0; // Đảm bảo offset không âm
            }
            System.out.println("selectByPage: lessonId=" + lessonId + ", page=" + page + ", pageSize=" + pageSize + ", offset=" + offset);

            if (lessonId > 0) {
                stmt.setInt(1, lessonId);
                stmt.setInt(2, offset);
                stmt.setInt(3, pageSize);
            } else {
                stmt.setInt(1, offset);
                stmt.setInt(2, pageSize);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    questions.add(question);
                }
                System.out.println("selectByPage: Fetched " + questions.size() + " questions for lessonId=" + lessonId + ", page=" + page);
            }
        } catch (SQLException e) {
            System.err.println("Error in selectByPage for lessonId=" + lessonId + ", page=" + page + ": " + e.getMessage());
            e.printStackTrace();
        }
        return questions;
    }

    // Tính tổng số trang
    public int getTotalPages(int lessonId, int pageSize) {
        if (pageSize <= 0) {
            System.err.println("Invalid pageSize: " + pageSize);
            return 1; // Trả về 1 nếu pageSize không hợp lệ
        }
        int totalQuestions = getTotalQuestions(lessonId);
        int totalPages = (totalQuestions > 0) ? (int) Math.ceil((double) totalQuestions / pageSize) : 1;
        System.out.println("getTotalPages: lessonId=" + lessonId + ", pageSize=" + pageSize + ", totalPages=" + totalPages);
        return totalPages;
    }

    // Phương thức main để kiểm tra
    public static void main(String[] args) {
        QuestionDAO questionDAO = new QuestionDAO();
        // Kiểm tra selectAll
        List<Question> questions = questionDAO.selectAll();
        System.out.println("Total questions from selectAll: " + questions.size());

        // Kiểm tra selectByPage
        int lessonId = 0; // Thử với lessonId = 0 (tất cả câu hỏi)
        int page = 1;
        int pageSize = 10;
        questions = questionDAO.selectByPage(lessonId, page, pageSize);
        System.out.println("Total questions from selectByPage (lessonId=" + lessonId + ", page=" + page + "): " + questions.size());

        // Kiểm tra getTotalPages
        int totalPages = questionDAO.getTotalPages(lessonId, pageSize);
        System.out.println("Total pages for lessonId=" + lessonId + ": " + totalPages);
    }

    public boolean isLinkedToLesson(int questionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Question WHERE question_id = ? AND lesson_id IS NOT NULL";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Thêm phương thức updateLessonId
    public void updateLessonId(int questionId, int lessonId) throws SQLException {
        String sql = "UPDATE Question SET lesson_id = ? WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lessonId);
            stmt.setInt(2, questionId);
            stmt.executeUpdate();
        }
    }

    public boolean isQuestionContentExists(String questionContent) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Question WHERE LOWER(CAST(question_content AS NVARCHAR(MAX))) = LOWER(?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, questionContent);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public void insert(Question question) throws SQLException {
        String sql = "INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer, level) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, question.getQuestionContent());
            // Xử lý lesson_id, dùng 0 để biểu thị NULL
            if (question.getLessonId() == 0) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, question.getLessonId());
            }
            ps.setString(3, question.getStatus());
            ps.setBoolean(4, question.isAiGenerated());
            ps.setString(5, question.getAnswer());
            ps.setString(6, question.getCorrectAnswer());
            ps.setString(7, question.getLevel());
            ps.executeUpdate();
        }
    }

    // Xóa lesson_id (set về NULL) cho câu hỏi
    public void clearLessonId(int questionId) throws SQLException {
        String sql = "UPDATE Question SET lesson_id = NULL WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            stmt.executeUpdate();
            System.out.println("clearLessonId: Cleared lessonId for questionId=" + questionId);
        }
    }

    public List<Question> searchByLessonIdsAndTerm(List<Integer> lessonIds, String searchTerm) throws SQLException {
        List<Question> questions = new ArrayList<>();
        if (lessonIds == null || lessonIds.isEmpty()) {
            return questions;
        }

        String sql = "SELECT * FROM Question WHERE lesson_id IN ("
                + String.join(",", java.util.Collections.nCopies(lessonIds.size(), "?"))
                + ") AND status = 'active'";
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql += " AND question_content LIKE ?";
        }
        sql += " ORDER BY question_id";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < lessonIds.size(); i++) {
                stmt.setInt(i + 1, lessonIds.get(i));
            }
            if (searchTerm != null && !searchTerm.isEmpty()) {
                stmt.setString(lessonIds.size() + 1, "%" + searchTerm + "%");
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    questions.add(question);
                }
            }
        }
        return questions;
    }

    // New method to search questions by lesson IDs, search term, and level
    public List<Question> searchByLessonIdsAndTermWithLevel(List<Integer> lessonIds, String searchTerm, String level) throws SQLException {
        List<Question> questions = new ArrayList<>();
        if (lessonIds == null || lessonIds.isEmpty()) {
            return questions;
        }

        String sql = "SELECT * FROM Question WHERE lesson_id IN ("
                + String.join(",", java.util.Collections.nCopies(lessonIds.size(), "?"))
                + ") AND status = 'active'";
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql += " AND question_content LIKE ?";
        }
        if (level != null && !level.isEmpty()) {
            sql += " AND level = ?";
        }
        sql += " ORDER BY question_id";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            for (int i = 0; i < lessonIds.size(); i++) {
                stmt.setInt(paramIndex++, lessonIds.get(i));
            }
            if (searchTerm != null && !searchTerm.isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchTerm + "%");
            }
            if (level != null && !level.isEmpty()) {
                stmt.setString(paramIndex++, level);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    questions.add(question);
                }
            }
        }
        return questions;
    }

    public int insertForAi(Question question) throws SQLException {
        String sql = "INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer, level) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, question.getQuestionContent());
            stmt.setInt(2, question.getLessonId());
            stmt.setString(3, question.getStatus());
            stmt.setBoolean(4, question.isAiGenerated());
            stmt.setString(5, question.getAnswer());
            stmt.setString(6, question.getCorrectAnswer());
            stmt.setString(7, question.getLevel());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Chèn câu hỏi thất bại, không có hàng nào được ảnh hưởng.");
            }

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1); // Trả về ID của câu hỏi vừa chèn
                } else {
                    throw new SQLException("Chèn thành công nhưng không lấy được ID.");
                }
            }
        }
    }

    public void insertAI(Question question) throws SQLException {
        String sql = "INSERT INTO Question (question_content, lesson_id, status, is_ai_generated, answer, correct_answer, userID, level) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, question.getQuestionContent());
            if (question.getLessonId() == 0) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, question.getLessonId());
            }
            ps.setString(3, question.getStatus());
            ps.setBoolean(4, question.isAiGenerated());
            ps.setString(5, question.getAnswer());
            ps.setString(6, question.getCorrectAnswer());
            if (question.getUserID() == 0) {
                ps.setNull(7, java.sql.Types.INTEGER);
            } else {
                ps.setInt(7, question.getUserID());
            }
            ps.setString(8, question.getLevel());
            ps.executeUpdate();
        }
    }
    // Lấy câu hỏi theo Lesson ID và Status với phân trang
    public List<Question> selectByLessonIdAndStatus(Integer lessonId, String status, int page, int pageSize) throws SQLException {
        List<Question> questions = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Question WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (lessonId != null && lessonId > 0) {
            sql.append(" AND lesson_id = ?");
            params.add(lessonId);
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        } else {
            sql.append(" AND status != 'Deleted'");
        }
        sql.append(" ORDER BY question_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            for (Object param : params) {
                stmt.setObject(paramIndex++, param);
            }
            int offset = (page - 1) * pageSize;
            if (offset < 0) offset = 0;
            stmt.setInt(paramIndex++, offset);
            stmt.setInt(paramIndex, pageSize);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    question.setUserID(rs.getInt("userID"));
                    question.setLevel(rs.getString("level"));
                    questions.add(question);
                }
                System.out.println("selectByLessonIdAndStatus: Fetched " + questions.size() + " questions for lessonId=" + lessonId + ", status=" + status + ", page=" + page);
            }
        }
        return questions;
    }
     // Đếm tổng số câu hỏi theo Lesson ID và Status
    public int getTotalPagesForLessonIdAndStatus(Integer lessonId, String status, int pageSize) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Question WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (lessonId != null && lessonId > 0) {
            sql.append(" AND lesson_id = ?");
            params.add(lessonId);
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        } else {
            sql.append(" AND status != 'Deleted'");
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            for (Object param : params) {
                stmt.setObject(paramIndex++, param);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int totalQuestions = rs.getInt(1);
                    int totalPages = (totalQuestions > 0) ? (int) Math.ceil((double) totalQuestions / pageSize) : 1;
                    System.out.println("getTotalPagesForLessonIdAndStatus: lessonId=" + lessonId + ", status=" + status + ", totalPages=" + totalPages);
                    return totalPages;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in getTotalPagesForLessonIdAndStatus for lessonId=" + lessonId + ", status=" + status + ": " + e.getMessage());
            e.printStackTrace();
        }
        return 1;
    }


    
   // Phương thức getById để lấy câu hỏi theo ID
    public Question getById(int questionId) throws SQLException {
        String sql = "SELECT * FROM Question WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Question question = new Question();
                    question.setQuestionId(rs.getInt("question_id"));
                    question.setQuestionContent(rs.getString("question_content"));
                    question.setLessonId(rs.getInt("lesson_id"));
                    question.setStatus(rs.getString("status"));
                    question.setAiGenerated(rs.getBoolean("is_ai_generated"));
                    question.setAnswer(rs.getString("answer"));
                    question.setCorrectAnswer(rs.getString("correct_answer"));
                    question.setLevel(rs.getString("level"));
                    // Tạm thời bỏ qua userID do cột user_id không tồn tại
                    question.setUserID(null); // Gán null nếu không có cột tương ứng
                    return question;
                }
            }
        }
        return null;
    }

    
    
    // Cập nhật trạng thái câu hỏi (phương thức mới)
    public boolean updateQuestionStatus(int questionId, String status) throws SQLException {
        String sql = "UPDATE Question SET status = ? WHERE question_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, questionId);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("updateQuestionStatus: Rows affected=" + rowsAffected + " for questionId=" + questionId);
            return rowsAffected > 0;
        }
    }
}
