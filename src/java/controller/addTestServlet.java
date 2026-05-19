/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.SubjectDAO;
import dal.TestDAO;
import model.Subject;
import model.Test;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/addTest")
public class addTestServlet extends HttpServlet {
    private TestDAO testDAO = new TestDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Subject> subjects = subjectDAO.selectAllFiltered("", "", "active");
            request.setAttribute("subjects", subjects);
            request.getRequestDispatcher("addTest.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Error loading subjects: " + e.getMessage());
            request.getRequestDispatcher("addTest.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String testName = request.getParameter("testName");
            int lessonId = Integer.parseInt(request.getParameter("lessonId"));
            int duration = Integer.parseInt(request.getParameter("duration"));
            String status = request.getParameter("status");

            Test test = new Test();
            test.setTestName(testName);
            test.setLessonId(lessonId);
            test.setDuration(duration);
            test.setStatus(status);

            testDAO.insert(test); // Assuming TestDAO has an insert method
            response.sendRedirect("testList?subjectId=" + request.getParameter("subjectId"));
        } catch (SQLException e) {
            request.setAttribute("error", "Error adding test: " + e.getMessage());
            doGet(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid input format.");
            doGet(request, response);
        }
    }
}