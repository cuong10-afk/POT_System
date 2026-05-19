package controller;

import dal.LessonDAO;
import dal.StudentPackageDAO;
import dal.ChapterDAO;
import dal.SubjectDAO;
import dal.GradeDAO;
import model.Lesson;
import model.User;
import model.Chapter;
import model.Subject;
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

@WebServlet("/lessonListStd")
public class LessonListStdServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(LessonListStdServlet.class.getName());
    private static final int PAGE_SIZE = 6;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // Parse parameters
            int chapterId = Integer.parseInt(request.getParameter("chapterId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName").trim() : "";
            String status = request.getParameter("status") != null ? request.getParameter("status") : "";
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            if (page < 1) page = 1;

            // Check user authentication and role
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !("Student".equals(user.getRole()) || "Content Manager".equals(user.getRole()))) {
                response.sendRedirect("loginuserv.jsp");
                return;
            }

            // Verify subject access
            StudentPackageDAO spDAO = new StudentPackageDAO();
            List<Integer> accessibleSubjectIds = spDAO.getAccessibleSubjectIds(user.getUserId(), gradeId);
            if (!accessibleSubjectIds.contains(subjectId)) {
                request.setAttribute("error", "You do not have access to this subject.");
                request.getRequestDispatcher("subjectListByGrade?gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Fetch chapter name
            ChapterDAO chapterDAO = new ChapterDAO();
            String chapterName = chapterDAO.getChapterNameById(chapterId);
            if (chapterName == null) {
                request.setAttribute("error", "Chapter not found.");
                request.getRequestDispatcher("chapterListStd?subjectId=" + subjectId + "&gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Set status filter based on user role
            String lessonStatusFilter = status;
            if ("Student".equals(user.getRole()) && status.isEmpty()) {
                lessonStatusFilter = "Active"; // Only show Active lessons for Students
            }

            // Fetch lessons with search filters and pagination
            LessonDAO lessonDAO = new LessonDAO();
            List<Lesson> lessons = lessonDAO.searchLessons(searchName, chapterId, lessonStatusFilter, page, PAGE_SIZE);
            int totalLessons = lessonDAO.countLessons(chapterId, searchName, lessonStatusFilter);
            int totalPages = (int) Math.ceil((double) totalLessons / PAGE_SIZE);

            // Fetch sidebar data
            GradeDAO gradeDAO = new GradeDAO();
            String gradeName = gradeDAO.getGradeNameById(gradeId);
            if (gradeName == null) {
                throw new SQLException("Grade not found.");
            }

            // Fetch subjects for sidebar
            SubjectDAO subjectDAO = new SubjectDAO();
            List<Subject> subjects = subjectDAO.selectAllFiltered("", String.valueOf(gradeId), "");

            // Create chapter map for sidebar
            Map<Integer, List<Chapter>> chapterMap = new HashMap<>();
            List<Chapter> subjectChapters = chapterDAO.selectAllFiltered("", String.valueOf(subjectId), "");
            chapterMap.put(subjectId, subjectChapters);

            // Create lesson map for sidebar
            Map<Integer, List<Lesson>> lessonMap = new HashMap<>();
            for (Chapter chapter : subjectChapters) {
                List<Lesson> chapterLessons = lessonDAO.selectByChapterId(chapter.getChapterId());
                lessonMap.put(chapter.getChapterId(), chapterLessons);
            }

            // Set request attributes for lesson list
            request.setAttribute("lessons", lessons);
            request.setAttribute("chapterId", chapterId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("searchName", searchName);
            request.setAttribute("status", status);
            request.setAttribute("chapterName", chapterName);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);

            // Set request attributes for sidebar
            request.setAttribute("gradeName", gradeName);
            request.setAttribute("subjects", subjects);
            request.setAttribute("chapterMap", chapterMap);
            request.setAttribute("lessonMap", lessonMap);

            // Forward to JSP
            request.getRequestDispatcher("lessonListStd.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid chapterId, subjectId, gradeId, or page parameter", e);
            request.setAttribute("error", "Invalid parameters.");
            request.getRequestDispatcher("chapterListStd?subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId")).forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading data", e);
            request.setAttribute("error", "Error loading data: " + e.getMessage());
            request.getRequestDispatcher("chapterListStd?subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId")).forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}