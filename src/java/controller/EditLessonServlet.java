package controller;

import dal.LessonDAO;
import dal.ChapterDAO;
import model.Lesson;
import model.Chapter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/editLesson")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10 * 1024 * 1024, maxRequestSize = 50 * 1024 * 1024)
public class EditLessonServlet extends HttpServlet {
    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String lessonIdStr = request.getParameter("lessonId");
        if (lessonIdStr == null || lessonIdStr.trim().isEmpty()) {
            request.setAttribute("error", "ID bài học không hợp lệ.");
            request.getRequestDispatcher("lessonList").forward(request, response);
            return;
        }

        try {
            int lessonId = Integer.parseInt(lessonIdStr);
            LessonDAO lessonDAO = new LessonDAO();
            Lesson lesson = lessonDAO.getById(lessonId);
            if (lesson == null) {
                request.setAttribute("error", "Không tìm thấy bài học.");
                request.getRequestDispatcher("lessonList").forward(request, response);
                return;
            }

            ChapterDAO chapterDAO = new ChapterDAO();
            List<Chapter> chapterList = chapterDAO.selectAll();

            request.setAttribute("lesson", lesson);
            request.setAttribute("chapterList", chapterList);
            request.getRequestDispatcher("editLesson.jsp").forward(request, response);
        } catch (Exception ex) {
            Logger.getLogger(EditLessonServlet.class.getName()).log(Level.SEVERE, null, ex);
            request.setAttribute("error", "Lỗi khi tải thông tin bài học: " + ex.getMessage());
            request.getRequestDispatcher("lessonList").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String lessonIdStr = request.getParameter("lessonId");
        String lessonName = request.getParameter("lessonName");
        int chapterId = Integer.parseInt(request.getParameter("chapterId"));
        String contentText = request.getParameter("contentText");
        String linkUrl = request.getParameter("linkUrl");
        String status = request.getParameter("status");
        Part filePart = request.getPart("file");

        String fileUrl = "";

        // Validation: đảm bảo chỉ một trong hai (linkUrl hoặc file) được cung cấp
        boolean hasLink = linkUrl != null && !linkUrl.trim().isEmpty();
        boolean hasFile = filePart != null && filePart.getSize() > 0;

        if (hasLink && hasFile) {
            request.setAttribute("error", "Vui lòng chỉ cung cấp một trong hai: URL hoặc file.");
            doGet(request, response);
            return;
        }

        // Lấy bài học hiện tại để giữ file_url và kiểm tra trạng thái
        int lessonId = Integer.parseInt(lessonIdStr);
        LessonDAO lessonDAO = new LessonDAO();
        Lesson currentLesson = null;
        try {
            currentLesson = lessonDAO.getById(lessonId);
        } catch (SQLException ex) {
            Logger.getLogger(EditLessonServlet.class.getName()).log(Level.SEVERE, null, ex);
        }
        if (currentLesson == null) {
            request.setAttribute("error", "Không tìm thấy bài học.");
            request.getRequestDispatcher("lessonList").forward(request, response);
            return;
        }

        // Xử lý link URL
        if (hasLink) {
            fileUrl = linkUrl.trim();
        }
        // Xử lý file upload
        else if (hasFile) {
            String fileName = extractFileName(filePart);
            String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;
            String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            String filePath = uploadPath + File.separator + uniqueFileName;
            filePart.write(filePath);
            fileUrl = UPLOAD_DIR + "/" + uniqueFileName;
        }
        // Giữ file_url hiện tại nếu không có thay đổi
        else {
            fileUrl = currentLesson.getFileUrl();
        }

        // Validate lesson name
        if (lessonName == null || lessonName.trim().isEmpty()) {
            request.setAttribute("error", "Tên bài học là bắt buộc.");
            doGet(request, response);
            return;
        }

        // Đặt giá trị mặc định cho contentText nếu null
        if (contentText == null) {
            contentText = "";
        }

        // Tạo đối tượng Lesson
        Lesson lesson = new Lesson();
        lesson.setLessonId(lessonId);
        lesson.setLessonName(lessonName);
        lesson.setChapterId(chapterId);
        lesson.setContentText(contentText);
        lesson.setFileUrl(fileUrl);
        lesson.setStatus(status);

        // Kiểm tra và đặt inactiveDate
        if ("Inactive".equals(status)) {
            if (currentLesson.getInactiveDate() == null) {
                lesson.setInactiveDate(new java.sql.Timestamp(System.currentTimeMillis()));
            } else {
                lesson.setInactiveDate(currentLesson.getInactiveDate());
            }
        } else {
            lesson.setInactiveDate(null); // Đặt inactiveDate thành null nếu chuyển sang Active
        }

        try {
            lessonDAO.update(lesson);
            response.sendRedirect("lessonList");
        } catch (Exception ex) {
            Logger.getLogger(EditLessonServlet.class.getName()).log(Level.SEVERE, null, ex);
            request.setAttribute("error", "Cập nhật bài học thất bại: " + ex.getMessage());
            doGet(request, response);
        }
    }

    // Helper method để lấy tên file từ Part
    private String extractFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        String[] items = contentDisposition.split(";");
        for (String s : items) {
            if (s.trim().startsWith("filename")) {
                return s.substring(s.indexOf("=") + 2, s.length() - 1);
            }
        }
        return "";
    }
}