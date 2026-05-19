/**
 * Kiểm tra kết nối SQL Server — chạy: npm run check:db
 */
require("dotenv").config({
  path: require("path").join(__dirname, "..", ".env"),
});
const { getPool, sql } = require("../src/config/db");

async function main() {
  console.log("🔍 Đang kiểm tra kết nối database...");
  console.log(`   Server : ${process.env.DB_SERVER || "localhost"}`);
  console.log(`   DB     : ${process.env.DB_NAME || "OnlineLearningDB11"}`);

  try {
    const pool = await getPool();
    const result = await pool.request().query(`
      SELECT DB_NAME() AS dbName,
             (SELECT COUNT(*) FROM [User]) AS userCount,
             (SELECT COUNT(*) FROM Grade) AS gradeCount
    `);
    const row = result.recordset[0];
    console.log("✅ Kết nối thành công!");
    console.log(`   Database hiện tại: ${row.dbName}`);
    console.log(`   Số user         : ${row.userCount}`);
    console.log(`   Số grade        : ${row.gradeCount}`);
    process.exit(0);
  } catch (err) {
    console.error("❌ Không kết nối được database:", err.message);
    console.error("\nGợi ý:");
    console.error("  1. SQL Server đang chạy");
    console.error("  2. Copy .env.example → .env và sửa DB_USER / DB_PASSWORD");
    console.error(
      "  3. Database OnlineLearningDB11 đã được restore (xem docs/database/README.md)",
    );
    process.exit(1);
  }
}

main();
