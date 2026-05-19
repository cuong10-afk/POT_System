package dal;

import model.WalletTransaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WalletTransactionDAO {

    public int insertWalletTransaction(WalletTransaction wt) throws SQLException {
    String sql = "INSERT INTO [WalletTransaction] (wallet_id, amount, transaction_type, transaction_date, status) " +
                 "VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = DBContext.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
        stmt.setInt(1, wt.getWalletId());
        stmt.setDouble(2, wt.getAmount());
        stmt.setString(3, wt.getTransactionType());
        stmt.setTimestamp(4, wt.getCreatedAt());
        stmt.setString(5, wt.getStatus());
        stmt.executeUpdate();

        
        try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1);
            } else {
                throw new SQLException("Không thể lấy ID giao dịch, không có key được tạo.");
            }
        }
    }catch(Exception e){
        System.out.println("dal.WalletTransactionDAO.insertWalletTransaction()");
        return -1;
    }
    
}

    public List<WalletTransaction> getTransactionsByUserId(int userId, String transactionId, String startDate, String endDate, String status, int page, int pageSize) throws SQLException {
        List<WalletTransaction> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT wt.*, w.wallet_id, w.parent_id, u.full_name " +
            "FROM [WalletTransaction] wt " +
            "JOIN [Wallet] w ON wt.wallet_id = w.wallet_id " +
            "JOIN [User] u ON w.parent_id = u.user_id " +
            "WHERE w.parent_id = ?"
        );

        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (transactionId != null && !transactionId.isEmpty()) {
            sql.append(" AND wt.transaction_id = ?");
            params.add(Integer.parseInt(transactionId));
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND wt.transaction_date >= ?");
            params.add(Timestamp.valueOf(startDate + " 00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND wt.transaction_date <= ?");
            params.add(Timestamp.valueOf(endDate + " 23:59:59"));
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND wt.status = ?");
            params.add(status);
        }

        sql.append(" ORDER BY wt.transaction_date DESC");
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    WalletTransaction wt = new WalletTransaction();
                    wt.setTransactionId(rs.getInt("transaction_id"));
                    wt.setWalletId(rs.getInt("wallet_id"));
                    wt.setAmount(rs.getDouble("amount"));
                    wt.setTransactionType(rs.getString("transaction_type"));
                    wt.setCreatedAt(rs.getTimestamp("transaction_date"));
                    wt.setStatus(rs.getString("status"));
                    transactions.add(wt);
                }
            }
        }
        return transactions;
    }

    public int countTransactions(int userId, String transactionId, String startDate, String endDate, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM [WalletTransaction] wt " +
            "JOIN [Wallet] w ON wt.wallet_id = w.wallet_id " +
            "JOIN [User] u ON w.parent_id = u.user_id " +
            "WHERE w.parent_id = ?"
        );

        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (transactionId != null && !transactionId.isEmpty()) {
            sql.append(" AND wt.transaction_id = ?");
            params.add(Integer.parseInt(transactionId));
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND wt.transaction_date >= ?");
            params.add(Timestamp.valueOf(startDate + " 00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND wt.transaction_date <= ?");
            params.add(Timestamp.valueOf(endDate + " 23:59:59"));
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND wt.status = ?");
            params.add(status);
        }

        try (Connection conn = DBContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<WalletTransaction> getWalletTransactions(String transactionId, String startDate, String endDate, String status, String transactionType, int page, int pageSize) throws SQLException {
        List<WalletTransaction> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM [WalletTransaction] WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (transactionId != null && !transactionId.isEmpty()) {
            sql.append(" AND transaction_id = ?");
            params.add(Integer.parseInt(transactionId));
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND transaction_date >= ?");
            params.add(Timestamp.valueOf(startDate + " 00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND transaction_date <= ?");
            params.add(Timestamp.valueOf(endDate + " 23:59:59"));
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (transactionType != null && !transactionType.isEmpty()) {
            sql.append(" AND transaction_type = ?");
            params.add(transactionType);
        }

        sql.append(" ORDER BY transaction_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    WalletTransaction wt = new WalletTransaction();
                    wt.setTransactionId(rs.getInt("transaction_id"));
                    wt.setWalletId(rs.getInt("wallet_id"));
                    wt.setAmount(rs.getDouble("amount"));
                    wt.setTransactionType(rs.getString("transaction_type"));
                    wt.setCreatedAt(rs.getTimestamp("transaction_date"));
                    wt.setStatus(rs.getString("status"));
                    transactions.add(wt);
                }
            }
        }
        return transactions;
    }

    public int countTransactions(String transactionId, String startDate, String endDate, String status, String transactionType) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM [WalletTransaction] WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (transactionId != null && !transactionId.isEmpty()) {
            sql.append(" AND transaction_id = ?");
            params.add(Integer.parseInt(transactionId));
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND transaction_date >= ?");
            params.add(Timestamp.valueOf(startDate + " 00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND transaction_date <= ?");
            params.add(Timestamp.valueOf(endDate + " 23:59:59"));
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (transactionType != null && !transactionType.isEmpty()) {
            sql.append(" AND transaction_type = ?");
            params.add(transactionType);
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void updateTransactionStatus(int transactionId, String newStatus) throws SQLException {
        String sql = "UPDATE [WalletTransaction] SET status = ? WHERE transaction_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, transactionId);
            stmt.executeUpdate();
        }
    }

    public WalletTransaction getTransactionById(int transactionId) throws SQLException {
        String sql = "SELECT * FROM [WalletTransaction] WHERE transaction_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    WalletTransaction wt = new WalletTransaction();
                    wt.setTransactionId(rs.getInt("transaction_id"));
                    wt.setWalletId(rs.getInt("wallet_id"));
                    wt.setAmount(rs.getDouble("amount"));
                    wt.setTransactionType(rs.getString("transaction_type"));
                    wt.setCreatedAt(rs.getTimestamp("transaction_date"));
                    wt.setStatus(rs.getString("status"));
                    return wt;
                }
            }
        }
        return null;
    }
    public static void main(String[] args) {
        WalletTransactionDAO walletTransactionDAO = new WalletTransactionDAO();

        try {
            // Test 1: Kiểm tra phương thức insertWalletTransaction
            System.out.println("=== Test 1: Insert Wallet Transaction ===");
            WalletTransaction newTransaction = new WalletTransaction();
            newTransaction.setWalletId(1); // Giả định wallet_id = 1 tồn tại trong bảng Wallet
            newTransaction.setAmount(500.00);
            newTransaction.setTransactionType("TopUp");
            newTransaction.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            newTransaction.setStatus("Pending");
            newTransaction.setStudentPackageId(0); // Không liên kết với student_package_id
            walletTransactionDAO.insertWalletTransaction(newTransaction);
            System.out.println("Inserted new transaction successfully.");

            // Test 2: Kiểm tra phương thức getWalletTransactions
            System.out.println("\n=== Test 2: Get Wallet Transactions ===");
            String transactionId = null; // Thử với transactionId rỗng
            String startDate = "2025-06-01";
            String endDate = "2025-07-01";
            String status = "Pending";
            String transactionType = "TopUp";
            int page = 1;
            int pageSize = 5;
            List<WalletTransaction> transactions = walletTransactionDAO.getWalletTransactions(
                transactionId, startDate, endDate, status, transactionType, page, pageSize
            );
            if (transactions.isEmpty()) {
                System.out.println("No transactions found with given filters.");
            } else {
                System.out.println("Found " + transactions.size() + " transactions:");
                for (WalletTransaction wt : transactions) {
                    System.out.println("Transaction ID: " + wt.getTransactionId() +
                                       ", Wallet ID: " + wt.getWalletId() +
                                       ", Amount: " + wt.getAmount() +
                                       ", Type: " + wt.getTransactionType() +
                                       ", Date: " + wt.getCreatedAt() +
                                       ", Status: " + wt.getStatus());
                }
            }

            // Test 3: Kiểm tra phương thức countTransactions
            System.out.println("\n=== Test 3: Count Transactions ===");
            int totalTransactions = walletTransactionDAO.countTransactions(
                transactionId, startDate, endDate, status, transactionType
            );
            System.out.println("Total transactions: " + totalTransactions);

            // Test 4: Kiểm tra phương thức getTransactionById
            System.out.println("\n=== Test 4: Get Transaction By ID ===");
            int testTransactionId = 1; // Giả định transaction_id = 1 tồn tại
            WalletTransaction transaction = walletTransactionDAO.getTransactionById(testTransactionId);
            if (transaction != null) {
                System.out.println("Transaction found: ID=" + transaction.getTransactionId() +
                                   ", Wallet ID: " + transaction.getWalletId() +
                                   ", Amount: " + transaction.getAmount() +
                                   ", Type: " + transaction.getTransactionType() +
                                   ", Status: " + transaction.getStatus());
            } else {
                System.out.println("No transaction found with ID: " + testTransactionId);
            }

            // Test 5: Kiểm tra phương thức updateTransactionStatus
            System.out.println("\n=== Test 5: Update Transaction Status ===");
            walletTransactionDAO.updateTransactionStatus(testTransactionId, "Completed");
            System.out.println("Updated status for transaction ID " + testTransactionId + " to Completed.");
            // Kiểm tra lại trạng thái
            transaction = walletTransactionDAO.getTransactionById(testTransactionId);
            if (transaction != null) {
                System.out.println("New status: " + transaction.getStatus());
            }

        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("General Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}