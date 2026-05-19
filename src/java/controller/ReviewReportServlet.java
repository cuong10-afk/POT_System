package controller;

import dal.QuestionReportDAO;
import model.QuestionReport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebServlet(name = "ReviewReportServlet", urlPatterns = {"/reviewReport"})
public class ReviewReportServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String reportIdStr = request.getParameter("reportId");
        try {
            int reportId = Integer.parseInt(reportIdStr);
            QuestionReportDAO dao = new QuestionReportDAO();
            QuestionReport report = dao.getQuestionReportById(reportId);
            if (report != null) {
                String[] questionDetails = dao.getQuestionDetailsById(report.getQuestionId());
                request.setAttribute("report", report);
                request.setAttribute("questionContent", questionDetails[0]);
                request.setAttribute("answer", questionDetails[1]);
                request.setAttribute("correctAnswer", questionDetails[2]);
                request.setAttribute("questionStatus", dao.getQuestionStatusById(report.getQuestionId()));
                request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Report not found.");
                request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
            }
        } catch (NumberFormatException | SQLException e) {
            request.setAttribute("error", "Error retrieving report: " + e.getMessage());
            request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        QuestionReportDAO dao = new QuestionReportDAO();
        String reportIdStr = request.getParameter("reportId");
        int reportId;

        try {
            reportId = Integer.parseInt(reportIdStr);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid report ID.");
            request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
            return;
        }

        try {
            if ("updateStatus".equals(action)) {
                String status = request.getParameter("status");
                if (!Arrays.asList("Pending", "Reviewed", "Resolved").contains(status)) {
                    request.setAttribute("error", "Invalid status value.");
                } else if (dao.updateReportStatus(reportId, status)) {
                    request.setAttribute("message", "Report status updated successfully.");
                } else {
                    request.setAttribute("error", "Failed to update report status.");
                }
                reloadReportDetails(request, response, dao, reportId);
            } else if ("updateQuestionStatus".equals(action)) {
                String questionStatus = request.getParameter("questionStatus");
                String questionIdStr = request.getParameter("questionId");
                try {
                    int questionId = Integer.parseInt(questionIdStr);
                    if (!Arrays.asList("Active", "Inactive", "Deleted").contains(questionStatus)) {
                        request.setAttribute("error", "Invalid question status value.");
                        reloadReportDetails(request, response, dao, reportId);
                        return;
                    }
                    if (dao.updateQuestionStatus(questionId, questionStatus)) {
                        request.setAttribute("message", "Question status updated successfully.");
                        reloadReportDetails(request, response, dao, reportId);
                    } else {
                        request.setAttribute("error", "Failed to update question status.");
                        reloadReportDetails(request, response, dao, reportId);
                    }
                } catch (SQLException e) {
                    request.setAttribute("error", "Database error: " + e.getMessage());
                    reloadReportDetails(request, response, dao, reportId);
                }
            } else if ("editQuestion".equals(action)) {
                String questionIdStr = request.getParameter("questionId");
                String questionContent = request.getParameter("questionContent");
                String answer = request.getParameter("answer");
                String correctAnswer = request.getParameter("correctAnswer");
                try {
                    int questionId = Integer.parseInt(questionIdStr);

                    // Validation 1: Check if fields are null or empty
                    if (questionContent == null || questionContent.trim().isEmpty()
                            || answer == null || answer.trim().isEmpty()
                            || correctAnswer == null || correctAnswer.trim().isEmpty()) {
                        request.setAttribute("error", "Question content, answer options, or correct answer cannot be empty.");
                        reloadReportDetails(request, response, dao, reportId);
                        return;
                    }

                    // Validation 2: Check question content length (max 500 characters)
                    if (questionContent.length() > 500) {
                        request.setAttribute("error", "Question content must not exceed 500 characters.");
                        reloadReportDetails(request, response, dao, reportId);
                        return;
                    }

                    // Validation 3: Validate answer format (A) option, B) option, etc.) and minimum 2 answers
                    Pattern answerPattern = Pattern.compile("^([A-Z])\\)\\s*[^\\s].*?(?:,\\s*[A-Z]\\)\\s*[^\\s].*?)+$");
                    Matcher answerMatcher = answerPattern.matcher(answer.trim());
                    String[] answerOptions = answer.trim().split("\\s*(?=[A-Z]\\))");
                    if (!answerMatcher.matches() || answerOptions.length < 2) {
                        request.setAttribute("error", "Answer options must be at least 2 and formatted as 'A) option, B) option', etc.");
                        reloadReportDetails(request, response, dao, reportId);
                        return;
                    }

                    // Validation 4: Check answer options length (each option max 500 characters)
                    for (String option : answerOptions) {
                        if (option.length() > 500) {
                            request.setAttribute("error", "Each answer option must not exceed 500 characters.");
                            reloadReportDetails(request, response, dao, reportId);
                            return;
                        }
                    }

                    // Validation 5: Validate correct answer(s) are within provided options
                    Set<String> validOptions = new HashSet<>();
                    Pattern optionPattern = Pattern.compile("^([A-Z])\\)\\s*(.*?)$");
                    for (String option : answerOptions) {
                        Matcher matcher = optionPattern.matcher(option.trim());
                        if (matcher.matches()) {
                            validOptions.add(matcher.group(1));
                        }
                    }
                    String[] correctAnswers = correctAnswer.trim().split("\\s*,\\s*");
                    if (correctAnswers.length == 0) {
                        request.setAttribute("error", "At least one correct answer must be provided.");
                        reloadReportDetails(request, response, dao, reportId);
                        return;
                    }
                    for (String correct : correctAnswers) {
                        if (!validOptions.contains(correct.trim())) {
                            request.setAttribute("error", "Correct answer(s) must be one or more of the provided option labels (e.g., 'A', 'B').");
                            reloadReportDetails(request, response, dao, reportId);
                            return;
                        }
                    }

                    // Validation 6: Ensure answer options are unique
                    Set<String> uniqueOptions = new HashSet<>();
                    for (String option : answerOptions) {
                        Matcher matcher = optionPattern.matcher(option.trim());
                        if (matcher.matches()) {
                            String content = matcher.group(2).trim();
                            if (!uniqueOptions.add(content.toLowerCase())) {
                                request.setAttribute("error", "Answer options must be unique.");
                                reloadReportDetails(request, response, dao, reportId);
                                return;
                            }
                        }
                    }

                    // Proceed with update if all validations pass
                    if (dao.updateQuestionContent(questionId, questionContent, answer, correctAnswer)) {
                        request.setAttribute("message", "Question content, answer options, and correct answer updated successfully.");
                        QuestionReport report = dao.getQuestionReportById(reportId);
                        request.setAttribute("report", report);
                        request.setAttribute("questionContent", questionContent);
                        request.setAttribute("answer", answer);
                        request.setAttribute("correctAnswer", correctAnswer);
                        request.setAttribute("questionStatus", dao.getQuestionStatusById(report.getQuestionId()));
                        request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
                    } else {
                        request.setAttribute("error", "Failed to update question content, answer options, or correct answer.");
                        reloadReportDetails(request, response, dao, reportId);
                    }
                } catch (SQLException e) {
                    request.setAttribute("error", "Database error: " + e.getMessage());
                    reloadReportDetails(request, response, dao, reportId);
                }
            } else if ("deleteQuestion".equals(action)) {
                String questionIdStr = request.getParameter("questionId");
                try {
                    int questionId = Integer.parseInt(questionIdStr);
                    if (dao.deleteQuestion(questionId)) {
                        response.sendRedirect(request.getContextPath() + "/searchReports");
                    } else {
                        request.setAttribute("error", "Failed to delete question. No question found with the given ID.");
                        reloadReportDetails(request, response, dao, reportId);
                    }
                } catch (SQLException e) {
                    request.setAttribute("error", "Database error: " + e.getMessage());
                    reloadReportDetails(request, response, dao, reportId);
                }
            } else {
                request.setAttribute("error", "Invalid action.");
                request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
            request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
        }
    }

    private void reloadReportDetails(HttpServletRequest request, HttpServletResponse response, QuestionReportDAO dao, int reportId)
            throws SQLException, ServletException, IOException {
        QuestionReport report = dao.getQuestionReportById(reportId);
        String[] questionDetails = dao.getQuestionDetailsById(report.getQuestionId());
        request.setAttribute("report", report);
        request.setAttribute("questionContent", questionDetails[0]);
        request.setAttribute("answer", questionDetails[1]);
        request.setAttribute("correctAnswer", questionDetails[2]);
        request.setAttribute("questionStatus", dao.getQuestionStatusById(report.getQuestionId()));
        request.getRequestDispatcher("/reviewReport.jsp").forward(request, response);
    }
}
