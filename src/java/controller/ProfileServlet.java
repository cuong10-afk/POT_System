package controller;
import dal.UserDAO;
import dal.StudentPackageDAO;
import dal.GradeDAO;
import dal.SubjectDAO;
import dal.WalletDAO;
import model.User;
import model.StudentPackage;
import model.Grade;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import model.Wallet;

@WebServlet(urlPatterns = {"/profile", "/linkedStudents"})
public class ProfileServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ProfileServlet.class.getName());
    private static final int PAGE_SIZE = 3;
    private UserDAO userDAO;
    private StudentPackageDAO studentPackageDAO;
    private GradeDAO gradeDAO;
    private SubjectDAO subjectDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
        studentPackageDAO = new StudentPackageDAO();
        gradeDAO = new GradeDAO();
        subjectDAO = new SubjectDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            LOGGER.warning("Session null or userId null, redirecting to login.jsp");
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        LOGGER.info("Processing request for userId: " + userId);

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        try {
            String servletPath = request.getServletPath();
            if ("/linkedStudents".equals(servletPath)) {
                handleLinkedStudentsRequest(request, response, userId);
            } else {
                handleProfileRequest(request, response, userId);
            }
        } catch (SQLException e) {
            LOGGER.severe("Database error: " + e.getMessage());
            throw new ServletException("Database error", e);
        }
    }

    private void handleProfileRequest(HttpServletRequest request, HttpServletResponse response, Integer userId)
            throws ServletException, IOException, SQLException {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            LOGGER.severe("User not found for userId: " + userId);
            throw new ServletException("User not found with ID: " + userId);
        }
        request.setAttribute("fullName", user.getFullName());
        request.setAttribute("email", user.getEmail());
        request.setAttribute("role", user.getRole());
        request.setAttribute("status", user.getStatus());
        request.setAttribute("user", user);
        request.getSession().setAttribute("user", user);

        String role = user.getRole();
        if ("Student".equals(role)) {
            int currentPage = getPageParameter(request, "page");
            List<StudentPackage> studentPackages = studentPackageDAO.getStudentPackagesByStudentId(userId);
            Set<Integer> gradeIds = new HashSet<>();
            Set<Integer> subjectIds = new HashSet<>();
            for (StudentPackage sp : studentPackages) {
                gradeIds.add(sp.getGradeId());
                subjectIds.add(sp.getSubjectId());
            }

            List<Grade> allGrades = new ArrayList<>();
            for (Integer gradeId : gradeIds) {
                Grade grade = gradeDAO.getById(gradeId);
                if (grade != null) {
                    allGrades.add(grade);
                }
            }

            int totalGrades = allGrades.size();
            int totalPages = (int) Math.ceil((double) totalGrades / PAGE_SIZE);
            if (currentPage > totalPages && totalPages > 0) {
                currentPage = totalPages;
            }
            int startIndex = (currentPage - 1) * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, totalGrades);
            List<Grade> grades = totalGrades > 0 ? allGrades.subList(startIndex, endIndex) : new ArrayList<>();

            Map<Integer, String> deleteWarnings = new HashMap<>();
            for (Grade grade : grades) {
                if ("Inactive".equals(grade.getStatus()) && grade.getInactiveDate() != null && grade.getDeletedDate() == null) {
                    long daysInactive = ChronoUnit.DAYS.between(grade.getInactiveDate().toInstant(), Instant.now());
                    if (daysInactive >= 25 && daysInactive < 30) {
                        long daysRemaining = 30 - daysInactive;
                        deleteWarnings.put(grade.getGradeId(), "Will be deleted in: " + daysRemaining + " days.");
                    }
                }
            }

            request.setAttribute("gradesCount", gradeIds.size());
            request.setAttribute("subjectsCount", subjectIds.size());
            request.setAttribute("grades", grades);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("deleteWarnings", deleteWarnings);
        } else if ("Parent".equals(role)) {
            WalletDAO walletDAO = new WalletDAO();
            Wallet wallet = walletDAO.getWalletByParentId(userId);
            request.setAttribute("wallet", wallet);
            int currentStudentPage = getPageParameter(request, "studentPage");
            List<User> allLinkedStudents = userDAO.getLinkedStudents(userId, null, "asc", 1, Integer.MAX_VALUE);

            int totalStudents = allLinkedStudents.size();
            int totalStudentPages = (int) Math.ceil((double) totalStudents / PAGE_SIZE);
            if (currentStudentPage > totalStudentPages && totalStudentPages > 0) {
                currentStudentPage = totalStudentPages;
            }
            int startIndex = (currentStudentPage - 1) * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, totalStudents);
            List<User> linkedStudents = totalStudents > 0 ? allLinkedStudents.subList(startIndex, endIndex) : new ArrayList<>();

            request.setAttribute("linkedStudents", linkedStudents);
            request.setAttribute("currentStudentPage", currentStudentPage);
            request.setAttribute("totalStudentPages", totalStudentPages);
        } else if ("Mentor".equals(role)) {
            List<String> mentees = new ArrayList<>();
            request.setAttribute("mentees", mentees);
        } else if ("Content Manager".equals(role)) {
        }

        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }

    private void handleLinkedStudentsRequest(HttpServletRequest request, HttpServletResponse response, Integer userId)
            throws ServletException, IOException, SQLException {
        User user = userDAO.getUserById(userId);
        if (user == null || !"Parent".equals(user.getRole())) {
            LOGGER.warning("Invalid access to linkedStudents for userId: " + userId);
            response.sendRedirect("profile");
            return;
        }

        int currentStudentPage = getPageParameter(request, "studentPage");
        String searchQuery = request.getParameter("searchQuery");
        String sortByStatus = request.getParameter("sortByStatus");

        if (searchQuery != null) {
            searchQuery = searchQuery.trim();
            if (searchQuery.length() > 100) {
                request.setAttribute("mess", "Search query is too long (max 100 characters).");
                searchQuery = "";
            } else if (!searchQuery.matches("^[a-zA-Z0-9@._\\-\\s]*$")) {
                request.setAttribute("mess", "Search query contains invalid characters.");
                searchQuery = "";
            }
        } else {
            searchQuery = "";
        }

        if (sortByStatus == null || (!"asc".equalsIgnoreCase(sortByStatus) && !"desc".equalsIgnoreCase(sortByStatus))) {
            sortByStatus = "asc";
        }

        List<User> linkedStudents = userDAO.getLinkedStudents(userId, searchQuery, sortByStatus, currentStudentPage, PAGE_SIZE);
        int totalStudents = userDAO.getTotalLinkedStudents(userId, searchQuery);
        int totalStudentPages = (int) Math.ceil((double) totalStudents / PAGE_SIZE);
        if (currentStudentPage > totalStudentPages && totalStudentPages > 0) {
            currentStudentPage = totalStudentPages;
        }

        request.setAttribute("linkedStudents", linkedStudents);
        request.setAttribute("currentStudentPage", currentStudentPage);
        request.setAttribute("totalStudentPages", totalStudentPages);
        request.setAttribute("searchQuery", searchQuery);
        request.setAttribute("sortByStatus", sortByStatus);
        request.setAttribute("mess", request.getSession().getAttribute("mess"));
        request.getSession().removeAttribute("mess");

        request.getRequestDispatcher("linkedStudents.jsp").forward(request, response);
    }

    private int getPageParameter(HttpServletRequest request, String paramName) {
        String param = request.getParameter(paramName);
        int page = 1;
        if (param != null && !param.isEmpty()) {
            try {
                page = Integer.parseInt(param);
            } catch (NumberFormatException e) {
                LOGGER.warning("Invalid page parameter: " + param);
            }
        }
        return Math.max(page, 1);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}