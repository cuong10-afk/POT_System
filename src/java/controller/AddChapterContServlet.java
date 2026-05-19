package controller;

import dal.ChapterDAO;
import model.Chapter;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/addChapterCont")
public class AddChapterContServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AddChapterContServlet.class.getName());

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
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            dal.SubjectDAO subjectDAO = new dal.SubjectDAO();
            String subjectName = subjectDAO.getSubjectNameById(subjectId);
            if (subjectName == null) subjectName = "Unknown Subject";

            request.setAttribute("subjectId", subjectId);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("subjectName", subjectName);
            request.getRequestDispatcher("addChapterCont.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid subjectId or gradeId: " + request.getParameter("subjectId"));
            request.setAttribute("error", "Invalid subject or grade ID.");
            request.getRequestDispatcher("subjectListByGrade.jsp").forward(request, response);
        } catch (SQLException ex) {
            Logger.getLogger(AddChapterContServlet.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request, response)) {
            return;
        }
        try {
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String chapterName = request.getParameter("chapterName");

            if (chapterName == null || chapterName.trim().isEmpty()) {
                request.setAttribute("error", "Chapter name is required.");
                doGet(request, response);
                return;
            }

            ChapterDAO chapterDAO = new ChapterDAO();
            if (chapterDAO.checkChapterNameExists(chapterName, subjectId)) {
                request.setAttribute("error", "Chapter name already exists for this subject.");
                doGet(request, response);
                return;
            }

            Chapter chapter = new Chapter(0, chapterName, subjectId, "Active", null, null);
            chapterDAO.insert(chapter);

            request.setAttribute("success", "Chapter added successfully.");
            doGet(request, response);
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid subjectId or gradeId: " + request.getParameter("subjectId"));
            request.setAttribute("error", "Invalid subject or grade ID.");
            request.getRequestDispatcher("subjectListByGrade.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding chapter", e);
            request.setAttribute("error", "Error adding chapter: " + e.getMessage());
            doGet(request, response);
        }
    }
}