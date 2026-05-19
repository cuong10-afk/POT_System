/**
 * Kiểm tra biến môi trường bắt buộc — chạy: npm run verify:env
 */
require('dotenv').config({ path: require('path').join(__dirname, '..', '.env') });

const REQUIRED = [
  'DB_SERVER',
  'DB_NAME',
  'DB_USER',
  'DB_PASSWORD',
  'JWT_SECRET',
];

const RECOMMENDED = [
  'FRONTEND_URL',
  'GEMINI_API_KEY',
  'EMAIL_USER',
  'EMAIL_PASS',
];

let failed = false;

console.log('🔍 Kiểm tra file .env...\n');

for (const key of REQUIRED) {
  const val = process.env[key];
  if (!val || val.includes('your_') || val.includes('change_this')) {
    console.log(`❌ ${key} — thiếu hoặc chưa cấu hình`);
    failed = true;
  } else {
    console.log(`✅ ${key}`);
  }
}

console.log('\nKhuyến nghị (có thể bổ sung sau):');
for (const key of RECOMMENDED) {
  const val = process.env[key];
  const bad = !val || val.includes('your_') || val.includes('your_app');
  console.log(val && !bad ? `✅ ${key}` : `⚠️  ${key} — chưa có hoặc placeholder`);
}

if (process.env.EMAIL_USER && !process.env.EMAIL_USER.includes('your_')) {
  console.log('\n📧 Email OTP: chạy `npm run test:email` để gửi thử.');
}

if (process.env.JWT_SECRET && process.env.JWT_SECRET.length < 32) {
  console.log('\n⚠️  JWT_SECRET nên dài ít nhất 32 ký tự trong production');
}

if (failed) {
  console.log('\n❌ Sao chép .env.example → .env và điền giá trị thật.');
  process.exit(1);
}

console.log('\n✅ Các biến bắt buộc đã có.');
process.exit(0);
