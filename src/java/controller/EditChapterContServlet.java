package controller;

import dal.ChapterDAO;
import model.Chapter;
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

@WebServlet("/editChapterCont")
public class EditChapterContServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(EditChapterContServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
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

            ChapterDAO chapterDAO = new ChapterDAO();
            Chapter chapter = chapterDAO.getById(chapterId);
            if (chapter == null) {
                session.setAttribute("error", "Chapter not found.");
                response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId);
                return;
            }
            request.setAttribute("chapter", chapter);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.getRequestDispatcher("editChapterCont.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid chapter ID.");
            response.sendRedirect("chapterListCont?subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId"));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving chapter", e);
            session.setAttribute("error", "Error loading chapter: " + e.getMessage());
            response.sendRedirect("chapterListCont?subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId"));
        }
    }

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
            String chapterName = request.getParameter("chapterName");
            String newStatus = request.getParameter("status");

            if (chapterName == null || chapterName.trim().isEmpty()) {
                session.setAttribute("error", "Chapter name is required.");
                doGet(request, response);
                return;
            }
            if (!"Active".equals(newStatus) && !"Inactive".equals(newStatus)) {
                session.setAttribute("error", "Invalid status.");
                doGet(request, response);
                return;
            }

            ChapterDAO chapterDAO = new ChapterDAO();
            if (chapterDAO.checkChapterNameExists(chapterName, subjectId, chapterId)) {
                session.setAttribute("error", "Chapter name already exists for this subject.");
                doGet(request, response);
                return;
            }

            Chapter chapter = chapterDAO.getById(chapterId);
            if (chapter == null) {
                session.setAttribute("error", "Chapter not found.");
                response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId);
                return;
            }

            String oldStatus = chapter.getStatus();
            Timestamp oldInactiveDate = chapter.getInactiveDate();

            chapter.setChapterName(chapterName);
            chapter.setStatus(newStatus);

            // Gọi update để cập nhật các trường, nhưng inactive_date sẽ bị ghi đè bởi GETDATE()
            chapterDAO.update(chapter);

            // Điều chỉnh inactive_date nếu cần
            if ("Inactive".equals(newStatus) && "Inactive".equals(oldStatus)) {
                // Trạng thái vẫn là Inactive: khôi phục inactive_date cũ
                chapterDAO.updateInactiveDate(chapterId, oldInactiveDate);
            } else if ("Inactive".equals(newStatus) && "Active".equals(oldStatus)) {
                // Chuyển từ Active sang Inactive: đặt inactive_date mới
                chapterDAO.updateInactiveDate(chapterId, new Timestamp(System.currentTimeMillis()));
            } else if ("Active".equals(newStatus)) {
                // Chuyển sang Active: đảm bảo inactive_date là null (update đã làm việc này)
                chapterDAO.updateInactiveDate(chapterId, null);
            }

            session.setAttribute("success", "Chapter updated successfully.");
            response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId);
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid chapter ID.");
            response.sendRedirect("chapterListCont?subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId"));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating chapter", e);
            session.setAttribute("error", "Error updating chapter: " + e.getMessage());
            doGet(request, response);
        }
    }
}