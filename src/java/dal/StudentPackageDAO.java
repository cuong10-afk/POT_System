package dal;

import model.StudentPackage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class StudentPackageDAO {

    private static final Logger LOGGER = Logger.getLogger(StudentPackageDAO.class.getName());

    public int insertStudentPackage(StudentPackage studentPackage) throws SQLException {
        String sql = "INSERT INTO [StudentPackage] (student_id, package_id, subject_id, grade_id, start_date, end_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, studentPackage.getStudentId());
            stmt.setInt(2, studentPackage.getPackageId());
            stmt.setInt(3, studentPackage.getSubjectId());
            stmt.setInt(4, studentPackage.getGradeId());
            stmt.setDate(5, studentPackage.getStartDate());
            stmt.setDate(6, studentPackage.getEndDate());
            stmt.setString(7, studentPackage.getStatus());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LOGGER.severe("Error in insertStudentPackage: " + e.getMessage());
            throw e;
        }
        return -1;
    }

    public int insertStudentPackagesForGrade(int studentId, int packageId, int gradeId, Date startDate, Date endDate, List<Integer> subjectIds) throws SQLException {
        String sql = "INSERT INTO StudentPackage (student_id, package_id, subject_id, grade_id, start_date, end_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Active')";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int firstStudentPackageId = 0;
            for (int subjectId : subjectIds) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, packageId);
                stmt.setInt(3, subjectId);
                stmt.setInt(4, gradeId);
                stmt.setDate(5, startDate);
                stmt.setDate(6, endDate);
                stmt.executeUpdate();
                if (firstStudentPackageId == 0) {
                    try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            firstStudentPackageId = generatedKeys.getInt(1);
                        }
                    }
                }
            }
            return firstStudentPackageId;
        }
    }

    public boolean hasActivePackageForGrade(int studentId, int packageId, int gradeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM StudentPackage "
                + "WHERE student_id = ? AND package_id = ? AND grade_id = ? "
                + "AND status = 'Active' AND end_date >= GETDATE()";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, packageId);
            stmt.setInt(3, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<StudentPackage> getStudentPackagesByStudentId(int studentId) throws SQLException {
        long startTime = System.currentTimeMillis();
        List<StudentPackage> packages = new ArrayList<>();
        String sql = "SELECT * FROM [StudentPackage] WHERE student_id = ? AND status = 'Active'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    StudentPackage sp = new StudentPackage();
                    sp.setStudentPackageId(rs.getInt("student_package_id"));
                    sp.setStudentId(rs.getInt("student_id"));
                    sp.setPackageId(rs.getInt("package_id"));
                    sp.setSubjectId(rs.getInt("subject_id"));
                    sp.setGradeId(rs.getInt("grade_id"));
                    sp.setStartDate(rs.getDate("start_date"));
                    sp.setEndDate(rs.getDate("end_date"));
                    sp.setStatus(rs.getString("status"));
                    packages.add(sp);
                }
            }
        } catch (SQLException e) {
            LOGGER.severe("Error in getStudentPackagesByStudentId: " + e.getMessage());
            throw e;
        }
        LOGGER.info("getStudentPackagesByStudentId took " + (System.currentTimeMillis() - startTime) + "ms");
        return packages;
    }

    public StudentPackage getStudentPackageById(int studentPackageId) throws SQLException {
        String sql = "SELECT * FROM [StudentPackage] WHERE student_package_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentPackageId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    StudentPackage sp = new StudentPackage();
                    sp.setStudentPackageId(rs.getInt("student_package_id"));
                    sp.setStudentId(rs.getInt("student_id"));
                    sp.setPackageId(rs.getInt("package_id"));
                    sp.setSubjectId(rs.getInt("subject_id"));
                    sp.setGradeId(rs.getInt("grade_id"));
                    sp.setStartDate(rs.getDate("start_date"));
                    sp.setEndDate(rs.getDate("end_date"));
                    sp.setStatus(rs.getString("status"));
                    return sp;
                }
            }
        }
        return null;
    }

    public List<Integer> getAccessibleSubjectIds(int studentId, int gradeId) throws SQLException {
        List<Integer> subjectIds = new ArrayList<>();
        String sql = "SELECT subject_id FROM StudentPackage WHERE student_id = ? AND grade_id = ? AND status = 'Active' AND GETDATE() BETWEEN start_date AND end_date";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjectIds.add(rs.getInt("subject_id"));
                }
            }
        }
        return subjectIds;
    }

    public List<Integer> getAccessibleGradeIds(int studentId) throws SQLException {
        List<Integer> gradeIds = new ArrayList<>();
        String sql = "SELECT DISTINCT grade_id FROM StudentPackage WHERE student_id = ? AND status = 'Active' AND GETDATE() BETWEEN start_date AND end_date";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    gradeIds.add(rs.getInt("grade_id"));
                }
            }
        }
        return gradeIds;
    }

}
