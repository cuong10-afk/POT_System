package controller;

import dal.SubjectDAO;
import dal.TestDAO;
import dal.QuestionDAO;
import dal.TestQuestionDAO;
import dal.LessonDAO;
import dal.ChapterDAO;
import model.Subject;
import model.Test;
import model.Question;
import model.TestQuestion;
import model.Lesson;
import model.Chapter;
import AI.GeminiAPI;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import model.User;

@WebServlet("/AIGeneratePracticeServlet")
public class AIGeneratePracticeServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AIGeneratePracticeServlet.class.getName());
    private GeminiAPI geminiAPI;
    private QuestionDAO questionDAO;
    private LessonDAO lessonDAO;
    private SubjectDAO subjectDAO;
    private TestDAO testDAO;
    private TestQuestionDAO testQuestionDAO;
    private ChapterDAO chapterDAO;

    @Override
    public void init() {
        geminiAPI = new GeminiAPI();
        questionDAO = new QuestionDAO();
        lessonDAO = new LessonDAO();
        subjectDAO = new SubjectDAO();
        testDAO = new TestDAO();
        testQuestionDAO = new TestQuestionDAO();
        chapterDAO = new ChapterDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            // Get parameters from request
            String practiceName = request.getParameter("practiceName") != null ? 
                    request.getParameter("practiceName").trim() : "AI Practice " + System.currentTimeMillis();
            String durationStr = request.getParameter("duration");
            String subjectIdStr = request.getParameter("subjectId");
            String gradeIdStr = request.getParameter("gradeId");
            String rememberCountStr = request.getParameter("rememberQuestions");
            String understandCountStr = request.getParameter("understandQuestions");
            String applyCountStr = request.getParameter("applyQuestions");
            String additionalRequirements = request.getParameter("additionalRequirements");

            // Validate input data
            int duration = parseIntWithValidation(durationStr, "Please enter a valid duration (positive number).");
            if (duration <= 0) {
                throw new IllegalArgumentException("Test duration must be a positive number.");
            }

            int subjectId = parseIntWithValidation(subjectIdStr, "Invalid subject ID format.");
            int gradeId = parseIntWithValidation(gradeIdStr, "Invalid grade ID format.");
            int rememberCount = parseIntWithValidation(rememberCountStr, "Invalid number of Remember questions.");
            int understandCount = parseIntWithValidation(understandCountStr, "Invalid number of Understand questions.");
            int applyCount = parseIntWithValidation(applyCountStr, "Invalid number of Apply questions.");

            if (rememberCount + understandCount + applyCount == 0) {
                throw new IllegalArgumentException("Please select at least one question.");
            }

            // Validate subject
            Subject subject = subjectDAO.getSubjectById(subjectId);
            if (subject == null) {
                throw new IllegalArgumentException("Subject does not exist.");
            }

            // Get chapters and lessons
            List<Chapter> chapters = chapterDAO.selectBySubjectId(subjectId);
            if (chapters.isEmpty()) {
                throw new IllegalArgumentException("No chapters found for this subject.");
            }

            List<Lesson> lessons = new ArrayList<>();
            for (Chapter chapter : chapters) {
                lessons.addAll(lessonDAO.selectByChapterId(chapter.getChapterId()));
            }
            if (lessons.isEmpty()) {
                throw new IllegalArgumentException("No lessons found in the chapters of this subject.");
            }

            // Get existing questions
            List<Question> existingQuestions = new ArrayList<>();
            for (Lesson lesson : lessons) {
                existingQuestions.addAll(questionDAO.selectByLessonId(lesson.getLessonId()));
            }

            // Validate session and get studentId
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("user");
            int studentId = user.getUserId();
            if (!"Student".equalsIgnoreCase(user.getRole())) {
                throw new SecurityException("You must be logged in as a Student to create a test.");
            }

            // Create practice
            Test practice = new Test();
            practice.setTestName(practiceName);
            practice.setSubjectId(subjectId);
            practice.setDuration(duration);
            practice.setStatus("Active");
            practice.setTypes("Practice");
            practice.setStudentId(studentId);
            int practiceId = testDAO.insertForAi(practice);

            // Generate and save questions
            List<Question> questions = new ArrayList<>();
            int[] counts = {rememberCount, understandCount, applyCount};
            String[] levels = {"Remember", "Understand", "Apply"};
            for (int i = 0; i < levels.length; i++) {
                String level = levels[i];
                int count = counts[i];
                for (int j = 0; j < count; j++) {
                    try {
                        String prompt = buildPrompt(level, lessons, existingQuestions, additionalRequirements, subject);
                        LOGGER.info("Sending API request for level " + level + ", question " + (j + 1) + "/" + count);
                        String aiResponse = geminiAPI.generateContent(prompt);
                        LOGGER.info("AI response for level " + level + ": " + aiResponse);
                        Question question = parseAIResponse(aiResponse, getSuitableLessonId(lessons), level);
                        if (question != null && !questionDAO.isQuestionContentExists(question.getQuestionContent())) {
                            int questionId = questionDAO.insertForAi(question);
                            questions.add(question);

                            TestQuestion testQuestion = new TestQuestion();
                            testQuestion.setTestId(practiceId);
                            testQuestion.setQuestionId(questionId);
                            testQuestionDAO.insert(testQuestion);
                            LOGGER.info("Successfully created question for level " + level + ": " + question.getQuestionContent());
                        } else {
                            LOGGER.info("Question already exists or is invalid for level " + level + ": " + 
                                    (question != null ? question.getQuestionContent() : "null"));
                        }
                    } catch (Exception e) {
                        LOGGER.severe("Error creating question for level " + level + ": " + e.getMessage());
                        if (e.getMessage().contains("429")) {
                            LOGGER.warning("API rate limit exceeded. Retrying after 32 seconds...");
                            try {
                                Thread.sleep(32000);
                                j--;
                                continue;
                            } catch (InterruptedException ie) {
                                LOGGER.severe("Retry interrupted: " + ie.getMessage());
                            }
                        }
                    }
                }
            }

            // Prepare success response
            String message = "Successfully created test with " + questions.size() + " questions.";
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"message\": \"" + message.replace("\"", "'") + "\", \"practiceId\": " + practiceId + "}");
        } catch (Exception e) {
            LOGGER.severe("Error in doPost: " + e.getMessage());
            String errorMessage = e.getMessage().contains("429") 
                    ? "Unable to create questions due to API rate limit. Please try again later or check your API service plan."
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

    private int getSuitableLessonId(List<Lesson> lessons) {
        return lessons.isEmpty() ? 0 : lessons.get(0).getLessonId();
    }

    private String buildPrompt(String level, List<Lesson> lessons, List<Question> existingQuestions, 
            String additionalRequirements, Subject subject) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Create a new multiple-choice question for the subject '")
              .append(subject.getSubjectName())
              .append("' with difficulty level '")
              .append(level)
              .append("' (based on Bloom's Taxonomy: Remember, Understand, Apply).\n");
        if ("Apply".equals(level)) {
            prompt.append("The question must involve applying lesson concepts to a clear, concise real-world scenario or problem. Ensure the question is straightforward and the correct answer matches one of the options exactly.\n");
        }
        prompt.append("The question should cover content from the following lessons:\n");
        for (Lesson lesson : lessons) {
            prompt.append("- Lesson: ").append(lesson.getLessonName())
                  .append("  Content: ").append(lesson.getContentText() != null ? lesson.getContentText() : "No content available")
                  .append("\n");
        }
        prompt.append("\nList of existing questions (to avoid duplication):\n");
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

    private Question parseAIResponse(String result, int lessonId, String level) {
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
        answer = answer.replaceAll("\\s*,\\s*", ", "); 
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

        return new Question(0, questionContent, lessonId, "Active", true, answer, correctAnswer, level);
    }

    // String normalization function
    private String normalizeString(String input) {
        return input.replaceAll("\\s+", " ") // Normalize whitespace
                    .replaceAll("[^a-zA-Z0-9\\s)]", "") // Remove unnecessary punctuation
                    .trim()
                    .toLowerCase();
    }
}