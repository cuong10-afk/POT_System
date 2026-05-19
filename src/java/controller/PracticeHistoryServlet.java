/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.TestAttemptDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.TestAttempt;

/**
 *
 * @author bang
 */
@WebServlet("/practiceHistory")
public class PracticeHistoryServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            request.setAttribute("error", "You must be logged in to view practice history.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        TestAttemptDAO testAttemptDAO = new TestAttemptDAO();
        try {
            List<TestAttempt> attempts = testAttemptDAO.getTestAttemptsByUserId(userId);
            request.setAttribute("attempts", attempts);
            request.getRequestDispatcher("/practiceHistory.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Error retrieving practice history: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }
}
