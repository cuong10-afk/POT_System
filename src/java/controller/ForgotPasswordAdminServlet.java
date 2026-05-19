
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
import java.util.Properties;
import java.util.Random;
import org.json.JSONObject;

@WebServlet("/ForgotPasswordAdminServlet")
public class ForgotPasswordAdminServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        String role = request.getParameter("role");
        UserDAO userDAO = new UserDAO();
        HttpSession session = request.getSession();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JSONObject jsonResponse = new JSONObject();

        if ("checkEmail".equals(action)) {
            String email = request.getParameter("email");

            // Validation
            if (email == null || email.trim().isEmpty()) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Vui lòng nhập email.");
                response.getWriter().write(jsonResponse.toString());
                return;
            }

            if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Email không hợp lệ.");
                response.getWriter().write(jsonResponse.toString());
                return;
            }

            User user = userDAO.getUserByEmail(email);
            String expectedRole = role != null && role.equals("Content Approver") ? "Content Approver" : "Admin";
            if (user == null || !user.getRole().equalsIgnoreCase(expectedRole)) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Email không tồn tại hoặc không đúng vai trò " + expectedRole + ".");
                response.getWriter().write(jsonResponse.toString());
                return;
            }

            jsonResponse.put("success", true);
            jsonResponse.put("message", "Email hợp lệ, sẵn sàng gửi mã xác minh.");
            response.getWriter().write(jsonResponse.toString());
            return;
        } else if ("sendCode".equals(action)) {
            String email = request.getParameter("email");

            // Validation
            if (email == null || email.trim().isEmpty()) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Vui lòng nhập email.");
                response.getWriter().write(jsonResponse.toString());
                return;
            }

            if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Email không hợp lệ.");
                response.getWriter().write(jsonResponse.toString());
                return;
            }

            User user = userDAO.getUserByEmail(email);
            String expectedRole = role != null && role.equals("Content Approver") ? "Content Approver" : "Admin";
            if (user == null || !user.getRole().equalsIgnoreCase(expectedRole)) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Email không tồn tại hoặc không đúng vai trò " + expectedRole + ".");
                response.getWriter().write(jsonResponse.toString());
                return;
            }

            String verificationCode = String.format("%06d", new Random().nextInt(999999));
            session.setAttribute("verificationCode", verificationCode);
            session.setAttribute("email", email);

            try {
                sendVerificationEmail(email, verificationCode, expectedRole);
                jsonResponse.put("success", true);
                jsonResponse.put("message", "Mã xác minh đã được gửi đến email của bạn.");
                response.getWriter().write(jsonResponse.toString());
            } catch (MessagingException e) {
                e.printStackTrace();
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Lỗi khi gửi email xác minh. Vui lòng thử lại.");
                response.getWriter().write(jsonResponse.toString());
            }
        } else if ("verify".equals(action)) {
            String email = (String) session.getAttribute("email");
            String storedCode = (String) session.getAttribute("verificationCode");
            String inputCode = request.getParameter("verificationCode");
            String newPassword = request.getParameter("newPassword");
            String confirmNewPassword = request.getParameter("confirmNewPassword");
            String expectedRole = role != null && role.equals("Content Approver") ? "Content Approver" : "Admin";

            // Validation
            if (email == null || storedCode == null) {
                request.setAttribute("errorMessage", "Phiên xác minh đã hết hạn. Vui lòng thử lại.");
                request.getRequestDispatcher("forgotPasswordAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            if (inputCode == null || !inputCode.equals(storedCode)) {
                request.setAttribute("errorMessage", "Mã xác minh không đúng.");
                request.getRequestDispatcher("forgotPasswordAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            if (newPassword == null || confirmNewPassword == null || newPassword.trim().isEmpty() || confirmNewPassword.trim().isEmpty()) {
                request.setAttribute("errorMessage", "Vui lòng nhập đầy đủ mật khẩu mới.");
                request.getRequestDispatcher("forgotPasswordAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            if (!newPassword.equals(confirmNewPassword)) {
                request.setAttribute("errorMessage", "Mật khẩu xác nhận không khớp.");
                request.getRequestDispatcher("forgotPasswordAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            if (!newPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
                request.setAttribute("errorMessage", "Mật khẩu mới phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.");
                request.getRequestDispatcher("forgotPasswordAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            User user = userDAO.getUserByEmail(email);
            if (user == null || !user.getRole().equalsIgnoreCase(expectedRole)) {
                request.setAttribute("errorMessage", "Email không tồn tại hoặc không đúng vai trò.");
                request.getRequestDispatcher("forgotPasswordAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
                return;
            }

            user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
            userDAO.updatePassword(user);

            session.removeAttribute("verificationCode");
            session.removeAttribute("email");
            request.setAttribute("successMessage", "Đặt lại mật khẩu thành công! Vui lòng đăng nhập.");
            request.getRequestDispatcher("forgotPasswordAdmin.jsp?role=" + (role != null ? role : "")).forward(request, response);
        }
    }

    private void sendVerificationEmail(String toEmail, String code, String role) throws MessagingException {
        String fromEmail = "banhlo263@gmail.com"; // Thay bằng email của bạn
        String appPassword = "lfvm duwi bfed tzmn"; // Thay bằng App Password của Gmail

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromEmail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject(role.equals("Content Approver") ? 
            "Content Approver Password Reset Verification Code" : 
            "Admin Password Reset Verification Code");
        message.setText("Your verification code is: " + code + "\nPlease enter this code to reset your password.");
        Transport.send(message);
    }
}
