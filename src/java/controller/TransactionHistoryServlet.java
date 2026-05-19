package controller;

import dal.*;
import model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet("/transactionHistory")
public class TransactionHistoryServlet extends HttpServlet {

    private static final int PAGE_SIZE = 4;
    private UserDAO userDAO = new UserDAO();
    private WalletDAO walletDAO = new WalletDAO();
    private WalletTransactionDAO walletTransactionDAO = new WalletTransactionDAO();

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

        try {
            // Lấy tham số tìm kiếm
            String transactionId = request.getParameter("transactionId");
            String startDate = request.getParameter("startDate");
            String endDate = request.getParameter("endDate");
            String status = request.getParameter("status");
            int currentPage = 1;

            // Validation
            String error = null;
            if (transactionId != null && !transactionId.isEmpty()) {
                try {
                    if (Integer.parseInt(transactionId) <= 0) {
                        error = "Transaction ID must be a positive integer.";
                    }
                } catch (NumberFormatException e) {
                    error = "Invalid Transaction ID format.";
                }
            }
            if (startDate != null && !startDate.isEmpty()) {
                try {
                    new SimpleDateFormat("yyyy-MM-dd").parse(startDate);
                } catch (ParseException e) {
                    error = "Invalid start date format.";
                }
            }
            if (endDate != null && !endDate.isEmpty()) {
                try {
                    new SimpleDateFormat("yyyy-MM-dd").parse(endDate);
                } catch (ParseException e) {
                    error = "Invalid end date format.";
                }
            }
            if (startDate != null && endDate != null && !startDate.isEmpty() && !endDate.isEmpty()) {
                if (startDate.compareTo(endDate) > 0) {
                    error = "End date must be after start date.";
                }
            }
            if (status != null && !status.isEmpty() && !status.equals("Completed") && !status.equals("Pending") && !status.equals("Canceled")) {
                error = "Invalid status.";
            }

            if (error != null) {
                request.setAttribute("error", error);
                request.setAttribute("user", user);
                request.setAttribute("wallet", walletDAO.getWalletByParentId(user.getUserId()));
                request.getRequestDispatcher("transactionHistory.jsp").forward(request, response);
                return;
            }

            // Lấy tham số phân trang
            try {
                String pageParam = request.getParameter("page");
                if (pageParam != null) {
                    currentPage = Integer.parseInt(pageParam);
                }
            } catch (NumberFormatException e) {
                currentPage = 1;
            }
            if (currentPage < 1) {
                currentPage = 1;
            }

            // Lấy dữ liệu
            Wallet wallet = walletDAO.getWalletByParentId(user.getUserId());
            List<WalletTransaction> transactions = walletTransactionDAO.getTransactionsByUserId(
                    user.getUserId(), transactionId, startDate, endDate, status, currentPage, PAGE_SIZE);
            int totalTransactions = walletTransactionDAO.countTransactions(user.getUserId(), transactionId, startDate, endDate, status);
            int totalPages = (int) Math.ceil((double) totalTransactions / PAGE_SIZE);

            // Thiết lập thuộc tính
            request.setAttribute("user", user);
            request.setAttribute("wallet", wallet);
            request.setAttribute("transactions", transactions);
            request.setAttribute("totalTransactions", totalTransactions);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("transactionHistory.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
        }
    }
}