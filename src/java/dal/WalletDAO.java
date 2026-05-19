package dal;

import model.Wallet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WalletDAO {

    public Wallet getWalletByParentId(int parentId) throws SQLException {
        String sql = "SELECT * FROM [Wallet] WHERE parent_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, parentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Wallet wallet = new Wallet();
                    wallet.setWalletId(rs.getInt("wallet_id"));
                    wallet.setParentId(rs.getInt("parent_id"));
                    wallet.setBalance(rs.getDouble("balance"));
                    wallet.setLastUpdated(rs.getTimestamp("last_updated"));
                    return wallet;
                }
            }
        }
        return null;
    }

    public void updateWalletBalance(int walletId, double newBalance) throws SQLException {
        String sql = "UPDATE [Wallet] SET balance = ?, last_updated = GETDATE() WHERE wallet_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newBalance);
            stmt.setInt(2, walletId);
            stmt.executeUpdate();
        }
    }

    public void updateWalletBalanceByParentId(int parentId, double newBalance) throws SQLException {
        Wallet wallet = getWalletByParentId(parentId);
        if (wallet != null) {
            updateWalletBalance(wallet.getWalletId(), newBalance);
        } else {
            // Thêm ví mới nếu chưa tồn tại
            String insertSql = "INSERT INTO [Wallet] (parent_id, balance, last_updated) VALUES (?, ?, GETDATE())";
            try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setInt(1, parentId);
                stmt.setDouble(2, newBalance);
                stmt.executeUpdate();
            }
        }
    }
public Wallet getWalletById(int walletId) throws SQLException {
        String sql = "SELECT * FROM [Wallet] WHERE wallet_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, walletId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Wallet wallet = new Wallet();
                    wallet.setWalletId(rs.getInt("wallet_id"));
                    wallet.setParentId(rs.getInt("parent_id"));
                    wallet.setBalance(rs.getDouble("balance"));
                    wallet.setLastUpdated(rs.getTimestamp("last_updated"));
                    return wallet;
                }
            }
        }
        return null;
    }
    public void createWalletByUserId(int userId, double balance) throws SQLException {
        // Kiểm tra xem ví đã tồn tại cho userId hay chưa
        Wallet existingWallet = getWalletByParentId(userId);
        if (existingWallet == null) {
            // Tạo ví mới với số dư ban đầu là 0
            String insertSql = "INSERT INTO [Wallet] (parent_id, balance, last_updated) VALUES (?, ?, GETDATE())";
            try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setInt(1, userId);
                 stmt.setDouble(2, balance);
                stmt.executeUpdate();
            }
        }
        // Nếu ví đã tồn tại, không làm gì (hoặc có thể throw exception tùy yêu cầu)
    }
}
