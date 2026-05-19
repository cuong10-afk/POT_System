package controller;

import model.Test;
import model.TestQuestion;
import model.Question;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import dal.*;

@WebServlet("/TestApproverServlet")
public class TestApproverServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        TestDAO testDAO = new TestDAO();
        try {
            if ("list".equals(action)) {
                String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName") : "";
                String status = request.getParameter("status") != null ? request.getParameter("status") : "";
                int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
                int pageSize = 6;

                List<Test> tests = testDAO.selectAllFiltered(searchName, status, page, pageSize);
                int totalTests = testDAO.countFilteredTests(searchName, status);
                int totalPages = (int) Math.ceil((double) totalTests / pageSize);

                request.setAttribute("tests", tests);
                request.setAttribute("searchName", searchName);
                request.setAttribute("status", status);
                request.setAttribute("currentPage", page);
                request.setAttribute("totalPages", totalPages);
                request.getRequestDispatcher("testListApprover.jsp").forward(request, response);
            } else if ("detail".equals(action)) {
                int testId = Integer.parseInt(request.getParameter("testId"));
                Test test = testDAO.getById(testId);
                if (test != null) {
                    TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
                    List<TestQuestion> testQuestions = testQuestionDAO.getByTestId(testId);
                    List<Question> questions = new ArrayList<>();
                    QuestionDAO questionDAO = new QuestionDAO();
                    for (TestQuestion tq : testQuestions) {
                        Question q = questionDAO.getById(tq.getQuestionId());
                        if (q != null) {
                            questions.add(q);
                        }
                    }
                    request.setAttribute("test", test);
                    request.setAttribute("questions", questions);
                    request.getRequestDispatcher("testDetailApprover.jsp").forward(request, response);
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Bài kiểm tra không tồn tại");
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi cơ sở dữ liệu", e);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    String action = request.getParameter("action");
    int testId = Integer.parseInt(request.getParameter("testId"));
    TestDAO testDAO = new TestDAO();
    try {
        Test test = testDAO.getByIdWithNullCheck(testId);
        if (test != null) {
            if ("activate".equals(action)) {
                test.setStatus("Active");
                test.setTypes("Test Subject");
                testDAO.updateWithDynamicSubject(test);
                request.setAttribute("successMessage", "Bài kiểm tra đã được kích hoạt thành công!");
            } else if ("deactivate".equals(action)) {
                test.setStatus("Inactive");
                test.setTypes("Test Subject");
                testDAO.updateWithDynamicSubject(test);
                request.setAttribute("successMessage", "Bài kiểm tra đã được hủy kích hoạt thành công!");
            }
            // Kiểm tra lessonId chỉ khi nó khác null
            if (test.getLessonId() != null) {
                LessonDAO lessonDAO = new LessonDAO();
                if (!lessonDAO.isValidLessonId(test.getLessonId())) {
                    request.setAttribute("error", "Lỗi: lessonId không hợp lệ trong cơ sở dữ liệu.");
                    request.setAttribute("test", test);
                    TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
                    List<TestQuestion> testQuestions = testQuestionDAO.getByTestId(testId);
                    List<Question> questions = new ArrayList<>();
                    QuestionDAO questionDAO = new QuestionDAO();
                    for (TestQuestion tq : testQuestions) {
                        Question q = questionDAO.getById(tq.getQuestionId());
                        if (q != null) {
                            questions.add(q);
                        }
                    }
                    request.setAttribute("questions", questions);
                    request.getRequestDispatcher("testDetailApprover.jsp").forward(request, response);
                    return;
                }
            }
            // Chuyển tiếp đến trang chi tiết để hiển thị thông báo
            TestQuestionDAO testQuestionDAO = new TestQuestionDAO();
            List<TestQuestion> testQuestions = testQuestionDAO.getByTestId(testId);
            List<Question> questions = new ArrayList<>();
            QuestionDAO questionDAO = new QuestionDAO();
            for (TestQuestion tq : testQuestions) {
                Question q = questionDAO.getById(tq.getQuestionId());
                if (q != null) {
                    questions.add(q);
                }
            }
            request.setAttribute("test", test);
            request.setAttribute("questions", questions);
            request.getRequestDispatcher("testDetailApprover.jsp").forward(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Bài kiểm tra không tồn tại");
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new ServletException("Lỗi cơ sở dữ liệu: " + e.getMessage(), e);
    }
}
}