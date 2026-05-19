package controller;

import dal.ChapterDAO;
import dal.DBContext;
import model.Chapter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.*;

@WebServlet("/deleteChapter")
public class DeleteChapterServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int chapterId = Integer.parseInt(request.getParameter("chapterId"));
        ChapterDAO chapterDAO = new ChapterDAO();
        try {
            Chapter chapter = chapterDAO.getById(chapterId);
            if (chapter == null) {
                request.setAttribute("error", "Chương không tồn tại.");
            } else if (!"Inactive".equals(chapter.getStatus())) {
                request.setAttribute("error", "Chỉ có thể xóa chương ở trạng thái Inactive.");
            } else {
                int lessonCount = chapterDAO.countLessons(chapterId);
                if (lessonCount > 0) {
                    request.setAttribute("error", "Không thể xóa chương này vì còn " + lessonCount + " bài học liên quan.");
                } else {
                    // Xóa dữ liệu liên quan
                    String deleteTests = "DELETE FROM Test WHERE lesson_id IN (SELECT lesson_id FROM Lesson WHERE chapter_id = ?)";
                    try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(deleteTests)) {
                        stmt.setInt(1, chapterId);
                        stmt.executeUpdate();
                    }
                    String deleteLessons = "DELETE FROM Lesson WHERE chapter_id = ?";
                    try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(deleteLessons)) {
                        stmt.setInt(1, chapterId);
                        stmt.executeUpdate();
                    }
                    // Xóa chương
                    chapterDAO.delete(chapterId);
                    response.sendRedirect("chapterList");
                    return;
                }
            }
            request.getRequestDispatcher("chapterList").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi xóa chương: " + e.getMessage());
            request.getRequestDispatcher("chapterList").forward(request, response);
        }
    }
}