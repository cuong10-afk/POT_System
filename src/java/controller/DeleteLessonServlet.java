package controller;

import dal.LessonDAO;
import model.Lesson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@WebServlet("/deleteLesson")
public class DeleteLessonServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int lessonId = Integer.parseInt(request.getParameter("lessonId"));
        LessonDAO lessonDAO = new LessonDAO();

        try {
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null) {
                request.setAttribute("error", "Bài học không tồn tại.");
            } else if (!"Inactive".equals(lesson.getStatus())) {
                request.setAttribute("error", "Bài học phải ở trạng thái Inactive để xóa toàn bộ.");
            } else {
                long daysInactive = ChronoUnit.DAYS.between(lesson.getInactiveDate().toInstant(), Instant.now());
                System.out.println("Lesson ID: " + lessonId + ", Days Inactive: " + daysInactive);
                if (daysInactive < 30) {
                    request.setAttribute("error", "Chỉ có thể xóa sau " + (30 - daysInactive) + " ngày nữa.");
                } else {
                    int questionCount = lessonDAO.countQuestions(lessonId);
                    int testCount = lessonDAO.countTests(lessonId);
                    System.out.println("Lesson ID: " + lessonId + ", Question Count: " + questionCount + ", Test Count: " + testCount);
                    if (questionCount > 0 || testCount > 0) {
                        request.setAttribute("error", "Không thể xóa vì có " + questionCount + " câu hỏi và " + testCount + " bài kiểm tra liên quan.");
                    } else {
                        // Xóa bài học
                        lessonDAO.delete(lessonId);
                        response.sendRedirect("lessonList?success=Bài+học+đã+được+xóa+thành+công.");
                        return;
                    }
                }
            }
            request.getRequestDispatcher("lessonList").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi cơ sở dữ liệu: " + e.getMessage());
            request.getRequestDispatcher("/lessonList.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID bài học không hợp lệ.");
            request.getRequestDispatcher("lessonList").forward(request, response);
        }
    }
}