package controller;

import dal.UserDAO;
import dal.WalletDAO;
import dal.WalletTransactionDAO;
import model.User;
import model.Wallet;
import model.WalletTransaction;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;

@WebServlet("/WalletTopUpServlet")
public class WalletTopUpServlet extends HttpServlet {
    
    private WalletDAO walletDAO = new WalletDAO();
    private WalletTransactionDAO walletTransactionDAO = new WalletTransactionDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"Parent".equals(user.getRole())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        // Lấy thông tin ví
        try {
            Wallet wallet = walletDAO.getWalletByParentId(user.getUserId());
            if (wallet == null) {
                walletDAO.createWalletByUserId(user.getUserId(), 0.0);
                wallet = walletDAO.getWalletByParentId(user.getUserId());
            }
            request.setAttribute("wallet", wallet);
            request.setAttribute("qrCodePath", "/images/qr_code.png"); // Đường dẫn mã QR động
            request.setAttribute("transferContent", user.getUserId() + " " + user.getFullName());
            request.getRequestDispatcher("walletTopUp.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"Parent".equals(user.getRole())) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");
        try {
            Wallet wallet = walletDAO.getWalletByParentId(user.getUserId());
            if ("confirm".equals(action)) {
                double amount = Double.parseDouble(request.getParameter("amount"));
                if (amount <= 0) {
                    request.setAttribute("error", "Số tiền không hợp lệ.");
                    doGet(request, response);
                    return;
                }

                // Tạo giao dịch nạp tiền
                WalletTransaction wt = new WalletTransaction();
                wt.setWalletId(wallet.getWalletId());
                wt.setAmount(amount);
                wt.setTransactionType("TopUp");
                wt.setStatus("Pending");
                wt.setCreatedAt(new Timestamp(System.currentTimeMillis()));
                walletTransactionDAO.insertWalletTransaction(wt);

                request.setAttribute("message", "Yêu cầu nạp tiền đã được gửi, chờ Admin phê duyệt.");
            } else if ("cancel".equals(action)) {
                request.setAttribute("message", "Giao dịch đã bị hủy.");
            } else if ("back".equals(action)) {
                response.sendRedirect("index.jsp");
                return;
            }
            doGet(request, response);
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Số tiền không hợp lệ.");
            doGet(request, response);
        }
    }
}