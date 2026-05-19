package controller;

import dal.UserDAO;
import dal.WalletDAO;
import model.User;
import model.Wallet;
import java.io.IOException;
import java.sql.Date;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/editUser")
public class EditUserServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private WalletDAO walletDAO = new WalletDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int userId = Integer.parseInt(request.getParameter("userId"));
        UserDAO userDAO = new UserDAO();
        WalletDAO walletDAO = new WalletDAO();

        // Lấy thông tin người dùng
        User user = userDAO.getUserById(userId);
        if (user == null) {
            response.sendError(404, "Người dùng không tồn tại.");
            return;
        }

        // Chỉ truy vấn ví nếu vai trò là "Parent"
        Wallet wallet = null;
        if ("Parent".equals(user.getRole())) {
            try {
                wallet = walletDAO.getWalletByParentId(userId);
                if (wallet == null) {
                    wallet = new Wallet();
                    wallet.setParentId(userId);
                    wallet.setBalance(0.0); // Mặc định số dư là 0 nếu chưa có ví
                }
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("error", "Lỗi khi truy vấn hoặc tạo ví: " + e.getMessage());
                // Tiếp tục với wallet = null để JSP xử lý
            }
        }

        // Gán attributes
        request.setAttribute("user", user);
        request.setAttribute("wallet", wallet);
        // Chỉ gán balance nếu wallet không null
        request.setAttribute("balance", wallet != null ? Double.toString(wallet.getBalance()) : "0");

        request.getRequestDispatcher("editUser.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int userId = Integer.parseInt(request.getParameter("userId"));

        String role = request.getParameter("role");
        String fullName = request.getParameter("fullName");
        String dobStr = request.getParameter("dob");
        String phone = request.getParameter("phone");
        String status = request.getParameter("status");
        String workTime = request.getParameter("workTime");
        String balanceStr = request.getParameter("balance");

        // Kiểm tra dữ liệu bắt buộc
        if (role == null || role.isEmpty() || fullName == null || fullName.isEmpty()
                || status == null || status.isEmpty()) {
            request.setAttribute("error", "Vui lòng điền đầy đủ thông tin bắt buộc.");
            request.getRequestDispatcher("editUser.jsp").forward(request, response);
            return;
        }

        User user = userDAO.getUserById(userId);
        if (user == null) {
            response.sendError(404, "Người dùng không tồn tại.");
            return;
        }

        // Cập nhật thông tin người dùng
        user.setRole(role);
        user.setFullName(fullName);
        user.setDob(dobStr != null && !dobStr.isEmpty() ? Date.valueOf(dobStr) : null);
        user.setPhone(phone);
        user.setStatus(status);
        user.setWorkTime(workTime);

        // Cập nhật số dư ví nếu là Parent
        if ("Parent".equals(role)) {
            try {
                double newBalance = balanceStr != null && !balanceStr.isEmpty() ? Double.parseDouble(balanceStr) : 0.0;
                Wallet wallet = walletDAO.getWalletByParentId(userId);
                if (wallet == null) {
                    walletDAO.createWalletByUserId(userId, newBalance);
                } else {
                    walletDAO.updateWalletBalanceByParentId(userId, newBalance);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                request.setAttribute("error", "Lỗi khi cập nhật số dư ví: " + ex.getMessage());
                request.setAttribute("user", user);
                request.setAttribute("balance", balanceStr != null ? balanceStr : "0");
                request.getRequestDispatcher("editUser.jsp").forward(request, response);
                return;
            }
        }

        // Lưu thay đổi thông tin người dùng
        userDAO.updateUser(user);
        response.sendRedirect("userList");
    }
}
