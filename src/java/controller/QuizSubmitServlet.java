package controller;

import dal.LessonDAO;
import dal.QuestionDAO;
import dal.TestDAO;
import dal.TestAttemptDAO;
import dal.TestQuestionDAO;
import model.Lesson;
import model.Question;
import model.Test;
import model.TestAttempt;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.TestQuestion;

@WebServlet("/submitQuiz")
public class QuizSubmitServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(QuizSubmitServlet.class.getName());

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int lessonId = Integer.parseInt(request.getParameter("lessonId"));
            int chapterId = Integer.parseInt(request.getParameter("chapterId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));

            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Student".equals(user.getRole())) {
                response.sendRedirect("loginuserv.jsp");
                return;
            }

            // Fetch lesson
            LessonDAO lessonDAO = new LessonDAO();
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null) {
                request.setAttribute("error", "Lesson not found.");
                request.getRequestDispatcher("lessonListStd.jsp").forward(request, response);
                return;
            }

            // Fetch questions
            QuestionDAO questionDAO = new QuestionDAO();
            List<Question> questions = questionDAO.selectByLessonId(lessonId);
            List<Question> personalizedQuestions = questionDAO.selectPersonalizedQuestions(user.getUserId(), lessonId);

            // Combine both question lists for processing
            List<Question> allQuestions = new ArrayList<>();
            allQuestions.addAll(questions);
            allQuestions.addAll(personalizedQuestions);

            // Process student answers
            Map<Integer, String> studentAnswers = new HashMap<>();
            Map<Integer, String> answerFeedback = new HashMap<>();
            for (Question question : allQuestions) {
                String answer = request.getParameter("answer_" + question.getQuestionId());
                if (answer != null) {
                    studentAnswers.put(question.getQuestionId(), answer);
                    String feedback = answer.equals(question.getCorrectAnswer()) ? "Correct!" : "Incorrect. Correct answer: " + question.getCorrectAnswer();
                    answerFeedback.put(question.getQuestionId(), feedback);
                }
            }

            // Save quiz attempt to Test, TestAttempt, and TestQuestionResult
            try {
                TestDAO testDAO = new TestDAO();
                Test quizTest = testDAO.getQuizTestForLesson(lessonId);
                if (quizTest == null) {
                    quizTest = testDAO.createQuizTestForLesson(lessonId);
                }

                // Add all questions (both lesson and personalized) to TestQuestion
                TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
                for (Question question : allQuestions) {
                    int testQuestionId = testQuestionDAO.getTestQuestionId(quizTest.getTestId(), question.getQuestionId());
                    if (testQuestionId == -1) {
                        // If the question is not already linked to the test, add it
                        TestQuestion testQuestion = new TestQuestion();
                        testQuestion.setTestId(quizTest.getTestId());
                        testQuestion.setQuestionId(question.getQuestionId());
                        testQuestionDAO.insert(testQuestion);
                    }
                }

                TestAttemptDAO attemptDAO = new TestAttemptDAO();
                TestAttempt attempt = new TestAttempt();
                attempt.setTestId(quizTest.getTestId());
                attempt.setUserId(user.getUserId());
                Timestamp now = new Timestamp(System.currentTimeMillis());
                attempt.setStartTime(now);
                attempt.setEndTime(now);
                attempt.setStatus("Completed");

                int correctAnswers = 0;
                int totalQuestions = allQuestions.size();
                for (Question question : allQuestions) {
                    String studentAnswer = studentAnswers.get(question.getQuestionId());
                    if (studentAnswer != null && studentAnswer.equals(question.getCorrectAnswer())) {
                        correctAnswers++;
                    }
                }
                double totalScore = totalQuestions > 0 ? (double) correctAnswers / totalQuestions * 100 : 0;
                attempt.setTotalScore(totalScore);

                int attemptId = attemptDAO.addTestAttempt(attempt);

                // Save results for each question
                for (Question question : allQuestions) {
                    int testQuestionId = testQuestionDAO.getTestQuestionId(quizTest.getTestId(), question.getQuestionId());
                    if (testQuestionId != -1) {
                        String studentAnswer = studentAnswers.get(question.getQuestionId());
                        boolean isCorrect = studentAnswer != null && studentAnswer.equals(question.getCorrectAnswer());
                        testQuestionDAO.insertTestQuestionResult(attemptId, testQuestionId, studentAnswer, isCorrect);
                    } else {
                        LOGGER.warning("TestQuestion ID not found for question ID: " + question.getQuestionId());
                    }
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error saving quiz attempt", e);
                request.setAttribute("error", "Error saving quiz attempt: " + e.getMessage());
            }

            request.setAttribute("lesson", lesson);
            request.setAttribute("questions", questions);
            request.setAttribute("personalizedQuestions", personalizedQuestions);
            request.setAttribute("studentAnswers", studentAnswers);
            request.setAttribute("answerFeedback", answerFeedback);
            request.setAttribute("chapterId", chapterId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.getRequestDispatcher("lessonDetailStd.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid parameter", e);
            request.setAttribute("error", "Invalid lesson or chapter ID.");
            request.getRequestDispatcher("lessonDetailStd.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error processing quiz submission", e);
            request.setAttribute("error", "Error processing quiz: " + e.getMessage());
            request.getRequestDispatcher("lessonDetailStd.jsp").forward(request, response);
        }
    }
}