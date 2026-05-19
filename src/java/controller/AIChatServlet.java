package controller;

import AI.AiChat;
import dal.LessonDAO;
import model.Lesson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/aiChat")
public class AIChatServlet extends HttpServlet {

    private final AiChat aiChat = new AiChat();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userMessage = request.getParameter("message");
        String lessonIdStr = request.getParameter("lessonId");
        System.out.println("AIChatServlet: Received message='" + userMessage + "', lessonId='" + lessonIdStr + "'");

        // Validate message
        if (userMessage == null || userMessage.trim().isEmpty()) {
            System.out.println("AIChatServlet: Error: Message is empty");
            sendError(response, "Message cannot be empty");
            return;
        }

        // Validate lessonId
        int lessonId;
        try {
            lessonId = lessonIdStr != null && !lessonIdStr.trim().isEmpty() ? Integer.parseInt(lessonIdStr.trim()) : 0;
        } catch (NumberFormatException e) {
            System.out.println("AIChatServlet: Error: Invalid lesson ID format - '" + lessonIdStr + "'");
            sendError(response, "Invalid lesson ID format");
            return;
        }

        if (lessonId <= 0) {
            System.out.println("AIChatServlet: Error: Lesson ID is zero or negative - lessonId: " + lessonId);
            sendError(response, "Invalid lesson ID");
            return;
        }

        // Fetch lesson details
        LessonDAO lessonDAO = new LessonDAO();
        Lesson lesson = null;
        try {
            lesson = lessonDAO.getById(lessonId);
            System.out.println("AIChatServlet: Lesson fetched - " + (lesson != null ? "lessonName='" + lesson.getLessonName() + "'" : "null"));
        } catch (SQLException e) {
            System.err.println("AIChatServlet: SQL Error retrieving lesson for lessonId " + lessonId + ": " + e.getMessage());
            sendError(response, "Database error: " + e.getMessage());
            return;
        }

        if (lesson == null) {
            System.out.println("AIChatServlet: Error: Lesson not found for lessonId: " + lessonId);
            sendError(response, "Lesson not found for lessonId: " + lessonId);
            return;
        }

        // Construct AI prompt
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are an AI assistant helping a student with a lesson titled '").append(lesson.getLessonName()).append("'. ");
        prompt.append("Lesson content:\n").append(lesson.getContentText() != null ? lesson.getContentText() : "No content available").append("\n\n");
        prompt.append("The student asked: ").append(userMessage).append("\n\n");
        prompt.append("Please provide a clear and concise answer tailored to the lesson content.");
        System.out.println("AIChatServlet: Prompt constructed - " + prompt.toString());

        // Call AI
        String aiResponse;
        try {
            aiResponse = aiChat.generateContent(prompt.toString());
            System.out.println("AIChatServlet: AI Response - '" + aiResponse + "'");
        } catch (Exception e) {
            System.err.println("AIChatServlet: Error calling AI: " + e.getMessage());
            sendError(response, "Error calling AI: " + e.getMessage());
            return;
        }

        if (aiResponse == null || aiResponse.trim().isEmpty()) {
            System.err.println("AIChatServlet: Empty AI response");
            sendError(response, "Empty AI response");
            return;
        }

        // Return JSON response using Jackson
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        String jsonResponse = mapper.writeValueAsString(new ResponseAnswer(aiResponse));
        System.out.println("AIChatServlet: Sending JSON response - " + jsonResponse);
        response.getWriter().write(jsonResponse);
    }

    private void sendError(HttpServletResponse response, String errorMessage) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        String jsonError = mapper.writeValueAsString(new ResponseError(errorMessage));
        System.out.println("AIChatServlet: Sending error response - " + jsonError);
        response.getWriter().write(jsonError);
    }

    // Helper classes for JSON serialization
    private static class ResponseAnswer {
        public String answer;
        public ResponseAnswer(String answer) {
            this.answer = answer;
        }
    }

    private static class ResponseError {
        public String error;
        public ResponseError(String error) {
            this.error = error;
        }
    }
}