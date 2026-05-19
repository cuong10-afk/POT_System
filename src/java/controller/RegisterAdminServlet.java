
package controller;

import dal.UserDAO;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Properties;
import java.util.Random;
import java.time.LocalDate;

@WebServlet("/RegisterAdminServlet")
public class RegisterAdminServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        String role = request.getParameter("role");
        UserDAO userDAO = new UserDAO();
        HttpSession session = request.getSession();

        if ("checkEmail".equals(action)) {
            String email = request.getParameter("email");
            boolean emailExists = userDAO.emailExists(email);
            sendJsonResponse(response, emailExists, emailExists ? "Email đã được đăng ký." : "Email hợp lệ.");
            return;
        }

        if ("sendCode".equals(action)) {
            String username = request.getParameter("username");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String confirmPassword = request.getParameter("confirmPassword");
            String fullName = request.getParameter("fullName");
            String dob = request.getParameter("dob");
            String phone = request.getParameter("phone");

            // Validation
            if (username == null || email == null || password == null || confirmPassword == null || fullName == null || dob == null || phone == null ||
                username.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty() || confirmPassword.trim().isEmpty() ||
                fullName.trim().isEmpty() || dob.trim().isEmpty() || phone.trim().isEmpty()) {
                sendJsonResponse(response, false, "Vui lòng nhập đầy đủ thông tin.");
                return;
            }

            // Thêm kiểm tra định dạng username
            if (!username.matches("^[a-zA-Z0-9._]{6,}$")) {
                sendJsonResponse(response, false, "Tên đăng nhập phải có ít nhất 6 ký tự và chỉ chứa chữ cái, số, dấu gạch dưới hoặc dấu chấm.");
                return;
            }

            if (userDAO.usernameExists(username)) {
                sendJsonResponse(response, false, "Tên đăng nhập đã tồn tại.");
                return;
            }

            if (userDAO.emailExists(email)) {
                sendJsonResponse(response, false, "Email đã được đăng ký.");
                return;
            }

            if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                sendJsonResponse(response, false, "Email không hợp lệ.");
                return;
            }

            if (!phone.matches("^[0][0-9]{9}$")) {
                sendJsonResponse(response, false, "Số điện thoại phải có 10 số và bắt đầu bằng 0.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                sendJsonResponse(response, false, "Mật khẩu xác nhận không khớp.");
                return;
            }

            if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
                sendJsonResponse(response, false, "Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.");
                return;
            }

            // Validate DOB
            try {
                LocalDate dobDate = LocalDate.parse(dob);
                LocalDate today = LocalDate.now();
                if (dobDate.isAfter(today)) {
                    sendJsonResponse(response, false, "Ngày sinh không được vượt quá ngày hiện tại.");
                    return;
                }
            } catch (Exception e) {
                sendJsonResponse(response, false, "Ngày sinh không hợp lệ.");
                return;
            }

            String verificationCode = String.format("%06d", new Random().nextInt(999999));
            session.setAttribute("verificationCode", verificationCode);

            User user = new User();
            user.setUsername(username);
            user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
            user.setEmail(email);
            user.setRole(role != null && role.equals("Content Approver") ? "Content Approver" : "Admin");
            user.setFullName(fullName);
            user.setDob(java.sql.Date.valueOf(dob));
            user.setPhone(phone);
            user.setStatus(role.equals("Content Approver") ? "inactive" : "Active");
            session.setAttribute("registerData", user);

            try {
                sendVerificationEmail(email, verificationCode, role);
                sendJsonResponse(response, true, "Mã xác minh đã được gửi đến email của bạn.");
            } catch (MessagingException e) {
                e.printStackTrace();
                sendJsonResponse(response, false, "Không thể gửi email xác minh. Vui lòng thử lại sau.");
            }
        } else if ("verify".equals(action)) {
            String username = request.getParameter("username");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String confirmPassword = request.getParameter("confirmPassword");
            String fullName = request.getParameter("fullName");
            String dob = request.getParameter("dob");
            String phone = request.getParameter("phone");
            String verificationCode = request.getParameter("verificationCode");

            // Validation
            if (username == null || email == null || password == null || confirmPassword == null || fullName == null || dob == null || phone == null || verificationCode == null ||
                username.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty() || confirmPassword.trim().isEmpty() ||
                fullName.trim().isEmpty() || dob.trim().isEmpty() || phone.trim().isEmpty() || verificationCode.trim().isEmpty()) {
                request.setAttribute("errorMessage", "Vui lòng nhập đầy đủ thông tin.");
                request.getRequestDispatcher("registerAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            // Thêm kiểm tra định dạng username
            if (!username.matches("^[a-zA-Z0-9._]{6,}$")) {
                request.setAttribute("errorMessage", "Tên đăng nhập phải có ít nhất 6 ký tự và chỉ chứa chữ cái, số, dấu gạch dưới hoặc dấu chấm.");
                request.getRequestDispatcher("registerAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            // Validate DOB
            try {
                LocalDate dobDate = LocalDate.parse(dob);
                LocalDate today = LocalDate.now();
                if (dobDate.isAfter(today)) {
                    request.setAttribute("errorMessage", "Ngày sinh không được vượt quá ngày hiện tại.");
                    request.getRequestDispatcher("registerAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                    return;
                }
            } catch (Exception e) {
                request.setAttribute("errorMessage", "Ngày sinh không hợp lệ.");
                request.getRequestDispatcher("registerAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            String storedCode = (String) session.getAttribute("verificationCode");
            if (!verificationCode.equals(storedCode)) {
                request.setAttribute("errorMessage", "Mã xác minh không đúng.");
                request.getRequestDispatcher("registerAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            User user = (User) session.getAttribute("registerData");
            if (user == null || !user.getUsername().equals(username) || !user.getEmail().equals(email)) {
                request.setAttribute("errorMessage", "Dữ liệu không hợp lệ. Vui lòng thử lại.");
                request.getRequestDispatcher("registerAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            userDAO.insert(user);
            session.removeAttribute("verificationCode");
            session.removeAttribute("registerData");
            request.setAttribute("successMessage", role.equals("Content Approver") ? 
                "Đăng ký thành công! Tài khoản của bạn đang chờ phê duyệt bởi Admin." : 
                "Đăng ký thành công! Vui lòng đăng nhập.");
            request.getRequestDispatcher("registerAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
        }
    }

    private void sendVerificationEmail(String toEmail, String code, String role) throws MessagingException {
        String fromEmail = "banhlo263@gmail.com"; // Thay bằng email của bạn
        String appPassword = "lfvm duwi bfed tzmn"; // Thay bằng App Password của Gmail

        if (fromEmail == null || appPassword == null || fromEmail.trim().isEmpty() || appPassword.trim().isEmpty()) {
            throw new MessagingException("Thông tin email hoặc mật khẩu ứng dụng không hợp lệ. Vui lòng cấu hình lại.");
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.debug", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject((role != null && role.equals("Content Approver") ? 
                "Content Approver Registration Verification Code" : 
                "Admin Registration Verification Code"));
            message.setText("Your verification code is: " + code + 
                "\nPlease enter this code to complete the registration.");
            Transport.send(message);
        } catch (MessagingException e) {
            throw new MessagingException("Cannot send email: " + e.getMessage(), e);
        }
    }

    private void sendJsonResponse(HttpServletResponse response, boolean success, String message) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print("{\"success\": " + success + ", \"exists\": " + success + ", \"message\": \"" + message + "\"}");
        out.flush();
    }
}
