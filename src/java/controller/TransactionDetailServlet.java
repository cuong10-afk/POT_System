package controller;

import dal.TransactionDAO;
import model.Transaction;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/transactionDetail")
public class TransactionDetailServlet extends HttpServlet {
    private TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"Parent".equals(user.getRole())) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        String transactionIdStr = request.getParameter("transactionId");
        if (transactionIdStr == null || transactionIdStr.isEmpty()) {
            request.setAttribute("error", "Transaction ID is missing.");
            request.getRequestDispatcher("transactionHistory.jsp").forward(request, response);
            return;
        }

        try {
            int transactionId = Integer.parseInt(transactionIdStr);
            Transaction transaction = transactionDAO.getTransactionById(transactionId, user.getUserId());
            if (transaction != null) {
                request.setAttribute("transaction", transaction);
                request.getRequestDispatcher("transactionDetail.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Transaction not found.");
                request.getRequestDispatcher("transactionHistory.jsp").forward(request, response);
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid Transaction ID.");
            request.getRequestDispatcher("transactionHistory.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
        }
    }
}