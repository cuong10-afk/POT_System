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
import java.util.List;

@WebServlet("/editChapter")
public class EditChapterServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int chapterId;
        try {
            chapterId = Integer.parseInt(request.getParameter("chapterId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID chương không hợp lệ.");
            request.getRequestDispatcher("/editChapter.jsp").forward(request, response);
            return;
        }

        ChapterDAO chapterDAO = new ChapterDAO();
        try {
            Chapter chapter = chapterDAO.getById(chapterId);
            if (chapter == null) {
                throw new SQLException("Không tìm thấy chương với ID: " + chapterId);
            }
            SubjectDAO subjectDAO = new SubjectDAO();
            List<Subject> subjects = subjectDAO.selectAll();
            request.setAttribute("chapter", chapter);
            request.setAttribute("subjects", subjects);
            request.getRequestDispatcher("/editChapter.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi lấy thông tin chương: " + e.getMessage());
            request.getRequestDispatcher("/editChapter.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int chapterId = 0;
        int subjectId;
        try {
            chapterId = Integer.parseInt(request.getParameter("chapterId"));
            subjectId = Integer.parseInt(request.getParameter("subjectId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID chương hoặc môn học không hợp lệ.");
            forwardWithSubjectsAndChapter(request, response, chapterId);
            return;
        }

        String chapterName = request.getParameter("chapterName");
        String status = request.getParameter("status");

        ChapterDAO chapterDAO = new ChapterDAO();
        try {
            Chapter chapter = chapterDAO.getById(chapterId);
            if (chapter == null) {
                throw new SQLException("Không tìm thấy chương với ID: " + chapterId);
            }
            if (chapter.getDeletedDate() != null) {
                throw new SQLException("Không thể cập nhật chương đã bị xóa.");
            }
            if (chapterName == null || chapterName.trim().isEmpty()) {
                throw new SQLException("Tên chương không được để trống.");
            }
            if (chapterDAO.checkChapterNameExists(chapterName, subjectId, chapterId)) {
                throw new SQLException("Tên chương đã tồn tại trong môn học này!");
            }
            chapter.setChapterName(chapterName);
            chapter.setSubjectId(subjectId);
            chapter.setStatus(status);

            chapterDAO.update(chapter);
            response.sendRedirect("chapterList");
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi cập nhật chương: " + e.getMessage());
            forwardWithSubjectsAndChapter(request, response, chapterId);
        }
    }

    private void forwardWithSubjectsAndChapter(HttpServletRequest request, HttpServletResponse response, int chapterId)
            throws ServletException, IOException {
        SubjectDAO subjectDAO = new SubjectDAO();
        ChapterDAO chapterDAO = new ChapterDAO();
        try {
            List<Subject> subjects = subjectDAO.selectAll();
            request.setAttribute("subjects", subjects);
            request.setAttribute("chapter", chapterDAO.getById(chapterId));
        } catch (SQLException ex) {
            request.setAttribute("error", request.getAttribute("error") + "; Lỗi phụ: " + ex.getMessage());
        }
        request.getRequestDispatcher("/editChapter.jsp").forward(request, response);
    }
}