package controller;

import model.*;
import dal.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/lessonList")
public class LessonListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String searchName = request.getParameter("searchName");
        String gradeIdStr = request.getParameter("gradeId");
        String subjectIdStr = request.getParameter("subjectId");
        String chapterIdStr = request.getParameter("chapterId");
        String status = request.getParameter("status");
        int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
        int pageSize = 8;

        Integer gradeId = gradeIdStr != null && !gradeIdStr.isEmpty() ? Integer.parseInt(gradeIdStr) : null;
        Integer subjectId = subjectIdStr != null && !subjectIdStr.isEmpty() ? Integer.parseInt(subjectIdStr) : null;
        Integer chapterId = chapterIdStr != null && !chapterIdStr.isEmpty() ? Integer.parseInt(chapterIdStr) : null;

        LessonDAO lessonDAO = new LessonDAO();
        GradeDAO gradeDAO = new GradeDAO();
        try {
            List<Lesson> lessons = lessonDAO.searchLessons(searchName, gradeId, subjectId, chapterId, status, page, pageSize);
            List<Grade> gradeList = gradeDAO.getActiveGrades();
            int totalLessons = lessonDAO.countLessons(searchName, gradeId, subjectId, chapterId, status);
            int totalPages = (int) Math.ceil((double) totalLessons / pageSize);

            request.setAttribute("lessons", lessons);
            request.setAttribute("gradeList", gradeList);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Lỗi khi tải danh sách bài học: " + e.getMessage());
        }

        request.getRequestDispatcher("lessonListApr.jsp").forward(request, response);
    }
}
