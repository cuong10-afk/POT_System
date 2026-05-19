
package controller;

import AI.AiChat;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

@WebServlet("/systemStatsChat")
public class SystemStatsChatServlet extends HttpServlet {

    private final AiChat aiChat = new AiChat();
    private static final String STATS_FILE_PATH = "/WEB-INF/stats/system_stats.txt";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userMessage = request.getParameter("message");
        System.out.println("SystemStatsChatServlet: Received message='" + userMessage + "'");

        // Validate message
        if (userMessage == null || userMessage.trim().isEmpty()) {
            System.out.println("SystemStatsChatServlet: Error: Message is empty");
            sendError(response, "Message cannot be empty");
            return;
        }

        // Read system statistics from file
        String statsContent;
        try {
            statsContent = readStatsFile(request);
            System.out.println("SystemStatsChatServlet: Stats file content - " + statsContent);
        } catch (IOException e) {
            System.err.println("SystemStatsChatServlet: Error reading stats file: " + e.getMessage());
            sendError(response, "Error reading system statistics: " + e.getMessage());
            return;
        }

        if (statsContent.isEmpty()) {
            System.err.println("SystemStatsChatServlet: Stats file is empty");
            sendError(response, "System statistics data is empty");
            return;
        }

        // Construct AI prompt
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are an AI assistant answering questions about the Online Learning System (OLS) based on the following documentation:\n");
        prompt.append(statsContent).append("\n\n");
        prompt.append("The user asked: ").append(userMessage).append("\n\n");
        prompt.append("Instructions:\n");
        prompt.append("- If the question is about the Online Learning System (e.g., its features, statistics, architecture, or users), provide a clear and concise answer based solely on the provided documentation.\n");
        prompt.append("- If the documentation does not contain enough information to answer a system-related question, state: 'The provided documentation does not contain this information.' and, if possible, provide a general answer using accurate external knowledge.\n");
        prompt.append("- If the question is unrelated to the Online Learning System, answer it using accurate external knowledge, but clarify that the answer is not based on the system documentation.\n");
        prompt.append("- Always ensure the answer is accurate, concise, and polite.\n");

        // Call AI
        String aiResponse;
        try {
            aiResponse = aiChat.generateContent(prompt.toString());
            System.out.println("SystemStatsChatServlet: AI Response - '" + aiResponse + "'");
        } catch (Exception e) {
            System.err.println("SystemStatsChatServlet: Error calling AI: " + e.getMessage());
            sendError(response, "Error calling AI: " + e.getMessage());
            return;
        }

        if (aiResponse == null || aiResponse.trim().isEmpty()) {
            System.err.println("SystemStatsChatServlet: Empty AI response");
            sendError(response, "Empty AI response");
            return;
        }

        // Return JSON response using Jackson
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        String jsonResponse = mapper.writeValueAsString(new ResponseAnswer(aiResponse));
        System.out.println("SystemStatsChatServlet: Sending JSON response - " + jsonResponse);
        response.getWriter().write(jsonResponse);
    }

    private String readStatsFile(HttpServletRequest request) throws IOException {
        StringBuilder content = new StringBuilder();
        String filePath = request.getServletContext().getRealPath(STATS_FILE_PATH);
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    private void sendError(HttpServletResponse response, String errorMessage) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        String jsonError = mapper.writeValueAsString(new ResponseError(errorMessage));
        System.out.println("SystemStatsChatServlet: Sending error response - " + jsonError);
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
