package controller;

import dal.GradeDAO;
import dal.SubjectDAO;
import model.Grade;
import model.Subject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/addSubject")
public class AddSubjectServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            GradeDAO gradeDAO = new GradeDAO();
            List<Grade> grades = gradeDAO.selectAll();
            request.setAttribute("grades", grades);
            request.getRequestDispatcher("/addSubject.jsp").forward(request, response);
        } catch (SQLException e) {
            Logger.getLogger(AddSubjectServlet.class.getName()).log(Level.SEVERE, null, e);
            request.setAttribute("error", "Lỗi khi lấy danh sách khối lớp: " + e.getMessage());
            request.getRequestDispatcher("/addSubject.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String subjectName = request.getParameter("subjectName");
        String image = request.getParameter("image");
        int gradeId;
        try {
            gradeId = Integer.parseInt(request.getParameter("gradeId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID khối lớp không hợp lệ.");
            forwardWithGrades(request, response);
            return;
        }

        SubjectDAO subjectDAO = new SubjectDAO();
        try {
            if (subjectName == null || subjectName.trim().isEmpty()) {
                throw new SQLException("Tên môn học không được để trống.");
            }
            if (subjectDAO.checkSubjectNameExists(subjectName, gradeId)) {
                throw new SQLException("Tên môn học đã tồn tại trong khối lớp này!");
            }
            Subject newSubject = new Subject(0, subjectName, gradeId, "Active", null, null, image);
            subjectDAO.insert(newSubject);
            response.sendRedirect("subjectList");
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi thêm môn học: " + e.getMessage());
            forwardWithGrades(request, response);
        }
    }

    private void forwardWithGrades(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            GradeDAO gradeDAO = new GradeDAO();
            List<Grade> grades = gradeDAO.selectAll();
            request.setAttribute("grades", grades);
        } catch (SQLException e) {
            Logger.getLogger(AddSubjectServlet.class.getName()).log(Level.SEVERE, null, e);
            request.setAttribute("error", request.getAttribute("error") + "; Lỗi phụ: " + e.getMessage());
        }
        request.getRequestDispatcher("/addSubject.jsp").forward(request, response);
    }
}