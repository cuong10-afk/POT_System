package controller;

import dal.QuestionDAO;
import model.Question;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "AddQuestionCTServlet", urlPatterns = {"/AddQuestionCTServlet"})
public class AddQuestionCTServlet extends HttpServlet {

    private QuestionDAO questionDAO = new QuestionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        model.User user = (model.User) session.getAttribute("user");

        if (user == null || !"Content Manager".equals(user.getRole())) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }
        request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        model.User user = (model.User) session.getAttribute("user");

        if (user == null || !"Content Manager".equals(user.getRole())) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        try {
            Question question = new Question();
            // --- VALIDATION CHO CÁC TRƯỜNG KHÁC (GIỮ NGUYÊN) ---
            String questionContent = request.getParameter("questionContent");
            if (questionContent == null || questionContent.trim().isEmpty()) {
                request.setAttribute("error", "Question content is required.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }
            if (questionContent.length() > 500) {
                request.setAttribute("error", "Question content must not exceed 500 characters.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }
            question.setQuestionContent(questionContent);

            String lessonIdStr = request.getParameter("lessonId");
            if (lessonIdStr == null || lessonIdStr.trim().isEmpty()) {
                request.setAttribute("error", "Lesson ID is required.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }
            int lessonId = Integer.parseInt(lessonIdStr);
            if (lessonId < 1) {
                request.setAttribute("error", "Lesson ID must be a positive number.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }
            if (!questionDAO.isValidLessonId(lessonId)) {
                request.setAttribute("error", "Invalid Lesson ID. Please enter a valid Lesson ID.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }
            question.setLessonId(lessonId);

            String status = request.getParameter("status");
            question.setStatus(status);

            String aiGeneratedStr = request.getParameter("aiGenerated");
            question.setAiGenerated(Boolean.parseBoolean(aiGeneratedStr));

            // --- VALIDATION CHO TRƯỜNG ANSWER (GIỮ NGUYÊN) ---
            String answer = request.getParameter("answer");
            if (answer == null || answer.trim().isEmpty()) {
                request.setAttribute("error", "At least two answer options are required.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }
            Pattern answerPattern = Pattern.compile("^([A-Z])\\)\\s*[^\\s].*?(?:,\\s*[A-Z]\\)\\s*[^\\s].*?)+$");
            Matcher answerMatcher = answerPattern.matcher(answer.trim());
            String[] answerOptions = answer.trim().split("\\s*(?=[A-Z]\\))");
            if (!answerMatcher.matches() || answerOptions.length < 2) {
                request.setAttribute("error", "Answer options must be at least 2 and formatted as 'A) option, B) option', etc.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }
            for (String option : answerOptions) {
                if (option.length() > 500) {
                    request.setAttribute("error", "Each answer option must not exceed 500 characters.");
                    request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                    return;
                }
            }
            Set<String> uniqueOptions = new HashSet<>();
            Pattern optionPattern = Pattern.compile("^([A-Z])\\)\\s*(.*?)$");
            for (String option : answerOptions) {
                Matcher matcher = optionPattern.matcher(option.trim());
                if (matcher.matches()) {
                    String content = matcher.group(2).trim();
                    if (!uniqueOptions.add(content.toLowerCase())) {
                        request.setAttribute("error", "Answer options must be unique.");
                        request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                        return;
                    }
                }
            }
            question.setAnswer(answer);
            
            // START: THAY ĐỔI LOGIC VALIDATION CHO CORRECT ANSWER
            
            // Tạo một Set chứa tất cả các lựa chọn đầy đủ (full option) hợp lệ
            Set<String> validFullOptions = new HashSet<>(Arrays.asList(answerOptions));

            String correctAnswer = request.getParameter("correctAnswer");
            if (correctAnswer == null || correctAnswer.trim().isEmpty()) {
                request.setAttribute("error", "Correct answer is required.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }

            // Tách các câu trả lời đúng đã nhập
            String[] submittedCorrects = correctAnswer.trim().split("\\s*,\\s*(?=[A-Z]\\))");
            if (submittedCorrects.length == 0 || submittedCorrects[0].isEmpty()) {
                request.setAttribute("error", "At least one correct answer must be provided.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }

            for (String correct : submittedCorrects) {
                String trimmedCorrect = correct.trim();
                // 1. Kiểm tra định dạng: "A) Text"
                if (!trimmedCorrect.matches("^[A-Z]\\)\\s*.+")) {
                    request.setAttribute("error", "Invalid format for correct answer: '" + trimmedCorrect + "'. Must be 'A) Option'.");
                    request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                    return;
                }
                // 2. Kiểm tra xem câu trả lời có tồn tại trong các lựa chọn đã cho không
                if (!validFullOptions.contains(trimmedCorrect)) {
                    request.setAttribute("error", "Correct answer '" + trimmedCorrect + "' does not match any provided options.");
                    request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                    return;
                }
            }
            question.setCorrectAnswer(correctAnswer);

            // END: THAY ĐỔI

            String level = request.getParameter("level");
            question.setLevel(level);
            
            question.setUserID(user.getUserId()); 

            if (questionDAO.isQuestionContentExists(question.getQuestionContent())) {
                request.setAttribute("error", "Question content already exists.");
                request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
                return;
            }

            questionDAO.insert(question);
            response.sendRedirect("EditDeleteQuestionServlet");

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error: " + e.getMessage());
            request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            request.setAttribute("error", "Invalid Lesson ID format.");
            request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "An error occurred: " + e.getMessage());
            request.getRequestDispatcher("addQuestionCT.jsp").forward(request, response);
        }
    }
}