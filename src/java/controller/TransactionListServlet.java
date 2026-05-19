package controller;

import dal.WalletTransactionDAO;
import dal.WalletDAO;
import model.WalletTransaction;
import model.Wallet;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import java.sql.SQLException;

@WebServlet(name = "TransactionListServlet", urlPatterns = {"/transactionList"})
public class TransactionListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WalletTransactionDAO walletTransactionDAO = new WalletTransactionDAO();

        // Get search parameters
        String transactionIdParam = request.getParameter("transactionId");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String status = request.getParameter("status");
        String transactionType = request.getParameter("transactionType");

        // Get pagination parameters
        int page = 1;
        int pageSize = 5;
        try {
            if (request.getParameter("page") != null) {
                page = Integer.parseInt(request.getParameter("page"));
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        // Filter transactions
        List<WalletTransaction> transactions = null;
        int totalTransactions = 0;
        try {
            transactions = walletTransactionDAO.getWalletTransactions(
                    transactionIdParam, startDate, endDate, status, transactionType, page, pageSize
            );
            totalTransactions = walletTransactionDAO.countTransactions(
                    transactionIdParam, startDate, endDate, status, transactionType
            );

            // Check if no results found
            if (transactions == null || transactions.isEmpty()) {
                request.setAttribute("noResultsMessage", "Không tìm được giao dịch");
            }

            int totalPages = (int) Math.ceil((double) totalTransactions / pageSize);

            // Set request attributes
            request.setAttribute("transactions", transactions);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("transactionId", transactionIdParam);
            request.setAttribute("startDate", startDate);
            request.setAttribute("endDate", endDate);
            request.setAttribute("status", status);
            request.setAttribute("transactionType", transactionType);

            request.getRequestDispatcher("walletTransactionList.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi truy vấn cơ sở dữ liệu: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null || !"Admin".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập.");
            return;
        }

        String action = request.getParameter("action");
        int transactionId = Integer.parseInt(request.getParameter("transactionId"));
        String transactionIdParam = request.getParameter("transactionIdSearch");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String status = request.getParameter("status");
        String transactionType = request.getParameter("transactionType");
        String pageParam = request.getParameter("page");
        int page = (pageParam != null && !pageParam.isEmpty()) ? Integer.parseInt(pageParam) : 1;

        WalletTransactionDAO walletTransactionDAO = new WalletTransactionDAO();
        try {
            if ("approve".equals(action)) {
                walletTransactionDAO.updateTransactionStatus(transactionId, "Completed");
                // Cập nhật số dư ví
                WalletTransaction wt = walletTransactionDAO.getTransactionById(transactionId);
                WalletDAO walletDAO = new WalletDAO();
                Wallet wallet = walletDAO.getWalletById(wt.getWalletId());
                double newBalance = wallet.getBalance() + wt.getAmount();
                walletDAO.updateWalletBalance(wallet.getWalletId(), newBalance);
            } else if ("cancel".equals(action)) {
                walletTransactionDAO.updateTransactionStatus(transactionId, "Canceled");
            }
            String redirectUrl = String.format("transactionList?page=%d&transactionId=%s&startDate=%s&endDate=%s&status=%s&transactionType=%s",
                    page,
                    transactionIdParam != null ? transactionIdParam : "",
                    startDate != null ? startDate : "",
                    endDate != null ? endDate : "",
                    status != null ? status : "",
                    transactionType != null ? transactionType : "");
            response.sendRedirect(redirectUrl);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi cập nhật giao dịch: " + e.getMessage());
        }
    }
}
