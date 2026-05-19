/**
 * transactionDao.js — Migrate từ TransactionDAO.java (535 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  transactionId:    row.transaction_id,
  userId:           row.user_id,
  packageId:        row.package_id,
  studentPackageId: row.student_package_id,
  menteeCount:      row.mentee_count,
  amount:           row.amount,
  transactionDate:  row.transaction_date,
  status:           row.status,
  packageName:      row.package_name || null,
});

// Helper xây dynamic WHERE và params
const buildFilter = (request, { transactionId, startDate, endDate, status }) => {
  let where = '';
  if (transactionId) { where += ' AND t.transaction_id = @txId';         request.input('txId',      sql.Int,      parseInt(transactionId)); }
  if (startDate)     { where += ' AND t.transaction_date >= @startDate'; request.input('startDate', sql.Date,     startDate); }
  if (endDate)       { where += ' AND t.transaction_date <= @endDate';   request.input('endDate',   sql.Date,     endDate); }
  if (status)        { where += ' AND t.status = @status';               request.input('status',    sql.NVarChar, status); }
  return where;
};

const transactionDao = {

  /** Java: selectAll() */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM [Transaction]');
    return result.recordset.map(mapRow);
  },

  /** Java: selectById(int transactionId) */
  async selectById(transactionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('transactionId', sql.Int, transactionId)
      .query('SELECT * FROM [Transaction] WHERE transaction_id = @transactionId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /**
   * Java: getTransactionsByUserId(int userId, String transactionId,
   *        String startDate, String endDate, String status, int page, int pageSize)
   */
  async getByUserId(userId, filters = {}, page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request().input('userId', sql.Int, userId);
    const filterWhere = buildFilter(request, filters);
    request.input('offset',   sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(`
      SELECT t.*, p.package_name FROM [Transaction] t
      LEFT JOIN [Package] p ON t.package_id = p.package_id
      WHERE t.user_id = @userId ${filterWhere}
      ORDER BY t.transaction_date DESC OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  /** Java: countTransactions(int userId, ...) */
  async countByUserId(userId, filters = {}) {
    const pool = await getPool();
    const request = pool.request().input('userId', sql.Int, userId);
    let where = 'WHERE user_id = @userId';
    if (filters.transactionId) { where += ' AND transaction_id = @txId';         request.input('txId',      sql.Int,      parseInt(filters.transactionId)); }
    if (filters.startDate)     { where += ' AND transaction_date >= @startDate'; request.input('startDate', sql.Date,     filters.startDate); }
    if (filters.endDate)       { where += ' AND transaction_date <= @endDate';   request.input('endDate',   sql.Date,     filters.endDate); }
    if (filters.status)        { where += ' AND status = @status';               request.input('status',    sql.NVarChar, filters.status); }
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM [Transaction] ${where}`);
    return result.recordset[0].cnt;
  },

  /** Java: getTransactionById(int transactionId, int userId) */
  async getByIdAndUser(transactionId, userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('transactionId', sql.Int, transactionId)
      .input('userId',        sql.Int, userId)
      .query(`SELECT t.*, p.package_name FROM [Transaction] t
              LEFT JOIN [Package] p ON t.package_id = p.package_id
              WHERE t.transaction_id = @transactionId AND t.user_id = @userId`);
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: selectPaginated(int page, int pageSize, Date transactionDate, Double amount) */
  async selectPaginated(page = 1, pageSize = 10, { transactionDate, amount } = {}) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (transactionDate) { where += ' AND CAST(transaction_date AS DATE) = @txDate'; request.input('txDate', sql.Date,  transactionDate); }
    if (amount)          { where += ' AND amount = @amount';                         request.input('amount', sql.Float, amount); }
    request.input('offset', sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT * FROM [Transaction] ${where} ORDER BY transaction_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  /** Java: countTransactions(Date, Double) */
  async countFiltered({ transactionDate, amount } = {}) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (transactionDate) { where += ' AND CAST(transaction_date AS DATE) = @txDate'; request.input('txDate', sql.Date,  transactionDate); }
    if (amount)          { where += ' AND amount = @amount';                         request.input('amount', sql.Float, amount); }
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM [Transaction] ${where}`);
    return result.recordset[0].cnt;
  },

  /** Java: insertTransaction(Transaction transaction) */
  async insert(transaction) {
    const pool = await getPool();
    await pool.request()
      .input('userId',           sql.Int,      transaction.userId)
      .input('packageId',        sql.Int,      transaction.packageId)
      .input('studentPackageId', sql.Int,      transaction.studentPackageId || null)
      .input('menteeCount',      sql.Int,      transaction.menteeCount)
      .input('amount',           sql.Float,    transaction.amount)
      .input('status',           sql.NVarChar, transaction.status)
      .query(`INSERT INTO [Transaction]
              (user_id, package_id, student_package_id, mentee_count, amount, transaction_date, status)
              VALUES (@userId, @packageId, @studentPackageId, @menteeCount, @amount, GETDATE(), @status)`);
  },

  /**
   * Java: updateTransaction(Transaction transaction) — có transaction block phức tạp
   * Khi Failed → hoàn tiền ví; Khi Completed → trừ tiền ví
   */
  async updateTransaction(transaction) {
    const pool = await getPool();
    const dbTransaction = new sql.Transaction(pool);
    await dbTransaction.begin();
    try {
      const old = await this.selectById(transaction.transactionId);
      if (!old) throw new Error('Transaction not found');

      // Update status
      await dbTransaction.request()
        .input('status',        sql.NVarChar, transaction.status)
        .input('transactionId', sql.Int,      transaction.transactionId)
        .query('UPDATE [Transaction] SET status = @status WHERE transaction_id = @transactionId');

      // Refund khi Failed
      if (transaction.status === 'Failed' && old.status !== 'Failed') {
        await dbTransaction.request()
          .input('amount', sql.Float, transaction.amount)
          .input('userId', sql.Int,   transaction.userId)
          .query('UPDATE [Wallet] SET balance = balance + @amount, last_updated = GETDATE() WHERE parent_id = @userId');
        await dbTransaction.request()
          .input('userId',           sql.Int,   transaction.userId)
          .input('amount',           sql.Float, transaction.amount)
          .input('studentPackageId', sql.Int,   transaction.studentPackageId || null)
          .query(`INSERT INTO [WalletTransaction] (wallet_id, amount, transaction_type, transaction_date, student_package_id)
                  VALUES ((SELECT wallet_id FROM [Wallet] WHERE parent_id = @userId), @amount, 'Refund', GETDATE(), @studentPackageId)`);
      }

      // Trừ tiền khi Completed
      if (transaction.status === 'Completed' && old.status !== 'Completed') {
        const walletResult = await dbTransaction.request()
          .input('userId', sql.Int, transaction.userId)
          .query('SELECT balance FROM [Wallet] WHERE parent_id = @userId');
        if (!walletResult.recordset.length) throw new Error('Wallet not found');
        if (walletResult.recordset[0].balance < transaction.amount) throw new Error('Insufficient balance in wallet');
        await dbTransaction.request()
          .input('amount', sql.Float, transaction.amount)
          .input('userId', sql.Int,   transaction.userId)
          .query('UPDATE [Wallet] SET balance = balance - @amount, last_updated = GETDATE() WHERE parent_id = @userId');
        await dbTransaction.request()
          .input('userId',           sql.Int,   transaction.userId)
          .input('amount',           sql.Float, transaction.amount)
          .input('studentPackageId', sql.Int,   transaction.studentPackageId || null)
          .query(`INSERT INTO [WalletTransaction] (wallet_id, amount, transaction_type, transaction_date, student_package_id)
                  VALUES ((SELECT wallet_id FROM [Wallet] WHERE parent_id = @userId), @amount, 'Purchase', GETDATE(), @studentPackageId)`);
      }

      await dbTransaction.commit();
    } catch (err) {
      await dbTransaction.rollback();
      throw err;
    }
  },

  // === INCOME / ANALYTICS (Admin) ===

  /** Java: getTotalIncome() */
  async getTotalIncome() {
    const pool = await getPool();
    const result = await pool.request()
      .query("SELECT SUM(amount) AS total FROM [Transaction] WHERE status = 'Completed'");
    return result.recordset[0].total || 0;
  },

  /** Java: getMonthlyIncomeInYearAdm(int year) → array 12 tháng */
  async getMonthlyIncomeInYear(year) {
    const pool = await getPool();
    const monthlyIncome = [];
    for (let month = 1; month <= 12; month++) {
      const result = await pool.request()
        .input('year',  sql.Int, year)
        .input('month', sql.Int, month)
        .query("SELECT SUM(amount) AS total FROM [Transaction] WHERE status = 'Completed' AND YEAR(transaction_date) = @year AND MONTH(transaction_date) = @month");
      monthlyIncome.push(result.recordset[0].total || 0);
    }
    return monthlyIncome;
  },

  /** Java: getWeeklyIncomeInMonthAdm(int year, int month) */
  async getWeeklyIncomeInMonth(year, month) {
    const pool = await getPool();
    const result = await pool.request()
      .input('year',  sql.Int, year)
      .input('month', sql.Int, month)
      .query(`SELECT DATEPART(week, transaction_date) AS week_num, SUM(amount) AS total
              FROM [Transaction]
              WHERE status = 'Completed' AND YEAR(transaction_date) = @year AND MONTH(transaction_date) = @month
              GROUP BY DATEPART(week, transaction_date)
              ORDER BY week_num`);
    return result.recordset.map(r => ({ week: r.week_num, total: r.total || 0 }));
  },

  /** Java: getDailyIncomeInWeekAdm(int year, int week) */
  async getDailyIncomeInWeek(year, week) {
    const pool = await getPool();
    const result = await pool.request()
      .input('year', sql.Int, year)
      .input('week', sql.Int, week)
      .query(`SELECT DATEPART(weekday, transaction_date) AS day_num, SUM(amount) AS total
              FROM [Transaction]
              WHERE status = 'Completed' AND YEAR(transaction_date) = @year AND DATEPART(week, transaction_date) = @week
              GROUP BY DATEPART(weekday, transaction_date)
              ORDER BY day_num`);
    const dayNames = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
    const byDay = Object.fromEntries(result.recordset.map(r => [r.day_num, r.total || 0]));
    return dayNames.map((label, i) => ({ day: i + 1, label, total: byDay[i + 1] || 0 }));
  },
};

module.exports = transactionDao;
