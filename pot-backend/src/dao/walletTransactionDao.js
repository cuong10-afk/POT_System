/**
 * walletTransactionDao.js — Migrate từ WalletTransactionDAO.java (332 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  transactionId:   row.transaction_id,
  walletId:        row.wallet_id,
  amount:          row.amount,
  transactionType: row.transaction_type,
  createdAt:       row.transaction_date,
  status:          row.status,
  packageId:       row.package_id    || null,
  studentPackageId:row.student_package_id || null,
});

// Helper xây dynamic filter
const buildFilter = (request, { transactionId, startDate, endDate, status, transactionType }, prefix = '') => {
  let where = '';
  if (transactionId)   { where += ` AND ${prefix}transaction_id = @txId`;       request.input('txId',   sql.Int,      parseInt(transactionId)); }
  if (startDate)       { where += ` AND ${prefix}transaction_date >= @startDate`; request.input('startDate', sql.DateTime, new Date(startDate + ' 00:00:00')); }
  if (endDate)         { where += ` AND ${prefix}transaction_date <= @endDate`;   request.input('endDate',   sql.DateTime, new Date(endDate   + ' 23:59:59')); }
  if (status)          { where += ` AND ${prefix}status = @status`;               request.input('status',    sql.NVarChar, status); }
  if (transactionType) { where += ` AND ${prefix}transaction_type = @txType`;    request.input('txType',    sql.NVarChar, transactionType); }
  return where;
};

const walletTransactionDao = {

  /** Java: insertWalletTransaction(WalletTransaction wt) → trả về ID */
  async insert(wt) {
    const pool = await getPool();
    const result = await pool.request()
      .input('walletId',        sql.Int,      wt.walletId)
      .input('amount',          sql.Float,    wt.amount)
      .input('transactionType', sql.NVarChar, wt.transactionType)
      .input('createdAt',       sql.DateTime, wt.createdAt || new Date())
      .input('status',          sql.NVarChar, wt.status)
      .query(`INSERT INTO [WalletTransaction] (wallet_id, amount, transaction_type, transaction_date, status)
              OUTPUT INSERTED.transaction_id
              VALUES (@walletId, @amount, @transactionType, @createdAt, @status)`);
    return result.recordset[0]?.transaction_id || -1;
  },

  /** Java: getTransactionById(int transactionId) */
  async getById(transactionId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('transactionId', sql.Int, transactionId)
      .query('SELECT * FROM [WalletTransaction] WHERE transaction_id = @transactionId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: updateTransactionStatus(int transactionId, String newStatus) */
  async updateStatus(transactionId, newStatus) {
    const pool = await getPool();
    await pool.request()
      .input('status',        sql.NVarChar, newStatus)
      .input('transactionId', sql.Int,      transactionId)
      .query('UPDATE [WalletTransaction] SET status = @status WHERE transaction_id = @transactionId');
  },

  /**
   * Java: getTransactionsByUserId(int userId, ...) — có filter + phân trang
   * JOIN với Wallet và User
   */
  async getByUserId(userId, filters = {}, page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request().input('userId', sql.Int, userId);
    const filterWhere = buildFilter(request, filters, 'wt.');
    request.input('offset',   sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(`
      SELECT wt.*, w.wallet_id, w.parent_id, u.full_name
      FROM [WalletTransaction] wt
      JOIN [Wallet] w ON wt.wallet_id = w.wallet_id
      JOIN [User] u ON w.parent_id = u.user_id
      WHERE w.parent_id = @userId ${filterWhere}
      ORDER BY wt.transaction_date DESC OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`);
    return result.recordset.map(mapRow);
  },

  /** Java: countTransactions(int userId, ...) */
  async countByUserId(userId, filters = {}) {
    const pool = await getPool();
    const request = pool.request().input('userId', sql.Int, userId);
    const filterWhere = buildFilter(request, filters, 'wt.');
    const result = await request.query(`
      SELECT COUNT(*) AS cnt FROM [WalletTransaction] wt
      JOIN [Wallet] w ON wt.wallet_id = w.wallet_id
      JOIN [User] u ON w.parent_id = u.user_id
      WHERE w.parent_id = @userId ${filterWhere}`);
    return result.recordset[0].cnt;
  },

  /**
   * Java: getWalletTransactions(String transactionId, ...) — admin view tất cả
   */
  async getAll(filters = {}, page = 1, pageSize = 10) {
    const pool = await getPool();
    const request = pool.request();
    const filterWhere = buildFilter(request, filters);
    request.input('offset',   sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT * FROM [WalletTransaction] WHERE 1=1 ${filterWhere}
       ORDER BY transaction_date DESC OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  /** Java: countTransactions(String transactionId, ...) — admin count all */
  async countAll(filters = {}) {
    const pool = await getPool();
    const request = pool.request();
    const filterWhere = buildFilter(request, filters);
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM [WalletTransaction] WHERE 1=1 ${filterWhere}`);
    return result.recordset[0].cnt;
  },
};

module.exports = walletTransactionDao;
