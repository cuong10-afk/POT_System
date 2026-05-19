package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import dal.UserDAO;

@WebServlet("/ResetPasswordServlet")
public class ResetPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final long CODE_EXPIRATION_TIME = 5 * 60 * 1000; // 5 minutes in milliseconds

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Normalize email
        String email = request.getParameter("email") != null ? request.getParameter("email").trim().toLowerCase() : null;
        String verificationCode = request.getParameter("verificationCode");
        String newPassword = request.getParameter("newPassword");
        String confirmNewPassword = request.getParameter("confirmNewPassword");

        // Initialize UserDAO
        UserDAO userDAO = new UserDAO();
        HttpSession session = request.getSession();

        // Check null and validate
        if (email == null || verificationCode == null || newPassword == null || confirmNewPassword == null) {
            System.out.println("Missing required fields: email=" + email + ", verificationCode=" + verificationCode);
            request.setAttribute("error", "Please fill in all required fields.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
            return;
        }

        // Check if email exists
        if (!userDAO.emailExists(email)) {
            System.out.println("Email not found: " + email);
            request.setAttribute("error", "Email does not exist in the system.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
            return;
        }

        // Validate password
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        if (!newPassword.matches(passwordRegex)) {
            System.out.println("Invalid password format for email: " + email);
            request.setAttribute("error", "New password must be at least 8 characters, containing uppercase, lowercase, numbers, and special characters.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmNewPassword)) {
            System.out.println("Password confirmation mismatch for email: " + email);
            request.setAttribute("error", "Confirm password does not match.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
            return;
        }

        // Check verification code and expiration
        String storedCode = (String) session.getAttribute("verificationCode");
        String storedEmail = (String) session.getAttribute("email");
        Long codeTimestamp = (Long) session.getAttribute("codeTimestamp");

        if (storedCode == null || !storedCode.equals(verificationCode) || !email.equals(storedEmail)) {
            System.out.println("Invalid verification code for email: " + email + ", storedCode=" + storedCode);
            request.setAttribute("error", "Invalid verification code.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
            return;
        }

        // Check code expiration time
        if (codeTimestamp == null || (System.currentTimeMillis() - codeTimestamp > CODE_EXPIRATION_TIME)) {
            System.out.println("Verification code expired for email: " + email);
            session.removeAttribute("verificationCode");
            session.removeAttribute("email");
            session.removeAttribute("codeTimestamp");
            request.setAttribute("error", "Verification code has expired. Please request a new code.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
            return;
        }

        // Update password
        boolean isUpdated = userDAO.updatePassword(email, newPassword);
        if (isUpdated) {
            System.out.println("Password updated successfully for email: " + email);
            session.removeAttribute("verificationCode");
            session.removeAttribute("email");
            session.removeAttribute("codeTimestamp");
            request.setAttribute("success", "Password reset successful! Please return to the login page.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
        } else {
            System.out.println("Failed to update password for email: " + email);
            request.setAttribute("error", "An error occurred while resetting the password. Please try again.");
            request.getRequestDispatcher("forgetpassworduserv.jsp").forward(request, response);
        }
    }
}