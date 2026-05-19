package controller;

import dal.UserDAO;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;

@WebServlet("/RegisterUserServlet")
public class RegisterUserServlet extends HttpServlet {
    private static final long CODE_EXPIRATION_TIME = 5 * 60 * 1000; // 5 minutes in milliseconds

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String verificationCode = request.getParameter("verificationCode");
        String storedCode = (String) session.getAttribute("verificationCode");
        String storedEmail = (String) session.getAttribute("email");
        Long codeTimestamp = (Long) session.getAttribute("codeTimestamp");

        // Check verification code and expiration
        if (verificationCode == null || storedCode == null || !verificationCode.equals(storedCode) || 
            storedEmail == null) {
            System.out.println("Invalid verification code for email: " + storedEmail + ", storedCode=" + storedCode);
            request.setAttribute("error", "Invalid verification code.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }

        // Check if verification code has expired
        if (codeTimestamp == null || (System.currentTimeMillis() - codeTimestamp > CODE_EXPIRATION_TIME)) {
            System.out.println("Verification code expired for email: " + storedEmail);
            session.removeAttribute("verificationCode");
            session.removeAttribute("email");
            session.removeAttribute("codeTimestamp");
            request.setAttribute("error", "Verification code has expired. Please request a new code.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }

        UserDAO userDAO = new UserDAO();
        String username = request.getParameter("username") != null ? request.getParameter("username").trim().toLowerCase() : null;
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String email = request.getParameter("email") != null ? request.getParameter("email").trim().toLowerCase() : null;
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String dob = request.getParameter("dob");
        String role = request.getParameter("role");
        String specialization = request.getParameter("specialization");

        // Validate input fields
        if (username == null || password == null || email == null || fullName == null || role == null || dob == null ||
            username.isEmpty() || password.isEmpty() || email.isEmpty() || fullName.isEmpty() || role.isEmpty() || dob.isEmpty()) {
            System.out.println("Missing required fields: username=" + username + ", email=" + email + ", role=" + role + ", dob=" + dob);
            request.setAttribute("error", "Please fill in all required fields.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }

        // Server-side validation
        if (userDAO.usernameExists(username)) {
            System.out.println("Username already exists: " + username);
            request.setAttribute("error", "Username already exists.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }
        if (userDAO.emailExists(email)) {
            System.out.println("Email already exists: " + email);
            request.setAttribute("error", "Email is already in use.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }
        if (!password.equals(confirmPassword)) {
            System.out.println("Password confirmation mismatch for username: " + username);
            request.setAttribute("error", "Confirm password does not match.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }
        if (phone != null && !phone.isEmpty() && !phone.matches("^0\\d{9}$")) {
            System.out.println("Invalid phone number for username: " + username);
            request.setAttribute("error", "Phone number must be 10 digits and start with 0.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }
        if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
            System.out.println("Invalid password format for username: " + username);
            request.setAttribute("error", "Password must be at least 8 characters, containing uppercase, lowercase, numbers, and special characters.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }
        // Validate DOB
        try {
            LocalDate dobDate = LocalDate.parse(dob);
            LocalDate today = LocalDate.now();
            if (dobDate.isAfter(today)) {
                System.out.println("Invalid DOB for username: " + username + ", DOB=" + dob);
                request.setAttribute("error", "Date of birth cannot be in the future.");
                request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
                return;
            }
        } catch (Exception e) {
            System.out.println("Invalid DOB format for username: " + username + ", DOB=" + dob);
            request.setAttribute("error", "Invalid date of birth format.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }

        // Validate role
        if (!role.equalsIgnoreCase("Mentee") && !role.equalsIgnoreCase("Parent") && !role.equalsIgnoreCase("Content Manager")) {
            System.out.println("Invalid role: " + role);
            request.setAttribute("error", "Invalid role.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
            return;
        }

        // Create User object
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // Password will be hashed in UserDAO.insertUser
        user.setEmail(email);
        // Map "Mentee" to "Student" and "Content Manager" to "Content Manager" for database compatibility
        user.setRole("Mentee".equalsIgnoreCase(role) ? "Student" : "Content Manager".equalsIgnoreCase(role) ? "Content Manager" : role);
        user.setFullName(fullName);
        user.setPhone(phone != null && !phone.isEmpty() ? phone : null);
        user.setDob(Date.valueOf(dob));
        // Set status based on role
        user.setStatus("Content Manager".equalsIgnoreCase(role) ? "pending" : "active");
        if ("Content Manager".equalsIgnoreCase(role)) {
            user.setSpecialization(specialization != null && !specialization.isEmpty() ? specialization : null);
        }

        // Save to database
        try {
            userDAO.insertUser(user);
            System.out.println("User registered successfully: " + username + ", status=" + user.getStatus() + ", role=" + user.getRole());
            session.removeAttribute("verificationCode");
            session.removeAttribute("email");
            session.removeAttribute("codeTimestamp");
            request.setAttribute("success", 
                "Content Manager".equalsIgnoreCase(role) 
                ? "Registration successful! Please wait for Admin approval. Return to login page."
                : "Registration successful! Please return to login page.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
        } catch (Exception e) {
            System.err.println("Database error registering user: " + username + ", role=" + user.getRole());
            e.printStackTrace();
            request.setAttribute("error", "Database error during registration. Please try again.");
            request.getRequestDispatcher("registeruserv.jsp").forward(request, response);
        }
    }
}