package controller;

import dal.SubjectDAO;
import model.Subject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/deleteSubject")
public class DeleteSubjectServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int subjectId = Integer.parseInt(request.getParameter("subjectId"));
        SubjectDAO subjectDAO = new SubjectDAO();
        try {
            Subject subject = subjectDAO.getSubjectById(subjectId);
            if (!"Inactive".equals(subject.getStatus())) {
                request.setAttribute("error", "Môn học phải ở trạng thái Inactive để xóa.");
            } else {
                int chapterCount = subjectDAO.countChapters(subjectId);
                if (chapterCount > 0) {
                    request.setAttribute("error", "Không thể xóa vì có " + chapterCount + " chương học liên quan.");
                } else {
                    subjectDAO.deleteAllRelatedData(subjectId);
                    subjectDAO.delete(subjectId);
                    response.sendRedirect("subjectList");
                    return;
                }
            }
            request.getRequestDispatcher("subjectList").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi cơ sở dữ liệu: " + e.getMessage());
            request.getRequestDispatcher("/subjectList.jsp").forward(request, response);
        }
    }
}