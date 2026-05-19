package controller;

import dal.PackageDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Package;

@WebServlet("/packageListAdmin")
public class PackageAdminServlet extends HttpServlet {

    private PackageDAO packageDAO = new PackageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        int page = 1;
        int pageSize = 6;

        // Get page parameter
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.isEmpty()) {
            try {
                page = Integer.parseInt(pageParam);
                if (page < 1) {
                    page = 1;
                }
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        // Get search parameters
        String searchIdStr = request.getParameter("searchId");
        Integer searchId = null;
        if (searchIdStr != null && !searchIdStr.isEmpty()) {
            try {
                searchId = Integer.parseInt(searchIdStr);
            } catch (NumberFormatException e) {
                request.setAttribute("errorMessage", "Invalid ID format. Please enter a valid number.");
            }
        }
        String searchDurationStr = request.getParameter("searchDuration");
        Integer searchDuration = null;
        if (searchDurationStr != null && !searchDurationStr.isEmpty()) {
            try {
                searchDuration = Integer.parseInt(searchDurationStr);
            } catch (NumberFormatException e) {
                request.setAttribute("errorMessage", "Invalid duration format. Please select a valid number.");
            }
        }
        String searchPriceStr = request.getParameter("searchPrice");
        Double searchPrice = null;
        if (searchPriceStr != null && !searchPriceStr.isEmpty()) {
            try {
                searchPrice = Double.parseDouble(searchPriceStr);
            } catch (NumberFormatException e) {
                searchPrice = null; // Invalid price will be ignored
                request.setAttribute("errorMessage", "Invalid price format. Please enter a valid number.");
            }
        }
        String searchStatus = request.getParameter("searchStatus");
        if (searchStatus != null && !searchStatus.isEmpty() && !"active".equalsIgnoreCase(searchStatus) && !"inactive".equalsIgnoreCase(searchStatus)) {
            searchStatus = null; // Ignore invalid status
            request.setAttribute("errorMessage", "Invalid status. Please select 'active' or 'inactive'.");
        }

        System.out.println("Debug - Search ID: " + searchId + ", Search Duration: " + searchDuration + ", Search Price: " + searchPrice + ", Search Status: " + searchStatus); // Log to console

        if ("edit".equals(action)) {
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                try {
                    int id = Integer.parseInt(idParam);
                    var pkg = packageDAO.getPackageById(id);
                    if (pkg != null) {
                        request.setAttribute("pkg", pkg);
                        request.getRequestDispatcher("editPackage.jsp").forward(request, response);
                    } else {
                        request.setAttribute("errorMessage", "Package not found with ID: " + id);
                        setPaginationAttributes(request, page, pageSize, searchId, searchDuration, searchPrice, searchStatus);
                        request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
                    }
                } catch (NumberFormatException e) {
                    request.setAttribute("errorMessage", "Invalid ID.");
                    setPaginationAttributes(request, page, pageSize, searchId, searchDuration, searchPrice, searchStatus);
                    request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
                } catch (SQLException ex) {
                    Logger.getLogger(PackageAdminServlet.class.getName()).log(Level.SEVERE, null, ex);
                }
            } else {
                request.setAttribute("errorMessage", "Please provide a package ID.");
                setPaginationAttributes(request, page, pageSize, searchId, searchDuration, searchPrice, searchStatus);
                request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
            }
        } else {
            setPaginationAttributes(request, page, pageSize, searchId, searchDuration, searchPrice, searchStatus);
            request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
        }
    }

    private void setPaginationAttributes(HttpServletRequest request, int page, int pageSize, Integer searchId, Integer searchDuration, Double searchPrice, String searchStatus) {
        request.setAttribute("packages", packageDAO.selectPaginated(page, pageSize, searchId, searchDuration, searchPrice, searchStatus));
        int totalPackages = packageDAO.getTotalPackages(searchId, searchDuration, searchPrice, searchStatus);
        int totalPages = (int) Math.ceil((double) totalPackages / pageSize);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("searchId", searchId != null ? searchId.toString() : "");
        request.setAttribute("searchDuration", searchDuration != null ? searchDuration.toString() : "");
        request.setAttribute("searchPrice", searchPrice != null ? searchPrice.toString() : "");
        request.setAttribute("searchStatus", searchStatus != null ? searchStatus : "");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        try {
            Package pkg = new Package();
            pkg.setPackageName(request.getParameter("packageName"));
            String priceStr = request.getParameter("price");
            String durationStr = request.getParameter("duration");
            String status = request.getParameter("status");

            // Validate inputs
            if (pkg.getPackageName() == null || pkg.getPackageName().trim().isEmpty()) {
                throw new IllegalArgumentException("Package name is required.");
            }
            if (priceStr == null || priceStr.trim().isEmpty()) {
                throw new IllegalArgumentException("Price is required.");
            }
            if (durationStr == null || durationStr.trim().isEmpty()) {
                throw new IllegalArgumentException("Duration is required.");
            }
            if (!"active".equalsIgnoreCase(status) && !"inactive".equalsIgnoreCase(status)) {
                throw new IllegalArgumentException("Invalid status. Only 'active' or 'inactive' are accepted.");
            }

            pkg.setPrice(Double.parseDouble(priceStr));
            pkg.setDuration(Integer.parseInt(durationStr));
            pkg.setStatus(status.toLowerCase());

            if ("add".equals(action)) {
                packageDAO.insertPackage(pkg);
                response.sendRedirect(request.getContextPath() + "/packageListAdmin");
            } else if ("edit".equals(action)) {
                String packageIdStr = request.getParameter("packageId");
                if (packageIdStr == null || packageIdStr.trim().isEmpty()) {
                    throw new IllegalArgumentException("Package ID is required for editing.");
                }
                pkg.setPackageId(Integer.parseInt(packageIdStr));
                packageDAO.updatePackage(pkg);
                response.sendRedirect(request.getContextPath() + "/packageListAdmin");
            } else {
                throw new IllegalArgumentException("Invalid action.");
            }
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Invalid numeric data (ID, price, or duration).");
            if ("edit".equals(action)) {
                String packageIdStr = request.getParameter("packageId");
                if (packageIdStr != null && !packageIdStr.trim().isEmpty()) {
                    try {
                        int id = Integer.parseInt(packageIdStr);
                        var pkg = packageDAO.getPackageById(id);
                        if (pkg != null) {
                            request.setAttribute("pkg", pkg);
                            request.getRequestDispatcher("editPackage.jsp").forward(request, response);
                            return;
                        }
                    } catch (SQLException ex) {
                        Logger.getLogger(PackageAdminServlet.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
                setPaginationAttributes(request, 1, 5, null, null, null, null);
                request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
            } else {
                setPaginationAttributes(request, 1, 5, null, null, null, null);
                request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
            }
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            if ("edit".equals(action)) {
                String packageIdStr = request.getParameter("packageId");
                if (packageIdStr != null && !packageIdStr.trim().isEmpty()) {
                    try {
                        int id = Integer.parseInt(packageIdStr);
                        Package pkg = packageDAO.getPackageById(id);
                        if (pkg != null) {
                            request.setAttribute("pkg", pkg);
                            request.getRequestDispatcher("editPackage.jsp").forward(request, response);
                            return;
                        }
                    } catch (SQLException ex) {
                        Logger.getLogger(PackageAdminServlet.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
                setPaginationAttributes(request, 1, 5, null, null, null, null);
                request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
            } else {
                setPaginationAttributes(request, 1, 5, null, null, null, null);
                request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("errorMessage", "System error: " + e.getMessage());
            setPaginationAttributes(request, 1, 5, null, null, null, null);
            request.getRequestDispatcher("packageListAdmin.jsp").forward(request, response);
        }
    }
}
