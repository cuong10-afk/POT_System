/**
 * Kiểm tra cấu hình bảo mật — npm run security:check
 */
require('dotenv').config({ path: require('path').join(__dirname, '..', '.env') });

const isProd = process.env.NODE_ENV === 'production';
let failed = false;

const fail = (msg) => { console.log(`❌ ${msg}`); failed = true; };
const warn = (msg) => console.log(`⚠️  ${msg}`);
const pass = (msg) => console.log(`✅ ${msg}`);

console.log('🔒 POT Security Check\n');

const secret = process.env.JWT_SECRET || '';
if (!secret) fail('JWT_SECRET — thiếu');
else if (secret.length < 32) warn('JWT_SECRET — nên ≥ 32 ký tự');
else if (secret.includes('change_this') || secret === 'pot_secret') fail('JWT_SECRET — dùng giá trị mặc định không an toàn');
else pass('JWT_SECRET');

if (isProd) {
  if (!process.env.FRONTEND_URL) warn('FRONTEND_URL — nên cấu hình CORS chặt trong production');
  if (process.env.DB_PASSWORD === 'your_password_here') fail('DB_PASSWORD — chưa đổi');
  pass('NODE_ENV=production');
} else {
  console.log('ℹ️  NODE_ENV không phải production — một số kiểm tra được nới lỏng');
}

if (process.env.VNPAY_HASH_SECRET?.includes('your_')) {
  warn('VNPAY_HASH_SECRET — placeholder (OK cho dev)');
}

console.log('');
if (failed) {
  console.log('❌ Security check FAILED');
  process.exit(1);
}
console.log('✅ Security check passed (xem cảnh báo ⚠️ nếu có)');
process.exit(0);
