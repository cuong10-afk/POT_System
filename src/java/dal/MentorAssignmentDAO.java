package dal;

import model.MentorAssignment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class MentorAssignmentDAO {
    public List<MentorAssignment> selectAll() {
        List<MentorAssignment> assignments = new ArrayList<>();
        String sql = "SELECT * FROM MentorAssignment";
        
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                MentorAssignment assignment = new MentorAssignment();
                assignment.setAssignmentId(rs.getInt("assignment_id"));
                assignment.setMentorId(rs.getInt("mentor_id"));
                assignment.setMenteeId(rs.getInt("mentee_id"));
                assignment.setSubjectId(rs.getInt("subject_id"));
                assignment.setStartDate(rs.getDate("start_date"));
                assignment.setEndDate(rs.getDate("end_date"));
                assignment.setStatus(rs.getString("status"));
                assignments.add(assignment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return assignments;
    }
   // Lấy danh sách môn học cho học sinh
    public List<String> getSubjectsForMentee(int menteeId) throws SQLException {
        List<String> subjects = new ArrayList<>();
        String sql = "SELECT s.subject_name FROM Subject s "
                + "JOIN MentorAssignment ma ON s.subject_id = ma.subject_id "
                + "WHERE ma.mentee_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menteeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                subjects.add(rs.getString("subject_name"));
            }
        }
        return subjects;
    }

    // Lấy danh sách mentee cho mentor
    public List<String> getMenteesForMentor(int mentorId) throws SQLException {
        List<String> mentees = new ArrayList<>();
        String sql = "SELECT u.full_name FROM [User] u "
                + "JOIN MentorAssignment ma ON u.user_id = ma.mentee_id "
                + "WHERE ma.mentor_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mentorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                mentees.add(rs.getString("full_name"));
            }
        }
        return mentees;
    }
    public static void main(String[] args) {
        MentorAssignmentDAO assignmentDAO = new MentorAssignmentDAO();
        List<MentorAssignment> assignments = assignmentDAO.selectAll();
        System.out.println("List of Mentor Assignments:");
        for (MentorAssignment assignment : assignments) {
            System.out.println(assignment);
        }
    }
}