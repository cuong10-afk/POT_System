package controller;

import dal.QuestionDAO;
import dal.SubjectDAO;
import dal.TestAttemptDAO;
import dal.TestDAO;
import dal.TestQuestionDAO;
import dal.TestQuestionResultDAO;
import model.Question;
import model.Test;
import model.TestAttempt;
import model.TestQuestion;
import model.User;
import model.TestQuestionResult;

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
import java.util.logging.Logger;

@WebServlet("/takeTestStd")
public class TakeTestStdServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(TakeTestStdServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Get parameters from request
            int testId = Integer.parseInt(request.getParameter("testId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));

            // Store gradeId in session
            request.getSession().setAttribute("gradeId", gradeId);

            // Check user
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Student".equals(user.getRole())) {
                request.setAttribute("error", "You must log in as a student to take the test.");
                request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
                return;
            }

            // Get test information
            TestDAO testDAO = new TestDAO();
            Test test = testDAO.getById(testId);
            if (test == null) {
                request.setAttribute("error", "Test not found.");
                request.getRequestDispatcher("/testListStd2?subjectId=" + subjectId + "&gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Check or create test attempt
            TestAttemptDAO attemptDAO = new TestAttemptDAO();
            TestAttempt attempt = attemptDAO.getOngoingAttempt(user.getUserId(), testId);
            if (attempt == null) {
                attempt = new TestAttempt();
                attempt.setTestId(testId);
                attempt.setUserId(user.getUserId());
                attempt.setStartTime(new Timestamp(System.currentTimeMillis()));
                attempt.setStatus("InProgress");
                int attemptId = attemptDAO.addTestAttempt(attempt);
                attempt.setAttemptId(attemptId);
            }

            // Get list of questions
            TestQuestionDAO tqDAO = new TestQuestionDAO();
            List<TestQuestion> testQuestions = tqDAO.getByTestId(testId);
            List<Question> questions = new ArrayList<>();
            QuestionDAO qDAO = new QuestionDAO();
            for (TestQuestion tq : testQuestions) {
                Question q = qDAO.getQuestionById(tq.getQuestionId());
                if (q != null && q.getAnswer() != null && !q.getAnswer().isEmpty()) {
                    questions.add(q);
                }
            }
            if (questions.isEmpty()) {
                request.setAttribute("error", "No valid questions available for this test.");
                request.getRequestDispatcher("/testListStd2?subjectId=" + subjectId + "&gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Determine current question index
            int currentIndex = 0;
            String currentStr = request.getParameter("current");
            LOGGER.info("Current parameter value: " + currentStr);
            if (currentStr != null && !currentStr.trim().isEmpty()) {
                try {
                    currentStr = currentStr.trim();
                    if (currentStr.contains("&")) {
                        currentStr = currentStr.substring(0, currentStr.indexOf('&'));
                    }
                    currentIndex = Integer.parseInt(currentStr);
                    if (currentIndex < 0 || currentIndex >= questions.size()) {
                        currentIndex = 0;
                    }
                } catch (NumberFormatException e) {
                    LOGGER.warning("Invalid current parameter: " + currentStr);
                    currentIndex = 0;
                }
            }

            // Get current question and parse answers
            Question currentQuestion = questions.get(currentIndex);
            String answerText = currentQuestion.getAnswer();
            String[] options;
            if (answerText != null && !answerText.trim().isEmpty()) {
                options = answerText.split(",\\s*");
            } else {
                request.setAttribute("error", "The current question does not have valid answers.");
                request.getRequestDispatcher("/testListStd2?subjectId=" + subjectId + "&gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Manage answers in session
            Map<Integer, String> answers = (Map<Integer, String>) request.getSession().getAttribute("testAnswers");
            if (answers == null) {
                answers = new HashMap<>();
                request.getSession().setAttribute("testAnswers", answers);
            }
            String selectedAnswer = answers.get(currentQuestion.getQuestionId());

            // Track answered status
            List<Boolean> answered = new ArrayList<>();
            for (Question q : questions) {
                answered.add(answers.containsKey(q.getQuestionId()));
            }
            // Count answered questions
            long answeredCount = answered.stream().filter(a -> a).count();
            request.setAttribute("answeredCount", answeredCount);

            // Calculate remaining time
            long remainingSeconds = (attempt.getStartTime().getTime() + test.getDuration() * 60000 - System.currentTimeMillis()) / 1000;
            if (remainingSeconds <= 0) {
                processSubmission(request, response, attempt, questions, answers);
                return;
            }

            // Get subject name
            SubjectDAO subjectDAO = new SubjectDAO();
            String subjectName = subjectDAO.getSubjectNameById(subjectId);

            // Set attributes for JSP
            request.setAttribute("test", test);
            request.setAttribute("attempt", attempt);
            request.setAttribute("questions", questions);
            request.setAttribute("currentIndex", currentIndex);
            request.setAttribute("currentQuestion", currentQuestion);
            request.setAttribute("options", options);
            request.setAttribute("selectedAnswer", selectedAnswer);
            request.setAttribute("answered", answered);
            request.setAttribute("remainingSeconds", remainingSeconds);
            request.setAttribute("subjectName", subjectName);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);

            // Forward to JSP
            request.getRequestDispatcher("/takeTestStd.jsp").forward(request, response);
        } catch (NumberFormatException | SQLException e) {
            LOGGER.severe("Error loading test: " + e.getMessage());
            request.setAttribute("error", "Error loading the test: " + e.getMessage());
            request.getRequestDispatcher("/testListStd2").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Get parameters
            int testId = Integer.parseInt(request.getParameter("testId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            int currentIndex = Integer.parseInt(request.getParameter("current"));
            String action = request.getParameter("action");

            // Store gradeId in session
            request.getSession().setAttribute("gradeId", gradeId);

            // Get list of questions
            TestQuestionDAO tqDAO = new TestQuestionDAO();
            List<TestQuestion> testQuestions = tqDAO.getByTestId(testId);
            List<Question> questions = new ArrayList<>();
            QuestionDAO qDAO = new QuestionDAO();
            for (TestQuestion tq : testQuestions) {
                Question q = qDAO.getQuestionById(tq.getQuestionId());
                if (q != null && q.getAnswer() != null && !q.getAnswer().isEmpty()) {
                    questions.add(q);
                }
            }

            // Manage answers
            Map<Integer, String> answers = (Map<Integer, String>) request.getSession().getAttribute("testAnswers");
            if (answers == null) {
                answers = new HashMap<>();
                request.getSession().setAttribute("testAnswers", answers);
            }

            // Save current answer
            String answer = request.getParameter("answer");
            if (answer != null) {
                int questionId = questions.get(currentIndex).getQuestionId();
                answers.put(questionId, answer);
            }

            // Handle navigation or submission
            if ("next".equals(action)) {
                if (currentIndex < questions.size() - 1) {
                    currentIndex++;
                }
                response.sendRedirect(request.getContextPath() + "/takeTestStd?testId=" + testId + "&subjectId=" + subjectId + "&gradeId=" + gradeId + "&current=" + currentIndex);
            } else if ("previous".equals(action)) {
                if (currentIndex > 0) {
                    currentIndex--;
                }
                response.sendRedirect(request.getContextPath() + "/takeTestStd?testId=" + testId + "&subjectId=" + subjectId + "&gradeId=" + gradeId + "&current=" + currentIndex);
            } else {
                // Submit test
                TestAttemptDAO attemptDAO = new TestAttemptDAO();
                TestAttempt attempt = attemptDAO.getTestAttemptById(Integer.parseInt(request.getParameter("attemptId")));
                if (attempt == null) {
                    request.setAttribute("error", "Test attempt not found.");
                    request.getRequestDispatcher("/testListStd2?subjectId=" + subjectId + "&gradeId=" + gradeId).forward(request, response);
                    return;
                }
                processSubmission(request, response, attempt, questions, answers);
            }
        } catch (NumberFormatException | SQLException e) {
            LOGGER.severe("Error processing request: " + e.getMessage());
            request.setAttribute("error", "Error processing request: " + e.getMessage());
            request.getRequestDispatcher("/takeTestStd.jsp").forward(request, response);
        }
    }

    private void processSubmission(HttpServletRequest request, HttpServletResponse response, TestAttempt attempt, List<Question> questions, Map<Integer, String> answers)
            throws SQLException, IOException {
        // Khởi tạo các DAO cần thiết
        TestQuestionDAO tqDAO = new TestQuestionDAO();
        TestQuestionResultDAO tqrDAO = new TestQuestionResultDAO();
        QuestionDAO qDAO = new QuestionDAO();

        // Tính điểm và đếm số câu đúng
        int correctCount = 0;
        for (Question q : questions) {
            String selectedAnswer = answers.get(q.getQuestionId());
            boolean isCorrect = false;
            String answerText = selectedAnswer != null ? selectedAnswer : "";

            // Lấy danh sách các đáp án từ câu hỏi
            String[] options = q.getAnswer().split(",\\s*");
            String correctAnswer = null;
            for (String option : options) {
                if (option.startsWith(q.getCorrectAnswer().substring(0, 1))) {
                    correctAnswer = option; // Đáp án đúng đầy đủ
                    break;
                }
            }

            // Kiểm tra câu trả lời có đúng không
            if (selectedAnswer != null && correctAnswer != null) {
                if (selectedAnswer.trim().equals(correctAnswer.trim())) {
                    isCorrect = true;
                    correctCount++;
                }
            }

            // Lấy testQuestionId
            int testQuestionId = tqDAO.getTestQuestionId(attempt.getTestId(), q.getQuestionId());
            if (testQuestionId == -1) {
                // Xử lý lỗi nếu không tìm thấy testQuestionId
                continue;
            }

            // Tạo đối tượng TestQuestionResult và chèn dữ liệu
            TestQuestionResult result = new TestQuestionResult();
            result.setAttemptId(attempt.getAttemptId());
            result.setTestQuestionId(testQuestionId);
            result.setAnswerText(answerText); // Lưu nội dung đáp án đầy đủ
            result.setIsCorrect(isCorrect);
            result.setNumberQues(questions.size());
            result.setCorrect(correctCount);
            result.setNumberWrong(questions.size() - correctCount);

            // Chèn vào bảng TestQuestionResult
            tqrDAO.addTestQuestionResult(result);
        }

        // Tính điểm tổng
        double score = (double) correctCount / questions.size() * 10;

        // Cập nhật thông tin lần làm bài
        attempt.setEndTime(new Timestamp(System.currentTimeMillis()));
        attempt.setStatus("Completed");
        attempt.setTotalScore(score);
        TestAttemptDAO attemptDAO = new TestAttemptDAO();
        attemptDAO.updateTestAttempt(attempt);

        // Xóa dữ liệu câu trả lời khỏi session
        request.getSession().removeAttribute("testAnswers");

        // Chuyển hướng đến trang kết quả
        response.sendRedirect(request.getContextPath() + "/testResult?attemptId=" + attempt.getAttemptId());
    }
}