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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/addLesson")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10 * 1024 * 1024, maxRequestSize = 50 * 1024 * 1024)
public class AddLessonServlet extends HttpServlet {
    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ChapterDAO dao = new ChapterDAO();
        List<Chapter> chapterList = new ArrayList<>();
        try {
            chapterList = dao.selectAll();
        } catch (Exception ex) {
            Logger.getLogger(AddLessonServlet.class.getName()).log(Level.SEVERE, null, ex);
        }
        request.setAttribute("chapterList", chapterList);
        request.getRequestDispatcher("addLesson.jsp").forward(request, response);
    }

    @Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");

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
        request.setAttribute("error", "Please provide either a link URL or an uploaded file, not both.");
        doGet(request, response);
        return;
    }

    if (!hasLink && !hasFile) {
        request.setAttribute("error", "Please provide either a link URL or an uploaded file.");
        doGet(request, response);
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

    // Validate lesson name
    if (lessonName == null || lessonName.trim().isEmpty()) {
        request.setAttribute("error", "Lesson name is required");
        doGet(request, response);
        return;
    }

    // Đặt giá trị mặc định cho contentText nếu null
    if (contentText == null) {
        contentText = "";
    }

    // Tạo đối tượng Lesson
    Lesson lesson = new Lesson();
    lesson.setLessonName(lessonName);
    lesson.setChapterId(chapterId);
    lesson.setContentText(contentText);
    lesson.setFileUrl(fileUrl);
    lesson.setStatus(status);
    lesson.setInactiveDate(null);

    try {
        LessonDAO dao = new LessonDAO();
        dao.insert(lesson);
        response.sendRedirect("lessonList");
    } catch (Exception ex) {
        Logger.getLogger(AddLessonServlet.class.getName()).log(Level.SEVERE, null, ex);
        request.setAttribute("error", "Failed to add lesson: " + ex.getMessage());
        doGet(request, response);
    }
}

    // Helper method để lấy tên file từ Part
    private String extractFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition"); //Lấy tên tiêu đề file
        String[] items = contentDisposition.split(";"); // Tách chuỗi tiêu đề thành mảng bằng dấu ;
        for (String s : items) {
            if (s.trim().startsWith("filename")) {
                return s.substring(s.indexOf("=") + 2, s.length() - 1);
            }
        }
        return "";
    }
}