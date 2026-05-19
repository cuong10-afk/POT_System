package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import model.User;

@WebServlet("/ListLinkedStudentsServletlprv")
public class ListLinkedStudentsServletlprv extends HttpServlet {
    private UserDAO userDAO;
    private static final int PAGE_SIZE = 5; // Số học sinh mỗi trang

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer parentId = (Integer) session.getAttribute("userId");
        String searchQuery = request.getParameter("searchQuery");
        String sortByStatus = request.getParameter("sortByStatus");
        int page = 1;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null) {
                page = Integer.parseInt(pageParam);
                if (page < 1) page = 1;
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        try {
            // Load danh sách học sinh liên kết
            List<User> linkedStudents = userDAO.getLinkedStudents(parentId, searchQuery, sortByStatus, page, PAGE_SIZE);
            int totalStudents = userDAO.getTotalLinkedStudents(parentId, searchQuery);
            int totalPages = (int) Math.ceil((double) totalStudents / PAGE_SIZE);

            request.setAttribute("linkedStudents", linkedStudents);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("linkStudentlprv.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("mess", "Lỗi cơ sở dữ liệu. Vui lòng thử lại sau.");
            response.sendRedirect("profile.jsp");
        }
    }
}