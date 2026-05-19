package controller;

import dal.UserDAO;
import dal.WalletDAO;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Wallet;

@WebServlet("/LoginUserServlet")
public class LoginUserServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Normalize username
        String username = request.getParameter("username") != null ? request.getParameter("username").trim().toLowerCase() : null;
        String password = request.getParameter("password");

        // Input validation
        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            System.out.println("Missing username or password: username=" + username);
            request.setAttribute("error", "Please enter both username and password.");
            request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
            return;
        }

        // Check login credentials
        UserDAO userDAO = new UserDAO();
        User user = userDAO.checkLogin(username, password);

        if (user == null) {
            System.out.println("Login failed for username: " + username);
            request.setAttribute("error", "Incorrect username or password.");
            request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
            return;
        }

        // Check user role
        String role = user.getRole();
        if ("Admin".equalsIgnoreCase(role)) {
            System.out.println("Admin login attempt blocked for username: " + username);
            request.setAttribute("error", "Incorrect username or password.");
            request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
            return;
        }

        // Set session
        HttpSession session = request.getSession();
        session.setAttribute("user", user);
        session.setAttribute("userId", user.getUserId());
        System.out.println("Login successful for username: " + username + ", Role: " + role);
        WalletDAO wl = new WalletDAO();
        
        Wallet wll = new Wallet();
        try {
            
            if ("Parent".equalsIgnoreCase(role)) {
               wll = wl.getWalletByParentId(user.getUserId());
               session.setAttribute("wallet", wll);
            
            }
        } catch (SQLException ex) {
            Logger.getLogger(LoginUserServlet.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        // Redirect based on role
        if ("Content Manager".equalsIgnoreCase(role)) {
            response.sendRedirect("index.jsp");
        } else if ("Student".equalsIgnoreCase(role)) {
            response.sendRedirect("index.jsp");
        } else if ("Parent".equalsIgnoreCase(role)) {
            response.sendRedirect("index.jsp");
        } else {
            System.out.println("Invalid role for username: " + username + ", Role: " + role);
            request.setAttribute("error", "Invalid user role.");
            request.getRequestDispatcher("loginuserv.jsp").forward(request, response);
        }
    }
}