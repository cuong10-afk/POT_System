
package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {
    "/profile.jsp", "/changePassword.jsp", "/editProfile.jsp", "/profile",
    "/sidebar.jsp", "/changePasswordAdmin.jsp", "/ChangePasswordServlet"
})
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization code, if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Prevent caching of protected pages
        httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        httpResponse.setHeader("Pragma", "no-cache");
        httpResponse.setDateHeader("Expires", 0);

        HttpSession session = httpRequest.getSession(false); // Get session without creating a new one
        boolean isLoggedIn = (session != null && session.getAttribute("user") != null);
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        String requestURI = httpRequest.getRequestURI();
        boolean isAdminPage = requestURI.endsWith("/sidebar.jsp");

        if (isLoggedIn) {
            if (isAdminPage && !("Admin".equals(role) || "Content Approver".equals(role))) {
                // If the user is logged in but not an admin or content approver, redirect to index.jsp
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/index.jsp");
            } else {
                // User is authenticated and has the correct role, proceed
                chain.doFilter(request, response);
            }
        } else {
            // User is not authenticated, redirect based on the requested page
            if (isAdminPage) {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/loginAdmin.jsp");
            } else {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/index.jsp");
            }
        }
    }

    @Override
    public void destroy() {
        // Cleanup code, if needed
    }
}
