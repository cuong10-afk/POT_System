/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.NotificationDAO;
import dal.QuestionDAO;
import dal.QuestionReportDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.sql.SQLException;
import model.Question;
import model.QuestionReport;

/**
 *
 * @author bang
 */
@WebServlet("/viewReportedQuestion")
public class ViewReportedQuestionServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");
        if (userId == null || !"Content Manager".equals(role)) {
            request.setAttribute("error", "You must be logged in as a Content Manager to view reported questions.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        int reportId;
        try {
            reportId = Integer.parseInt(request.getParameter("reportId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid report ID.");
            request.getRequestDispatcher("/notificationList").forward(request, response);
            return;
        }

        QuestionReportDAO reportDAO = new QuestionReportDAO();
        QuestionDAO questionDAO = new QuestionDAO();
        try {
            QuestionReport report = reportDAO.getQuestionReportById(reportId);
            if (report == null) {
                request.setAttribute("error", "Report not found.");
                request.getRequestDispatcher("/notificationList").forward(request, response);
                return;
            }
            Question question = questionDAO.getQuestionById(report.getQuestionId());
            if (question == null) {
                request.setAttribute("error", "Question not found.");
                request.getRequestDispatcher("/notificationList").forward(request, response);
                return;
            }

            // Cập nhật trạng thái thông báo thành "Read"
            NotificationDAO notificationDAO = new NotificationDAO();
            notificationDAO.updateNotificationStatus(reportId, "Read");

            request.setAttribute("report", report);
            request.setAttribute("question", question);
            request.getRequestDispatcher("/viewReportedQuestion.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Error retrieving report or question: " + e.getMessage());
            request.getRequestDispatcher("/notificationList").forward(request, response);
        }
    }
}