package controller;

import dal.UserDAO;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/ChangePasswordAdminServlet")
public class ChangePasswordAdminServlet extends HttpServlet {

   

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null || !"Admin".equals(user.getRole())) {
            response.sendRedirect("loginAdmin.jsp");
            return;
        }

        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        if (oldPassword == null || oldPassword.isEmpty()) {
            request.setAttribute("error", "Mật khẩu cũ không được để trống.");
            request.getRequestDispatcher("changePasswordAdmin.jsp").forward(request, response);
            return;
        }

        if (newPassword == null || !newPassword.matches(passwordRegex)) {
            request.setAttribute("error", "Mật khẩu mới phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.");
            request.getRequestDispatcher("changePasswordAdmin.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp.");
            request.getRequestDispatcher("changePasswordAdmin.jsp").forward(request, response);
            return;
        }

        UserDAO userDAO = new UserDAO();
        // Verify old password
        User currentUser = userDAO.getUserByEmail(user.getEmail());
        if (currentUser != null) {
            if (BCrypt.checkpw(newPassword, currentUser.getPassword())) {
                request.setAttribute("error", "Mật khẩu mới không được trùng với mật khẩu cũ.");
                request.getRequestDispatcher("changePasswordAdmin.jsp").forward(request, response);
                return;
            }
        }
        if (currentUser != null && BCrypt.checkpw(oldPassword, currentUser.getPassword())) {
            // Update password
            boolean updated = userDAO.updatePassword(user.getEmail(), newPassword);
            if (updated) {
                request.setAttribute("success", "Đổi mật khẩu thành công!");
            } else {
                request.setAttribute("error", "Đã có lỗi xảy ra khi đổi mật khẩu.");
            }
        } else {
            request.setAttribute("error", "Mật khẩu cũ không đúng.");
        }

        request.getRequestDispatcher("changePasswordAdmin.jsp").forward(request, response);
    }
}
