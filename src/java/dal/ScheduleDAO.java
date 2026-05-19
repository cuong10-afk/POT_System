package dal;

import model.Schedule;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAO {
    public List<Schedule> selectAll() {
        List<Schedule> schedules = new ArrayList<>();
        String sql = "SELECT * FROM Schedule";
        
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Schedule schedule = new Schedule();
                schedule.setScheduleId(rs.getInt("schedule_id"));
                schedule.setAssignmentId(rs.getInt("assignment_id"));
                schedule.setSessionDate(rs.getDate("session_date"));
                schedule.setStartTime(rs.getTime("start_time"));
                schedule.setEndTime(rs.getTime("end_time"));
                schedule.setStatus(rs.getString("status"));
                schedules.add(schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return schedules;
    }

    public static void main(String[] args) {
        ScheduleDAO scheduleDAO = new ScheduleDAO();
        List<Schedule> schedules = scheduleDAO.selectAll();
        System.out.println("List of Schedules:");
        for (Schedule schedule : schedules) {
            System.out.println(schedule);
        }
    }
}