package controller;

import dal.QuestionDAO;
import model.Question;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "EditDeleteQuestionServlet", urlPatterns = {"/EditDeleteQuestionServlet"})
public class EditDeleteQuestionServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        QuestionDAO questionDAO = new QuestionDAO();
        String action = request.getParameter("action");
        int page = 1;
        int pageSize = 5; // Number of questions per page
        Integer lessonId = null;
        String status = request.getParameter("status");

        // Parse lessonId from parameter if provided
        String lessonIdParam = request.getParameter("lessonId");
        if (lessonIdParam != null && !lessonIdParam.isEmpty()) {
            try {
                lessonId = Integer.parseInt(lessonIdParam);
                if (lessonId < 0) {
                    lessonId = null; // Handle negative lessonId
                }
            } catch (NumberFormatException e) {
                lessonId = null;
            }
        }

        // Parse page number from parameter
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.isEmpty()) {
            try {
                page = Integer.parseInt(pageParam);
                if (page < 1) {
                    page = 1;
                }
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        try {
            // Handle pagination
            List<Question> questions = questionDAO.selectByLessonIdAndStatus(lessonId, status, page, pageSize);
            int totalPages = questionDAO.getTotalPagesForLessonIdAndStatus(lessonId, status, pageSize);

            request.setAttribute("questions", questions);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("lessonId", lessonId);
            request.setAttribute("status", status);

            if (action == null || action.isEmpty()) {
                // Display question list with pagination
                request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
            } else if (action.equals("edit")) {
                // Retrieve question for editing
                String questionIdParam = request.getParameter("questionId");
                if (questionIdParam == null || questionIdParam.isEmpty()) {
                    request.setAttribute("error", "Question ID is missing!");
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                    return;
                }
                try {
                    int questionId = Integer.parseInt(questionIdParam);
                    Question question = questionDAO.getQuestionById(questionId);
                    if (question != null) {
                        request.setAttribute("question", question);
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                    } else {
                        request.setAttribute("error", "Question not found!");
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                    }
                } catch (NumberFormatException e) {
                    request.setAttribute("error", "Invalid Question ID format!");
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                }
            } else if (action.equals("update")) {
                // Update question
                String questionIdParam = request.getParameter("questionId");
                if (questionIdParam == null || questionIdParam.isEmpty()) {
                    request.setAttribute("error", "Question ID is missing!");
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                    return;
                }
                try {
                    int questionId = Integer.parseInt(questionIdParam);
                    String questionContent = request.getParameter("questionContent");
                    String answer = request.getParameter("answer");
                    String correctAnswer = request.getParameter("correctAnswer");
                    String level = request.getParameter("level");
                    String statusParam = request.getParameter("statusInput");
                    boolean isAiGenerated = Boolean.parseBoolean(request.getParameter("aiGenerated"));
                    String lessonIdUpdateParam = request.getParameter("lessonIdInput");
                    Integer newLessonId = null;
                    if (lessonIdUpdateParam != null && !lessonIdUpdateParam.isEmpty()) {
                        try {
                            newLessonId = Integer.parseInt(lessonIdUpdateParam);
                            if (newLessonId < 0) {
                                newLessonId = null;
                            }
                        } catch (NumberFormatException e) {
                            newLessonId = null;
                        }
                    }

                    // Create Question object to retain form data in case of validation failure
                    Question question = new Question();
                    question.setQuestionId(questionId);
                    question.setQuestionContent(questionContent != null ? questionContent : "");
                    question.setAnswer(answer != null ? answer : "");
                    question.setCorrectAnswer(correctAnswer != null ? correctAnswer : "");
                    question.setLevel(level != null ? level : "");
                    question.setStatus(statusParam != null ? statusParam : "");
                    question.setAiGenerated(isAiGenerated);
                    question.setLessonId(newLessonId != null ? newLessonId : 0);

                    // Validation 1: Check if fields are null or empty
                    if (questionContent == null || questionContent.trim().isEmpty()
                            || answer == null || answer.trim().isEmpty()
                            || correctAnswer == null || correctAnswer.trim().isEmpty()
                            || level == null || level.isEmpty()
                            || statusParam == null || statusParam.isEmpty()) {
                        request.setAttribute("error", "Question content, answer options, correct answer, level, or status cannot be empty.");
                        request.setAttribute("question", question);
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                        return;
                    }

                    // Validation 2: Check question content length (max 500 characters)
                    if (questionContent.length() > 500) {
                        request.setAttribute("error", "Question content must not exceed 500 characters.");
                        request.setAttribute("question", question);
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                        return;
                    }

                    //Validation 3: Validate answer format (A) option, B) option, etc.) and minimum 2 answers
                    Pattern answerPattern = Pattern.compile("^([A-Z])\\)\\s*[^\\s].*?(?:,\\s*[A-Z]\\)\\s*[^\\s].*?)+$");
                    Matcher answerMatcher = answerPattern.matcher(answer.trim());
                    String[] answerOptions = answer.trim().split("\\s*(?=[A-Z]\\))");
                    if (!answerMatcher.matches() || answerOptions.length < 2) {
                        request.setAttribute("error", "Answer options must be at least 2 and formatted as 'A) option, B) option', etc.");
                        request.setAttribute("question", question);
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                        return;
                    }

                    // Validation 4: Check answer options length (each option max 500 characters)
                    for (String option : answerOptions) {
                        if (option.length() > 500) {
                            request.setAttribute("error", "Each answer option must not exceed 500 characters.");
                            request.setAttribute("question", question);
                            request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                            return;
                        }
                    }

                    // Validation 5: Validate correct answer(s) are within provided options
                    Set<String> validOptions = new HashSet<>();
                    Pattern optionPattern = Pattern.compile("^([A-Z])\\)\\s*(.*?)$");
                    for (String option : answerOptions) {
                        Matcher matcher = optionPattern.matcher(option.trim());
                        if (matcher.matches()) {
                            validOptions.add(matcher.group(1));
                        }
                    }
                    String[] correctAnswers = correctAnswer.trim().split("\\s*,\\s*");
                    if (correctAnswers.length == 0) {
                        request.setAttribute("error", "At least one correct answer must be provided.");
                        request.setAttribute("question", question);
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                        return;
                    }
                    for (String correct : correctAnswers) {
                        if (!validOptions.contains(correct.trim())) {
                            request.setAttribute("error", "Correct answer(s) must be one or more of the provided option labels (e.g., 'A', 'B').");
                            request.setAttribute("question", question);
                            request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                            return;
                        }
                    }

                    // Validation 6: Ensure answer options are unique
                    Set<String> uniqueOptions = new HashSet<>();
                    for (String option : answerOptions) {
                        Matcher matcher = optionPattern.matcher(option.trim());
                        if (matcher.matches()) {
                            String content = matcher.group(2).trim();
                            if (!uniqueOptions.add(content.toLowerCase())) {
                                request.setAttribute("error", "Answer options must be unique.");
                                request.setAttribute("question", question);
                                request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                                return;
                            }
                        }
                    }

                    // Validate lessonId if provided
                    if (newLessonId != null && !questionDAO.isValidLessonId(newLessonId)) {
                        request.setAttribute("error", "Invalid Lesson ID!");
                        request.setAttribute("question", question);
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                        return;
                    }

                    // Validate status
                    if (!Arrays.asList("active", "inactive").contains(statusParam)) {
                        request.setAttribute("error", "Invalid status value.");
                        request.setAttribute("question", question);
                        request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                        return;
                    }

                    // Proceed with update if all validations pass
                    boolean updated = questionDAO.updateQuestion(question);
                    if (updated) {
                        request.setAttribute("message", "Question updated successfully!");
                    } else {
                        request.setAttribute("error", "Failed to update question!");
                        request.setAttribute("question", question);
                    }
                    // Reload question list with pagination
                    questions = questionDAO.selectByLessonIdAndStatus(lessonId, status, page, pageSize);
                    request.setAttribute("questions", questions);
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                } catch (NumberFormatException e) {
                    request.setAttribute("error", "Invalid Question ID or Lesson ID format!");
                    request.setAttribute("question", new Question()); // Minimal question object for safety
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                }
            } else if (action.equals("delete")) {
                // Delete question (update status to 'Deleted')
                String questionIdParam = request.getParameter("questionId");
                if (questionIdParam == null || questionIdParam.isEmpty()) {
                    request.setAttribute("error", "Question ID is missing!");
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                    return;
                }
                try {
                    int questionId = Integer.parseInt(questionIdParam);
                    Question question = questionDAO.getQuestionById(questionId);
                    if (question != null) {
                        question.setStatus("Deleted");
                        boolean updated = questionDAO.updateQuestion(question);
                        if (updated) {
                            request.setAttribute("message", "Question deleted successfully!");
                        } else {
                            request.setAttribute("error", "Failed to delete question!");
                        }
                    } else {
                        request.setAttribute("error", "Question not found!");
                    }
                    // Reload question list with pagination
                    questions = questionDAO.selectByLessonIdAndStatus(lessonId, status, page, pageSize);
                    request.setAttribute("questions", questions);
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                } catch (NumberFormatException e) {
                    request.setAttribute("error", "Invalid Question ID format!");
                    request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in EditDeleteQuestionServlet: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "An error occurred while processing the request.");
            request.getRequestDispatcher("editDeleteQuestion.jsp").forward(request, response);
        }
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

    @Override
    public String getServletInfo() {
        return "Servlet for editing and deleting questions with pagination";
    }
}
