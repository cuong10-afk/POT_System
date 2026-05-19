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

@WebServlet("/QuestionListServlet")
public class QuestionListServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        QuestionDAO questionDAO = new QuestionDAO();
        LessonDAO lessonDAO = new LessonDAO();
        List<Lesson> lessons = lessonDAO.selectAll();

        // Lấy lessonId từ tham số
        String lessonIdParam = request.getParameter("lessonId");
        int lessonId = 0;
        try {
            lessonId = lessonIdParam != null && !lessonIdParam.isEmpty() ? Integer.parseInt(lessonIdParam) : 0;
        } catch (NumberFormatException e) {
            lessonId = 0; // Nếu lessonId không hợp lệ, đặt về 0
        }

        // Lấy tham số trang, mặc định là 1
        String pageParam = request.getParameter("page");
        int page = 1;
        try {
            page = pageParam != null && !pageParam.isEmpty() ? Integer.parseInt(pageParam) : 1;
            if (page < 1) page = 1; // Đảm bảo page không nhỏ hơn 1
        } catch (NumberFormatException e) {
            page = 1; // Nếu page không hợp lệ, đặt về 1
        }
        int pageSize = 10; // Số câu hỏi mỗi trang

        // Lấy danh sách câu hỏi theo trang
        List<Question> questions = (lessonId > 0 && questionDAO.isValidLessonId(lessonId)) 
            ? questionDAO.selectByPage(lessonId, page, pageSize) 
            : questionDAO.selectByPage(0, page, pageSize);

        // Tính tổng số trang
        int totalPages = questionDAO.getTotalPages(lessonId, pageSize);

        // Đặt các thuộc tính cho JSP
        request.setAttribute("questions", questions);
        request.setAttribute("lessons", lessons);
        request.setAttribute("selectedLessonId", lessonId);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);

        request.getRequestDispatcher("questionList.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response); // Xử lý POST giống GET
    }
}