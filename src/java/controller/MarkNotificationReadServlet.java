

package controller;

import dal.NotificationDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.SQLException;

/**
 *
 * @author bang
 */
@WebServlet(name="MarkNotificationReadServlet", urlPatterns={"/MarkNotificationReadServlet"})
public class MarkNotificationReadServlet extends HttpServlet {
   
    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int reportId;
        try {
            reportId = Integer.parseInt(request.getParameter("reportId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid report ID.");
            request.getRequestDispatcher("/notificationList").forward(request, response);
            return;
        }

        NotificationDAO notificationDAO = new NotificationDAO();
        try {
            notificationDAO.updateNotificationStatus(reportId, "Read");
            response.sendRedirect("notificationList");
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Error updating notification status: " + e.getMessage());
            request.getRequestDispatcher("/notificationList").forward(request, response);
        }
    }

}