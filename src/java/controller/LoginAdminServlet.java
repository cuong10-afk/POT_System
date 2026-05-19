
package controller;

import dal.UserDAO;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;

@WebServlet("/LoginAdminServlet")
public class LoginAdminServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String role = request.getParameter("role");
        UserDAO userDAO = new UserDAO();
        HttpSession session = request.getSession();

        // Debug log
        System.out.println("Received login attempt - Username: " + username + ", Role: " + role);

        // Validation
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            request.getRequestDispatcher("loginAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
            return;
        }

        User user = null;
        try {
            user = userDAO.getUserByUsername(username);
        } catch (Exception e) {
            System.out.println("Database error: " + e.getMessage());
            request.setAttribute("errorMessage", "Lỗi khi truy vấn cơ sở dữ liệu: " + e.getMessage());
            request.getRequestDispatcher("loginAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
            return;
        }

        if (user == null) {
            System.out.println("User not found: " + username);
            request.setAttribute("errorMessage", "Tên đăng nhập không tồn tại.");
            request.getRequestDispatcher("loginAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
            return;
        }

        // Chuẩn hóa và kiểm tra vai trò
        String expectedRole = role != null ? role.trim() : "Admin";
        if (!("Admin".equals(expectedRole) || "Content Approver".equals(expectedRole))) {
            System.out.println("Invalid role: " + expectedRole);
            request.setAttribute("errorMessage", "Vai trò không hợp lệ: " + expectedRole);
            request.getRequestDispatcher("loginAdmin.jsp?role=" + expectedRole).forward(request, response);
            return;
        }

        System.out.println("Expected role: " + expectedRole + ", User role: " + user.getRole());
        if (!user.getRole().equals(expectedRole)) {
            request.setAttribute("errorMessage", "Tài khoản không thuộc vai trò " + expectedRole + ".");
            request.getRequestDispatcher("loginAdmin.jsp?role=" + expectedRole).forward(request, response);
            return;
        }

        // Kiểm tra trạng thái cho Content Approver
        if ("Content Approver".equals(expectedRole) && !user.getStatus().equalsIgnoreCase("Active")) {
            request.setAttribute("errorMessage", "Tài khoản Content Approver chưa được kích hoạt. Vui lòng liên hệ Admin.");
            request.getRequestDispatcher("loginAdmin.jsp?role=" + expectedRole).forward(request, response);
            return;
        }

        // Kiểm tra mật khẩu
        if (!BCrypt.checkpw(password, user.getPassword())) {
            System.out.println("Password mismatch for username: " + username);
            request.setAttribute("errorMessage", "Mật khẩu không đúng.");
            request.getRequestDispatcher("loginAdmin.jsp?role=" + expectedRole).forward(request, response);
            return;
        }

        // Đăng nhập thành công - Thêm log trước khi redirect
        System.out.println("Login successful for username: " + username + ", Redirecting to sidebar.jsp");
        session.setAttribute("user", user);
        session.setAttribute("role", user.getRole());
        request.setAttribute("successMessage", "Đăng nhập thành công!");
        try {
            if(role.endsWith("Admin"))
            response.sendRedirect("packageListAdmin");
            else if(role.equals("Content Approver"))
                 response.sendRedirect("gradeList");
        } catch (Exception e) {
            System.out.println("Error during redirect: " + e.getMessage());
            request.setAttribute("errorMessage", "Lỗi khi chuyển hướng: " + e.getMessage());
            request.getRequestDispatcher("loginAdmin.jsp?role=" + expectedRole).forward(request, response);
        }
    }
}
