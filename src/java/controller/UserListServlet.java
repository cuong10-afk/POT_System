package controller;

import dal.UserDAO;
import model.User;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/userList")
public class UserListServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Lấy các tham số từ request
        String searchTerm = request.getParameter("searchTerm");
        String role = request.getParameter("role");
        String status = request.getParameter("status");
        int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
        int pageSize = 6; // Số người dùng trên mỗi trang

        // Lấy danh sách người dùng và tổng số người dùng từ UserDAO
        List<User> users = userDAO.searchUsers(searchTerm, role, status, page, pageSize);
        int totalUsers = userDAO.getTotalUsers(searchTerm, role, status);
        int totalPages = (int) Math.ceil((double) totalUsers / pageSize);

        // Đặt các thuộc tính để gửi đến JSP
        request.setAttribute("users", users);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentPage", page);
        request.setAttribute("searchTerm", searchTerm);
        request.setAttribute("role", role);
        request.setAttribute("status", status);

        // Chuyển tiếp đến trang JSP
        request.getRequestDispatcher("userList.jsp").forward(request, response);
    }
}