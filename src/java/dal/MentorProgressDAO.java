package dal;

import model.MentorProgress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MentorProgressDAO {
    public List<MentorProgress> selectAll() {
        List<MentorProgress> progresses = new ArrayList<>();
        String sql = "SELECT * FROM MentorProgress";
        
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                MentorProgress progress = new MentorProgress();
                progress.setProgressId(rs.getInt("progress_id"));
                progress.setAssignmentId(rs.getInt("assignment_id"));
                progress.setProgressNote(rs.getString("progress_note"));
                progress.setUpdateDate(rs.getTimestamp("update_date"));
                progresses.add(progress);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return progresses;
    }

    public static void main(String[] args) {
        MentorProgressDAO progressDAO = new MentorProgressDAO();
        List<MentorProgress> progresses = progressDAO.selectAll();
        System.out.println("List of Mentor Progresses:");
        for (MentorProgress progress : progresses) {
            System.out.println(progress);
        }
    }
}