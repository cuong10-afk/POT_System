package controller;

import dal.QuestionDAO;
import dal.LessonDAO;
import model.Question;
import model.Lesson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

@WebServlet("/createQuestionCont")
public class CreateQuestionContServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(CreateQuestionContServlet.class.getName());
    private QuestionDAO questionDAO;
    private LessonDAO lessonDAO;

    @Override
    public void init() {
        questionDAO = new QuestionDAO();
        lessonDAO = new LessonDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Lấy tham số từ request
        String lessonIdStr = request.getParameter("lessonId");
        String chapterIdStr = request.getParameter("chapterId");
        String subjectIdStr = request.getParameter("subjectId");
        String gradeIdStr = request.getParameter("gradeId");
        String level = request.getParameter("questionLevel");

        // Kiểm tra và chuyển đổi tham số
        int lessonId = parseIntWithValidation(lessonIdStr, "Invalid lesson ID.", 0);
        int chapterId = parseIntWithValidation(chapterIdStr, "Invalid chapter ID.", 0);
        int subjectId = parseIntWithValidation(subjectIdStr, "Invalid subject ID.", 0);
        int gradeId = parseIntWithValidation(gradeIdStr, "Invalid grade ID.", 0);

        // Đặt thuộc tính cho request
        request.setAttribute("lessonId", lessonId);
        request.setAttribute("chapterId", chapterId);
        request.setAttribute("subjectId", subjectId);
        request.setAttribute("gradeId", gradeId);
        request.setAttribute("questionLevel", level);

        // Chuyển tiếp đến JSP
        request.getRequestDispatcher("createQuestionCont.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        String action = request.getParameter("action");

        if ("generateAI".equals(action)) {
            // Xử lý tạo câu hỏi bằng AI
            String level = request.getParameter("level");
            String lessonIdStr = request.getParameter("lessonId");

            // Kiểm tra tham số
            if (level == null || level.trim().isEmpty() || !Arrays.asList("Remember", "Understand", "Apply").contains(level)) {
                LOGGER.log(Level.WARNING, "Mức độ câu hỏi không hợp lệ: " + level);
                sendJsonError(response, "Invalid question level. Must be Remember, Understand, or Apply.");
                return;
            }
            int lessonId = parseIntWithValidation(lessonIdStr, "Invalid lesson ID.", 0);
            if (lessonId == 0) {
                LOGGER.log(Level.WARNING, "Không tìm thấy lessonId trong request");
                sendJsonError(response, "Lesson ID is required.");
                return;
            }

            // Lấy thông tin bài học
            Lesson lesson;
            try {
                lesson = lessonDAO.getById(lessonId);
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Lỗi SQL khi lấy bài học: " + e.getMessage(), e);
                sendJsonError(response, "Database error: " + e.getMessage());
                return;
            }
            if (lesson == null) {
                LOGGER.log(Level.WARNING, "Không tìm thấy bài học với lessonId: " + lessonId);
                sendJsonError(response, "Lesson not found for lessonId: " + lessonId);
                return;
            }

            // Lấy danh sách câu hỏi hiện có
            List<Question> existingQuestions = questionDAO.selectByLessonId(lessonId);

            // Tạo prompt cho AI
            String prompt = buildPrompt(level, lesson, existingQuestions);
            LOGGER.info("Prompt sent to AI for level " + level + ": " + prompt);

            // Gọi AI servlet
            String aiResponse;
            try {
                aiResponse = callAIServlet(request, prompt);
                LOGGER.info("AI Response for level " + level + ": " + aiResponse);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Lỗi khi gọi AIServlet: " + e.getMessage(), e);
                if (e.getMessage().contains("429")) {
                    LOGGER.warning("Vượt quá giới hạn API. Thử lại sau 32 giây...");
                    try {
                        Thread.sleep(32000); // Chờ 32 giây theo retryDelay
                        aiResponse = callAIServlet(request, prompt); // Thử lại
                        LOGGER.info("AI Response after retry for level " + level + ": " + aiResponse);
                    } catch (InterruptedException ie) {
                        LOGGER.log(Level.SEVERE, "Thử lại bị gián đoạn: " + ie.getMessage(), ie);
                        sendJsonError(response, "Retry interrupted: " + ie.getMessage());
                        return;
                    } catch (Exception retryEx) {
                        LOGGER.log(Level.SEVERE, "Lỗi khi thử lại AIServlet: " + retryEx.getMessage(), retryEx);
                        sendJsonError(response, "Error generating question after retry: " + retryEx.getMessage());
                        return;
                    }
                } else {
                    sendJsonError(response, "Error generating question: " + e.getMessage());
                    return;
                }
            }

            // Phân tích phản hồi AI
            String[] parts = aiResponse.split("\n");
            if (parts.length < 3) {
                LOGGER.warning("Định dạng phản hồi AI không hợp lệ: " + aiResponse);
                sendJsonError(response, "Invalid AI response format: Expected at least 3 lines");
                return;
            }

            String questionContent = parts[0].startsWith("Question: ") ? parts[0].substring("Question: ".length()).trim() : "";
            String answer = parts[1].startsWith("Options: ") ? parts[1].substring("Options: ".length()).trim() : "";
            String correctAnswer = parts[2].startsWith("Correct: ") ? parts[2].substring("Correct: ".length()).trim() : "";

            // Kiểm tra dữ liệu hợp lệ
            if (questionContent.isEmpty() || answer.isEmpty() || correctAnswer.isEmpty()) {
                LOGGER.warning("Thiếu trường trong phản hồi AI: " + aiResponse);
                sendJsonError(response, "Incomplete AI response: Missing question, options, or correct answer");
                return;
            }

            // Làm sạch và tách tùy chọn
            answer = answer.replaceAll("\\s*,\\s*", ", "); // Chuẩn hóa dấu phẩy và khoảng trắng
            String[] options = answer.split(",\\s*(?=[A-D]\\))");
            options = Arrays.stream(options)
                    .map(String::trim)
                    .filter(opt -> !opt.isEmpty())
                    .toArray(String[]::new);

            // Kiểm tra số lượng tùy chọn
            if (options.length < 4) {
                LOGGER.warning("Định dạng tùy chọn không hợp lệ từ AI: " + answer + ". Full AI response: " + aiResponse);
                sendJsonError(response, "Invalid options format: Expected at least 4 options (A, B, C, D)");
                return;
            }

            // Chuẩn hóa và kiểm tra đáp án đúng
            String normalizedCorrectAnswer = normalizeString(correctAnswer);
            boolean isValidFormat = false;
            for (String opt : options) {
                if (normalizeString(opt).equals(normalizedCorrectAnswer)) {
                    isValidFormat = true;
                    break;
                }
            }
            if (!isValidFormat) {
                LOGGER.warning("Đáp án đúng không hợp lệ từ AI: " + correctAnswer + ". Options: " + Arrays.toString(options) + ". Full AI response: " + aiResponse);
                sendJsonError(response, "Correct answer must match one of the options with full format (e.g., A) answer 1)");
                return;
            }

            // Trả về phản hồi JSON
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{"
                    + "\"questionContent\": \"" + questionContent.replace("\"", "\\\"") + "\","
                    + "\"answer\": \"" + answer.replace("\"", "\\\"") + "\","
                    + "\"correctAnswer\": \"" + correctAnswer.replace("\"", "\\\"") + "\""
                    + "}");
        } else {
            // Xử lý tạo câu hỏi thủ công
            String questionContent = request.getParameter("questionContent");
            String answer = request.getParameter("answer");
            String correctAnswer = request.getParameter("correctAnswer");
            String level = request.getParameter("questionLevel");
            String lessonIdStr = request.getParameter("lessonId");
            String chapterIdStr = request.getParameter("chapterId");
            String subjectIdStr = request.getParameter("subjectId");
            String gradeIdStr = request.getParameter("gradeId");
            String isAi = request.getParameter("isAI");

            // Kiểm tra tham số
            int lessonId = parseIntWithValidation(lessonIdStr, "Invalid lesson ID.", 0);
            int chapterId = parseIntWithValidation(chapterIdStr, "Invalid chapter ID.", 0);
            int subjectId = parseIntWithValidation(subjectIdStr, "Invalid subject ID.", 0);
            int gradeId = parseIntWithValidation(gradeIdStr, "Invalid grade ID.", 0);

            if (questionContent == null || questionContent.trim().isEmpty()
                    || answer == null || answer.trim().isEmpty()
                    || correctAnswer == null || correctAnswer.trim().isEmpty()) {
                sendErrorToJsp(request, response, "Please fill in all fields.", "error", chapterId, subjectId, gradeId);
                return;
            }

            // Kiểm tra định dạng đáp án
            String answerRegex = "^[A-Z]\\)\\s*[^,]+,\\s*[A-Z]\\)\\s*[^,]+(?:,\\s*[A-Z]\\)\\s*[^,]+)*$";
            String[] options = Arrays.stream(answer.split(",\\s*(?=[A-Z]\\)\\s*)"))
                    .map(String::trim)
                    .filter(opt -> !opt.isEmpty())
                    .toArray(String[]::new);
            if (!answer.matches(answerRegex) || options.length < 2) {
                sendErrorToJsp(request, response, "Answer options must have at least 2 choices, format: A) text, B) text, ...", "error", chapterId, subjectId, gradeId);
                return;
            }

            // Kiểm tra đáp án đúng
            boolean isCorrectAnswerValid = false;
            for (String opt : options) {
                if (normalizeString(opt).equals(normalizeString(correctAnswer))) {
                    isCorrectAnswerValid = true;
                    break;
                }
            }
            if (!isCorrectAnswerValid) {
                sendErrorToJsp(request, response, "Correct answer must match one option in answer options with full format (e.g., A) answer 1).", "error", chapterId, subjectId, gradeId);
                return;
            }

            // Lưu câu hỏi vào cơ sở dữ liệu
            try {
                if (questionDAO.isQuestionContentExists(questionContent.trim())) {
                    sendErrorToJsp(request, response, "This question content already exists.", "error", chapterId, subjectId, gradeId);
                    return;
                }

                Question question = new Question();
                question.setQuestionContent(questionContent.trim());
                question.setLessonId(lessonId);
                question.setLevel(level);
                question.setStatus("Active");
                question.setAiGenerated(isAi != null && isAi.equals("1"));
                question.setAnswer(answer.trim());
                question.setCorrectAnswer(correctAnswer.trim());

                questionDAO.insert(question);

                request.setAttribute("message", "Question created successfully!");
                request.setAttribute("messageType", "success");
                request.setAttribute("chapterId", chapterId);
                request.setAttribute("subjectId", subjectId);
                request.setAttribute("gradeId", gradeId);
                request.getRequestDispatcher("createQuestionCont.jsp").forward(request, response);
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Lỗi SQL khi lưu câu hỏi: " + e.getMessage(), e);
                sendErrorToJsp(request, response, "Error creating question: " + e.getMessage(), "error", chapterId, subjectId, gradeId);
            }
        }
    }

    private int parseIntWithValidation(String value, String errorMessage, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private String buildPrompt(String level, Lesson lesson, List<Question> existingQuestions) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Create a new multiple-choice question for the lesson titled '")
              .append(lesson.getLessonName())
              .append("' with difficulty level '")
              .append(level)
              .append("' (based on Bloom's Taxonomy: Remember, Understand, Apply).\n");
        if ("Apply".equals(level)) {
            prompt.append("The question must involve applying lesson concepts to a clear, concise real-world scenario or problem. Ensure the question is straightforward and the correct answer matches one of the options exactly.\n");
        }
        prompt.append("Lesson content:\n")
              .append(lesson.getContentText() != null ? lesson.getContentText() : "No content available")
              .append("\n\n");
        prompt.append("List of existing questions in the lesson (to avoid duplication):\n");
        if (existingQuestions.isEmpty()) {
            prompt.append("No existing questions currently.\n");
        } else {
            for (Question q : existingQuestions) {
                prompt.append("- ").append(q.getQuestionContent() != null ? q.getQuestionContent() : "No content")
                      .append("\n");
            }
        }
        prompt.append("\nThe new question must align with the lesson content, not duplicate existing questions, and follow this format EXACTLY:\n")
              .append("Question: [question content]\n")
              .append("Options: A) [option 1], B) [option 2], C) [option 3], D) [option 4]\n")
              .append("Correct: [exact text of the correct option, e.g., B) option 2]\n")
              .append("Ensure the Correct answer matches one of the Options EXACTLY, including all text, spaces, and punctuation.\n")
              .append("All content and new multiple-choice questions must be in English.\n");
        return prompt.toString();
    }

    private String callAIServlet(HttpServletRequest request, String prompt) throws IOException {
        // Gọi AI endpoint
        CloseableHttpClient client = HttpClients.createDefault();
        String contextPath = request.getContextPath();
        String aiUrl = "http://localhost:8080" + (contextPath.isEmpty() ? "" : contextPath) + "/ai";
        LOGGER.info("Calling AI endpoint: " + aiUrl);

        HttpPost post = new HttpPost(aiUrl);
        post.setHeader("Content-Type", "application/x-www-form-urlencoded");
        post.setEntity(new StringEntity("prompt=" + java.net.URLEncoder.encode(prompt, "UTF-8"), "UTF-8"));

        try (CloseableHttpResponse response = client.execute(post)) {
            int statusCode = response.getStatusLine().getStatusCode();
            LOGGER.info("AI Servlet response status: " + statusCode);
            if (statusCode != 200) {
                throw new IOException("AI Servlet request failed: Status " + statusCode);
            }
            return EntityUtils.toString(response.getEntity(), "UTF-8");
        }
    }

    private String normalizeString(String input) {
        // Chuẩn hóa chuỗi
        return input.replaceAll("\\s+", " ") 
                    .replaceAll("[^a-zA-Z0-9\\s)]", "") 
                    .trim()
                    .toLowerCase();
    }

    private void sendJsonError(HttpServletResponse response, String message) throws IOException {
        // Gửi phản hồi lỗi JSON
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().write("{\"error\": \"" + message.replace("\"", "'") + "\"}");
    }

    private void sendErrorToJsp(HttpServletRequest request, HttpServletResponse response, String message, String messageType, 
            int chapterId, int subjectId, int gradeId) throws ServletException, IOException {
        // Gửi lỗi đến JSP
        request.setAttribute("message", message);
        request.setAttribute("messageType", messageType);
        request.setAttribute("chapterId", chapterId);
        request.setAttribute("subjectId", subjectId);
        request.setAttribute("gradeId", gradeId);
        request.getRequestDispatcher("createQuestionCont.jsp").forward(request, response);
    }
}