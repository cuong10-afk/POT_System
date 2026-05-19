package dal;

import model.CV;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class CVDAO {
    public List<CV> selectAll() {
        List<CV> cvs = new ArrayList<>();
        String sql = "SELECT * FROM CV";
        
        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                CV cv = new CV();
                cv.setCvId(rs.getInt("cv_id"));
                cv.setUserId(rs.getInt("user_id"));
                cv.setFilePath(rs.getString("file_path"));
                cv.setUploadDate(rs.getDate("upload_date"));
                cv.setStatus(rs.getString("status"));
                cvs.add(cv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cvs;
    }

   
}