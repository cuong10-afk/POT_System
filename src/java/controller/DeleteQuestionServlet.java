package controller;

import dal.QuestionDAO;
import model.Question;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/deleteQuestion")
public class DeleteQuestionServlet extends HttpServlet {
    private QuestionDAO questionDAO = new QuestionDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/plain");
        try {
            // Lấy questionId
            int questionId = Integer.parseInt(request.getParameter("questionId"));

            // Lấy thông tin người dùng
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Student".equals(user.getRole())) {
                response.getWriter().write("Unauthorized");
                return;
            }

            // Lấy câu hỏi để kiểm tra quyền sở hữu
            Question question = questionDAO.getQuestionById(questionId);
            if (question == null) {
                response.getWriter().write("Question not found");
                return;
            }

            // Kiểm tra quyền sở hữu
            if (question.getUserID() != null && question.getUserID() == user.getUserId()) {
                // Xóa mềm
                boolean success = questionDAO.updateQuestionStatus(questionId, "Deleted");
                if (success) {
                    response.getWriter().write("success");
                } else {
                    response.getWriter().write("Error updating question");
                }
            } else {
                response.getWriter().write("Unauthorized: You can only delete your own questions");
            }
        } catch (NumberFormatException e) {
            response.getWriter().write("Invalid question ID");
        } catch (SQLException e) {
            response.getWriter().write("Database error: " + e.getMessage());
        }
    }
}