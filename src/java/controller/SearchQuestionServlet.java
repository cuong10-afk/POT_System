package controller;

import dal.QuestionDAO;
import dal.ChapterDAO;
import dal.LessonDAO;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Question;
import model.Chapter;
import model.Lesson;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/searchQuestions")
public class SearchQuestionServlet extends HttpServlet {
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        String searchTerm = request.getParameter("searchTerm");
        String subjectIdParam = request.getParameter("subjectId");
        String chapterIdParam = request.getParameter("chapterId");
        String level = request.getParameter("level"); // New level parameter

        if (subjectIdParam == null || subjectIdParam.isEmpty()) {
            response.getWriter().write("[]");
            return;
        }

        int subjectId;
        try {
            subjectId = Integer.parseInt(subjectIdParam);
        } catch (NumberFormatException e) {
            response.getWriter().write("[]");
            return;
        }

        int chapterId = 0;
        if (chapterIdParam != null && !chapterIdParam.isEmpty()) {
            try {
                chapterId = Integer.parseInt(chapterIdParam);
            } catch (NumberFormatException e) {
                response.getWriter().write("[]");
                return;
            }
        }

        QuestionDAO questionDAO = new QuestionDAO();
        ChapterDAO chapterDAO = new ChapterDAO();
        LessonDAO lessonDAO = new LessonDAO();
        List<Question> questions = new ArrayList<>();

        try {
            List<Integer> lessonIds = new ArrayList<>();
            if (chapterId > 0) {
                List<Lesson> lessons = lessonDAO.selectByChapterId(chapterId);
                for (Lesson lesson : lessons) {
                    lessonIds.add(lesson.getLessonId());
                }
            } else {
                List<Chapter> chapters = chapterDAO.selectBySubjectId(subjectId);
                for (Chapter chapter : chapters) {
                    List<Lesson> lessons = lessonDAO.selectByChapterId(chapter.getChapterId());
                    for (Lesson lesson : lessons) {
                        lessonIds.add(lesson.getLessonId());
                    }
                }
            }
            // Call new DAO method with level parameter
            questions = questionDAO.searchByLessonIdsAndTermWithLevel(lessonIds, searchTerm, level);
            Gson gson = new Gson();
            response.getWriter().write(gson.toJson(questions));
        } catch (SQLException e) {
            response.getWriter().write("[]");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}