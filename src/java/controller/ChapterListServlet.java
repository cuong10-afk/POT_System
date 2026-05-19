package controller;

import dal.ChapterDAO;
import dal.SubjectDAO;
import model.Chapter;
import model.Subject;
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

@WebServlet("/chapterList")
public class ChapterListServlet extends HttpServlet {

    private static final int PAGE_SIZE = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ChapterDAO chapterDAO = new ChapterDAO();
        SubjectDAO subjectDAO = new SubjectDAO();
        List<Chapter> allChapters = new ArrayList<>();
        try {
            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName").trim() : "";
            String subjectId = request.getParameter("subjectId") != null ? request.getParameter("subjectId").trim() : "";
            String status = request.getParameter("status") != null ? request.getParameter("status").trim() : "";

            allChapters = chapterDAO.selectAllFiltered(searchName, subjectId, status);
            List<Subject> subjects = subjectDAO.selectAll();
            if (allChapters.isEmpty()) {
                request.setAttribute("error", "Không tìm thấy chương nào.");
            }

            int totalChapters = allChapters.size();
            int totalPages = (int) Math.ceil((double) totalChapters / PAGE_SIZE);

            int currentPage = 1;
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isEmpty()) {
                currentPage = Integer.parseInt(pageParam);
            }
            if (currentPage < 1) {
                currentPage = 1;
            }
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            int startIndex = (currentPage - 1) * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, totalChapters);
            List<Chapter> chapters = totalChapters > 0 ? allChapters.subList(startIndex, endIndex) : new ArrayList<>();

            Map<Integer, String> deleteWarnings = new HashMap<>();
            for (Chapter chapter : chapters) {
                if ("Inactive".equals(chapter.getStatus()) && chapter.getInactiveDate() != null && chapter.getDeletedDate() == null) {
                    long daysInactive = ChronoUnit.DAYS.between(chapter.getInactiveDate().toInstant(), Instant.now());
                    if (daysInactive >= 25 && daysInactive < 30) {
                        long daysRemaining = 30 - daysInactive;
                        deleteWarnings.put(chapter.getChapterId(), "Sắp đến hạn xóa: còn " + daysRemaining + " ngày.");
                    }
                }
            }

            request.setAttribute("chapters", chapters);
            request.setAttribute("subjects", subjects);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("searchName", searchName);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("status", status);
            request.setAttribute("deleteWarnings", deleteWarnings);
            request.getRequestDispatcher("chapterList.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi tải danh sách chương: " + e.getMessage());
            request.getRequestDispatcher("chapterList.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}