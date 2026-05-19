package controller;

import dal.TestDAO;
import model.Test;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/testList")
public class testListServlet extends HttpServlet {
    private TestDAO testDAO = new TestDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Lấy subjectId từ tham số yêu cầu
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            
            // Lấy danh sách bài kiểm tra theo subjectId
            List<Test> tests = testDAO.selectBySubjectId(subjectId);
            
            // Đặt danh sách bài kiểm tra và subjectId vào thuộc tính request
            request.setAttribute("tests", tests);
            request.setAttribute("subjectId", subjectId);
            
            // Chuyển tiếp đến trang testList.jsp
            request.getRequestDispatcher("testList.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid subject ID.");
            request.getRequestDispatcher("testList.jsp").forward(request, response);
        }
    }
}