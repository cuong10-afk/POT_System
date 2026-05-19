package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import AI.GeminiAPI;
import dal.QuestionDAO;
import dal.LessonDAO;
import model.Question;
import model.Lesson;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

@WebServlet("/aiCreateQuestion")
public class AICreateQuestionStdServlet extends HttpServlet {

    private GeminiAPI geminiAPI;
    private QuestionDAO questionDAO;
    private LessonDAO lessonDAO;
    private static final Logger LOGGER = Logger.getLogger(AICreateQuestionStdServlet.class.getName());

    @Override
    public void init() {
        geminiAPI = new GeminiAPI();
        questionDAO = new QuestionDAO();
        lessonDAO = new LessonDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            // Get parameters from request
            String level = request.getParameter("level");
            String countStr = request.getParameter("count");
            String lessonIdStr = request.getParameter("lessonId");
            String userIdStr = request.getParameter("userId");
            String additionalRequirements = request.getParameter("additionalRequirements");

            // Validate input data
            if (level == null || level.trim().isEmpty() || !Arrays.asList("Remember", "Understand", "Apply").contains(level)) {
                throw new IllegalArgumentException("Invalid question level. Must be Remember, Understand, or Apply.");
            }
            int count = parseIntWithValidation(countStr, "Invalid number of questions.");
            if (count <= 0) {
                throw new IllegalArgumentException("Number of questions must be a positive number.");
            }
            int lessonId = parseIntWithValidation(lessonIdStr, "Invalid lesson ID.");
            int userId = parseIntWithValidation(userIdStr, "Invalid user ID.");

            // Get lesson information
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null) {
                LOGGER.log(Level.WARNING, "Lesson not found with lessonId: " + lessonId);
                throw new IllegalArgumentException("Lesson does not exist.");
            }

            // Get list of existing questions for the lesson
            List<Question> existingQuestions = questionDAO.selectByLessonId(lessonId);

            // Generate and save questions
            int createdQuestions = 0;
            for (int i = 0; i < count; i++) {
                try {
                    String prompt = buildPrompt(level, lesson, existingQuestions, additionalRequirements);
                    LOGGER.info("Sending API request for level " + level + ", question " + (i + 1) + "/" + count);
                    String result = geminiAPI.generateContent(prompt);
                    LOGGER.info("AI response for level " + level + ": " + result);
                    Question question = parseAIResponse(result, lessonId, userId, level);
                    if (question != null && !questionDAO.isQuestionContentExists(question.getQuestionContent())) {
                        questionDAO.insertAI(question);
                        createdQuestions++;
                        LOGGER.info("Successfully created question for level " + level + ": " + question.getQuestionContent());
                    } else {
                        LOGGER.info("Question already exists or is invalid for level " + level + ": " + 
                                (question != null ? question.getQuestionContent() : "null"));
                    }
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Error creating question for level " + level + ": " + e.getMessage(), e);
                    if (e.getMessage().contains("429")) {
                        LOGGER.warning("API limit exceeded. Retrying after 32 seconds...");
                        try {
                            Thread.sleep(32000); // Wait 32 seconds per retryDelay
                            i--; // Retry current question
                            continue;
                        } catch (InterruptedException ie) {
                            LOGGER.log(Level.SEVERE, "Retry interrupted: " + ie.getMessage(), ie);
                        }
                    }
                }
            }

            // Prepare success response
            String message = "Successfully created " + createdQuestions + " questions for the lesson.";
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"message\": \"" + message.replace("\"", "'") + "\"}");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error: " + e.getMessage(), e);
            String errorMessage = "Database error: " + e.getMessage();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"message\": \"" + errorMessage.replace("\"", "'") + "\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in doPost: " + e.getMessage(), e);
            String errorMessage = e.getMessage().contains("429") 
                    ? "Unable to create questions due to API limit exceeded. Please try again later or check your API service plan."
                    : e.getMessage();
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + errorMessage.replace("\"", "'") + "\"}");
        }
    }

    private int parseIntWithValidation(String value, String errorMessage) throws IllegalArgumentException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private String buildPrompt(String level, Lesson lesson, List<Question> existingQuestions, String additionalRequirements) {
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
        if (additionalRequirements != null && !additionalRequirements.trim().isEmpty()) {
            prompt.append("Additional requirements: ").append(additionalRequirements.trim()).append("\n");
        }
        prompt.append("\nThe new question must align with the lesson content, not duplicate existing questions, and follow this format EXACTLY:\n")
              .append("Question: [question content]\n")
              .append("Options: A) [option 1], B) [option 2], C) [option 3], D) [option 4]\n")
              .append("Correct: [exact text of the correct option, e.g., B) option 2]\n")
              .append("Ensure the Correct answer matches one of the Options EXACTLY, including all text, spaces, and punctuation.\n")
              .append("All content and new multiple-choice questions must be in English.\n");
        return prompt.toString();
    }

    private Question parseAIResponse(String result, int lessonId, int userId, String level) {
        if (result == null || result.trim().isEmpty()) {
            LOGGER.warning("Empty AI response for level " + level + ": " + result);
            return null;
        }

        String[] lines = result.split("\n");
        String questionContent = "";
        String answer = "";
        String correctAnswer = "";

        // Parse response lines
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("Question: ")) {
                questionContent = line.substring("Question: ".length()).trim();
            } else if (line.startsWith("Options: ")) {
                answer = line.substring("Options: ".length()).trim();
            } else if (line.startsWith("Correct: ")) {
                correctAnswer = line.substring("Correct: ".length()).trim();
            }
        }

        // Validate data
        if (questionContent.isEmpty() || answer.isEmpty() || correctAnswer.isEmpty()) {
            LOGGER.warning("Missing fields in AI response for level " + level + ": " + result);
            return null;
        }

        // Clean and split options
        answer = answer.replaceAll("\\s*,\\s*", ", "); // Normalize commas and spaces
        String[] options = answer.split(",\\s*(?=[A-D]\\))");
        options = Arrays.stream(options)
                .map(String::trim)
                .filter(opt -> !opt.isEmpty())
                .toArray(String[]::new);

        // Validate number of options
        if (options.length < 4) {
            LOGGER.warning("Invalid options format from AI for level " + level + ": " + answer + ". Full AI response: " + result);
            return null;
        }

        // Normalize and validate correct answer
        String normalizedCorrectAnswer = normalizeString(correctAnswer);
        boolean isValidFormat = false;
        for (String opt : options) {
            if (normalizeString(opt).equals(normalizedCorrectAnswer)) {
                isValidFormat = true;
                break;
            }
        }
        if (!isValidFormat) {
            LOGGER.warning("Invalid correct answer from AI for level " + level + ": " + correctAnswer + ". Options: " + Arrays.toString(options) + ". Full AI response: " + result);
            return null;
        }

        // Create Question object
        return new Question(0, questionContent, lessonId, "Active", true, answer, correctAnswer, userId, level);
    }

    // String normalization function
    private String normalizeString(String input) {
        return input.replaceAll("\\s+", " ") // Normalize whitespace
                    .replaceAll("[^a-zA-Z0-9\\s)]", "") // Remove unnecessary punctuation
                    .trim()
                    .toLowerCase();
    }
}