package controller;

import dal.GradeDAO;
import dal.LessonDAO;
import dal.StudentPackageDAO;
import dal.SubjectDAO;
import dal.TestDAO;
import dal.TestAttemptDAO;
import model.Subject;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Lesson;
import model.Test;

@WebServlet("/subjectListByGrade")
public class SubjectListByGradeServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(SubjectListByGradeServlet.class.getName());
    private static final int PAGE_SIZE = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Retrieve parameters
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName").trim() : "";
            String status = request.getParameter("status") != null ? request.getParameter("status").trim() : "";
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            if (page < 1) page = 1;

            LOGGER.info("Fetching subjects for gradeId=" + gradeId + ", searchName=" + searchName + ", status=" + status + ", page=" + page);

            // Get user from session
            User user = (User) request.getSession().getAttribute("user");

            // Determine status filter based on user role
            String effectiveStatus = status;
            if (user == null || "Parent".equals(user.getRole()) || "Student".equals(user.getRole())) {
                effectiveStatus = "Active";
            }

            // Retrieve subjects
            SubjectDAO subjectDAO = new SubjectDAO();
            List<Subject> allSubjects = subjectDAO.selectAllFiltered(searchName, String.valueOf(gradeId), effectiveStatus);
            List<Subject> subjects = subjectDAO.selectAllFilteredWithPagination(searchName, String.valueOf(gradeId), effectiveStatus, page, PAGE_SIZE);
            int totalSubjects = subjectDAO.countFilteredSubjects(searchName, String.valueOf(gradeId), effectiveStatus);
            int totalPages = (int) Math.ceil((double) totalSubjects / PAGE_SIZE);

            // Get grade name
            GradeDAO gradeDAO = new GradeDAO();
            String gradeName = gradeDAO.getGradeNameById(gradeId);
            if (gradeName == null) gradeName = "Unknown Grade";

            // Get accessible subject IDs for the student
            String accessibleSubjectIdsStr = "";
            if (user != null && "Student".equals(user.getRole())) {
                StudentPackageDAO spDAO = new StudentPackageDAO();
                List<Integer> accessibleSubjectIds = spDAO.getAccessibleSubjectIds(user.getUserId(), gradeId);
                accessibleSubjectIdsStr = String.join(",", accessibleSubjectIds.stream().map(String::valueOf).toArray(String[]::new));
            }

            // Check lesson counts for each subject
            LessonDAO lessonDAO = new LessonDAO();
            Map<Integer, Integer> subjectLessonCountMap = new HashMap<>();
            for (Subject subject : allSubjects) {
                int lessonCount = lessonDAO.countLessons("", null, subject.getSubjectId(), null, "Active");
                subjectLessonCountMap.put(subject.getSubjectId(), lessonCount);
            }

            // Check quiz completion for students
            Map<Integer, Boolean> canViewTestsMap = new HashMap<>();
            if (user != null && "Student".equals(user.getRole())) {
                TestDAO testDAO = new TestDAO();
                TestAttemptDAO attemptDAO = new TestAttemptDAO();
                for (Subject subject : allSubjects) {
                    List<Lesson> lessons = lessonDAO.getActiveLessonsBySubjectId(subject.getSubjectId());
                    if (lessons.isEmpty()) {
                        canViewTestsMap.put(subject.getSubjectId(), false); // No lessons, can't view tests
                        continue;
                    }
                    boolean allLessonsHaveCompletedQuizzes = true;
                    boolean hasAtLeastOneQuiz = false;
                    for (Lesson lesson : lessons) {
                        Test quiz = testDAO.getActiveQuizLessonByLessonId(lesson.getLessonId());
                        if (quiz != null) { // Lesson has a quiz
                            hasAtLeastOneQuiz = true;
                            boolean hasCompleted = attemptDAO.hasCompletedQuiz(user.getUserId(), quiz.getTestId());
                            if (!hasCompleted) {
                                allLessonsHaveCompletedQuizzes = false;
                                break;
                            }
                        } else { // Lesson does not have a quiz
                            allLessonsHaveCompletedQuizzes = false;
                            break;
                        }
                    }
                    // Allow viewing tests only if there is at least one quiz and all quizzes are completed
                    canViewTestsMap.put(subject.getSubjectId(), hasAtLeastOneQuiz && allLessonsHaveCompletedQuizzes);
                }
            }

            // Set attributes
            request.setAttribute("accessibleSubjectIdsStr", accessibleSubjectIdsStr);
            request.setAttribute("gradeId", gradeId);
            request.setAttribute("subjectId", 0);
            request.setAttribute("chapterId", 0);
            request.setAttribute("subjects", subjects);
            request.setAttribute("allSubjects", allSubjects);
            request.setAttribute("gradeName", gradeName);
            request.setAttribute("searchName", searchName);
            request.setAttribute("status", status);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("user", user);
            request.setAttribute("subjectLessonCountMap", subjectLessonCountMap);
            request.setAttribute("canViewTestsMap", canViewTestsMap);

            request.getRequestDispatcher("subjectListByGrade.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid gradeId or page parameter: " + request.getParameter("gradeId") + ", " + request.getParameter("page"));
            request.setAttribute("error", "Invalid grade ID or page number.");
            request.getRequestDispatcher("subjectListByGrade.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving subjects", e);
            request.setAttribute("error", "Error loading subjects: " + e.getMessage());
            request.getRequestDispatcher("subjectListByGrade.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}