package controller;
import dal.QuestionDAO;
import model.Question;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "ListQuestionsServlet", urlPatterns = {"/ListQuestionsServlet"})
public class ListQuestionsServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ListQuestionsServlet.class.getName());
    private QuestionDAO questionDAO = new QuestionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        model.User user = (model.User) session.getAttribute("user");

        // Check if user is Content Manager
        if (user == null || !"Content Manager".equals(user.getRole())) {
            LOGGER.info("Unauthorized access attempt, redirecting to login.");
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        try {
            // Get pagination parameters
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            int pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;

            // Get search parameters
            String lessonIdStr = request.getParameter("lessonId");
            String status = request.getParameter("status");
            Integer lessonId = (lessonIdStr != null && !lessonIdStr.trim().isEmpty()) ? Integer.parseInt(lessonIdStr) : null;

            // Validate lessonId if provided
            if (lessonId != null && lessonId < 0) {
                LOGGER.warning("Invalid lessonId: " + lessonId);
                request.setAttribute("error", "Lesson ID must be a non-negative number.");
                request.getRequestDispatcher("listQuestion.jsp").forward(request, response);
                return;
            }

            // Fetch questions based on filters
            List<Question> questions = questionDAO.selectByLessonIdAndStatus(lessonId, status, page, pageSize);
            int totalPages = questionDAO.getTotalPagesForLessonIdAndStatus(lessonId, status, pageSize);

            // Set attributes for JSP
            request.setAttribute("questions", questions);
            request.setAttribute("currentPage", page);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("totalPages", totalPages);

            LOGGER.info("Fetched " + questions.size() + " questions for page " + page + ", lessonId=" + lessonId + ", status=" + status);
            request.getRequestDispatcher("listQuestion.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            LOGGER.log(Level.SEVERE, "Invalid pagination or lessonId parameters", e);
            request.setAttribute("error", "Invalid page, page size, or lesson ID format.");
            request.getRequestDispatcher("listQuestion.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching questions", e);
            request.setAttribute("error", "An error occurred while fetching questions: " + e.getMessage());
            request.getRequestDispatcher("listQuestion.jsp").forward(request, response);
        }
    }
    
}