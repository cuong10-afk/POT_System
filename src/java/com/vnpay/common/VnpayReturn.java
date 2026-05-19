package com.vnpay.common;

import dal.*;
import model.*;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author HP
 */
@WebServlet(name = "VnpayReturn", urlPatterns = {"/vnpayReturn"})
public class VnpayReturn extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(VnpayReturn.class.getName());

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            // Kiểm tra người dùng
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Parent".equals(user.getRole())) {
                LOGGER.warning("Unauthorized access to /vnpayReturn: User not logged in or not a Parent");
                request.setAttribute("error", "You must be logged in as a Parent to view payment results.");
                request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
                return;
            }

            // Xử lý tham số từ VNPAY
            Map<String, String> fields = new HashMap<>();
            for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();) {
                String fieldName = URLEncoder.encode(params.nextElement(), StandardCharsets.US_ASCII.toString());
                String fieldValue = URLEncoder.encode(request.getParameter(fieldName), StandardCharsets.US_ASCII.toString());
                if (fieldValue != null && !fieldValue.isEmpty()) {
                    fields.put(fieldName, fieldValue);
                }
            }

            String vnp_SecureHash = request.getParameter("vnp_SecureHash");
            if (fields.containsKey("vnp_SecureHashType")) {
                fields.remove("vnp_SecureHashType");
            }
            if (fields.containsKey("vnp_SecureHash")) {
                fields.remove("vnp_SecureHash");
            }

            String signValue = Config.hashAllFields(fields);
            if (signValue.equals(vnp_SecureHash)) {
                String wlTransID = request.getParameter("vnp_TxnRef");
                WalletTransactionDAO wtDAO = new WalletTransactionDAO();
                WalletTransaction order;

                // Lấy thông tin giao dịch
                try {
                    order = wtDAO.getTransactionById(Integer.parseInt(wlTransID));
                } catch (SQLException | NumberFormatException ex) {
                    LOGGER.log(Level.SEVERE, "Cannot retrieve transaction for ID: " + wlTransID, ex);
                    request.setAttribute("error", "Invalid transaction ID.");
                    request.getRequestDispatcher("error.jsp").forward(request, response);
                    return;
                }

                if (order == null) {
                    LOGGER.warning("Transaction not found for ID: " + wlTransID);
                    request.setAttribute("error", "Transaction not found.");
                    request.getRequestDispatcher("error.jsp").forward(request, response);
                    return;
                }

                boolean transSuccess = false;
                if ("00".equals(request.getParameter("vnp_TransactionStatus"))) {
                    order.setStatus("Completed");
                    transSuccess = true;
                    // Cập nhật số dư ví
                    try {
                        WalletDAO walletDAO = new WalletDAO();
                        Wallet wallet = walletDAO.getWalletByParentId(user.getUserId());
                        if (wallet != null) {
                            double newBalance = wallet.getBalance() + order.getAmount();
                            walletDAO.updateWalletBalance(wallet.getWalletId(), newBalance);
                        } else {
                            LOGGER.warning("Wallet not found for userId: " + user.getUserId());
                            request.setAttribute("error", "Wallet not found.");
                            request.getRequestDispatcher("error.jsp").forward(request, response);
                            return;
                        }
                    } catch (SQLException ex) {
                        LOGGER.log(Level.SEVERE, "Cannot update wallet balance", ex);
                        request.setAttribute("error", "Error updating wallet balance.");
                        request.getRequestDispatcher("error.jsp").forward(request, response);
                        return;
                    }
                } else {
                    order.setStatus("Failed");
                }

                // Cập nhật trạng thái giao dịch
                try {
                    wtDAO.updateTransactionStatus(order.getTransactionId(), order.getStatus());
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Cannot update transaction status for ID: " + order.getTransactionId(), ex);
                    request.setAttribute("error", "Error updating transaction status.");
                    request.getRequestDispatcher("error.jsp").forward(request, response);
                    return;
                }

                request.setAttribute("transResult", transSuccess);
                request.getRequestDispatcher("paymentResult.jsp").forward(request, response);
            } else {
                LOGGER.warning("Invalid signature for transaction");
                request.setAttribute("error", "Invalid transaction signature.");
                request.getRequestDispatcher("error.jsp").forward(request, response);
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Handles VNPAY return URL";
    }
}