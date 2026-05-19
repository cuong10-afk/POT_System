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

@WebServlet("/editGrade")
public class EditGradeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int gradeId;
        try {
            gradeId = Integer.parseInt(request.getParameter("gradeId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID khối lớp không hợp lệ.");
            request.getRequestDispatcher("/editGrade.jsp").forward(request, response);
            return;
        }

        GradeDAO gradeDAO = new GradeDAO();
        try {
            Grade grade = gradeDAO.getById(gradeId);
            if (grade == null) {
                throw new SQLException("Không tìm thấy khối lớp với ID: " + gradeId);
            }
            request.setAttribute("grade", grade);
            request.getRequestDispatcher("/editGrade.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi lấy thông tin khối lớp: " + e.getMessage());
            request.getRequestDispatcher("/editGrade.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int gradeId;
        try {
            gradeId = Integer.parseInt(request.getParameter("gradeId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID khối lớp không hợp lệ.");
            request.getRequestDispatcher("/editGrade.jsp").forward(request, response);
            return;
        }

        String gradeName = request.getParameter("gradeName");
        String status = request.getParameter("status");

        GradeDAO gradeDAO = new GradeDAO();
        try {
            Grade grade = gradeDAO.getById(gradeId);
            if (grade == null) {
                throw new SQLException("Không tìm thấy khối lớp với ID: " + gradeId);
            }
            if (gradeName == null || gradeName.trim().isEmpty()) {
                throw new SQLException("Tên khối lớp không được để trống.");
            }
            if (!gradeName.matches("^[a-zA-Z0-9\\s]{1,50}$")) {
                throw new SQLException("Tên khối lớp chỉ chứa chữ cái, số, khoảng trắng, tối đa 50 ký tự.");
            }
            if (gradeDAO.checkGradeNameExists(gradeName, gradeId)) {
                throw new SQLException("Tên khối lớp đã tồn tại!");
            }
            grade.setGradeName(gradeName);
            grade.setStatus(status);

            gradeDAO.update(grade);
            response.sendRedirect("gradeList");
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi cập nhật khối lớp: " + e.getMessage());
            try {
                request.setAttribute("grade", gradeDAO.getById(gradeId));
            } catch (SQLException ex) {
                request.setAttribute("error", request.getAttribute("error") + "; Lỗi phụ: " + ex.getMessage());
            }
            request.getRequestDispatcher("/editGrade.jsp").forward(request, response);
        }
    }
}