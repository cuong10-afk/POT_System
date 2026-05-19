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
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/featuredGrades")
public class FeaturedGradesServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(FeaturedGradesServlet.class.getName());
    private static final int MAX_GRADES = 3;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GradeDAO gradeDAO = new GradeDAO();
        LOGGER.info("Processing featured grades request");

        try {
            LOGGER.info("Fetching grades from GradeDAO");
            List<Grade> grades = gradeDAO.selectAll();
            LOGGER.info("Retrieved " + (grades != null ? grades.size() : 0) + " grades");

            if (grades != null && !grades.isEmpty()) {
                // Limit to top 3 grades
                grades = grades.subList(0, Math.min(MAX_GRADES, grades.size()));
                LOGGER.info("Limited to " + grades.size() + " grades for display");
            } else {
                LOGGER.warning("No grades retrieved from database");
            }

            request.setAttribute("featuredGrades", grades);
            request.getRequestDispatcher("index.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving featured grades: " + e.getMessage(), e);
            request.setAttribute("error", "Error loading grades: " + e.getMessage());
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}