/**
 * packageDao.js — Migrate từ PackageDAO.java (224 dòng)
 */
const { sql, getPool } = require('../config/db');

const mapRow = (row) => ({
  packageId:   row.package_id,
  packageName: row.package_name,
  price:       row.price,
  duration:    row.duration,
  status:      row.status ? row.status.trim().toLowerCase() : null,
  imageUrl:    row.image_Url,
});

const packageDao = {

  /** Java: selectAll() / getAllPackages() */
  async selectAll() {
    const pool = await getPool();
    const result = await pool.request().query('SELECT * FROM [dbo].[Package]');
    return result.recordset.map(mapRow);
  },

  /** Java: getPackageById(int packageId) */
  async getById(packageId) {
    const pool = await getPool();
    const result = await pool.request()
      .input('packageId', sql.Int, packageId)
      .query('SELECT * FROM [dbo].[Package] WHERE package_id = @packageId');
    return result.recordset.length > 0 ? mapRow(result.recordset[0]) : null;
  },

  /** Java: getActivePackages() */
  async getActive() {
    const pool = await getPool();
    const result = await pool.request()
      .query("SELECT * FROM [dbo].[Package] WHERE status = 'Active'");
    return result.recordset.map(mapRow);
  },

  /**
   * Java: selectPaginated(int page, int pageSize, Integer searchId,
   *        Integer searchDuration, Double searchPrice, String searchStatus)
   */
  async selectPaginated(page = 1, pageSize = 10, { searchId, searchDuration, searchPrice, searchStatus } = {}) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (searchId)       { where += ' AND package_id = @searchId';       request.input('searchId',       sql.Int,     searchId); }
    if (searchDuration) { where += ' AND duration = @searchDuration';   request.input('searchDuration', sql.Int,     searchDuration); }
    if (searchPrice)    { where += ' AND price = @searchPrice';         request.input('searchPrice',    sql.Float,   searchPrice); }
    if (searchStatus)   { where += ' AND status = @searchStatus';       request.input('searchStatus',   sql.NVarChar, searchStatus.toLowerCase()); }
    request.input('offset',   sql.Int, (page - 1) * pageSize);
    request.input('pageSize', sql.Int, pageSize);
    const result = await request.query(
      `SELECT * FROM [dbo].[Package] ${where} ORDER BY package_id OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY`
    );
    return result.recordset.map(mapRow);
  },

  /** Java: getTotalPackages(...) */
  async getTotal({ searchId, searchDuration, searchPrice, searchStatus } = {}) {
    const pool = await getPool();
    const request = pool.request();
    let where = 'WHERE 1=1';
    if (searchId)       { where += ' AND package_id = @searchId';       request.input('searchId',       sql.Int,     searchId); }
    if (searchDuration) { where += ' AND duration = @searchDuration';   request.input('searchDuration', sql.Int,     searchDuration); }
    if (searchPrice)    { where += ' AND price = @searchPrice';         request.input('searchPrice',    sql.Float,   searchPrice); }
    if (searchStatus)   { where += ' AND status = @searchStatus';       request.input('searchStatus',   sql.NVarChar, searchStatus.toLowerCase()); }
    const result = await request.query(`SELECT COUNT(*) AS cnt FROM [dbo].[Package] ${where}`);
    return result.recordset[0].cnt;
  },

  /** Java: insertPackage(Package pkg) */
  async insert(pkg) {
    const pool = await getPool();
    await pool.request()
      .input('packageName', sql.NVarChar, pkg.packageName)
      .input('price',       sql.Float,    pkg.price)
      .input('duration',    sql.Int,      pkg.duration)
      .input('status',      sql.NVarChar, pkg.status)
      .input('imageUrl',    sql.NVarChar, pkg.imageUrl || null)
      .query('INSERT INTO [dbo].[Package] (package_name, price, duration, status, image_Url) VALUES (@packageName, @price, @duration, @status, @imageUrl)');
  },

  /** Java: updatePackage(Package pkg) */
  async update(pkg) {
    const pool = await getPool();
    await pool.request()
      .input('packageName', sql.NVarChar, pkg.packageName)
      .input('price',       sql.Float,    pkg.price)
      .input('duration',    sql.Int,      pkg.duration)
      .input('status',      sql.NVarChar, pkg.status)
      .input('imageUrl',    sql.NVarChar, pkg.imageUrl || null)
      .input('packageId',   sql.Int,      pkg.packageId)
      .query('UPDATE [dbo].[Package] SET package_name=@packageName, price=@price, duration=@duration, status=@status, image_Url=@imageUrl WHERE package_id=@packageId');
  },
};

module.exports = packageDao;
