package controller;

import dal.TestDAO;
import dal.QuestionDAO;
import dal.TestQuestionDAO;
import dal.LessonDAO;
import dal.SubjectDAO;
import dal.ChapterDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Test;
import model.Question;
import model.TestQuestion;
import model.Chapter;

@WebServlet("/addTestCont2")
public class AddTestCont2Servlet extends HttpServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        String subjectIdParam = request.getParameter("subjectId");
        String gradeIdParam = request.getParameter("gradeId");

        if (isInvalidParam(subjectIdParam) || isInvalidParam(gradeIdParam)) {
            request.setAttribute("error", "Missing or empty subject/grade ID.");
            forwardToJsp(request, response);
            return;
        }

        int subjectId = parseIntParam(subjectIdParam, request, response, "Invalid subject ID.");
        int gradeId = parseIntParam(gradeIdParam, request, response, "Invalid grade ID.");
        if (subjectId == -1 || gradeId == -1) {
            forwardToJsp(request, response);
            return;
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            handlePostRequest(request, response, subjectId, gradeId);
        } else {
            handleGetRequest(request, response, subjectId, gradeId);
        }
    }

    private boolean isInvalidParam(String param) {
        return param == null || param.trim().isEmpty();
    }

    private int parseIntParam(String param, HttpServletRequest request, HttpServletResponse response, String errorMessage) 
            throws ServletException, IOException {
        try {
            return Integer.parseInt(param);
        } catch (NumberFormatException e) {
            request.setAttribute("error", errorMessage);
            return -1;
        }
    }

    private void handlePostRequest(HttpServletRequest request, HttpServletResponse response, int subjectId, int gradeId)
            throws ServletException, IOException {
        String testName = request.getParameter("testName");
        String durationStr = request.getParameter("duration");
        String[] questionIds = request.getParameterValues("questionIds");

        request.setAttribute("subjectId", subjectId);
        request.setAttribute("gradeId", gradeId);

        if (isInvalidParam(testName) || isInvalidParam(durationStr)) {
            request.setAttribute("error", "Test name and duration are required.");
            loadQuestionsAndSubjectName(request, subjectId);
            forwardToJsp(request, response);
            return;
        }

        int duration;
        try {
            duration = Integer.parseInt(durationStr);
            if (duration <= 0) {
                throw new NumberFormatException("Duration must be positive.");
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Duration must be a positive integer.");
            loadQuestionsAndSubjectName(request, subjectId);
            forwardToJsp(request, response);
            return;
        }

        if (questionIds == null || questionIds.length == 0) {
            request.setAttribute("error", "At least one question must be selected.");
            loadQuestionsAndSubjectName(request, subjectId);
            forwardToJsp(request, response);
            return;
        }

        TestDAO testDAO = new TestDAO();
        try {
            if (testDAO.checkTestNameForSubject(testName, subjectId)) { // Sử dụng phương thức mới
                request.setAttribute("error", "Test name already exists for this subject.");
                loadQuestionsAndSubjectName(request, subjectId);
                forwardToJsp(request, response);
                return;
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error checking test name: " + e.getMessage());
            loadQuestionsAndSubjectName(request, subjectId);
            forwardToJsp(request, response);
            return;
        }

        Test test = new Test();
        test.setTestName(testName.trim());
        test.setDuration(duration);
        test.setStatus("Inactive");
        test.setTypes("Test Subject");
        test.setSubjectId(subjectId);
        test.setLessonId(null);

        TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
        try {
            testDAO.insertForSubject(test);
            int testId = testDAO.getLatestTestId();
            if (testId == 0) {
                throw new SQLException("Failed to retrieve the latest test ID.");
            }

            Set<Integer> addedQuestionIds = new HashSet<>();
            for (String qId : questionIds) {
                int questionId;
                try {
                    questionId = Integer.parseInt(qId);
                } catch (NumberFormatException e) {
                    continue;
                }
                if (addedQuestionIds.contains(questionId) || testQuestionDAO.isQuestionInTest(testId, questionId)) {
                    continue;
                }
                TestQuestion testQuestion = new TestQuestion();
                testQuestion.setTestId(testId);
                testQuestion.setQuestionId(questionId);
                testQuestionDAO.insert(testQuestion);
                addedQuestionIds.add(questionId);
            }
            request.setAttribute("success", "Test added successfully.");
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            loadQuestionsAndSubjectName(request, subjectId);
            forwardToJsp(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Error adding test: " + e.getMessage());
            loadQuestionsAndSubjectName(request, subjectId);
            forwardToJsp(request, response);
        }
    }

    private void handleGetRequest(HttpServletRequest request, HttpServletResponse response, int subjectId, int gradeId)
            throws ServletException, IOException {
        request.setAttribute("subjectId", subjectId);
        request.setAttribute("gradeId", gradeId);
        loadQuestionsAndSubjectName(request, subjectId);
        forwardToJsp(request, response);
    }

    private void loadQuestionsAndSubjectName(HttpServletRequest request, int subjectId) 
            throws ServletException, IOException {
        QuestionDAO questionDAO = new QuestionDAO();
        ChapterDAO chapterDAO = new ChapterDAO();
        LessonDAO lessonDAO = new LessonDAO();
        List<Question> questions = new ArrayList<>();
        
        try {
            List<Chapter> chapters = chapterDAO.selectBySubjectId(subjectId);
            request.setAttribute("chapters", chapters);
            for (Chapter chapter : chapters) {
                try {
                    List<model.Lesson> lessons = lessonDAO.selectByChapterId(chapter.getChapterId());
                    if (lessons != null && !lessons.isEmpty()) {
                        for (model.Lesson lesson : lessons) {
                            questions.addAll(questionDAO.selectByLessonId(lesson.getLessonId()));
                        }
                    }
                } catch (SQLException e) {
                    System.out.println("Error retrieving lessons for chapterId " + chapter.getChapterId() + ": " + e.getMessage());
                }
            }
            if (questions.isEmpty()) {
                request.setAttribute("warning", "No questions available for this subject.");
            }
            request.setAttribute("availableQuestions", questions);
        } catch (SQLException e) {
            request.setAttribute("error", "Error loading questions or chapters: " + e.getMessage());
        }

        SubjectDAO subjectDAO = new SubjectDAO();
        try {
            String subjectName = subjectDAO.getSubjectNameById(subjectId);
            request.setAttribute("subjectName", subjectName);
        } catch (SQLException e) {
            request.setAttribute("error", "Error loading subject name: " + e.getMessage());
        }
    }

    private void forwardToJsp(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("/addTestCont2.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}