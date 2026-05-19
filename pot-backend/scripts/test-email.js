/**
 * Kiểm tra gửi email OTP — chạy: npm run test:email [email_nhận]
 * Ví dụ: npm run test:email banhlo263@gmail.com
 */
require('dotenv').config({ path: require('path').join(__dirname, '..', '.env') });

const { verifySmtpConnection, sendVerificationEmail } = require('../src/services/emailService');

async function main() {
  const to = process.argv[2] || process.env.EMAIL_USER;

  console.log('📧 Kiểm tra cấu hình email...\n');
  console.log(`   SMTP: ${process.env.SMTP_HOST || 'smtp.gmail.com'}:${process.env.SMTP_PORT || 587}`);
  console.log(`   From: ${process.env.EMAIL_USER}`);
  console.log(`   To:   ${to}\n`);

  try {
    const check = await verifySmtpConnection();
    if (!check.ok) {
      console.error('❌', check.message);
      process.exit(1);
    }
    console.log('✅', check.message);

    const code = String(Math.floor(100000 + Math.random() * 900000));
    const result = await sendVerificationEmail(to, code, 'register');

    if (result.sent) {
      console.log(`✅ Đã gửi email OTP thử nghiệm tới ${to}`);
      console.log('   (Kiểm tra hộp thư đến / spam)');
    } else {
      console.error('❌ Gửi thất bại:', result.error || 'unknown');
      if (result.devCode) console.log('   Mã dev:', result.devCode);
      process.exit(1);
    }
  } catch (err) {
    console.error('❌ Lỗi:', err.message);
    if (err.message?.includes('Invalid login')) {
      console.log('\n💡 Gmail: bật 2-Step Verification và tạo App Password mới tại');
      console.log('   https://myaccount.google.com/apppasswords');
    }
    process.exit(1);
  }
}

main();
