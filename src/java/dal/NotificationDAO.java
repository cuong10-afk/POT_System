/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

/**
 *
 * @author bang
 */
import model.Notification;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public List<Notification> getNotificationsByUserId(int userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT notification_id, user_id, report_id, message, created_date, status "
                + "FROM Notification WHERE user_id = ? ORDER BY created_date DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Notification notification = new Notification();
                    notification.setNotificationId(rs.getInt("notification_id"));
                    notification.setUserId(rs.getInt("user_id"));
                    notification.setReportId(rs.getInt("report_id"));
                    notification.setMessage(rs.getString("message"));
                    notification.setCreatedDate(rs.getTimestamp("created_date"));
                    notification.setStatus(rs.getString("status"));
                    notifications.add(notification);
                }
            }
        }
        return notifications;
    }
    public void updateNotificationStatus(int reportId, String status) throws SQLException {
        String sql = "UPDATE Notification SET status = ? WHERE report_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, reportId);
            stmt.executeUpdate();
        }
    }
}
