package controller;

import dal.UserDAO;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import com.google.gson.Gson;

@WebServlet("/CheckUserRoleServlet")
public class CheckUserRoleServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        UserDAO userDAO = new UserDAO();
        User user = userDAO.getUserByEmail(email);

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        Gson gson = new Gson();

        if (user == null) {
            out.print(gson.toJson(new Response("Email does not exist in the system.", false)));
        } else if ("Admin".equalsIgnoreCase(user.getRole())) {
            out.print(gson.toJson(new Response("Email cannot send the verification code.", false)));
        } else {
            out.print(gson.toJson(new Response("Valid email.", true)));
        }
        out.flush();
    }

    // Inner class for JSON response
    private static class Response {
        String message;
        boolean isValid;

        Response(String message, boolean isValid) {
            this.message = message;
            this.isValid = isValid;
        }
    }
}