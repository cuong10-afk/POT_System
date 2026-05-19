package controller;

import dal.QuestionReportDAO;
import model.QuestionReport;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Logger;

@WebServlet("/reportQuestionStd2")
public class ReportQuestionServletStd2 extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ReportQuestionServletStd2.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null || !"Student".equals(user.getRole())) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        try {
            int questionId = Integer.parseInt(request.getParameter("questionId"));
            String reportContent = request.getParameter("reportContent");
            String lessonId = request.getParameter("lessonId");
            String chapterId = request.getParameter("chapterId");
            String subjectId = request.getParameter("subjectId");
            String gradeId = request.getParameter("gradeId");

            if (reportContent == null || reportContent.trim().isEmpty()) {
                throw new IllegalArgumentException("Please provide a reason for reporting.");
            }

            QuestionReport report = new QuestionReport();
            report.setQuestionId(questionId);
            report.setUserId(user.getUserId());
            report.setReportContent(reportContent);
            report.setReportDate(new Timestamp(System.currentTimeMillis()));
            report.setStatus("Pending");

            QuestionReportDAO reportDAO = new QuestionReportDAO();
            reportDAO.insertReport(report);

            request.setAttribute("message", "Report submitted successfully!");
            response.sendRedirect("lessonDetailStd?lessonId=" + lessonId + "&chapterId=" + chapterId + "&subjectId=" + subjectId + "&gradeId=" + gradeId);
        } catch (NumberFormatException e) {
            LOGGER.severe("Invalid parameter format: " + e.getMessage());
            request.setAttribute("error", "Invalid parameters provided.");
            request.getRequestDispatcher("lessonDetailStd?lessonId=" + request.getParameter("lessonId") + "&chapterId=" + request.getParameter("chapterId") + "&subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId")).forward(request, response);
        } catch (IllegalArgumentException e) {
            LOGGER.severe("Validation error: " + e.getMessage());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("lessonDetailStd?lessonId=" + request.getParameter("lessonId") + "&chapterId=" + request.getParameter("chapterId") + "&subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId")).forward(request, response);
        } catch (SQLException e) {
            LOGGER.severe("Database error while saving report: " + e.getMessage());
            request.setAttribute("error", "Error saving report: " + e.getMessage());
            request.getRequestDispatcher("lessonDetailStd?lessonId=" + request.getParameter("lessonId") + "&chapterId=" + request.getParameter("chapterId") + "&subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId")).forward(request, response);
        }
    }
}