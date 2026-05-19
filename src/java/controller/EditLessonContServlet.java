
package controller;

import dal.LessonDAO;
import dal.QuestionDAO;
import model.Lesson;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/editLessonCont")
public class EditLessonContServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int lessonId = Integer.parseInt(request.getParameter("lessonId"));
        int subjectId = Integer.parseInt(request.getParameter("subjectId"));
        int gradeId = Integer.parseInt(request.getParameter("gradeId"));
        String removeQuestionId = request.getParameter("removeQuestionId");

        try {
            LessonDAO lessonDAO = new LessonDAO();
            QuestionDAO questionDAO = new QuestionDAO();
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null) {
                request.setAttribute("errorLes", "Lesson not found.");
                request.getRequestDispatcher("error.jsp").forward(request, response);
                return;
            }

            // Handle question removal
            if (removeQuestionId != null) {
                questionDAO.clearLessonId(Integer.parseInt(removeQuestionId));
                response.sendRedirect("editLessonCont?lessonId=" + lessonId + "&subjectId=" + subjectId + "&gradeId=" + gradeId);
                return;
            }

            request.setAttribute("lesson", lesson);
            request.setAttribute("availableQuestions", questionDAO.selectAll());
            request.setAttribute("selectedQuestions", questionDAO.selectByLessonId(lessonId));
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.getRequestDispatcher("editLessonCont.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("errorLes", "Error retrieving lesson: " + e.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int lessonId = Integer.parseInt(request.getParameter("lessonId"));
        int chapterId = Integer.parseInt(request.getParameter("chapterId"));
        int subjectId = Integer.parseInt(request.getParameter("subjectId"));
        int gradeId = Integer.parseInt(request.getParameter("gradeId"));
        String lessonName = request.getParameter("lessonName");
        String contentText = request.getParameter("contentText");
        String fileUrl = request.getParameter("fileUrl");
        String status = request.getParameter("status");
        String[] selectedQuestions = request.getParameterValues("questions");

        HttpSession session = request.getSession();

        try {
            LessonDAO lessonDAO = new LessonDAO();
            QuestionDAO questionDAO = new QuestionDAO();

            // Validate lesson name
            if (lessonName == null || lessonName.trim().isEmpty()) {
                request.setAttribute("errorLes", "Lesson name cannot be empty.");
                session.removeAttribute("successLes");
                request.setAttribute("lesson", lessonDAO.getById(lessonId));
                request.setAttribute("availableQuestions", questionDAO.selectAll());
                request.setAttribute("selectedQuestions", questionDAO.selectByLessonId(lessonId));
                request.setAttribute("subjectId", subjectId);
                request.setAttribute("gradeId", gradeId);
                request.getRequestDispatcher("editLessonCont.jsp").forward(request, response);
                return;
            }

            // Check for duplicate lesson name
            if (lessonDAO.isLessonNameExists(lessonName, chapterId, lessonId)) {
                request.setAttribute("errorLes", "Lesson name already exists in this chapter.");
                session.removeAttribute("successLes");
                request.setAttribute("lesson", lessonDAO.getById(lessonId));
                request.setAttribute("availableQuestions", questionDAO.selectAll());
                request.setAttribute("selectedQuestions", questionDAO.selectByLessonId(lessonId));
                request.setAttribute("subjectId", subjectId);
                request.setAttribute("gradeId", gradeId);
                request.getRequestDispatcher("editLessonCont.jsp").forward(request, response);
                return;
            }

            // Validate YouTube video ID
            if (!fileUrl.matches("^[a-zA-Z0-9_-]{11}$")) {
                request.setAttribute("errorLes", "Invalid YouTube video ID.");
                session.removeAttribute("successLes");
                request.setAttribute("lesson", lessonDAO.getById(lessonId));
                request.setAttribute("availableQuestions", questionDAO.selectAll());
                request.setAttribute("selectedQuestions", questionDAO.selectByLessonId(lessonId));
                request.setAttribute("subjectId", subjectId);
                request.setAttribute("gradeId", gradeId);
                request.getRequestDispatcher("editLessonCont.jsp").forward(request, response);
                return;
            }

            // Check if selected questions are already linked to another lesson
            if (selectedQuestions != null) {
                for (String questionId : selectedQuestions) {
                    int qId = Integer.parseInt(questionId);
                    // Kiểm tra nếu câu hỏi đã liên kết với lesson khác (khác lessonId hiện tại)
                    if (questionDAO.isLinkedToLesson(qId) && !questionDAO.selectByLessonId(lessonId).stream().anyMatch(q -> q.getQuestionId() == qId)) {
                        request.setAttribute("errorLes", "One or more selected questions are already linked to another lesson.");
                        session.removeAttribute("successLes");
                        request.setAttribute("lesson", lessonDAO.getById(lessonId));
                        request.setAttribute("availableQuestions", questionDAO.selectAll());
                        request.setAttribute("selectedQuestions", questionDAO.selectByLessonId(lessonId));
                        request.setAttribute("subjectId", subjectId);
                        request.setAttribute("gradeId", gradeId);
                        request.getRequestDispatcher("editLessonCont.jsp").forward(request, response);
                        return;
                    }
                }
            }

            // Update lesson details
            Lesson lesson = new Lesson();
            lesson.setLessonId(lessonId);
            lesson.setLessonName(lessonName);
            lesson.setChapterId(chapterId);
            lesson.setContentText(contentText);
            lesson.setFileUrl(fileUrl);
            lesson.setStatus(status);
            lesson.setInactiveDate(status.equals("Inactive") ? new Timestamp(System.currentTimeMillis()) : null);
            lessonDAO.update(lesson);

            // Add new selected questions
            if (selectedQuestions != null) {
                for (String questionId : selectedQuestions) {
                    int qId = Integer.parseInt(questionId);
                    if (!questionDAO.selectByLessonId(lessonId).stream().anyMatch(q -> q.getQuestionId() == qId)) {
                        questionDAO.updateLessonId(qId, lessonId);
                    }
                }
            }

            // Set success message
            session.setAttribute("successLes", "Lesson updated successfully!");
            response.sendRedirect("editLessonCont?lessonId=" + lessonId + "&subjectId=" + subjectId + "&gradeId=" + gradeId);
        } catch (SQLException e) {
            request.setAttribute("errorLes", "Error updating lesson: " + e.getMessage());
            session.removeAttribute("successLes");
            request.setAttribute("lessonId", lessonId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.getRequestDispatcher("editLessonCont.jsp").forward(request, response);
        }
    }
}
