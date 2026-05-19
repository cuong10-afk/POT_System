package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.*;

@WebServlet("/editProfile")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10, // 10MB
        maxRequestSize = 1024 * 1024 * 50)   // 50MB
public class EditProfileServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "assets/images";
    private static final Logger LOGGER = Logger.getLogger(EditProfileServlet.class.getName());
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = userDAO.getUserById(userId);
        if (user != null) {
            request.setAttribute("fullName", user.getFullName());
            request.setAttribute("email", user.getEmail());
            request.setAttribute("image", user.getImage());
            request.setAttribute("phone", user.getPhone());
            request.setAttribute("dob", user.getDob());
            request.setAttribute("specialization", user.getSpecialization());
            request.setAttribute("workTime", user.getWorkTime());
            request.setAttribute("role", user.getRole());
        }

        request.getRequestDispatcher("editProfile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
//        Integer userId = 2;
        if (userId == null) {
            response.sendRedirect("loginAdmin.jsp");
            return;
        }

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String dobStr = request.getParameter("dob");
        String specialization = request.getParameter("specialization");
        String workTime = request.getParameter("workTime");
        String imagePath = null;
        StringBuilder errorMessage = new StringBuilder();

        // Validate phone
        if (phone != null && !phone.trim().isEmpty()) {
            if (phone.length() > 11 ||phone.length() < 10 ) {
                errorMessage.append("Phone number must not exceed 11 numbers. ");
            } else if (!phone.matches("^0[0-9]{9,10}$")) {
                errorMessage.append("Invalid phone number must start with 0! ");
            }
        }

        // Validate dob
        Date dob = null;
        if (dobStr != null && !dobStr.trim().isEmpty()) {
            try {
                dob = Date.valueOf(dobStr);
                java.time.LocalDate dobLocal = dob.toLocalDate();
                java.time.LocalDate today = java.time.LocalDate.now();
                if (dobLocal.isAfter(today)) {
                    errorMessage.append("Date of birth cannot be in the future. ");
                }
                // Optional: Ensure user is at least 18 years old

            } catch (IllegalArgumentException e) {
                errorMessage.append("Invalid date of birth format (use YYYY-MM-DD). ");
                LOGGER.log(Level.SEVERE, "Invalid date format for dob: " + dobStr, e);
            }
        }

        // Validate specialization
        if (specialization != null && !specialization.trim().isEmpty()) {
            if (specialization.length() > 100) {
                errorMessage.append("Specialization must not exceed 100 characters. ");
            } else if (!specialization.matches("^[a-zA-Z0-9\\s,.()-]+$")) {
                errorMessage.append("Specialization contains invalid characters. ");
            }
        }

        // Validate workTime
        if (workTime != null && !workTime.trim().isEmpty()) {
            if (workTime.length() > 30) {
                errorMessage.append("Work time must input time by number and not exceed 30 characters. ");
            } else if (!workTime.matches("^([0-1][0-9]|2[0-3]):([0-5][0-9])-([0-1][0-9]|2[0-3]):([0-5][0-9])$")) {
                errorMessage.append("Work time must be in the format HH:mm-HH:mm (e.g. 08:00-17:00)");
            }
        }
        // Xử lý ngày sinh
//        Date dob = null;
//        if (dobStr != null && !dobStr.isEmpty()) {
//            try {
//                dob = Date.valueOf(dobStr);
//            } catch (IllegalArgumentException e) {
//                LOGGER.log(Level.SEVERE, "Invalid date format for dob: " + dobStr, e);
//            }
//        }
        if (errorMessage.length() > 0) {
            request.setAttribute("errorMessage", errorMessage.toString());
            User user = userDAO.getUserById(userId);
            if (user != null) {
                request.setAttribute("fullName", fullName != null ? fullName : user.getFullName());
                request.setAttribute("email", email != null ? email : user.getEmail());
                request.setAttribute("image", user.getImage());
                request.setAttribute("phone", phone != null ? phone : user.getPhone());
                request.setAttribute("dob", dobStr != null ? dobStr : user.getDob());
                request.setAttribute("specialization", specialization != null ? specialization : user.getSpecialization());
                request.setAttribute("workTime", workTime != null ? workTime : user.getWorkTime());
                request.setAttribute("role", user.getRole());
            }
            request.getRequestDispatcher("editProfile.jsp").forward(request, response);
            return;
        }
        // Xử lý upload file ảnh
        Part filePart = request.getPart("image");

        if (filePart != null && filePart.getSize() > 0) {
            String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String uploadPath = getServletContext().getRealPath("") + UPLOAD_DIR;
            Files.createDirectories(Paths.get(uploadPath));
            imagePath = UPLOAD_DIR + "/" + userId + "_" + fileName;
            try (InputStream fileContent = filePart.getInputStream()) {
                Files.copy(fileContent, Paths.get(uploadPath, userId + "_" + fileName));
            }
        }

        // Gọi phương thức updateUser từ UserDAO
        try {
            userDAO.updateUser(fullName, email, imagePath, phone, dob, specialization, workTime, userId);
            LOGGER.log(Level.INFO, "User updated successfully for userId: " + userId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to update user", e);
            throw new ServletException("Failed to update user", e);
        }

        response.sendRedirect("profile?updated=true");
    }
}
