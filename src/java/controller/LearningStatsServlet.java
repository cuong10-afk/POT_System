package controller;

import dal.TestAttemptDAO;
import dal.UserDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.TestAttempt;
import model.User;

@WebServlet("/learningStatistic")
public class LearningStatsServlet extends HttpServlet {
    private TestAttemptDAO testAttemptDAO = new TestAttemptDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            System.out.println("User is null, redirecting to loginuserv.jsp at " + new java.util.Date());
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        int userId = user.getUserId();
        String role = user.getRole();
        System.out.println("UserId: " + userId + ", Role: " + role + " at " + new java.util.Date());

        // Lấy tham số
        int page = 1;
        int pageSize = 5;
        String chartMode = request.getParameter("chartMode");
        String studentIdParam = request.getParameter("studentId");
        int targetUserId = userId; // Mặc định là chính userId của người dùng

        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isEmpty()) {
                page = Integer.parseInt(pageParam);
            }

            // Xử lý cho Parent
            List<User> linkedStudents = new ArrayList<>();
            if ("Parent".equals(role)) {
                linkedStudents = userDAO.getLinkedStudents(userId);
                if (studentIdParam != null && !studentIdParam.equals("0")) {
                    targetUserId = Integer.parseInt(studentIdParam);
                } else {
                    targetUserId = 0; // Không chọn học sinh nào
                }
            }

            // Tính toán phân trang
            int totalRecords = testAttemptDAO.getTotalLearningStatsByUserId(targetUserId);
            int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
            if (page < 1) page = 1;
            if (page > totalPages && totalPages > 0) page = totalPages;

            // Tính toán startPage và endPage cho nhóm 5 trang
            int pageRange = 5;
            int currentPageGroup = (int) Math.ceil((double) page / pageRange);
            int startPage = (currentPageGroup - 1) * pageRange + 1;
            int endPage = Math.min(startPage + pageRange - 1, totalPages);

            // Lấy danh sách thống kê
            List<TestAttempt> stats = new ArrayList<>();
            if (targetUserId != 0) {
                stats = testAttemptDAO.getLearningStatsByUserIdWithPaging(targetUserId, page, pageSize);
            }

            // Lấy toàn bộ dữ liệu nếu cần hiển thị tổng thể
            List<TestAttempt> allStats = null;
            if ("all".equals(chartMode)) {
                allStats = testAttemptDAO.getLearningStatsByUserId(targetUserId);
            }

            // Truyền các thuộc tính cho JSP
            request.setAttribute("stats", stats);
            request.setAttribute("role", role);
            request.setAttribute("linkedStudents", linkedStudents);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("startPage", startPage);
            request.setAttribute("endPage", endPage);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("studentId", studentIdParam);
            if (allStats != null) {
                request.setAttribute("allStats", allStats);
            }
            request.setAttribute("chartMode", chartMode);

            request.getRequestDispatcher("/learningStats.jsp").forward(request, response);
        } catch (NumberFormatException | SQLException e) {
            System.err.println("Error: " + e.getMessage() + " at " + new java.util.Date());
            request.setAttribute("error", "Đã xảy ra lỗi khi tải dữ liệu.");
            request.getRequestDispatcher("/learningStats.jsp").forward(request, response);
        }
    }
}