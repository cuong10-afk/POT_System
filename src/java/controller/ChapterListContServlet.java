package controller;

import dal.ChapterDAO;
import dal.GradeDAO;
import dal.SubjectDAO;
import dal.LessonDAO;
import model.Chapter;
import model.User;
import model.Subject;
import model.Lesson;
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
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/chapterListCont")
public class ChapterListContServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ChapterListContServlet.class.getName());
    private static final int PAGE_SIZE = 4;

    // Kiểm tra quyền truy cập
    private boolean isAuthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("loginuserv.jsp");
            return false;
        }

        User user = (User) session.getAttribute("user");
        if (!"Content Manager".equals(user.getRole())) {
            session.setAttribute("error", "Access denied. Content Manager role required.");
            response.sendRedirect("index.jsp");
            return false;
        }

        return true;
    }

    // Xử lý GET: hiển thị danh sách chương
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAuthorized(request, response)) return;

        HttpSession session = request.getSession();

        try {
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));

            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName") : "";
            String statusFilter = request.getParameter("statusFilter") != null ? request.getParameter("statusFilter") : "";
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            if (page < 1) page = 1;

            ChapterDAO chapterDAO = new ChapterDAO();
            SubjectDAO subjectDAO = new SubjectDAO();
            GradeDAO gradeDAO = new GradeDAO();
            LessonDAO lessonDAO = new LessonDAO();

            // Lấy danh sách chương đã lọc
            List<Chapter> allChapters = chapterDAO.selectAllFiltered(searchName, String.valueOf(subjectId), statusFilter);
            int totalChapters = allChapters.size();
            int totalPages = (int) Math.ceil((double) totalChapters / PAGE_SIZE);

            int start = (page - 1) * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, totalChapters);
            List<Chapter> paginatedChapters = allChapters.subList(start, end);

            String subjectName = subjectDAO.getSubjectNameById(subjectId);
            if (subjectName == null) subjectName = "Unknown Subject";

            String gradeName = gradeDAO.getGradeNameById(gradeId);
            if (gradeName == null) throw new SQLException("Grade not found.");

            // Lấy danh sách môn học và chương + bài học cho sidebar
            List<Subject> subjects = subjectDAO.selectAllFiltered("", String.valueOf(gradeId), "");
            Map<Integer, List<Chapter>> chapterMap = new HashMap<>();
            Map<Integer, List<Lesson>> lessonMap = new HashMap<>();

            if (subjectId > 0) {
                List<Chapter> chaptersForSidebar = chapterDAO.selectAllFiltered("", String.valueOf(subjectId), "");
                chapterMap.put(subjectId, chaptersForSidebar);
                for (Chapter chapter : chaptersForSidebar) {
                    List<Lesson> lessons = lessonDAO.selectByChapterId(chapter.getChapterId());
                    lessonMap.put(chapter.getChapterId(), lessons);
                }
            }

            // Gửi dữ liệu tới JSP
            request.setAttribute("chapters", paginatedChapters);
            request.setAttribute("subjectName", subjectName);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("searchName", searchName);
            request.setAttribute("statusFilter", statusFilter);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);

            // Dữ liệu sidebar
            request.setAttribute("gradeName", gradeName);
            request.setAttribute("subjects", subjects);
            request.setAttribute("chapterMap", chapterMap);
            request.setAttribute("lessonMap", lessonMap);

            request.getRequestDispatcher("chapterListCont.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid subjectId or page: " + e.getMessage());
            session.setAttribute("error", "Invalid subject ID or page number.");
            response.sendRedirect("subjectListByGrade");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving chapters or sidebar data", e);
            session.setAttribute("error", "Error loading chapters: " + e.getMessage());
            response.sendRedirect("subjectListByGrade");
        }
    }

    // Xử lý POST: thêm chương mới
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAuthorized(request, response)) return;

        HttpSession session = request.getSession();

        try {
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String chapterName = request.getParameter("chapterName");
            String status = request.getParameter("status");
            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName") : "";
            String statusFilter = request.getParameter("statusFilter") != null ? request.getParameter("statusFilter") : "";

            // Validate dữ liệu đầu vào
            if (chapterName == null || chapterName.trim().isEmpty()) {
                session.setAttribute("error", "Chapter name is required.");
                response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId + "&searchName=" + searchName + "&statusFilter=" + statusFilter);
                return;
            }

            if (!"Active".equals(status) && !"Inactive".equals(status)) {
                session.setAttribute("error", "Invalid status selected.");
                response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId + "&searchName=" + searchName + "&statusFilter=" + statusFilter);
                return;
            }

            ChapterDAO chapterDAO = new ChapterDAO();

            // Kiểm tra trùng tên chương
            if (chapterDAO.checkChapterNameExists(chapterName, subjectId)) {
                session.setAttribute("error", "Chapter name already exists for this subject.");
                response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId + "&searchName=" + searchName + "&statusFilter=" + statusFilter);
                return;
            }

            Timestamp inactiveDate = "Inactive".equals(status) ? new Timestamp(System.currentTimeMillis()) : null;
            Chapter newChapter = new Chapter(0, chapterName, subjectId, status, inactiveDate, null);
            chapterDAO.insert(newChapter);

            session.setAttribute("success", "Chapter added successfully.");
            response.sendRedirect("chapterListCont?subjectId=" + subjectId + "&gradeId=" + gradeId + "&searchName=" + searchName + "&statusFilter=" + statusFilter);

        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid subjectId or gradeId: " + e.getMessage());
            session.setAttribute("error", "Invalid subject or grade ID.");
            response.sendRedirect("subjectListByGrade");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding chapter", e);
            session.setAttribute("error", "Error adding chapter: " + e.getMessage());
            response.sendRedirect("chapterListCont?subjectId=" + request.getParameter("subjectId")
                    + "&gradeId=" + request.getParameter("gradeId")
                    + "&searchName=" + request.getParameter("searchName")
                    + "&statusFilter=" + request.getParameter("statusFilter"));
        }
    }
}
