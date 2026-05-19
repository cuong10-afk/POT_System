package controller;

import dal.QuestionReportDAO;
import model.QuestionReport;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.logging.Logger;
import java.util.logging.Level;

@WebServlet("/searchReports")
public class SearchReportServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(SearchReportServlet.class.getName());
    private static final int PAGE_SIZE = 10; // Number of reports per page

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            QuestionReportDAO dao = new QuestionReportDAO();
            // Get page parameter, default to 1 if not provided
            String pageParam = request.getParameter("page");
            int currentPage = (pageParam != null && !pageParam.isEmpty()) ? Integer.parseInt(pageParam) : 1;
            if (currentPage < 1) currentPage = 1;

            // Fetch paginated reports
            List<QuestionReport> reports = dao.getReportsPaginated(currentPage, PAGE_SIZE);
            LOGGER.log(Level.INFO, "Total reports retrieved: " + reports.size());

            // Apply filters
            String userIdParam = request.getParameter("userId");
            String reportDateParam = request.getParameter("reportDate");
            String statusParam = request.getParameter("status");
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            if (userIdParam != null && !userIdParam.isEmpty()) {
                try {
                    int userId = Integer.parseInt(userIdParam);
                    reports.removeIf(report -> report.getUserId() != userId);
                } catch (NumberFormatException e) {
                    LOGGER.log(Level.WARNING, "Invalid userId: " + userIdParam, e);
                }
            }
            if (reportDateParam != null && !reportDateParam.isEmpty()) {
                try {
                    java.util.Date date = dateFormat.parse(reportDateParam);
                    java.sql.Date sqlDate = new java.sql.Date(date.getTime());
                    reports.removeIf(report -> !report.getReportDate().toLocalDateTime().toLocalDate().equals(sqlDate.toLocalDate()));
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Invalid reportDate: " + reportDateParam, e);
                }
            }
            if (statusParam != null && !statusParam.isEmpty()) {
                reports.removeIf(report -> !report.getStatus().equals(statusParam));
            }

            // Calculate pagination details
            int totalReports = dao.getTotalReports();
            int totalPages = (int) Math.ceil((double) totalReports / PAGE_SIZE);
            if (totalPages == 0) totalPages = 1; // Ensure at least one page

            LOGGER.log(Level.INFO, "Reports after filtering: " + reports.size());
            request.setAttribute("reports", reports);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("/viewListReport.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error processing search", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error processing search: " + e.getMessage());
        }
    }
}