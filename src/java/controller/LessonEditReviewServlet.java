package controller;

import dal.LessonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Lesson;
import model.User;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/lessonEdit")
public class LessonEditReviewServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LessonEditReviewServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // Validate user role
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Content Approver".equalsIgnoreCase(user.getRole())) {
                response.sendRedirect("error?code=401&message=Unauthorized");
                return;
            }

// Get lesson ID
            int lessonId = Integer.parseInt(request.getParameter("id"));
            LessonDAO lessonDAO = new LessonDAO();
            Lesson lesson = lessonDAO.getById(lessonId);

            if (lesson == null) {
                request.setAttribute("error", "Lesson not found.");
                request.getRequestDispatcher("/lessonList").forward(request, response);
                return;
            }

            request.setAttribute("lesson", lesson);
            request.getRequestDispatcher("/lessonEditReview.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid lesson ID", e);
            request.setAttribute("error", "Invalid lesson ID.");
            request.getRequestDispatcher("/lessonList").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading lesson for edit/review", e);
            request.setAttribute("error", "Error loading lesson: " + e.getMessage());
            request.getRequestDispatcher("/lessonList").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Content Approver".equalsIgnoreCase(user.getRole())) {
                response.sendRedirect("error?code=401&message=Unauthorized");
                return;
            }
            int lessonId = Integer.parseInt(request.getParameter("lessonId"));
            String action = request.getParameter("action");

            LessonDAO lessonDAO = new LessonDAO();
            Lesson lesson = lessonDAO.getById(lessonId);

            if (lesson == null) {
                request.setAttribute("error", "Bài học không tồn tại.");
                request.getRequestDispatcher("/lessonEditReview.jsp").forward(request, response);
                return;
            }

            if ("update".equalsIgnoreCase(action)) {
                String lessonName = request.getParameter("lessonName");
                int chapterId = Integer.parseInt(request.getParameter("chapterId"));
                String contentText = request.getParameter("contentText");
                String fileUrl = request.getParameter("fileUrl");
                String status = request.getParameter("status");
                Timestamp inactiveDate = null;
                String imageUrl = request.getParameter("imageUrl");

                // Xử lý datetime-local input
                String inactiveDateStr = request.getParameter("inactiveDate");
                if (inactiveDateStr != null && !inactiveDateStr.isEmpty()) {
                    try {
                        // Chuyển đổi định dạng yyyy-MM-ddThh:mm sang yyyy-MM-dd HH:mm:ss
                        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                        LocalDateTime localDateTime = LocalDateTime.parse(inactiveDateStr, inputFormatter);
                        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        inactiveDate = Timestamp.valueOf(localDateTime.format(outputFormatter));
                    } catch (Exception e) {
                        request.setAttribute("error", "Định dạng ngày không hợp lệ.");
                        request.setAttribute("lesson", lesson);
                        request.getRequestDispatcher("/lessonEditReview.jsp").forward(request, response);
                        return;
                    }
                }

                // Kiểm tra tên bài học trùng lặp
                if (lessonDAO.isLessonNameExists(lessonName, chapterId, lessonId)) {
                    request.setAttribute("error", "Tên bài học đã tồn tại trong chương này.");
                    request.setAttribute("lesson", new Lesson(lessonId, lessonName, chapterId, contentText, fileUrl, status, inactiveDate, imageUrl));
                    request.getRequestDispatcher("/lessonEditReview.jsp").forward(request, response);
                    return;
                }

                // Cập nhật bài học
                lesson = new Lesson(lessonId, lessonName, chapterId, contentText, fileUrl, status, inactiveDate, imageUrl);
                lessonDAO.update(lesson);
                request.setAttribute("message", "Cập nhật bài học thành công.");

            } else if ("activate".equalsIgnoreCase(action)) {
                lessonDAO.recover(lessonId);
                request.setAttribute("message", "Kích hoạt bài học thành công.");
            } else if ("deactivate".equalsIgnoreCase(action)) {
                lessonDAO.setInactive(lessonId);
                request.setAttribute("message", "Hủy kích hoạt bài học thành công.");
            } else {
                request.setAttribute("error", "Hành động không hợp lệ.");
            }

            lesson = lessonDAO.getById(lessonId);
            request.setAttribute("lesson", lesson);
            request.getRequestDispatcher("/lessonEditReview.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Tham số đầu vào không hợp lệ", e);
            request.setAttribute("error", "Tham số đầu vào không hợp lệ.");
            request.getRequestDispatcher("/lessonEditReview.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi cập nhật bài học", e);
            request.setAttribute("error", "Lỗi khi cập nhật bài học: " + e.getMessage());
            request.getRequestDispatcher("/lessonEditReview.jsp").forward(request, response);
        }
    }
}
