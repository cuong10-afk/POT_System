
package controller;

import dal.GradeDAO;
import dal.StudentPackageDAO;
import model.Grade;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@WebServlet("/gradeListInterface")
public class GradeListInterfaceServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(GradeListInterfaceServlet.class.getName());
    private static final int PAGE_SIZE = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String searchName = request.getParameter("searchName") != null ? request.getParameter("searchName") : "";
            String status = request.getParameter("status") != null ? request.getParameter("status") : "";
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            if (page < 1) page = 1;

            User user = (User) request.getSession().getAttribute("user");
            String role = (user != null) ? user.getRole() : null;

            // Điều chỉnh logic hiển thị dựa trên vai trò và trạng thái đăng nhập
            if (role == null || "Parent".equals(role) || "Student".equals(role)) {
                status = "Active"; // Chỉ hiển thị Active cho người chưa đăng nhập, Parent, Student
            } else if ("Content Manager".equals(role)) {
                // Content Manager có thể lọc theo status hoặc xem tất cả nếu không có lọc
                if (status.isEmpty()) {
                    status = ""; // Hiển thị tất cả (Active và Inactive)
                }
            } else {
                // Các vai trò khác (nếu có) mặc định chỉ thấy Active
                status = "Active";
            }

            LOGGER.info("Fetching grades with searchName=" + searchName + ", status=" + status + ", page=" + page);

            GradeDAO gradeDAO = new GradeDAO();
            List<Grade> allGrades = gradeDAO.selectAllFiltered(searchName, status);
            int totalGrades = allGrades.size();
            int totalPages = (int) Math.ceil((double) totalGrades / PAGE_SIZE);

            // Phân trang thủ công
            int startIndex = (page - 1) * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, totalGrades);
            List<Grade> grades = startIndex < totalGrades ? allGrades.subList(startIndex, endIndex) : List.of();

            String accessibleGradeIdsStr = "";
            if (user != null && "Student".equals(user.getRole())) {
                StudentPackageDAO spDAO = new StudentPackageDAO();
                List<Integer> accessibleGradeIds = spDAO.getAccessibleGradeIds(user.getUserId());
                accessibleGradeIdsStr = accessibleGradeIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
            }

            request.setAttribute("grades", grades);
            request.setAttribute("searchName", searchName);
            request.setAttribute("status", status);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("accessibleGradeIdsStr", accessibleGradeIdsStr);
            request.setAttribute("user", user);

            request.getRequestDispatcher("gradeListInterface.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid page parameter: " + request.getParameter("page"));
            request.setAttribute("error", "Invalid page number.");
            request.getRequestDispatcher("gradeListInterface.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving grades", e);
            request.setAttribute("error", "Error loading grades: " + e.getMessage());
            request.getRequestDispatcher("gradeListInterface.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
