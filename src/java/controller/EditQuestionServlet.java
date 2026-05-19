package controller;

import dal.LessonDAO;
import dal.QuestionDAO;
import model.Lesson;
import model.Question;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/EditQuestionServlet")
public class EditQuestionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String questionIdParam = request.getParameter("id");
        try {
            int questionId = Integer.parseInt(questionIdParam);
            QuestionDAO questionDAO = new QuestionDAO();
            Question question = questionDAO.getQuestionById(questionId);

            if (question == null) {
                request.setAttribute("error", "Không tìm thấy câu hỏi.");
            } else {
                request.setAttribute("question", question);
                LessonDAO lessonDAO = new LessonDAO();
                List<Lesson> lessons = lessonDAO.selectAll();
                request.setAttribute("lessons", lessons);
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID câu hỏi không hợp lệ.");
        }
        request.getRequestDispatcher("editQuestion.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int questionId = Integer.parseInt(request.getParameter("questionId"));
            String questionContent = request.getParameter("questionContent");
            int lessonId = Integer.parseInt(request.getParameter("lessonId"));
            String status = request.getParameter("status");
            boolean isAiGenerated = Boolean.parseBoolean(request.getParameter("isAiGenerated"));
            String answer = request.getParameter("answer").trim();
            String correctAnswer = request.getParameter("correctAnswer").trim();

            // Server-side validation
            String error = validateAnswer(answer, correctAnswer);
            if (error != null) {
                response.sendRedirect("editQuestion.jsp?id=" + questionId + "&error=" + java.net.URLEncoder.encode(error, "UTF-8"));
                return;
            }

            Question question = new Question();
            question.setQuestionId(questionId);
            question.setQuestionContent(questionContent);
            question.setLessonId(lessonId);
            question.setStatus(status);
            question.setAiGenerated(isAiGenerated);
            question.setAnswer(answer);
            question.setCorrectAnswer(correctAnswer);

            QuestionDAO questionDAO = new QuestionDAO();
            boolean success = questionDAO.updateQuestion(question);

            if (success) {
                response.sendRedirect("QuestionListServlet");
            } else {
                response.sendRedirect("editQuestion.jsp?id=" + questionId + "&error=" + java.net.URLEncoder.encode("Failed to update question", "UTF-8"));
            }
        } catch (NumberFormatException e) {
            response.sendRedirect("editQuestion.jsp?error=" + java.net.URLEncoder.encode("Invalid input format", "UTF-8"));
        }
    }

    private String validateAnswer(String answer, String correctAnswer) {
        // Validate answer not empty
        if (answer == null || answer.isEmpty()) {
            return "Đáp án không được để trống.";
        }

        // Validate answer length
        if (answer.length() > 500) {
            return "Tổng độ dài đáp án không được vượt quá 500 ký tự.";
        }

        // Validate answer format
        String answerRegex = "^[A-Z]\\)\\s*[^,\\s]+(\\s*,\\s*[A-Z]\\)\\s*[^,\\s]+)*$";
        if (!answer.matches(answerRegex)) {
            return "Đáp án phải có định dạng như: A) nội dung, B) nội dung, ...";
        }

        // Ensure at least 2 answers and check individual answer length
        String[] answers = answer.split("\\s*,\\s*");
        if (answers.length < 2) {
            return "Phải có ít nhất 2 đáp án.";
        }
        for (String ans : answers) {
            if (ans.length() > 100) {
                return "Mỗi đáp án không được vượt quá 100 ký tự.";
            }
        }

        // Validate correctAnswer not empty
        if (correctAnswer == null || correctAnswer.isEmpty()) {
            return "Đáp án đúng không được để trống.";
        }

        // Validate correctAnswer length
        if (correctAnswer.length() > 100) {
            return "Đáp án đúng không được vượt quá 100 ký tự.";
        }

        // Validate correctAnswer
        boolean isValidCorrectAnswer = false;
        for (String ans : answers) {
            if (ans.equals(correctAnswer)) {
                isValidCorrectAnswer = true;
                break;
            }
        }
        if (!isValidCorrectAnswer) {
            return "Đáp án đúng phải thuộc danh sách đáp án đã nhập.";
        }

        return null; // No error
    }
}
