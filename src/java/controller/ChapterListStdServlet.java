package controller;

import dal.ChapterDAO;
import dal.StudentPackageDAO;
import dal.SubjectDAO;
import dal.GradeDAO;
import dal.LessonDAO;
import model.Chapter;
import model.Subject;
import model.Lesson;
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

@WebServlet("/chapterListStd")
public class ChapterListStdServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ChapterListStdServlet.class.getName());
    private static final int PAGE_SIZE = 6;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // Parse parameters
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName").trim() : "";
            String status = request.getParameter("status") != null ? request.getParameter("status") : "";
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            if (page < 1) page = 1;

            // Check user authentication and role
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || (!"Student".equals(user.getRole()) && !"Content Manager".equals(user.getRole()))) {
                response.sendRedirect("loginuserv.jsp");
                return;
            }

            // For Student role, force status to "Active" unless it's Content Manager
            if ("Student".equals(user.getRole())) {
                status = "Active"; // Only show active chapters for students
            }

            // Verify subject access
            StudentPackageDAO spDAO = new StudentPackageDAO();
            List<Integer> accessibleSubjectIds = spDAO.getAccessibleSubjectIds(user.getUserId(), gradeId);
            if (!accessibleSubjectIds.contains(subjectId)) {
                request.setAttribute("error", "You do not have access to this subject.");
                request.getRequestDispatcher("subjectListByGrade?gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Fetch subject name
            SubjectDAO subjectDAO = new SubjectDAO();
            String subjectName = subjectDAO.getSubjectNameById(subjectId);
            if (subjectName == null) {
                request.setAttribute("error", "Subject not found.");
                request.getRequestDispatcher("subjectListByGrade?gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Fetch chapters with pagination
            ChapterDAO chapterDAO = new ChapterDAO();
            List<Chapter> chapters = chapterDAO.selectAllFilteredWithPagination(searchName, String.valueOf(subjectId), status, page, PAGE_SIZE);
            int totalChapters = chapterDAO.countFilteredChapters(searchName, String.valueOf(subjectId), status);
            int totalPages = (int) Math.ceil((double) totalChapters / PAGE_SIZE);

            // Fetch sidebar data
            GradeDAO gradeDAO = new GradeDAO();
            String gradeName = gradeDAO.getGradeNameById(gradeId);
            if (gradeName == null) {
                throw new SQLException("Grade not found.");
            }

            // Fetch subjects for sidebar
            List<Subject> subjects = subjectDAO.selectAllFiltered("", String.valueOf(gradeId), "");

            // Create chapter map for sidebar
            Map<Integer, List<Chapter>> chapterMap = new HashMap<>();
            List<Chapter> subjectChapters = chapterDAO.selectAllFiltered("", String.valueOf(subjectId), "Student".equals(user.getRole()) ? "Active" : "");
            chapterMap.put(subjectId, subjectChapters);

            // Create lesson map for sidebar
            Map<Integer, List<Lesson>> lessonMap = new HashMap<>();
            LessonDAO lessonDAO = new LessonDAO();
            for (Chapter chapter : subjectChapters) {
                List<Lesson> lessons = lessonDAO.selectByChapterId(chapter.getChapterId());
                lessonMap.put(chapter.getChapterId(), lessons);
            }

            // Set request attributes for chapter list
            request.setAttribute("chapters", chapters);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("searchName", searchName);
            request.setAttribute("status", status);
            request.setAttribute("subjectName", subjectName);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);

            // Set request attributes for sidebar
            request.setAttribute("gradeName", gradeName);
            request.setAttribute("subjects", subjects);
            request.setAttribute("chapterMap", chapterMap);
            request.setAttribute("lessonMap", lessonMap);

            // Forward to JSP
            request.getRequestDispatcher("chapterListStd.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid subjectId, gradeId, or page parameter", e);
            request.setAttribute("error", "Invalid subject or grade ID.");
            request.getRequestDispatcher("subjectListByGrade?gradeId=" + request.getParameter("gradeId")).forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading data", e);
            request.setAttribute("error", "Error loading data: " + e.getMessage());
            request.getRequestDispatcher("subjectListByGrade?gradeId=" + request.getParameter("gradeId")).forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}