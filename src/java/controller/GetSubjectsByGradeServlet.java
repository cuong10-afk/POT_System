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

@WebServlet("/getSubjectsByGrade")
public class GetSubjectsByGradeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<option value=\"\">Tất cả môn</option>");

        String gradeIdStr = request.getParameter("gradeId");
        if (gradeIdStr != null && !gradeIdStr.isEmpty()) {
            try {
                int gradeId = Integer.parseInt(gradeIdStr);
                SubjectDAO subjectDAO = new SubjectDAO();
                List<Subject> subjects = subjectDAO.selectAllFiltered("", String.valueOf(gradeId), "Active");
                for (Subject subject : subjects) {
                    out.println("<option value=\"" + subject.getSubjectId() + "\">" + subject.getSubjectName() + "</option>");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                out.println("<option value=\"\">Lỗi khi tải môn học</option>");
            } catch (NumberFormatException e) {
                out.println("<option value=\"\">ID lớp không hợp lệ</option>");
            }
        }
    }
}