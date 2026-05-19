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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/subjectList")
public class SubjectListServlet extends HttpServlet {
    private static final int PAGE_SIZE = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SubjectDAO subjectDAO = new SubjectDAO();
        GradeDAO gradeDAO = new GradeDAO();
        List<Subject> allSubjects = new ArrayList<>();
        try {
            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName").trim() : "";
            String gradeId = request.getParameter("gradeId") != null ? request.getParameter("gradeId") : "";
            String status = request.getParameter("status") != null ? request.getParameter("status") : "";

            allSubjects = subjectDAO.selectAllFiltered(searchName, gradeId, status);
            List<Grade> grades = gradeDAO.selectAll();
            request.setAttribute("grades", grades);

            int totalSubjects = allSubjects.size();
            int totalPages = (int) Math.ceil((double) totalSubjects / PAGE_SIZE);

            int currentPage = 1;
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isEmpty()) {
                currentPage = Integer.parseInt(pageParam);
            }
            if (currentPage < 1) currentPage = 1;
            if (currentPage > totalPages) currentPage = totalPages;

            int startIndex = (currentPage - 1) * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, totalSubjects);
            List<Subject> subjects = totalSubjects > 0 ? allSubjects.subList(startIndex, endIndex) : new ArrayList<>();



            request.setAttribute("subjects", subjects);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("searchName", searchName);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("status", status);

            request.getRequestDispatcher("subjectList.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi tải danh sách môn học: " + e.getMessage());
            request.getRequestDispatcher("subjectList.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}