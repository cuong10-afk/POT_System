/**
 * walletDao.js — Migrate từ WalletDAO.java (105 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  walletId:    row.wallet_id,
  parentId:    row.parent_id,
  balance:     row.balance,
  lastUpdated: row.last_updated,
});

const walletDao = {

  /** Java: getWalletByParentId(int parentId) */
  async getByParentId(parentId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('parentId', sql.Int, parentId)
      .query('SELECT * FROM [Wallet] WHERE parent_id = @parentId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: getWalletById(int walletId) */
  async getById(walletId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('walletId', sql.Int, walletId)
      .query('SELECT * FROM [Wallet] WHERE wallet_id = @walletId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: updateWalletBalance(int walletId, double newBalance) */
  async updateBalance(walletId, newBalance) {
    const pool = await getPool();
    await pool.request()
      .input('balance',  sql.Float, newBalance)
      .input('walletId', sql.Int,   walletId)
      .query('UPDATE [Wallet] SET balance = @balance, last_updated = GETDATE() WHERE wallet_id = @walletId');
  },

  /**
   * Java: updateWalletBalanceByParentId(int parentId, double newBalance)
   * Nếu ví chưa tồn tại → tạo mới
   */
  async updateBalanceByParentId(parentId, newBalance) {
    const existing = await this.getByParentId(parentId);
    if (existing) {
      await this.updateBalance(existing.walletId, newBalance);
    } else {
      const pool = await getPool();
      await pool.request()
        .input('parentId', sql.Int,   parentId)
        .input('balance',  sql.Float, newBalance)
        .query('INSERT INTO [Wallet] (parent_id, balance, last_updated) VALUES (@parentId, @balance, GETDATE())');
    }
  },

  /** Java: getBalanceByUserId(int userId) → trả string format "%.2f" */
  async getBalanceByUserId(userId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('userId', sql.Int, userId)
      .query('SELECT balance FROM [Wallet] WHERE parent_id = @userId');
    if (result.recordset.length > 0) {
      return result.recordset[0].balance.toFixed(2);
    }
    return 'Not found';
  },

  /**
   * Java: createWalletByUserId(int userId, double balance)
   * Chỉ tạo nếu chưa có
   */
  async createIfNotExists(userId, balance = 0) {
    const existing = await this.getByParentId(userId);
    if (!existing) {
      const pool = await getPool();
      await pool.request()
        .input('parentId', sql.Int,   userId)
        .input('balance',  sql.Float, balance)
        .query('INSERT INTO [Wallet] (parent_id, balance, last_updated) VALUES (@parentId, @balance, GETDATE())');
    }
  },
};

module.exports = walletDao;
