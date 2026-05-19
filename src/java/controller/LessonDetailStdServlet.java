package controller;

import dal.LessonDAO;
import dal.QuestionDAO;
import dal.StudentPackageDAO;
import dal.ChapterDAO;
import model.Lesson;
import model.Question;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/lessonDetailStd")
public class LessonDetailStdServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LessonDetailStdServlet.class.getName());

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int lessonId = Integer.parseInt(request.getParameter("lessonId"));
            int chapterId = Integer.parseInt(request.getParameter("chapterId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));

            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Student".equals(user.getRole())) {
                response.sendRedirect("loginuserv.jsp");
                return;
            }

            // Verify subject access
            StudentPackageDAO spDAO = new StudentPackageDAO();
            List<Integer> accessibleSubjectIds = spDAO.getAccessibleSubjectIds(user.getUserId(), gradeId);
            if (!accessibleSubjectIds.contains(subjectId)) {
                request.setAttribute("error", "Bạn không có quyền truy cập môn học này.");
                request.getRequestDispatcher("subjectListByGrade?gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Fetch chapter name
            ChapterDAO chapterDAO = new ChapterDAO();
            String chapterName = chapterDAO.getChapterNameById(chapterId);
            if (chapterName == null) {
                request.setAttribute("error", "Không tìm thấy chương.");
                request.getRequestDispatcher("lessonListStd?chapterId=" + chapterId + "&subjectId=" + subjectId + "&gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Fetch lesson
            LessonDAO lessonDAO = new LessonDAO();
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null) {
                request.setAttribute("error", "Không tìm thấy bài học.");
                request.getRequestDispatcher("lessonListStd?chapterId=" + chapterId + "&subjectId=" + subjectId + "&gradeId=" + gradeId).forward(request, response);
                return;
            }

            // Fetch questions
            QuestionDAO questionDAO = new QuestionDAO();
            List<Question> questions = questionDAO.selectByLessonId(lessonId);
            List<Question> personalizedQuestions = new ArrayList<>();

            // Fetch personalized questions by userID
            if (user.getUserId() > 0) {
                personalizedQuestions = questionDAO.selectPersonalizedQuestions(user.getUserId(), lessonId);
            }

            // Calculate previous and next lesson IDs
            List<Lesson> lessons = lessonDAO.selectByChapterId(chapterId);
            int currentIndex = -1;
            for (int i = 0; i < lessons.size(); i++) {
                if (lessons.get(i).getLessonId() == lessonId) {
                    currentIndex = i;
                    break;
                }
            }
            if (currentIndex > 0) {
                request.setAttribute("previousLessonId", lessons.get(currentIndex - 1).getLessonId());
            }
            if (currentIndex < lessons.size() - 1 && currentIndex != -1) {
                request.setAttribute("nextLessonId", lessons.get(currentIndex + 1).getLessonId());
            }

            // Debug: Log questions and navigation IDs
            LOGGER.info("Fetched " + questions.size() + " lesson questions for lessonId=" + lessonId);
            LOGGER.info("Fetched " + personalizedQuestions.size() + " personalized questions for userId=" + user.getUserId());
            LOGGER.info("Previous Lesson ID: " + request.getAttribute("previousLessonId"));
            LOGGER.info("Next Lesson ID: " + request.getAttribute("nextLessonId"));
            for (Question q : questions) {
                LOGGER.info("Lesson Question ID: " + q.getQuestionId() + ", Content: " + q.getQuestionContent() + ", Answer: " + q.getAnswer());
            }
            for (Question q : personalizedQuestions) {
                LOGGER.info("Personalized Question ID: " + q.getQuestionId() + ", Content: " + q.getQuestionContent() + ", Answer: " + q.getAnswer());
            }

            request.setAttribute("lesson", lesson);
            request.setAttribute("questions", questions);
            request.setAttribute("personalizedQuestions", personalizedQuestions);
            request.setAttribute("chapterName", chapterName);
            request.setAttribute("chapterId", chapterId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.getRequestDispatcher("lessonDetailStd.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Tham số lessonId, chapterId, subjectId hoặc gradeId không hợp lệ", e);
            request.setAttribute("error", "Tham số không hợp lệ.");
            request.getRequestDispatcher("lessonListStd?chapterId=" + request.getParameter("chapterId") + "&subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId")).forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi tải chi tiết bài học", e);
            request.setAttribute("error", "Lỗi khi tải bài học: " + e.getMessage());
            request.getRequestDispatcher("lessonListStd?chapterId=" + request.getParameter("chapterId") + "&subjectId=" + request.getParameter("subjectId") + "&gradeId=" + request.getParameter("gradeId")).forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}
