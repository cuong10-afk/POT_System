package controller;

import dal.TestAttemptDAO;
import dal.TestDAO;
import dal.SubjectDAO;
import model.TestAttempt;
import model.Test;
import model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/practiceResult")
public class PracticeResultServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Lấy tham số attemptId
            int attemptId = Integer.parseInt(request.getParameter("attemptId"));

            // Kiểm tra người dùng đã đăng nhập
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !"Student".equals(user.getRole())) {
                request.setAttribute("error", "Bạn phải đăng nhập với vai trò học sinh để xem kết quả.");
                request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
                return;
            }

            // Lấy thông tin phiên làm bài
            TestAttemptDAO attemptDAO = new TestAttemptDAO();
            TestAttempt attempt = attemptDAO.getTestAttemptById(attemptId);
            if (attempt == null || attempt.getUserId() != user.getUserId()) {
                request.setAttribute("error", "Không tìm thấy phiên làm bài hoặc bạn không có quyền truy cập.");
                request.getRequestDispatcher("/testListStd2").forward(request, response);
                return;
            }

            // Lấy thông tin bài thi
            TestDAO testDAO = new TestDAO();
            Test test = testDAO.getByIdSubject(attempt.getTestId());
            if (test == null) {
                request.setAttribute("error", "Không tìm thấy bài thi.");
                request.getRequestDispatcher("/testListStd2").forward(request, response);
                return;
            }

            // Kiểm tra nếu không phải bài thực hành
            if (!"Practice".equals(test.getTypes() != null ? test.getTypes().trim() : null)) {
                request.setAttribute("error", "Đây không phải bài thực hành.");
                request.getRequestDispatcher("/testListStd2").forward(request, response);
                return;
            }

            // Lấy tên môn học
            SubjectDAO subjectDAO = new SubjectDAO();
            String subjectName = subjectDAO.getSubjectNameById(test.getSubjectId());

            // Lấy gradeId từ request parameter, fallback đến session nếu không có
            Integer gradeId = request.getParameter("gradeId") != null ? Integer.parseInt(request.getParameter("gradeId")) : (Integer) request.getSession().getAttribute("gradeId");
            if (gradeId == null) {
                request.setAttribute("error", "Không tìm thấy thông tin khối lớp.");
                request.getRequestDispatcher("/testListStd2?subjectId=" + test.getSubjectId() + "&gradeId=1").forward(request, response);
                return;
            }

            // Đặt gradeId vào session để duy trì ngữ cảnh
            request.getSession().setAttribute("gradeId", gradeId);

            // Lấy chi tiết kết quả câu hỏi cho bài thực hành
            List<Map<String, Object>> questionResults = testDAO.getTestQuestionResultsWithQuestionsByAttemptId(attemptId);
            request.setAttribute("questionResults", questionResults);

            // Xác định trạng thái pass/fail (giả sử điểm pass là 5/10)
            String passFailStatus = attempt.getTotalScore() >= 5 ? "Pass" : "Fail";
            request.setAttribute("passFailStatus", passFailStatus);

            request.setAttribute("attempt", attempt);
            request.setAttribute("test", test);
            request.setAttribute("subjectName", subjectName);
            request.setAttribute("gradeId", gradeId);

            // Chuyển tiếp đến JSP
            request.getRequestDispatcher("/practiceResult.jsp").forward(request, response);
        } catch (NumberFormatException | SQLException e) {
            request.setAttribute("error", "Lỗi khi tải kết quả: " + e.getMessage());
            request.getRequestDispatcher("/testListStd2").forward(request, response);
        }
    }
}