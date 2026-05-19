package controller;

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

@WebServlet("/SendVerificationCodeServlet")
public class SendVerificationCodeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        HttpSession session = request.getSession();

        // Generate random 6-digit verification code
        Random random = new Random();
        String verificationCode = String.format("%06d", random.nextInt(999999));
        session.setAttribute("verificationCode", verificationCode);
        session.setAttribute("email", email);
        session.setAttribute("codeTimestamp", System.currentTimeMillis()); // Store code creation time

        // Configure JavaMail
        String host = "smtp.gmail.com";
        final String user = "banhlo263@gmail.com"; // Replace with your email
        final String password = "lfvm duwi bfed tzmn"; // Replace with your Gmail App Password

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

            // Determine if this is for registration or password reset
            String referer = request.getHeader("Referer");
            boolean isRegistration = referer != null && referer.contains("registeruserv.jsp");

            if (isRegistration) {
                message.setSubject("Cyborg Registration Verification Code");
                message.setText("Your registration verification code is: " + verificationCode + "\nThis code will expire in 5 minutes.");
            } else {
                message.setSubject("Cyborg Password Reset Verification Code");
                message.setText("Your password reset verification code is: " + verificationCode + "\nThis code will expire in 5 minutes.");
            }

            Transport.send(message);

            request.setAttribute("success", "Verification code has been sent to your email. The code will expire in 5 minutes.");
        } catch (MessagingException e) {
            e.printStackTrace();
            request.setAttribute("error", "Failed to send verification code. Please try again.");
        }

        // Redirect back to the referring page
        String referer = request.getHeader("Referer");
        request.getRequestDispatcher(referer.contains("registeruserv.jsp") ? "registeruserv.jsp" : "forgetpassworduserv.jsp").forward(request, response);
    }
}