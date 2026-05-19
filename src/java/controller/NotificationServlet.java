/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.sql.SQLException;
import dal.NotificationDAO;
import model.Notification;

/**
 *
 * @author bang
 */
@WebServlet("/notificationList")
public class NotificationServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");
        if (userId == null || !"Content Manager".equals(role)) {
            request.setAttribute("error", "You must be logged in as a Content Manager to view notifications.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        NotificationDAO notificationDAO = new NotificationDAO();
        try {
            List<Notification> notifications = notificationDAO.getNotificationsByUserId(userId);
            request.setAttribute("notifications", notifications);
            request.getRequestDispatcher("/notificationList.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Error retrieving notifications: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }
}