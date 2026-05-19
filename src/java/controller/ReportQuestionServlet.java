/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.DBContext;
import dal.UserDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.util.List;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author bang
 */
@WebServlet("/ReportQuestionServlet")

public class ReportQuestionServlet extends HttpServlet {

    /**
     *
     * @param request
     * @param response
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doGet (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int questionId;
        String reportContent;
        int attemptId;
        try {
            questionId = Integer.parseInt(request.getParameter("questionId"));
            reportContent = request.getParameter("reportContent");
            attemptId = Integer.parseInt(request.getParameter("attemptId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid question ID or attempt ID.");
            request.getRequestDispatcher("/practiceHistoryDetails?attemptId=" + request.getParameter("attemptId")).forward(request, response);
            return;
        }

        if (reportContent == null || reportContent.trim().isEmpty()) {
            request.setAttribute("error", "Report content cannot be empty.");
            request.getRequestDispatcher("/practiceHistoryDetails?attemptId=" + attemptId).forward(request, response);
            return;
        }

        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            request.setAttribute("error", "You must be logged in to report a question.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        Connection conn = null;
        PreparedStatement stmtReport = null;
        PreparedStatement stmtNotification = null;
        ResultSet rs = null;
        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction

            // Lưu báo cáo vào QuestionReport
            String sqlReport = "INSERT INTO QuestionReport (question_id, user_id, report_content) VALUES (?, ?, ?)";
            stmtReport = conn.prepareStatement(sqlReport, PreparedStatement.RETURN_GENERATED_KEYS);
            stmtReport.setInt(1, questionId);
            stmtReport.setInt(2, userId);
            stmtReport.setString(3, reportContent);
            stmtReport.executeUpdate();

            // Lấy report_id vừa tạo
            rs = stmtReport.getGeneratedKeys();
            int reportId = 0;
            if (rs.next()) {
                reportId = rs.getInt(1);
            }

            // Lấy danh sách Mentor (Content Manager)
            UserDAO userDAO = new UserDAO();
            List<Integer> mentorIds = userDAO.getMentorIds();

            // Gửi thông báo đến từng Mentor
            String sqlNotification = "INSERT INTO Notification (user_id, report_id, message, status) VALUES (?, ?, ?, 'Unread')";
            stmtNotification = conn.prepareStatement(sqlNotification);
            String message = "Câu hỏi ID " + questionId + " đã được báo cáo bởi người dùng ID " + userId + ": " + reportContent;
            for (Integer mentorId : mentorIds) {
                stmtNotification.setInt(1, mentorId);
                stmtNotification.setInt(2, reportId);
                stmtNotification.setString(3, message);
                stmtNotification.executeUpdate();
            }

            conn.commit(); // Commit transaction
            request.setAttribute("success", "Báo cáo đã được gửi thành công.");
            request.getRequestDispatcher("/practiceHistoryDetails?attemptId=" + attemptId).forward(request, response);
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback nếu có lỗi
                } catch (SQLException ex) {
                }
            }
            request.setAttribute("error", "Lỗi khi gửi báo cáo: " + e.getMessage());
            request.getRequestDispatcher("/practiceHistoryDetails?attemptId=" + attemptId).forward(request, response);
        } finally {
            if (rs != null) try {
                rs.close();
            } catch (SQLException ex) {
                Logger.getLogger(ReportQuestionServlet.class.getName()).log(Level.SEVERE, null, ex);
            }
            if (stmtReport != null) try {
                stmtReport.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            if (stmtNotification != null) try {
                stmtNotification.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            if (conn != null) try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

}
