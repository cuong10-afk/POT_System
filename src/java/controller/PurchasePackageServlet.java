package controller;

import dal.*;
import model.*;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/purchasePackage")
public class PurchasePackageServlet extends HttpServlet {

    private PackageDAO packageDAO = new PackageDAO();
    private UserDAO userDAO = new UserDAO();
    private WalletDAO walletDAO = new WalletDAO();
    private StudentPackageDAO studentPackageDAO = new StudentPackageDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();
    private GradeDAO gradeDAO = new GradeDAO();
    private WalletTransactionDAO walletTransactionDAO = new WalletTransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User parent = (User) session.getAttribute("user");
        if (parent == null || !"Parent".equals(parent.getRole())) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        try {
            int packageId = Integer.parseInt(request.getParameter("packageId"));
            int gradeId = request.getParameter("gradeId") != null ? Integer.parseInt(request.getParameter("gradeId")) : 0;
            int studentId = request.getParameter("studentId") != null ? Integer.parseInt(request.getParameter("studentId")) : 0;
            var selectedPackage = packageDAO.getPackageById(packageId);
            List<User> students = userDAO.getLinkedStudents(parent.getUserId());
            List<Grade> grades = gradeDAO.getActiveGrades();
            String successBuyPackage = (String) request.getAttribute("successBuyPackage");
            request.setAttribute("successBuyPackage", successBuyPackage);
            List<model.Package> packages = packageDAO.getAllPackages();
            request.setAttribute("packages", packages);
            request.setAttribute("selectedPackage", selectedPackage);
            request.setAttribute("students", students);
            request.setAttribute("grades", grades);
            request.setAttribute("selectedGradeId", gradeId);
            request.setAttribute("selectedStudentId", studentId);
            request.getRequestDispatcher("purchasePackage.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi lấy thông tin gói dịch vụ");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User parent = (User) session.getAttribute("user");
        if (parent == null || !"Parent".equals(parent.getRole())) {
            response.sendRedirect("loginuserv.jsp");
            return;
        }

        try {
            int packageId = Integer.parseInt(request.getParameter("packageId"));
            int studentId = Integer.parseInt(request.getParameter("studentId"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));

            var selectedPackage = packageDAO.getPackageById(packageId);
            Wallet wallet = walletDAO.getWalletByParentId(parent.getUserId());
            List<model.Package> packages = packageDAO.getAllPackages();

            // Kiểm tra số dư ví
            if (wallet == null || wallet.getBalance() < selectedPackage.getPrice()) {
                request.setAttribute("error", "Số dư ví không đủ để mua gói này!");
                request.setAttribute("selectedPackage", selectedPackage);
                request.setAttribute("students", userDAO.getLinkedStudents(parent.getUserId()));
                request.setAttribute("grades", gradeDAO.getActiveGrades());
                request.setAttribute("packages", packages);
                request.setAttribute("selectedGradeId", gradeId);
                request.setAttribute("selectedStudentId", studentId);
                request.getRequestDispatcher("purchasePackage.jsp").forward(request, response);
                return;
            }

            // Kiểm tra xem học sinh đã có gói học đang hoạt động cho gói và lớp này chưa
            if (studentPackageDAO.hasActivePackageForGrade(studentId, packageId, gradeId)) {
                request.setAttribute("error", "Học sinh đã mua gói đã chọn cho lớp này!");
                request.setAttribute("selectedPackage", selectedPackage);
                request.setAttribute("students", userDAO.getLinkedStudents(parent.getUserId()));
                request.setAttribute("grades", gradeDAO.getActiveGrades());
                request.setAttribute("packages", packages);
                request.setAttribute("selectedGradeId", gradeId);
                request.setAttribute("selectedStudentId", studentId);
                request.getRequestDispatcher("purchasePackage.jsp").forward(request, response);
                return;
            }
            // Trừ tiền từ ví của phụ huynh
            double newBalance = wallet.getBalance() - selectedPackage.getPrice();
            walletDAO.updateWalletBalance(wallet.getWalletId(), newBalance);

            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusMonths(selectedPackage.getDuration());

            // Lấy danh sách môn học theo grade_id
            List<Integer> subjectIds = subjectDAO.getSubjectIdsByGradeId(gradeId);
            if (subjectIds.isEmpty()) {
                request.setAttribute("error", "Không tìm thấy môn học nào cho lớp này!");
                request.setAttribute("selectedPackage", selectedPackage);
                request.setAttribute("students", userDAO.getLinkedStudents(parent.getUserId()));
                request.setAttribute("grades", gradeDAO.getActiveGrades());
                request.setAttribute("packages", packages);
                request.setAttribute("selectedGradeId", gradeId);
                request.setAttribute("selectedStudentId", studentId);
                request.getRequestDispatcher("purchasePackage.jsp").forward(request, response);
                return;
            }

            // Chèn bản ghi StudentPackage cho tất cả môn học
            int studentPackageId = studentPackageDAO.insertStudentPackagesForGrade(studentId, packageId, gradeId,
                    Date.valueOf(startDate), Date.valueOf(endDate), subjectIds);

            // Ghi lại giao dịch vào bảng WalletTransaction
            WalletTransaction wt = new WalletTransaction();
            wt.setWalletId(wallet.getWalletId());
            wt.setAmount(selectedPackage.getPrice());
            wt.setTransactionType("Purchase");
            wt.setDescription("Purchased package " + selectedPackage.getPackageName());
            wt.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            wt.setStatus("Completed");
            wt.setPackageId(packageId);
            wt.setStudentPackageId(studentPackageId);
            walletTransactionDAO.insertWalletTransaction(wt);

            // Ghi lại giao dịch vào bảng Transaction
            Transaction transaction = new Transaction();
            transaction.setUserId(parent.getUserId());
            transaction.setPackageId(packageId);
            transaction.setStudentPackageId(studentPackageId);
            transaction.setMenteeCount(1);
            transaction.setAmount(selectedPackage.getPrice());
            transaction.setStatus("Completed");
            transactionDAO.insertTransaction(transaction);
               request.setAttribute("error", "");
            // Thiết lập thông báo thành công và chuyển hướng lại trang purchase
            request.setAttribute("successBuyPackage", "Mua gói dịch vụ thành công!");
            request.getRequestDispatcher("purchasePackage?packageId=" + packageId + "&studentId=" + studentId + "&gradeId=" + gradeId).forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi xử lý giao dịch");
        }
    }
}
