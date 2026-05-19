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

@WebServlet("/addGrade")
public class AddGradeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("addGrade.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String gradeName = request.getParameter("gradeName");
        String imageUrl = request.getParameter("imageurl");
        GradeDAO gradeDAO = new GradeDAO();

        try {
            if (gradeName == null || gradeName.trim().isEmpty()) {
                throw new SQLException("Tên khối lớp không được để trống.");
            }
            if (!gradeName.matches("^[a-zA-Z0-9\\s]{1,50}$")) {
                throw new SQLException("Tên khối lớp chỉ chứa chữ cái, số, khoảng trắng, tối đa 50 ký tự.");
            }
            if (gradeDAO.checkGradeNameExists(gradeName)) {
                throw new SQLException("Tên khối lớp đã tồn tại!");
            }
            Grade grade = new Grade(0, gradeName, "Active", null, null , imageUrl);
            gradeDAO.insert(grade);
            response.sendRedirect("gradeList");
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi thêm khối lớp: " + e.getMessage());
            request.getRequestDispatcher("addGrade.jsp").forward(request, response);
        }
    }
}
