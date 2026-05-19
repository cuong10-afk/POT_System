package controller;

import dal.TestDAO;
import dal.TestQuestionDAO;
import model.TestQuestion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/deleteTestCont2")
public class DeleteTestCont2Servlet extends HttpServlet {
    private TestDAO testDAO = new TestDAO();
    private TestQuestionDAO testQuestionDAO = new TestQuestionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int testId = Integer.parseInt(request.getParameter("testId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String search = request.getParameter("search");

            // Delete associated test questions
            List<TestQuestion> testQuestions = testQuestionDAO.getByTestId(testId);
            for (TestQuestion tq : testQuestions) {
                testQuestionDAO.delete(tq.getTestQuestionId());
            }

            // Delete test
            testDAO.delete(testId);

            // Redirect back to test list, preserving search parameter if present
            String redirectUrl = search != null && !search.trim().isEmpty()
                ? "testListCont2?subjectId=" + subjectId + "&gradeId=" + gradeId + "&search=" + search
                : "testListCont2?subjectId=" + subjectId + "&gradeId=" + gradeId;
            response.sendRedirect(redirectUrl);
        } catch (NumberFormatException | SQLException e) {
            Logger.getLogger(DeleteTestCont2Servlet.class.getName()).log(Level.SEVERE, null, e);
            request.setAttribute("error", "Failed to delete test.");
            request.getRequestDispatcher("testListCont2.jsp").forward(request, response);
        }
    }
}