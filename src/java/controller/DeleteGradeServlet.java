package controller;

import dal.GradeDAO;
import model.Grade;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/deleteGrade")
public class DeleteGradeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int gradeId;
        try {
            gradeId = Integer.parseInt(request.getParameter("gradeId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID khối lớp không hợp lệ.");
            request.getRequestDispatcher("/gradeList.jsp").forward(request, response);
            return;
        }

        GradeDAO gradeDAO = new GradeDAO();
        try {
            Grade grade = gradeDAO.getById(gradeId);
            if (grade == null) {
                request.setAttribute("error", "Khối lớp không tồn tại.");
            } else if (!"Inactive".equals(grade.getStatus())) {
                request.setAttribute("error", "Khối lớp phải ở trạng thái Inactive để xóa.");
            } else {
                int subjectCount = gradeDAO.countSubjects(gradeId);
                if (subjectCount > 0) {
                    request.setAttribute("error", "Không thể xóa vì có " + subjectCount + " môn học liên quan.");
                } else {
                    gradeDAO.delete(gradeId);
                    response.sendRedirect("gradeList");
                    return;
                }
            }
            request.getRequestDispatcher("/gradeList.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi cơ sở dữ liệu: " + e.getMessage());
            request.getRequestDispatcher("/gradeList.jsp").forward(request, response);
        }
    }
}