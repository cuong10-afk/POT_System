package dal;

import model.Package;
import model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;

public class TransactionDAO {

    public List<Transaction> getTransactionsByUserId(int userId, String transactionId, String startDate, String endDate, String status, int page, int pageSize) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT t.*, p.package_name FROM [Transaction] t "
                + "LEFT JOIN [Package] p ON t.package_id = p.package_id WHERE t.user_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (transactionId != null && !transactionId.isEmpty()) {
            sql.append(" AND t.transaction_id = ?");
            params.add(Integer.parseInt(transactionId));
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND t.transaction_date >= ?");
            params.add(Date.valueOf(startDate));
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND t.transaction_date <= ?");
            params.add(Date.valueOf(endDate));
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND t.status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY t.transaction_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(rs.getInt("transaction_id"));
                    transaction.setUserId(rs.getInt("user_id"));
                    transaction.setPackageId(rs.getInt("package_id"));
                    transaction.setStudentPackageId(rs.getInt("student_package_id"));
                    transaction.setMenteeCount(rs.getInt("mentee_count"));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setTransactionDate(rs.getDate("transaction_date"));
                    transaction.setStatus(rs.getString("status"));
                    Package pkg = new Package();
                    pkg.setPackageName(rs.getString("package_name") != null ? rs.getString("package_name") : "Unknown");
                    transaction.setPackage(pkg);
                    transactions.add(transaction);
                }
            }
        }
        return transactions;
    }

    public int countTransactions(int userId, String transactionId, String startDate, String endDate, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM [Transaction] WHERE user_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (transactionId != null && !transactionId.isEmpty()) {
            sql.append(" AND transaction_id = ?");
            params.add(Integer.parseInt(transactionId));
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND transaction_date >= ?");
            params.add(Date.valueOf(startDate));
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND transaction_date <= ?");
            params.add(Date.valueOf(endDate));
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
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

    public Transaction getTransactionById(int transactionId, int userId) throws SQLException {
        String sql = "SELECT t.*, p.package_name FROM [Transaction] t "
                + "LEFT JOIN [Package] p ON t.package_id = p.package_id "
                + "WHERE t.transaction_id = ? AND t.user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            stmt.setInt(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(rs.getInt("transaction_id"));
                    transaction.setUserId(rs.getInt("user_id"));
                    transaction.setPackageId(rs.getInt("package_id"));
                    transaction.setStudentPackageId(rs.getInt("student_package_id"));
                    transaction.setMenteeCount(rs.getInt("mentee_count"));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setTransactionDate(rs.getDate("transaction_date"));
                    transaction.setStatus(rs.getString("status"));
                    Package pkg = new Package();
                    pkg.setPackageName(rs.getString("package_name") != null ? rs.getString("package_name") : "Unknown");
                    transaction.setPackage(pkg);
                    return transaction;
                }
            }
        }
        return null;
    }

    public List<Transaction> selectAll() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM [Transaction]";

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Transaction transaction = new Transaction();
                transaction.setTransactionId(rs.getInt("transaction_id"));
                transaction.setUserId(rs.getInt("user_id"));
                transaction.setPackageId(rs.getInt("package_id"));
                transaction.setStudentPackageId(rs.getInt("student_package_id"));
                transaction.setMenteeCount(rs.getInt("mentee_count"));
                transaction.setAmount(rs.getDouble("amount"));
                transaction.setTransactionDate(rs.getDate("transaction_date"));
                transaction.setStatus(rs.getString("status"));
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public List<Transaction> selectByFilter(Date transactionDate, Double amount) {
        List<Transaction> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM [Transaction] WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (transactionDate != null) {
            sql.append(" AND CAST(transaction_date AS DATE) = ?");
            params.add(transactionDate);
        }
        if (amount != null) {
            sql.append(" AND amount = ?");
            params.add(amount);
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(rs.getInt("transaction_id"));
                    transaction.setUserId(rs.getInt("user_id"));
                    transaction.setPackageId(rs.getInt("package_id"));
                    transaction.setStudentPackageId(rs.getInt("student_package_id"));
                    transaction.setMenteeCount(rs.getInt("mentee_count"));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setTransactionDate(rs.getDate("transaction_date"));
                    transaction.setStatus(rs.getString("status"));
                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public List<Transaction> selectPaginated(int page, int pageSize, Date transactionDate, Double amount) {
        List<Transaction> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM [Transaction] WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (transactionDate != null) {
            sql.append(" AND CAST(transaction_date AS DATE) = ?");
            params.add(transactionDate);
        }
        if (amount != null) {
            sql.append(" AND amount = ?");
            params.add(amount);
        }

        sql.append(" ORDER BY transaction_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(rs.getInt("transaction_id"));
                    transaction.setUserId(rs.getInt("user_id"));
                    transaction.setPackageId(rs.getInt("package_id"));
                    transaction.setStudentPackageId(rs.getInt("student_package_id"));
                    transaction.setMenteeCount(rs.getInt("mentee_count"));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setTransactionDate(rs.getDate("transaction_date"));
                    transaction.setStatus(rs.getString("status"));
                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public int countTransactions(Date transactionDate, Double amount) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM [Transaction] WHERE 1=1");
        List<Object> params = new ArrayList<>();
        int count = 0;

        if (transactionDate != null) {
            sql.append(" AND CAST(transaction_date AS DATE) = ?");
            params.add(transactionDate);
        }
        if (amount != null) {
            sql.append(" AND amount = ?");
            params.add(amount);
        }

        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    public void insertTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO [Transaction] (user_id, package_id, student_package_id, mentee_count, amount, transaction_date, status) "
                + "VALUES (?, ?, ?, ?, ?, GETDATE(), ?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transaction.getUserId());
            stmt.setInt(2, transaction.getPackageId());
            if (transaction.getStudentPackageId() == 0) {
                stmt.setNull(3, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(3, transaction.getStudentPackageId());
            }
            stmt.setInt(4, transaction.getMenteeCount());
            stmt.setDouble(5, transaction.getAmount());
            stmt.setString(6, transaction.getStatus());
            stmt.executeUpdate();
        }
    }

    public void updateTransaction(Transaction transaction) throws SQLException {
        Connection conn = null;
        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Get current transaction status
            Transaction oldTransaction = selectById(transaction.getTransactionId());
            if (oldTransaction == null) {
                throw new SQLException("Transaction not found");
            }

            // Update Transaction table
            String sql = "UPDATE [Transaction] SET status = ? WHERE transaction_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, transaction.getStatus());
                stmt.setInt(2, transaction.getTransactionId());
                stmt.executeUpdate();
            }
            if ("Failed".equals(transaction.getStatus()) && !"Failed".equals(oldTransaction.getStatus())) {
                String updateWalletSql = "UPDATE [Wallet] SET balance = balance + ?, last_updated = GETDATE() WHERE parent_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateWalletSql)) {
                    stmt.setDouble(1, transaction.getAmount());
                    stmt.setInt(2, transaction.getUserId());
                    stmt.executeUpdate();
                }

                // Insert WalletTransaction
                String walletTransactionSql = "INSERT INTO [WalletTransaction] (wallet_id, amount, transaction_type, transaction_date, student_package_id) "
                        + "VALUES ((SELECT wallet_id FROM [Wallet] WHERE parent_id = ?), ?, 'Refund', GETDATE(), ?)";
                try (PreparedStatement stmt = conn.prepareStatement(walletTransactionSql)) {
                    stmt.setInt(1, transaction.getUserId());
                    stmt.setDouble(2, transaction.getAmount());
                    if (transaction.getStudentPackageId() == 0) {
                        stmt.setNull(3, java.sql.Types.INTEGER);
                    } else {
                        stmt.setInt(3, transaction.getStudentPackageId());
                    }
                    stmt.executeUpdate();
                }
            }
            // If status is changed to Completed, update Wallet and insert WalletTransaction
            else if ("Completed".equals(transaction.getStatus()) && !"Completed".equals(oldTransaction.getStatus())) {
                // Check if wallet exists and has sufficient balance
                String walletSql = "SELECT balance FROM [Wallet] WHERE parent_id = ?";
                double balance = 0;
                try (PreparedStatement stmt = conn.prepareStatement(walletSql)) {
                    stmt.setInt(1, transaction.getUserId());
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            balance = rs.getDouble("balance");
                        } else {
                            throw new SQLException("Wallet not found for user_id: " + transaction.getUserId());
                        }
                    }
                }

                if (balance < transaction.getAmount()) {
                    throw new SQLException("Insufficient balance in wallet");
                }

                // Update Wallet balance
                String updateWalletSql = "UPDATE [Wallet] SET balance = balance - ?, last_updated = GETDATE() WHERE parent_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateWalletSql)) {
                    stmt.setDouble(1, transaction.getAmount());
                    stmt.setInt(2, transaction.getUserId());
                    stmt.executeUpdate();
                }

                // Insert WalletTransaction
                String walletTransactionSql = "INSERT INTO [WalletTransaction] (wallet_id, amount, transaction_type, transaction_date, student_package_id) "
                        + "VALUES ((SELECT wallet_id FROM [Wallet] WHERE parent_id = ?), ?, 'Purchase', GETDATE(), ?)";
                try (PreparedStatement stmt = conn.prepareStatement(walletTransactionSql)) {
                    stmt.setInt(1, transaction.getUserId());
                    stmt.setDouble(2, transaction.getAmount());
                    if (transaction.getStudentPackageId() == 0) {
                        stmt.setNull(3, java.sql.Types.INTEGER);
                    } else {
                        stmt.setInt(3, transaction.getStudentPackageId());
                    }
                    stmt.executeUpdate();
                }
            }

            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public Transaction selectById(int transactionId) {
        Transaction transaction = null;
        String sql = "SELECT * FROM [Transaction] WHERE transaction_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    transaction = new Transaction();
                    transaction.setTransactionId(rs.getInt("transaction_id"));
                    transaction.setUserId(rs.getInt("user_id"));
                    transaction.setPackageId(rs.getInt("package_id"));
                    transaction.setStudentPackageId(rs.getInt("student_package_id"));
                    transaction.setMenteeCount(rs.getInt("mentee_count"));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setTransactionDate(rs.getDate("transaction_date"));
                    transaction.setStatus(rs.getString("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transaction;
    }

    // Phương thức mới: Lấy doanh thu theo các tuần trong một tháng
    public List<Double> getWeeklyIncomeInMonthAdm(int year, int month) throws SQLException {
        List<Double> weeklyIncome = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, 1); // month - 1 vì Calendar bắt đầu từ 0
        int firstWeek = getWeekOfYear(cal.getTime()); // Sử dụng java.util.Date
        System.out.println("First Week of month " + month + ": " + firstWeek); // Debug
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        int lastWeek = getWeekOfYear(cal.getTime()); // Sử dụng java.util.Date
        System.out.println("Last Week of month " + month + ": " + lastWeek); // Debug
        for (int week = firstWeek; week <= lastWeek; week++) {
            String sql = "SELECT SUM(amount) FROM [Transaction] WHERE status = 'Completed' AND YEAR(transaction_date) = ? AND DATEPART(week, transaction_date) = ? AND MONTH(transaction_date) = ?";
            try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, year);
                stmt.setInt(2, week);
                stmt.setInt(3, month);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        weeklyIncome.add(rs.getDouble(1));
                    } else {
                        weeklyIncome.add(0.0);
                    }
                }
            }
        }
        return weeklyIncome;
    }

    // Phương thức mới: Lấy doanh thu theo các ngày trong một tuần
    public List<Double> getDailyIncomeInWeekAdm(int year, int week) throws SQLException {
        List<Double> dailyIncome = new ArrayList<>();
        Calendar cal = getStartOfWeek(year, week);
        for (int i = 0; i < 7; i++) {
            Calendar dayCal = (Calendar) cal.clone();
            dayCal.add(Calendar.DAY_OF_MONTH, i);
            java.sql.Date day = new java.sql.Date(dayCal.getTimeInMillis()); // Chuyển đổi sang java.sql.Date
            String sql = "SELECT SUM(amount) FROM [Transaction] WHERE status = 'Completed' AND CAST(transaction_date AS DATE) = ? AND YEAR(transaction_date) = ? AND DATEPART(week, transaction_date) = ?";
            try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setDate(1, day);
                stmt.setInt(2, year);
                stmt.setInt(3, week);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        dailyIncome.add(rs.getDouble(1));
                    } else {
                        dailyIncome.add(0.0);
                    }
                }
            }
        }
        return dailyIncome;
    }

    // Phương thức mới: Lấy doanh thu theo các tháng trong một năm
    public List<Double> getMonthlyIncomeInYearAdm(int year) throws SQLException {
        List<Double> monthlyIncome = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            String sql = "SELECT SUM(amount) FROM [Transaction] WHERE status = 'Completed' AND YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?";
            try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, year);
                stmt.setInt(2, month);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        monthlyIncome.add(rs.getDouble(1));
                    } else {
                        monthlyIncome.add(0.0);
                    }
                }
            }
        }
        return monthlyIncome;
    }

    // Phương thức mới: Lấy tổng doanh thu từ đầu đến giờ
    public double getTotalIncome() throws SQLException {
        String sql = "SELECT SUM(amount) FROM [Transaction] WHERE status = 'Completed'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }
        return 0.0;
    }

    // Phương thức hỗ trợ: Lấy số tuần trong năm dựa trên ngày
    public int getWeekOfYear(java.util.Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.WEEK_OF_YEAR);
    }

    // Phương thức hỗ trợ: Lấy ngày bắt đầu của tuần
    public Calendar getStartOfWeek(int year, int week) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.WEEK_OF_YEAR, week);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); // Bắt đầu từ thứ Hai
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }
    
    
    
    public static void main(String[] args) {
        TransactionDAO transactionDAO = new TransactionDAO();
        List<Transaction> transactions = transactionDAO.selectAll();
        System.out.println("List of Transactions:");
        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }
    }
}
