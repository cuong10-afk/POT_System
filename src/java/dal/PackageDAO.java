package dal;

import model.Package;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PackageDAO {

    // Select all packages
    public List<Package> selectAll() {
        List<Package> packages = new ArrayList<>();
        String sql = "SELECT * FROM [dbo].[Package]";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Package pkg = new Package();
                pkg.setPackageId(rs.getInt("package_id"));
                pkg.setPackageName(rs.getString("package_name"));
                pkg.setPrice(rs.getDouble("price"));
                pkg.setDuration(rs.getInt("duration"));
                pkg.setStatus(rs.getString("status").trim().toLowerCase());
                pkg.setImageUrl(rs.getString("image_Url"));
                packages.add(pkg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return packages;
    }

    // Get all packages (from the second file)
    public List<Package> getAllPackages() throws SQLException {
        List<Package> packages = new ArrayList<>();
        String sql = "SELECT package_id, package_name, price, duration, status FROM [dbo].[Package]";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Package pkg = new Package();
                pkg.setPackageId(rs.getInt("package_id"));
                pkg.setPackageName(rs.getString("package_name"));
                pkg.setPrice(rs.getDouble("price"));
                pkg.setDuration(rs.getInt("duration"));
                pkg.setStatus(rs.getString("status"));
                packages.add(pkg);
            }
        }
        return packages;
    }

    // Select paginated packages with search criteria
    public List<Package> selectPaginated(int page, int pageSize, Integer searchId, Integer searchDuration, Double searchPrice, String searchStatus) {
        List<Package> packages = new ArrayList<>();
        String sql = "SELECT * FROM [dbo].[Package] WHERE 1=1";
        if (searchId != null) {
            sql += " AND package_id = ?";
        }
        if (searchDuration != null) {
            sql += " AND duration = ?";
        }
        if (searchPrice != null) {
            sql += " AND price = ?";
        }
        if (searchStatus != null && !searchStatus.isEmpty()) {
            sql += " AND status = ?";
        }
        sql += " ORDER BY package_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        int offset = (page - 1) * pageSize;

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (searchId != null) {
                stmt.setInt(paramIndex++, searchId);
            }
            if (searchDuration != null) {
                stmt.setInt(paramIndex++, searchDuration);
            }
            if (searchPrice != null) {
                stmt.setDouble(paramIndex++, searchPrice);
            }
            if (searchStatus != null && !searchStatus.isEmpty()) {
                stmt.setString(paramIndex++, searchStatus.toLowerCase());
            }
            stmt.setInt(paramIndex++, offset);
            stmt.setInt(paramIndex++, pageSize);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Package pkg = new Package();
                pkg.setPackageId(rs.getInt("package_id"));
                pkg.setPackageName(rs.getString("package_name"));
                pkg.setPrice(rs.getDouble("price"));
                pkg.setDuration(rs.getInt("duration"));
                pkg.setStatus(rs.getString("status").trim().toLowerCase());
                packages.add(pkg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return packages;
    }

    // Get total number of packages with search criteria
    public int getTotalPackages(Integer searchId, Integer searchDuration, Double searchPrice, String searchStatus) {
        String sql = "SELECT COUNT(*) FROM [dbo].[Package] WHERE 1=1";
        if (searchId != null) {
            sql += " AND package_id = ?";
        }
        if (searchDuration != null) {
            sql += " AND duration = ?";
        }
        if (searchPrice != null) {
            sql += " AND price = ?";
        }
        if (searchStatus != null && !searchStatus.isEmpty()) {
            sql += " AND status = ?";
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (searchId != null) {
                stmt.setInt(paramIndex++, searchId);
            }
            if (searchDuration != null) {
                stmt.setInt(paramIndex++, searchDuration);
            }
            if (searchPrice != null) {
                stmt.setDouble(paramIndex++, searchPrice);
            }
            if (searchStatus != null && !searchStatus.isEmpty()) {
                stmt.setString(paramIndex++, searchStatus.toLowerCase());
            }
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Insert a new package
    public void insertPackage(Package pkg) {
        String sql = "INSERT INTO [dbo].[Package] (package_name, price, duration, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pkg.getPackageName());
            stmt.setDouble(2, pkg.getPrice());
            stmt.setInt(3, pkg.getDuration());
            stmt.setString(4, pkg.getStatus());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update an existing package
    public void updatePackage(Package pkg) {
        String sql = "UPDATE [dbo].[Package] SET package_name = ?, price = ?, duration = ?, status = ? WHERE package_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pkg.getPackageName());
            stmt.setDouble(2, pkg.getPrice());
            stmt.setInt(3, pkg.getDuration());
            stmt.setString(4, pkg.getStatus());
            stmt.setInt(5, pkg.getPackageId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get active packages
    public List<Package> getActivePackages() throws SQLException {
        List<Package> packages = new ArrayList<>();
        String sql = "SELECT * FROM [dbo].[Package] WHERE status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Package pkg = new Package();
                pkg.setPackageId(rs.getInt("package_id"));
                pkg.setPackageName(rs.getString("package_name"));
                pkg.setPrice(rs.getDouble("price"));
                pkg.setDuration(rs.getInt("duration"));
                pkg.setStatus(rs.getString("status"));
                packages.add(pkg);
            }
        }
        return packages;
    }

    // Get package by ID
    public Package getPackageById(int packageId) throws SQLException {
        String sql = "SELECT * FROM [dbo].[Package] WHERE package_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, packageId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Package pkg = new Package();
                    pkg.setPackageId(rs.getInt("package_id"));
                    pkg.setPackageName(rs.getString("package_name"));
                    pkg.setPrice(rs.getDouble("price"));
                    pkg.setDuration(rs.getInt("duration"));
                    pkg.setStatus(rs.getString("status"));
                    return pkg;
                }
            }
        }
        return null;
    }

    // Main method for testing
    public static void main(String[] args) {
        PackageDAO packageDAO = new PackageDAO();
        List<Package> packages = packageDAO.selectAll();
        System.out.println("List of Packages:");
        for (Package pkg : packages) {
            System.out.println(pkg);
        }
    }
}
