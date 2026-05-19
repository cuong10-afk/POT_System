package dal;

import model.Chat;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ChatDAO {
    public List<Chat> selectAll() {
        List<Chat> chats = new ArrayList<>();
        String sql = "SELECT * FROM Chat";
        
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Chat chat = new Chat();
                chat.setChatId(rs.getInt("chat_id"));
                chat.setAssignmentId(rs.getInt("assignment_id"));
                chat.setSenderId(rs.getInt("sender_id"));
                chat.setMessage(rs.getString("message"));
                chat.setSendTime(rs.getTimestamp("send_time"));
                chats.add(chat);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return chats;
    }


}