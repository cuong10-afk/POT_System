/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.QuestionDAO;
import dal.TestAttemptDAO;
import dal.TestQuestionDAO;
import dal.TestQuestionResultDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Question;
import model.TestAttempt;
import model.TestQuestion;
import model.TestQuestionResult;

/**
 *
 * @author bang
 */
@WebServlet("/practiceHistoryDetails")
public class PracticeHistoryDetailsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int attemptId;
        try {
            attemptId = Integer.parseInt(request.getParameter("attemptId"));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid attempt ID.");
            request.getRequestDispatcher("/error.jsp").forward(request, response);
            return;
        }

        TestAttemptDAO testAttemptDAO = new TestAttemptDAO();
        TestQuestionResultDAO resultDAO = new TestQuestionResultDAO();
        TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
        QuestionDAO questionDAO = new QuestionDAO();

        try {
            TestAttempt attempt = testAttemptDAO.getTestAttemptById(attemptId);
            if (attempt == null) {
                request.setAttribute("error", "Practice session not found.");
                request.getRequestDispatcher("/error.jsp").forward(request, response);
                return;
            }

            List<TestQuestionResult> results = resultDAO.getTestQuestionResultsByAttemptId(attemptId);
            List<Question> questions = new ArrayList<>();

            for (TestQuestionResult result : results) {
                TestQuestion testQuestion = testQuestionDAO.getById(result.getTestQuestionId());
                if (testQuestion != null) {
                    Question question = questionDAO.getQuestionById(testQuestion.getQuestionId());
                    if (question != null) {
                        questions.add(question);
                    }
                }
            }

            request.setAttribute("attempt", attempt);
            request.setAttribute("results", results);
            request.setAttribute("questions", questions);
            request.getRequestDispatcher("/practiceHistoryDetails.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Error retrieving practice details: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }
}