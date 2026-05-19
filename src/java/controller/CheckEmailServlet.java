package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/CheckEmailServlet")
public class CheckEmailServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email") != null ? request.getParameter("email").trim().toLowerCase() : null;
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (email == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Email is required.\"}");
            return;
        }

        UserDAO userDAO = new UserDAO();
        boolean emailExists = userDAO.emailExists(email);
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write("{\"emailExists\": " + emailExists + "}");
    }
}