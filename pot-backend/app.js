/**
 * app.js — Entry point: khởi động server
 */
require('dotenv').config();
const { getPool } = require('./src/config/db');
const { createApp } = require('./src/createApp');

const PORT = process.env.PORT || 5000;
const app = createApp();

const startServer = async () => {
  try {
    await getPool();
    app.listen(PORT, () => {
      console.log('');
      console.log('🟢 ==========================================');
      console.log(`🚀 POT System Backend đang chạy`);
      console.log(`📡 Port    : http://localhost:${PORT}`);
      console.log(`🔗 API     : http://localhost:${PORT}/api`);
      console.log(`🌿 Env     : ${process.env.NODE_ENV || 'development'}`);
      console.log('🟢 ==========================================');
      console.log('');
    });
  } catch (err) {
    console.error('❌ Không thể khởi động server:', err.message);
    process.exit(1);
  }
};

if (require.main === module) {
  startServer();
}

module.exports = app;
