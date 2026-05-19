package controller;

import dal.LessonDAO;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Lesson;

@WebServlet("/deleteLessonCont")
public class DeleteLessonContServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(DeleteLessonContServlet.class.getName());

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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request, response)) {
            return;
        }
        try {
            int lessonId = Integer.parseInt(request.getParameter("lessonId"));
            int chapterId = Integer.parseInt(request.getParameter("chapterId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));

            LessonDAO lessonDAO = new LessonDAO();
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null || !"Inactive".equals(lesson.getStatus())) {
                throw new SQLException("Lesson not found or not inactive.");
            }

            // Check if inactive for 30 days
            long currentTime = System.currentTimeMillis();
            long thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000;
            Timestamp inactiveDate = lesson.getInactiveDate();
            if (inactiveDate == null || inactiveDate.getTime() > currentTime - thirtyDaysInMillis) {
                request.setAttribute("error", "Lesson cannot be deleted yet. Must be inactive for at least 30 days.");
                response.sendRedirect("lessonListCont?chapterId=" + chapterId + "&subjectId=" + subjectId + "&gradeId=" + gradeId);
                return;
            }

            lessonDAO.delete(lessonId);
            request.setAttribute("success", "Lesson deleted successfully.");
            response.sendRedirect("lessonListCont?chapterId=" + chapterId + "&subjectId=" + subjectId + "&gradeId=" + gradeId);
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid lessonId: " + request.getParameter("lessonId"));
            request.setAttribute("error", "Invalid lesson ID.");
            request.getRequestDispatcher("lessonListCont.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting lesson", e);
            request.setAttribute("error", "Error deleting lesson: " + e.getMessage());
            request.getRequestDispatcher("lessonListCont.jsp").forward(request, response);
        }
    }
}