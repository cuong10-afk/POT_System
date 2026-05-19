package controller;

import dal.LessonDAO;
import dal.SubjectDAO;
import dal.TestDAO;
import dal.TestAttemptDAO;
import model.Test;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/testListStd2")
public class TestListStd2Servlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(TestListStd2Servlet.class.getName());
    private static final int PAGE_SIZE = 3;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Lấy các tham số từ request với giá trị mặc định nếu null
            String subjectIdParam = request.getParameter("subjectId");
            String gradeIdParam = request.getParameter("gradeId");
            int subjectId = (subjectIdParam != null && !subjectIdParam.isEmpty()) ? Integer.parseInt(subjectIdParam) : 1;
            int gradeId = (gradeIdParam != null && !gradeIdParam.isEmpty()) ? Integer.parseInt(gradeIdParam) : 1;
            String search = request.getParameter("search") != null ? request.getParameter("search").trim() : "";
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            if (page < 1) {
                page = 1;
            }

            // Lấy filter parameter
            String filter = request.getParameter("filter");
            if (filter == null || filter.isEmpty()) {
                filter = "all";
            }

            LOGGER.info("Fetching tests for subjectId=" + subjectId + ", gradeId=" + gradeId + ", search=" + search + ", filter=" + filter + ", page=" + page);

            // Lấy thông tin người dùng từ session
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Student".equals(user.getRole())) {
                request.setAttribute("error", "You must be logged in as a student to view tests.");
                request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
                return;
            }

            // Kiểm tra xem môn học có bài học nào không
            LessonDAO lessonDAO = new LessonDAO();
            int lessonCount = lessonDAO.countLessons("", null, subjectId, null, "Active");
            if (lessonCount == 0) {
                request.setAttribute("error", "No lessons available for this subject.");
                request.getRequestDispatcher("/subjectListByGrade?gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Lấy danh sách bài kiểm tra với phân trang và filter
            TestDAO testDAO = new TestDAO();
            int start = (page - 1) * PAGE_SIZE;
            List<Test> tests = testDAO.searchActiveTestSubjectsBySubjectIdNameTypeAndCompletion(subjectId, search, "Test Subject", filter, user.getUserId(), start, PAGE_SIZE);
            List<Test> practices = testDAO.searchBySubjectIdNameTypeAndCompletion(subjectId, search, "Practice", filter, user.getUserId(), start, PAGE_SIZE);

            // Tính tổng số trang
            int totalTests = testDAO.countActiveTestSubjectsBySubjectIdNameTypeAndCompletion(subjectId, search, "Test Subject", filter, user.getUserId());
            int totalPractices = testDAO.countTestsBySubjectIdNameTypeAndCompletion(subjectId, search, "Practice", filter, user.getUserId());
            int totalTestPages = (int) Math.ceil((double) totalTests / PAGE_SIZE);
            int totalPracticePages = (int) Math.ceil((double) totalPractices / PAGE_SIZE);
            int totalPages = Math.max(totalTestPages, totalPracticePages);

            // Kiểm tra nếu trang hiện tại vượt quá số trang hợp lệ
            if (page > totalPages && totalPages > 0) {
                String redirectUrl = String.format("%s/testListStd2?subjectId=%d&gradeId=%d&search=%s&filter=%s&page=%d&accessibleSubjectIdsStr=%s",
                        request.getContextPath(), subjectId, gradeId, search, filter, totalPages, request.getParameter("accessibleSubjectIdsStr"));
                response.sendRedirect(redirectUrl);
                return;
            }

            // Chỉ truyền dữ liệu nếu có bài test hoặc practice
            if (tests.isEmpty() && practices.isEmpty() && totalTests == 0 && totalPractices == 0) {
                request.setAttribute("tests", new ArrayList<>());
                request.setAttribute("practices", new ArrayList<>());
                request.setAttribute("totalPages", 0);
            } else {
                request.setAttribute("tests", tests);
                request.setAttribute("practices", practices);
                request.setAttribute("totalPages", totalPages);
            }

            // Lấy tên môn học
            SubjectDAO subjectDAO = new SubjectDAO();
            String subjectName = subjectDAO.getSubjectNameById(subjectId);
            if (subjectName == null) {
                subjectName = "Unknown Subject";
            }
            List<Test> combinedList = new ArrayList<>();
            combinedList.addAll(tests);
            combinedList.addAll(practices);

            // Lấy thông tin về các bài test đã hoàn thành
            TestAttemptDAO attemptDAO = new TestAttemptDAO();
            Map<Integer, Integer> completedTests = new HashMap<>();
            for (Test test : combinedList) {
                int attemptId = attemptDAO.getLatestCompletedAttemptId(user.getUserId(), test.getTestId());
                if (attemptId != -1) {
                    completedTests.put(test.getTestId(), attemptId);
                }
            }

            // Đặt các thuộc tính để truyền sang JSP
            request.setAttribute("subjectName", subjectName);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("search", search);
            request.setAttribute("currentPage", page);
            request.setAttribute("user", user);
            request.setAttribute("completedTests", completedTests);
            request.setAttribute("filter", filter);

            request.getRequestDispatcher("/testListStd2.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid subjectId, gradeId, or page parameter: " + e.getMessage());
            int gradeId = request.getParameter("gradeId") != null ? Integer.parseInt(request.getParameter("gradeId")) : 1;
            request.setAttribute("error", "Invalid subject ID, grade ID, or page number.");
            request.getRequestDispatcher("/subjectListByGrade?gradeId=" + gradeId).forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving tests", e);
            request.setAttribute("error", "Error loading tests: " + e.getMessage());
            request.getRequestDispatcher("/testListStd2.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}