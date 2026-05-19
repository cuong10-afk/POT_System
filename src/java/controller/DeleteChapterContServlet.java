package controller;

import dal.LessonDAO;
import dal.ChapterDAO;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Chapter;

@WebServlet("/deleteChapterCont")
public class DeleteChapterContServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(DeleteChapterContServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (!"Content Manager".equals(user.getRole())) {
            session.setAttribute("error", "Access denied. Content Manager role required.");
            response.sendRedirect("index.jsp");
            return;
        }

        try {
            int chapterId = Integer.parseInt(request.getParameter("chapterId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));

            LessonDAO lessonDAO = new LessonDAO();
            ChapterDAO chapterDAO = new ChapterDAO();

            // Kiểm tra trạng thái Inactive
            Chapter chapter = chapterDAO.getById(chapterId);
            if (chapter == null || !"Inactive".equals(chapter.getStatus())) {
                session.setAttribute("error", "Only inactive chapters can be deleted.");
                response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId);
                return;
            }

            // Kiểm tra điều kiện xóa (không có bài học)
            String deletionError = lessonDAO.getChapterDeletionError(chapterId);
            if (deletionError != null) {
                session.setAttribute("error", deletionError);
                response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId);
                return;
            }

            // Xóa chương
            chapterDAO.delete(chapterId);
            session.setAttribute("success", "Chapter deleted successfully.");
            response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId);
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid chapter ID.");
            response.sendRedirect("chapterListCont?subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId"));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting chapter", e);
            session.setAttribute("error", "Error deleting chapter: " + e.getMessage());
            response.sendRedirect("chapterListCont?subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId"));
        }
    }
}