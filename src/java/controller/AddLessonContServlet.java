package controller;

import dal.LessonDAO;
import dal.QuestionDAO;
import model.Lesson;
import model.Question;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/addLessonCont")
public class AddLessonContServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AddLessonContServlet.class.getName());

    private boolean isAuthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("loginuserv.jsp");
            return false;
        }
        User user = (User) session.getAttribute("user");
        if (!"Content Manager".equals(user.getRole())) {
            request.setAttribute("error", "Access denied. Content Manager role required.");
            response.sendRedirect("index.jsp");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request, response)) {
            return;
        }
        try {
            int chapterId = Integer.parseInt(request.getParameter("chapterId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            QuestionDAO questionDAO = new QuestionDAO();
            List<Question> availableQuestions = questionDAO.selectAll();
            request.setAttribute("availableQuestions", availableQuestions);
            request.setAttribute("chapterId", chapterId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.getRequestDispatcher("addLessonCont.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid chapterId: " + request.getParameter("chapterId"), e);
            request.setAttribute("error", "Invalid chapter ID.");
            request.getRequestDispatcher("lessonListCont.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request, response)) {
            return;
        }
        try {
            int chapterId = Integer.parseInt(request.getParameter("chapterId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String lessonName = request.getParameter("lessonName");
            String contentText = request.getParameter("contentText");
            String fileUrl = request.getParameter("fileUrl");
            String status = request.getParameter("status");
            String imageUrl = request.getParameter("imageUrl");
            String[] selectedQuestions = request.getParameterValues("questions");

            if (lessonName == null || lessonName.trim().isEmpty()) {
                request.setAttribute("error", "Lesson name cannot be empty.");
                QuestionDAO questionDAO = new QuestionDAO();
                request.setAttribute("availableQuestions", questionDAO.selectAll());
                request.setAttribute("chapterId", chapterId);
                request.setAttribute("subjectId", subjectId);
                request.setAttribute("gradeId", gradeId);
                request.getRequestDispatcher("addLessonCont.jsp").forward(request, response);
                return;
            }

            if (!fileUrl.matches("^[a-zA-Z0-9_-]{11}$")) {
                request.setAttribute("error", "Invalid YouTube video ID.");
                QuestionDAO questionDAO = new QuestionDAO();
                request.setAttribute("availableQuestions", questionDAO.selectAll());
                request.setAttribute("chapterId", chapterId);
                request.setAttribute("subjectId", subjectId);
                request.setAttribute("gradeId", gradeId);
                request.getRequestDispatcher("addLessonCont.jsp").forward(request, response);
                return;
            }

            // Check for duplicate lesson name
            LessonDAO lessonDAO = new LessonDAO();
            if (lessonDAO.isLessonNameExists(lessonName, chapterId, 0)) {
                request.setAttribute("error", "Lesson name already exists in this chapter.");
                QuestionDAO questionDAO = new QuestionDAO();
                request.setAttribute("availableQuestions", questionDAO.selectAll());
                request.setAttribute("chapterId", chapterId);
                request.setAttribute("subjectId", subjectId);
                request.setAttribute("gradeId", gradeId);
                request.getRequestDispatcher("addLessonCont.jsp").forward(request, response);
                return;
            }

            // Check if selected questions are already linked to another lesson
            if (selectedQuestions != null) {
                QuestionDAO questionDAO = new QuestionDAO();
                for (String questionId : selectedQuestions) {
                    int qId = Integer.parseInt(questionId);
                    // Kiểm tra xem câu hỏi đã được liên kết với bất kỳ lesson nào chưa
                    if (questionDAO.isLinkedToLesson(qId)) {
                        request.setAttribute("error", "One or more selected questions are already linked to another lesson.");
                        request.setAttribute("availableQuestions", questionDAO.selectAll());
                        request.setAttribute("chapterId", chapterId);
                        request.setAttribute("subjectId", subjectId);
                        request.setAttribute("gradeId", gradeId);
                        request.getRequestDispatcher("addLessonCont.jsp").forward(request, response);
                        return;
                    }
                }
            }

            Timestamp inactiveDate = "Inactive".equals(status) ? new Timestamp(System.currentTimeMillis()) : null;
            Lesson lesson = new Lesson(0, lessonName, chapterId, contentText, fileUrl, status, inactiveDate,imageUrl);
            lessonDAO.insert(lesson);

            // Get the inserted lesson ID
            Lesson insertedLesson = lessonDAO.getById(lessonDAO.getLatestLessonId());
            int lessonId = insertedLesson.getLessonId();

            // Link questions to lesson
            if (selectedQuestions != null) {
                QuestionDAO questionDAO = new QuestionDAO();
                for (String questionId : selectedQuestions) {
                    questionDAO.updateLessonId(Integer.parseInt(questionId), lessonId);
                }
            }

            response.sendRedirect("lessonListCont?chapterId=" + chapterId + "&subjectId=" + subjectId + "&gradeId=" + gradeId);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid chapterId or questionId: " + request.getParameter("chapterId"), e);
            request.setAttribute("error", "Invalid chapter or question ID.");
            request.getRequestDispatcher("addLessonCont.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding lesson", e);
            request.setAttribute("error", "Error adding lesson: " + e.getMessage());
            request.getRequestDispatcher("addLessonCont.jsp").forward(request, response);
        }
    }
}
