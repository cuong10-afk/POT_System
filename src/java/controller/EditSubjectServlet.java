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

@WebServlet("/editSubject")
public class EditSubjectServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            SubjectDAO subjectDAO = new SubjectDAO();
            Subject subject = subjectDAO.getSubjectById(subjectId);
            if (subject == null) {
                request.setAttribute("error", "Môn học không tồn tại.");
                request.getRequestDispatcher("/subjectList").forward(request, response);
                return;
            }
            GradeDAO gradeDAO = new GradeDAO();
            List<Grade> grades = gradeDAO.selectAll();
            request.setAttribute("subject", subject);
            request.setAttribute("grades", grades);
            request.getRequestDispatcher("/editSubject.jsp").forward(request, response);
        } catch (SQLException e) {
            Logger.getLogger(EditSubjectServlet.class.getName()).log(Level.SEVERE, null, e);
            request.setAttribute("error", "Lỗi khi lấy thông tin môn học: " + e.getMessage());
            request.getRequestDispatcher("/subjectList").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int subjectId = Integer.parseInt(request.getParameter("subjectId"));
        String subjectName = request.getParameter("subjectName");
        String image = request.getParameter("image");
        int gradeId;
        String status = request.getParameter("status");

        try {
            gradeId = Integer.parseInt(request.getParameter("gradeId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID khối lớp không hợp lệ.");
            forwardWithData(request, response, subjectId);
            return;
        }

        SubjectDAO subjectDAO = new SubjectDAO();
        try {
            if (subjectName == null || subjectName.trim().isEmpty()) {
                throw new SQLException("Tên môn học không được để trống.");
            }
            if (subjectDAO.checkSubjectNameExists(subjectName, gradeId, subjectId)) {
                throw new SQLException("Tên môn học đã tồn tại trong khối lớp này!");
            }
            Subject updatedSubject = new Subject(subjectId, subjectName, gradeId, status, null, null, image);
            subjectDAO.update(updatedSubject);
            response.sendRedirect("subjectList");
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi sửa môn học: " + e.getMessage());
            forwardWithData(request, response, subjectId);
        }
    }

    private void forwardWithData(HttpServletRequest request, HttpServletResponse response, int subjectId)
            throws ServletException, IOException {
        try {
            SubjectDAO subjectDAO = new SubjectDAO();
            GradeDAO gradeDAO = new GradeDAO();
            Subject subject = subjectDAO.getSubjectById(subjectId);
            List<Grade> grades = gradeDAO.selectAll();
            request.setAttribute("subject", subject);
            request.setAttribute("grades", grades);
        } catch (SQLException e) {
            Logger.getLogger(EditSubjectServlet.class.getName()).log(Level.SEVERE, null, e);
            request.setAttribute("error", request.getAttribute("error") + "; Lỗi phụ: " + e.getMessage());
        }
        request.getRequestDispatcher("/editSubject.jsp").forward(request, response);
    }
}