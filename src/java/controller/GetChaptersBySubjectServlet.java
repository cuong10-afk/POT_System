package controller;

import model.*;
import dal.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/getChaptersBySubject")
public class GetChaptersBySubjectServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<option value=\"\">Tất cả chương</option>");

        String subjectIdStr = request.getParameter("subjectId");
        if (subjectIdStr != null && !subjectIdStr.isEmpty()) {
            try {
                int subjectId = Integer.parseInt(subjectIdStr);
                ChapterDAO chapterDAO = new ChapterDAO();
                List<Chapter> chapters = chapterDAO.selectBySubjectId(subjectId);
                for (Chapter chapter : chapters) {
                    out.println("<option value=\"" + chapter.getChapterId() + "\">" + chapter.getChapterName() + "</option>");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                out.println("<option value=\"\">Lỗi khi tải chương</option>");
            } catch (NumberFormatException e) {
                out.println("<option value=\"\">ID môn học không hợp lệ</option>");
            }
        }
    }
}