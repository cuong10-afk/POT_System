package controller;

import dal.TransactionDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Transaction;

@WebServlet(name = "EditTransactionServlet", urlPatterns = {"/editTransaction"})
public class EditTransactionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String transactionId = request.getParameter("transactionId");
        if (transactionId != null) {
            TransactionDAO transactionDAO = new TransactionDAO();
            Transaction transaction = transactionDAO.selectById(Integer.parseInt(transactionId));
            if (transaction != null) {
                request.setAttribute("transaction", transaction);
                request.getRequestDispatcher("editTransaction.jsp").forward(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Giao dịch không tồn tại.");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int transactionId = Integer.parseInt(request.getParameter("transactionId"));
        String status = request.getParameter("status");

        TransactionDAO transactionDAO = new TransactionDAO();
        Transaction transaction = transactionDAO.selectById(transactionId);
        if (transaction == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Giao dịch không tồn tại.");
            return;
        }

        // Only update status
        transaction.setStatus(status);

        try {
            transactionDAO.updateTransaction(transaction);
            if ("Completed".equals(status)) {
                request.setAttribute("successMessage", "Đã mua khóa học thành công!");
            }
            response.sendRedirect("transactionList");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi cập nhật giao dịch: " + e.getMessage());
        }
    }
}