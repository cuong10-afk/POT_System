package controller;

import dal.GradeDAO;
import dal.SubjectDAO;
import dal.ChapterDAO;
import dal.LessonDAO;
import dal.QuestionDAO;
import model.Lesson;
import model.Question;
import model.Subject;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/lessonDetailCont")
public class LessonDetailContServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(LessonDetailContServlet.class.getName());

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

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request, response)) {
            return;
        }
        try {
            // Validate parameters
            int lessonId = validateIntParam(request.getParameter("lessonId"), "Invalid lesson ID.");
            int chapterId = validateIntParam(request.getParameter("chapterId"), "Invalid chapter ID.");
            int subjectId = validateIntParam(request.getParameter("subjectId"), "Invalid subject ID.");
            int gradeId = validateIntParam(request.getParameter("gradeId"), "Invalid grade ID.");

            // Initialize DAOs
            GradeDAO gradeDAO = new GradeDAO();
            SubjectDAO subjectDAO = new SubjectDAO();
            ChapterDAO chapterDAO = new ChapterDAO();
            LessonDAO lessonDAO = new LessonDAO();
            QuestionDAO questionDAO = new QuestionDAO();

            // Get lesson details
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null) {
                request.setAttribute("error", "Không tìm thấy bài học.");
                request.getRequestDispatcher("lessonListCont.jsp").forward(request, response);
                return;
            }

            // Get questions for the lesson
            List<Question> questions = questionDAO.selectByLessonId(lessonId);

            // Get grade name
            String gradeName = gradeDAO.getGradeNameById(gradeId);
            if (gradeName == null) {
                throw new SQLException("Grade not found.");
            }

            // Get subjects
            List<Subject> subjects = subjectDAO.selectAllFiltered("", String.valueOf(gradeId), "");

            // Create maps for chapters and lessons
            Map<Integer, List<model.Chapter>> chapterMap = new HashMap<>();
            Map<Integer, List<Lesson>> lessonMap = new HashMap<>();

            // Populate chapters for the selected subject
            List<model.Chapter> chapters = chapterDAO.selectAllFiltered("", String.valueOf(subjectId), "");
            chapterMap.put(subjectId, chapters);

            // Populate lessons for the selected chapter
            List<Lesson> lessons = lessonDAO.selectByChapterId(chapterId);
            lessonMap.put(chapterId, lessons);

            // Set request attributes
            request.setAttribute("lesson", lesson);
            request.setAttribute("questions", questions);
            request.setAttribute("chapterId", chapterId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("lessonId", lessonId);
            request.setAttribute("gradeName", gradeName);
            request.setAttribute("subjects", subjects);
            request.setAttribute("chapterMap", chapterMap);
            request.setAttribute("lessonMap", lessonMap);

            // Forward to lessonDetailCont.jsp
            request.getRequestDispatcher("lessonDetailCont.jsp").forward(request, response);

        } catch (ServletException e) {
            LOGGER.log(Level.WARNING, "Invalid parameter: " + e.getMessage());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("lessonListCont.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving lesson details", e);
            request.setAttribute("error", "Error loading lesson details: " + e.getMessage());
            request.getRequestDispatcher("lessonListCont.jsp").forward(request, response);
        }
    }
}