package controller;

import dal.UserDAO;
import model.User;
import java.io.IOException;
import java.sql.Date;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/addUser")
public class AddUserServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Lấy dữ liệu từ form
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String role = request.getParameter("role");
        String fullName = request.getParameter("fullName");
        String dobStr = request.getParameter("dob");
        String phone = request.getParameter("phone");
        String status = request.getParameter("status");

        // Kiểm tra dữ liệu bắt buộc
        if (username == null || username.isEmpty() || password == null || password.isEmpty()
                || email == null || email.isEmpty() || role == null || role.isEmpty()
                || fullName == null || fullName.isEmpty() || status == null || status.isEmpty()) {
            request.setAttribute("error", "Vui lòng điền đầy đủ thông tin bắt buộc.");
            request.getRequestDispatcher("addUser.jsp").forward(request, response);
            return;
        }

        // Kiểm tra username và email đã tồn tại chưa
        if (userDAO.usernameExists(username)) {
            request.setAttribute("error", "Tên đăng nhập đã tồn tại.");
            request.getRequestDispatcher("addUser.jsp").forward(request, response);
            return;
        }
        if (userDAO.emailExists(email)) {
            request.setAttribute("error", "Email đã tồn tại.");
            request.getRequestDispatcher("addUser.jsp").forward(request, response);
            return;
        }

        // Tạo đối tượng User
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // Nên mã hóa mật khẩu trong thực tế
        user.setEmail(email);
        user.setRole(role);
        user.setFullName(fullName);
        user.setDob(dobStr != null && !dobStr.isEmpty() ? Date.valueOf(dobStr) : null);
        user.setPhone(phone);
        user.setStatus(status);

        // Thêm người dùng vào cơ sở dữ liệu
        userDAO.insert(user);
        response.sendRedirect("userList");
    }
}
