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

@WebServlet("/addChapter")
public class AddChapterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SubjectDAO subjectDAO = new SubjectDAO();
        try {
            List<Subject> subjects = subjectDAO.selectAll();
            request.setAttribute("subjects", subjects);
            request.getRequestDispatcher("/addChapter.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi lấy danh sách môn học: " + e.getMessage());
            request.getRequestDispatcher("/addChapter.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String chapterName = request.getParameter("chapterName");
        int subjectId;
        try {
            subjectId = Integer.parseInt(request.getParameter("subjectId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID môn học không hợp lệ.");
            forwardWithSubjects(request, response);
            return;
        }

        ChapterDAO chapterDAO = new ChapterDAO();
        try {
            if (chapterName == null || chapterName.trim().isEmpty()) {
                throw new SQLException("Tên chương không được để trống.");
            }
            if (chapterDAO.checkChapterNameExists(chapterName, subjectId)) {
                throw new SQLException("Tên chương đã tồn tại trong môn học này!");
            }
            Chapter chapter = new Chapter(0, chapterName, subjectId, "Active", null, null);
            chapterDAO.insert(chapter);
            response.sendRedirect("chapterList");
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi thêm chương: " + e.getMessage());
            forwardWithSubjects(request, response);
        }
    }

    private void forwardWithSubjects(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SubjectDAO subjectDAO = new SubjectDAO();
        try {
            List<Subject> subjects = subjectDAO.selectAll();
            request.setAttribute("subjects", subjects);
        } catch (SQLException ex) {
            request.setAttribute("error", request.getAttribute("error") + "; Lỗi phụ: " + ex.getMessage());
        }
        request.getRequestDispatcher("/addChapter.jsp").forward(request, response);
    }
}