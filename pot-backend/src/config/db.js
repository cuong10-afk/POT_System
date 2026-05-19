/**
 * db.js — Kết nối SQL Server
 * Thay thế: DBContext.java
 * 
 * Java cũ:
 *   Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
 *   DriverManager.getConnection("jdbc:sqlserver://localhost:1433;databaseName=OnlineLearningDB11", "sa", "12345678");
 * 
 * Node.js mới: dùng thư viện 'mssql' với connection pool (hiệu quả hơn)
 */
const sql = require('mssql');
require('dotenv').config();

const dbConfig = {
  server: process.env.DB_SERVER || 'localhost',
  port: parseInt(process.env.DB_PORT) || 1433,
  database: process.env.DB_NAME || 'OnlineLearningDB11',
  user: process.env.DB_USER || 'sa',
  password: process.env.DB_PASSWORD || '12345678',
  options: {
    encrypt: process.env.DB_ENCRYPT === 'true',
    trustServerCertificate: process.env.DB_ENCRYPT !== 'true',
    enableArithAbort: true,
  },
  pool: {
    max: 10,   // Tối đa 10 kết nối đồng thời
    min: 0,
    idleTimeoutMillis: 30000,
  },
};

// Connection Pool — dùng lại thay vì mở/đóng mỗi request
// Tương đương với việc Java mở/đóng Connection trong mỗi DAO method
let poolPromise;

const getPool = () => {
  if (!poolPromise) {
    poolPromise = new sql.ConnectionPool(dbConfig)
      .connect()
      .then((pool) => {
        console.log('✅ Kết nối SQL Server thành công:', process.env.DB_NAME);
        return pool;
      })
      .catch((err) => {
        poolPromise = null;
        console.error('❌ Lỗi kết nối SQL Server:', err.message);
        throw err;
      });
  }
  return poolPromise;
};

module.exports = { sql, getPool };
