package controller;

import dal.GradeDAO;
import dal.SubjectDAO;
import dal.ChapterDAO;
import dal.LessonDAO;
import model.Subject;
import model.Chapter;
import model.Lesson;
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

@WebServlet(name = "SidebarSubjectDataServlet", urlPatterns = {"/sidebarSubjectData"})
public class SidebarSubjectDataServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(SidebarDataServletCont.class.getName());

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
        try {
            // Validate gradeId
            int gradeId = validateIntParam(request.getParameter("gradeId"), "Invalid grade ID.");
            int subjectId = 0;
            int chapterId = 0;

            // Validate optional parameters
            String subjectIdParam = request.getParameter("subjectId");
            String chapterIdParam = request.getParameter("chapterId");
            if (subjectIdParam != null) {
                subjectId = validateIntParam(subjectIdParam, "Invalid subject ID.");
            }
            if (chapterIdParam != null) {
                chapterId = validateIntParam(chapterIdParam, "Invalid chapter ID.");
            }

            GradeDAO gradeDAO = new GradeDAO();
            SubjectDAO subjectDAO = new SubjectDAO();
            ChapterDAO chapterDAO = new ChapterDAO();
            LessonDAO lessonDAO = new LessonDAO();

            // Get grade name
            String gradeName = gradeDAO.getGradeNameById(gradeId);
            if (gradeName == null) {
                throw new SQLException("Grade not found.");
            }

            // Get all subjects for the grade without pagination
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
                    List<Lesson> lessons = lessonDAO.selectByChapterId(chapterId);
                    lessonMap.put(chapterId, lessons);
                }
            }

            // Set request attributes
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("gradeName", gradeName);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("chapterId", chapterId);
            request.setAttribute("subjects", subjects);
            request.setAttribute("chapterMap", chapterMap);
            request.setAttribute("lessonMap", lessonMap);

            // Forward to sidebar JSP
            request.getRequestDispatcher("sidebarSubjectCont.jsp").forward(request, response);

        } catch (ServletException e) {
            LOGGER.log(Level.WARNING, "Invalid parameter: " + e.getMessage());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving sidebar data", e);
            request.setAttribute("error", "Error loading sidebar data: " + e.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }
}