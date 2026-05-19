package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Properties;
import java.util.Random;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import model.User;
import org.json.JSONObject;

@WebServlet("/LinkStudentServletlprv")
public class LinkStudentServletlprv extends HttpServlet {
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer parentId = (Integer) session.getAttribute("userId");
        String action = request.getParameter("action");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if ("sendCode".equals(action)) {
            String studentEmail = request.getParameter("studentEmail");
            if (studentEmail == null || studentEmail.trim().isEmpty()) {
                sendJsonResponse(response, "Please enter a student email.", "error");
                return;
            }
            String emailPattern = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
            if (!studentEmail.matches(emailPattern)) {
                sendJsonResponse(response, "Invalid email format.", "error");
                return;
            }
            if (!userDAO.studentEmailExists(studentEmail)) {
                sendJsonResponse(response, "Email does not belong to any student in the system.", "error");
                return;
            }
            User student = userDAO.getUserByEmail(studentEmail);
            if (student != null && student.getParentId() != null && student.getParentId().equals(parentId)) {
                sendJsonResponse(response, "This student is already linked to your account.", "error");
                return;
            }
            Random random = new Random();
            String verificationCode = String.format("%06d", random.nextInt(999999));
            session.setAttribute("verificationCode", verificationCode);
            session.setAttribute("studentEmail", studentEmail);
            session.setAttribute("codeTimestamp", System.currentTimeMillis());
            sendVerificationEmail(studentEmail, verificationCode);
            sendJsonResponse(response, "Verification code sent to email.", "success");
        } else if ("verifyCode".equals(action)) {
            String inputCode = request.getParameter("verificationCode");
            String storedCode = (String) session.getAttribute("verificationCode");
            Long codeTimestamp = (Long) session.getAttribute("codeTimestamp");
            String studentEmail = (String) session.getAttribute("studentEmail");

            if (studentEmail == null) {
                sendJsonResponse(response, "Session expired. Please request a new verification code.", "error");
                return;
            }
            if (inputCode == null || inputCode.trim().isEmpty()) {
                sendJsonResponse(response, "Please enter the verification code.", "error");
                return;
            }
            String codePattern = "^\\d{6}$";
            if (!inputCode.matches(codePattern)) {
                sendJsonResponse(response, "Verification code must be 6 digits.", "error");
                return;
            }
            if (codeTimestamp == null || (System.currentTimeMillis() - codeTimestamp) > 300000) {
                session.removeAttribute("verificationCode");
                session.removeAttribute("studentEmail");
                session.removeAttribute("codeTimestamp");
                sendJsonResponse(response, "Verification code has expired. Please request a new one.", "error");
                return;
            }
            if (storedCode != null && storedCode.equals(inputCode)) {
                User student = userDAO.getUserByEmail(studentEmail);
                if (student != null) {
                    student.setParentId(parentId);
                    userDAO.updateUser(student);
                    session.removeAttribute("verificationCode");
                    session.removeAttribute("studentEmail");
                    session.removeAttribute("codeTimestamp");
                    sendJsonResponse(response, "Student account linked successfully!", "success");
                } else {
                    sendJsonResponse(response, "Student account not found.", "error");
                }
            } else {
                sendJsonResponse(response, "Invalid verification code. Please try again.", "error");
            }
        }
    }

    private void sendJsonResponse(HttpServletResponse response, String message, String type) throws IOException {
        JSONObject jsonResponse = new JSONObject();
        jsonResponse.put("message", message);
        jsonResponse.put("type", type);
        response.getWriter().write(jsonResponse.toString());
    }

    private void sendVerificationEmail(String email, String code) throws IOException {
        String host = "smtp.gmail.com";
        final String user = "banhlo263@gmail.com"; // Replace with your email
        final String password = "lfvm duwi bfed tzmn"; // Replace with your app password

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", "587");

        Session mailSession = Session.getInstance(props, new jakarta.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });

        try {
            MimeMessage message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress(user));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
            message.setSubject("Student Account Link Verification");
            message.setText("Your verification code is: " + code + "\nThis code will expire in 5 minutes.");
            Transport.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
            throw new IOException("Unable to send verification email.");
        }
    }
}