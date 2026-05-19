package controller;

import dal.TestDAO;
import dal.SubjectDAO;
import model.Test;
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

@WebServlet("/testListCont2")
public class TestListCont2Servlet extends HttpServlet {
    private TestDAO testDAO = new TestDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        response.setContentType("text/html;charset=UTF-8");
        try {
            // Get parameters
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String search = request.getParameter("search");
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            int pageSize = 4;

            // Validate page number
            if (page < 1) page = 1;

            // Calculate offset for pagination
            int offset = (page - 1) * pageSize;

            // Fetch paginated tests and total count based on search
            List<Test> tests;
            int totalTests;
            if (search != null && !search.trim().isEmpty()) {
                tests = testDAO.searchBySubjectIdAndName(subjectId, search, offset, pageSize);
                totalTests = testDAO.countTestsBySubjectIdAndName(subjectId, search);
            } else {
                tests = testDAO.selectBySubjectIdWithPagination(subjectId, offset, pageSize);
                totalTests = testDAO.countTestsBySubjectId(subjectId);
            }
            int totalPages = (totalTests + pageSize - 1) / pageSize;

            // Set attributes for JSP
            request.setAttribute("tests", tests);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("subjectName", subjectDAO.getSubjectNameById(subjectId));
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("currentPage", page);
            request.setAttribute("search", search);

            // Forward to JSP
            request.getRequestDispatcher("testListCont2.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid subject or grade ID.");
            request.getRequestDispatcher("testListCont2.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (SQLException ex) {
            Logger.getLogger(TestListCont2Servlet.class.getName()).log(Level.SEVERE, null, ex);
            request.setAttribute("error", "Database error occurred.");
            request.getRequestDispatcher("testListCont2.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (SQLException ex) {
            Logger.getLogger(TestListCont2Servlet.class.getName()).log(Level.SEVERE, null, ex);
            request.setAttribute("error", "Database error occurred.");
            request.getRequestDispatcher("testListCont2.jsp").forward(request, response);
        }
    }
}