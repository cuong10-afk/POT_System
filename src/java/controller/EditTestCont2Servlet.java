package controller;

import dal.ChapterDAO;
import dal.QuestionDAO;
import dal.SubjectDAO;
import dal.TestDAO;
import dal.TestQuestionDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Chapter;
import model.Question;
import model.Test;
import model.TestQuestion;

@WebServlet("/editTestCont2")
public class EditTestCont2Servlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(EditTestCont2Servlet.class.getName());

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        response.setContentType("text/html;charset=UTF-8");
        LOGGER.info("Accessing EditTestCont2Servlet");

        String testIdParam = request.getParameter("testId");
        String subjectIdParam = request.getParameter("subjectId");
        String gradeIdParam = request.getParameter("gradeId");
        LOGGER.info("Parameters: testId=" + testIdParam + ", subjectId=" + subjectIdParam + ", gradeId=" + gradeIdParam);

        if (testIdParam == null || subjectIdParam == null || gradeIdParam == null) {
            request.setAttribute("error", "Missing required parameters.");
            request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
            return;
        }

        int testId, subjectId, gradeId;
        try {
            testId = Integer.parseInt(testIdParam);
            subjectId = Integer.parseInt(subjectIdParam);
            gradeId = Integer.parseInt(gradeIdParam);
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid parameter format: " + e.getMessage());
            request.setAttribute("error", "Invalid parameter format.");
            request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
            return;
        }

        TestDAO testDAO = new TestDAO();
        TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
        QuestionDAO questionDAO = new QuestionDAO();
        ChapterDAO chapterDAO = new ChapterDAO();
        SubjectDAO subjectDAO = new SubjectDAO();

        if (request.getMethod().equalsIgnoreCase("GET")) {
            LOGGER.info("Processing GET request for testId=" + testId);
            Test test = testDAO.getById(testId);
            if (test == null) {
                LOGGER.warning("Test not found for testId=" + testId);
                request.setAttribute("error", "Test not found.");
                request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
                return;
            }

            List<TestQuestion> testQuestions = testQuestionDAO.getByTestId(testId);
            List<Question> selectedQuestions = new ArrayList<>();
            for (TestQuestion tq : testQuestions) {
                Question question = questionDAO.getQuestionById(tq.getQuestionId());
                if (question != null) {
                    selectedQuestions.add(question);
                }
            }
            LOGGER.info("Selected questions count: " + selectedQuestions.size());

            List<Chapter> chapters = chapterDAO.selectBySubjectId(subjectId);
            List<Integer> lessonIds = new ArrayList<>();
            for (Chapter chapter : chapters) {
                List<model.Lesson> lessons = new dal.LessonDAO().selectByChapterId(chapter.getChapterId());
                for (model.Lesson lesson : lessons) {
                    lessonIds.add(lesson.getLessonId());
                }
            }
            String level = request.getParameter("level");
            List<Question> availableQuestions = questionDAO.searchByLessonIdsAndTermWithLevel(lessonIds, "", level);
            LOGGER.info("Total available questions before filtering: " + availableQuestions.size());

            availableQuestions.removeIf(q -> selectedQuestions.stream().anyMatch(sq -> sq.getQuestionId() == q.getQuestionId()));
            LOGGER.info("Available questions after filtering: " + availableQuestions.size());

            String subjectName = subjectDAO.getSubjectNameById(subjectId);
            LOGGER.info("Subject name: " + subjectName);

            request.setAttribute("test", test);
            request.setAttribute("selectedQuestions", selectedQuestions);
            request.setAttribute("availableQuestions", availableQuestions);
            request.setAttribute("chapters", chapters);
            request.setAttribute("subjectName", subjectName);
            request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
        } else if (request.getMethod().equalsIgnoreCase("POST")) {
            LOGGER.info("Processing POST request for testId=" + testId);
            String newTestName = request.getParameter("testName");
            String durationParam = request.getParameter("duration");
            String[] questionIds = request.getParameterValues("questionIds");
            LOGGER.info("Form data: testName=" + newTestName + ", duration=" + durationParam + ", questionIds=" + (questionIds != null ? questionIds.length : 0));

            if (newTestName == null || newTestName.trim().isEmpty()) {
                LOGGER.warning("Invalid input: test name missing or empty");
                request.setAttribute("error", "Test name is required.");
                request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
                return;
            }
            newTestName = newTestName.trim();

            // Check for duplicate test name
            if (testDAO.isTestNameExistsForSubjectExcludingId(newTestName, subjectId, testId)) {
                LOGGER.warning("Duplicate test name detected: " + newTestName);
                request.setAttribute("error", "Test name '" + newTestName + "' already exists for this subject.");
                request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
                return;
            }

            if (durationParam == null) {
                LOGGER.warning("Invalid input: duration missing");
                request.setAttribute("error", "Duration is required.");
                request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
                return;
            }

            int duration;
            try {
                duration = Integer.parseInt(durationParam);
                if (duration <= 0) {
                    throw new NumberFormatException("Duration must be positive.");
                }
            } catch (NumberFormatException e) {
                LOGGER.warning("Invalid duration format: " + e.getMessage());
                request.setAttribute("error", "Invalid duration format.");
                request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
                return;
            }

            Test test = testDAO.getById(testId);
            test.setTestName(newTestName);
            test.setDuration(duration);
            test.setStatus("Inactive");
            test.setTypes("Test Subject");
            test.setSubjectId(subjectId);
            test.setLessonId(null);
            testDAO.updateForSubject(test);
            LOGGER.info("Updated test: " + test.getTestName());

            List<TestQuestion> currentQuestions = testQuestionDAO.getByTestId(testId);
            for (TestQuestion tq : currentQuestions) {
                testQuestionDAO.deleteWithRelatedResults(tq.getTestQuestionId());
            }

            if (questionIds != null) {
                for (String qId : questionIds) {
                    try {
                        int questionId = Integer.parseInt(qId);
                        if (!testQuestionDAO.isQuestionInTest(testId, questionId)) {
                            TestQuestion tq = new TestQuestion();
                            tq.setTestId(testId);
                            tq.setQuestionId(questionId);
                            testQuestionDAO.insert(tq);
                        }
                    } catch (NumberFormatException e) {
                        LOGGER.warning("Invalid question ID: " + qId);
                    }
                }
            }

            request.setAttribute("success", "Test updated successfully.");
            LOGGER.info("Test updated successfully");
            Test updatedTest = testDAO.getById(testId);
            List<TestQuestion> updatedTestQuestions = testQuestionDAO.getByTestId(testId);
            List<Question> updatedSelectedQuestions = new ArrayList<>();
            for (TestQuestion tq : updatedTestQuestions) {
                Question question = questionDAO.getQuestionById(tq.getQuestionId());
                if (question != null) {
                    updatedSelectedQuestions.add(question);
                }
            }
            List<Chapter> chapters = chapterDAO.selectBySubjectId(subjectId);
            List<Integer> lessonIds = new ArrayList<>();
            for (Chapter chapter : chapters) {
                List<model.Lesson> lessons = new dal.LessonDAO().selectByChapterId(chapter.getChapterId());
                for (model.Lesson lesson : lessons) {
                    lessonIds.add(lesson.getLessonId());
                }
            }
            List<Question> availableQuestions = questionDAO.searchByLessonIdsAndTermWithLevel(lessonIds, "", null);
            availableQuestions.removeIf(q -> updatedSelectedQuestions.stream().anyMatch(sq -> sq.getQuestionId() == q.getQuestionId()));
            String subjectName = subjectDAO.getSubjectNameById(subjectId);

            request.setAttribute("test", updatedTest);
            request.setAttribute("selectedQuestions", updatedSelectedQuestions);
            request.setAttribute("availableQuestions", availableQuestions);
            request.setAttribute("chapters", chapters);
            request.setAttribute("subjectName", subjectName);
            request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "SQL error in doGet", ex);
            request.setAttribute("error", "An error occurred while processing your request: " + ex.getMessage());
            request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "SQL error in doPost", ex);
            request.setAttribute("error", "An error occurred while processing your request: " + ex.getMessage());
            request.getRequestDispatcher("editTestCont2.jsp").forward(request, response);
        }
    }
}