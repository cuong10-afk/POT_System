package controller;

import dal.QuestionDAO;
import dal.TestDAO;
import dal.TestQuestionDAO;
import model.Question;
import model.TestQuestion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/manageTestQuestions")
public class manageTestQuestionServlet extends HttpServlet {
    private TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
    private QuestionDAO questionDAO = new QuestionDAO();
    private TestDAO testDAO = new TestDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int testId = Integer.parseInt(request.getParameter("testId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId")); // Lấy subjectId từ request
            List<TestQuestion> testQuestions = testQuestionDAO.getByTestId(testId);
            List<Question> availableQuestions = questionDAO.selectAll();
            request.setAttribute("testId", testId);
            request.setAttribute("subjectId", subjectId); // Đặt subjectId vào request
            request.setAttribute("testQuestions", testQuestions);
            request.setAttribute("availableQuestions", availableQuestions);
            request.getRequestDispatcher("manageTestQuestions.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Error loading questions: " + e.getMessage());
            request.getRequestDispatcher("manageTestQuestions.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid test ID or subject ID.");
            request.getRequestDispatcher("manageTestQuestions.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        int testId = Integer.parseInt(request.getParameter("testId"));
        int subjectId = Integer.parseInt(request.getParameter("subjectId")); // Lấy subjectId từ request

        try {
            if ("add".equals(action)) {
                int questionId = Integer.parseInt(request.getParameter("questionId"));
                TestQuestion testQuestion = new TestQuestion();
                testQuestion.setTestId(testId);
                testQuestion.setQuestionId(questionId);
                testQuestionDAO.insert(testQuestion);
            } else if ("delete".equals(action)) {
                int testQuestionId = Integer.parseInt(request.getParameter("testQuestionId"));
                testQuestionDAO.delete(testQuestionId);
            }
            response.sendRedirect("manageTestQuestions?testId=" + testId + "&subjectId=" + subjectId);
        } catch (SQLException e) {
            request.setAttribute("error", "Error performing action: " + e.getMessage());
            doGet(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid input format.");
            doGet(request, response);
        }
    }
}