package controller;

import dal.GradeDAO;
import model.Grade;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/gradeList")
public class GradeListServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(GradeListServlet.class.getName());
    private static final int PAGE_SIZE = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GradeDAO gradeDAO = new GradeDAO();
        String forNav = request.getParameter("forNav");
        String redirect = request.getParameter("redirect") != null ? request.getParameter("redirect") : "gradeList.jsp";
        LOGGER.info("Processing request: forNav=" + forNav + ", redirect=" + redirect);

        try {
            if ("true".equals(forNav)) {
                LOGGER.info("Fetching active grades for navigation bar");
                List<Grade> grades = gradeDAO.selectAllFiltered("", "Active");
                LOGGER.info("Retrieved " + grades.size() + " active grades");
                request.setAttribute("grades", grades);
                request.getRequestDispatcher(redirect).forward(request, response);
            } else {
                String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName").trim() : "";
                String status = request.getParameter("status") != null ? request.getParameter("status") : "";
                LOGGER.info("Fetching grades with searchName=" + searchName + ", status=" + status);

                List<Grade> allGrades = gradeDAO.selectAllFiltered(searchName, status);
                LOGGER.info("Retrieved " + allGrades.size() + " total grades");
                int totalGrades = allGrades.size();
                int totalPages = (int) Math.ceil((double) totalGrades / PAGE_SIZE);

                int currentPage = 1;
                String pageParam = request.getParameter("page");
                if (pageParam != null && !pageParam.isEmpty()) {
                    try {
                        currentPage = Integer.parseInt(pageParam);
                    } catch (NumberFormatException e) {
                        LOGGER.warning("Invalid page parameter: " + pageParam);
                        currentPage = 1;
                    }
                }
                if (currentPage < 1) currentPage = 1;
                if (currentPage > totalPages && totalPages > 0) currentPage = totalPages;

                int startIndex = (currentPage - 1) * PAGE_SIZE;
                int endIndex = Math.min(startIndex + PAGE_SIZE, totalGrades);
                List<Grade> grades = totalGrades > 0 ? allGrades.subList(startIndex, endIndex) : new ArrayList<>();
                LOGGER.info("Paginated grades: " + grades.size() + " for page " + currentPage);

                Map<Integer, String> deleteWarnings = new HashMap<>();
                for (Grade grade : grades) {
                    if ("Inactive".equals(grade.getStatus()) && grade.getInactiveDate() != null && grade.getDeletedDate() == null) {
                        long daysInactive = ChronoUnit.DAYS.between(grade.getInactiveDate().toInstant(), Instant.now());
                        if (daysInactive >= 25 && daysInactive < 30) {
                            long daysRemaining = 30 - daysInactive;
                            deleteWarnings.put(grade.getGradeId(), "Sắp đến hạn xóa: còn " + daysRemaining + " ngày.");
                        }
                    }
                }

                request.setAttribute("grades", grades);
                request.setAttribute("currentPage", currentPage);
                request.setAttribute("totalPages", totalPages);
                request.setAttribute("searchName", searchName);
                request.setAttribute("status", status);
                request.setAttribute("deleteWarnings", deleteWarnings);
                request.getRequestDispatcher(redirect).forward(request, response);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving grades", e);
            request.setAttribute("error", "Lỗi khi tải danh sách khối lớp: " + e.getMessage());
            request.getRequestDispatcher(redirect).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}