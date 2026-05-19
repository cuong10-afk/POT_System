package controller;

import dal.LessonDAO;
import dal.ChapterDAO;
import dal.GradeDAO;
import dal.SubjectDAO;
import model.Lesson;
import model.User;
import model.Subject;
import model.Chapter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/lessonListCont")
public class LessonListContServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(LessonListContServlet.class.getName());
    private static final int PAGE_SIZE = 6;
    private static final int MAX_SEARCH_LENGTH = 100;

    private boolean isAuthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("loginuserv.jsp");
            return false;
        }
        User user = (User) session.getAttribute("user");
        if (!"Content Manager".equals(user.getRole())) {
            request.setAttribute("error", "Access denied. Content Manager role required.");
            response.sendRedirect("index.jsp");
            return false;
        }
        return true;
    }

    private int validateIntParam(String param, String errorMessage) throws ServletException {
        if (param == null || param.trim().isEmpty()) {
            throw new ServletException(errorMessage);
        }
        try {
            int value = Integer.parseInt(param);
            if (value <= 0) {
                throw new ServletException(errorMessage);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ServletException(errorMessage);
        }
    }

    private int validatePageParam(String pageParam) {
        if (pageParam == null || pageParam.trim().isEmpty()) {
            return 1;
        }
        try {
            int page = Integer.parseInt(pageParam);
            return Math.max(1, page);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private String validateSearchName(String searchName) {
        if (searchName == null || searchName.trim().isEmpty()) {
            return "";
        }
        String trimmed = searchName.trim();
        return trimmed.length() > MAX_SEARCH_LENGTH ? trimmed.substring(0, MAX_SEARCH_LENGTH) : trimmed;
    }

    private String validateStatusFilter(String statusFilter) {
        if (statusFilter == null || statusFilter.isEmpty() || statusFilter.equals("Active") || statusFilter.equals("Inactive")) {
            return statusFilter == null ? "" : statusFilter;
        }
        return "";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request, response)) {
            return;
        }
        try {
            // Validate parameters
            int chapterId = validateIntParam(request.getParameter("chapterId"), "Invalid chapter ID.");
            int subjectId = validateIntParam(request.getParameter("subjectId"), "Invalid subject ID.");
            int gradeId = validateIntParam(request.getParameter("gradeId"), "Invalid grade ID.");
            int page = validatePageParam(request.getParameter("page"));
            String searchName = validateSearchName(request.getParameter("searchName"));
            String statusFilter = validateStatusFilter(request.getParameter("statusFilter"));

            LessonDAO lessonDAO = new LessonDAO();
            ChapterDAO chapterDAO = new ChapterDAO();
            GradeDAO gradeDAO = new GradeDAO();
            SubjectDAO subjectDAO = new SubjectDAO();

            // Get total lessons for pagination
            int totalLessons = lessonDAO.countLessons(chapterId, searchName, statusFilter);
            int totalPages = (int) Math.ceil((double) totalLessons / PAGE_SIZE);

            // Adjust page if invalid
            if (page > totalPages && totalPages > 0) {
                page = totalPages;
            }

            // Get lessons for current page
            List<Lesson> lessons = lessonDAO.searchLessons(searchName, chapterId, statusFilter, page, PAGE_SIZE);

            // Get chapter name
            String chapterName = chapterDAO.getChapterNameById(chapterId);
            if (chapterName == null) {
                throw new SQLException("Chapter not found.");
            }

            // Get sidebar data
            String gradeName = gradeDAO.getGradeNameById(gradeId);
            if (gradeName == null) {
                throw new SQLException("Grade not found.");
            }

            // Get subjects
            List<Subject> subjects = subjectDAO.selectAllFiltered("", String.valueOf(gradeId), "");

            // Create maps for chapters and lessons
            Map<Integer, List<Chapter>> chapterMap = new HashMap<>();
            Map<Integer, List<Lesson>> lessonMap = new HashMap<>();

            // Populate chapters for selected subject
            if (subjectId > 0) {
                List<Chapter> chapters = chapterDAO.selectAllFiltered("", String.valueOf(subjectId), "");
                chapterMap.put(subjectId, chapters);

                // Populate lessons for selected chapter
                if (chapterId > 0) {
                    List<Lesson> chapterLessons = lessonDAO.selectByChapterId(chapterId);
                    lessonMap.put(chapterId, chapterLessons);
                }
            }

            // Set request attributes
            request.setAttribute("lessons", lessons);
            request.setAttribute("chapterName", chapterName);
            request.setAttribute("chapterId", chapterId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("searchName", searchName);
            request.setAttribute("statusFilter", statusFilter);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            // Sidebar attributes
            request.setAttribute("gradeName", gradeName);
            request.setAttribute("subjects", subjects);
            request.setAttribute("chapterMap", chapterMap);
            request.setAttribute("lessonMap", lessonMap);

            request.getRequestDispatcher("lessonListCont.jsp").forward(request, response);
        } catch (ServletException e) {
            LOGGER.warning("Invalid parameter: " + e.getMessage());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("chapterListCont.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving lessons or sidebar data", e);
            request.setAttribute("error", "Error loading data: " + e.getMessage());
            request.getRequestDispatcher("chapterListCont.jsp").forward(request, response);
        }
    }
}