const nodemailer = require('nodemailer');

/** Gmail App Password: bỏ khoảng trắng nếu user dán dạng "xxxx xxxx xxxx xxxx" */
const normalizeAppPassword = (pass) => (pass || '').replace(/\s+/g, '');

const createTransport = () => {
  const user = process.env.EMAIL_USER?.trim();
  const pass = normalizeAppPassword(process.env.EMAIL_PASS);
  if (!user || !pass || user.includes('your_email') || pass.includes('your_app')) {
    return null;
  }

  return nodemailer.createTransport({
    host: process.env.SMTP_HOST || 'smtp.gmail.com',
    port: parseInt(process.env.SMTP_PORT || '587', 10),
    secure: process.env.SMTP_SECURE === 'true',
    auth: { user, pass },
  });
};

const buildHtml = (code, purpose) => {
  const title = purpose === 'register' ? 'Xác minh đăng ký POT System' : 'Đặt lại mật khẩu POT System';
  const desc = purpose === 'register'
    ? 'Bạn đang đăng ký tài khoản. Mã xác minh của bạn:'
    : 'Bạn yêu cầu đặt lại mật khẩu. Mã xác minh của bạn:';
  return `
    <div style="font-family:Arial,sans-serif;max-width:480px;margin:0 auto;padding:24px;background:#0f172a;color:#e2e8f0;border-radius:12px">
      <h2 style="color:#38bdf8;margin:0 0 12px">${title}</h2>
      <p style="color:#94a3b8;line-height:1.6">${desc}</p>
      <p style="font-size:32px;font-weight:800;letter-spacing:8px;color:#22c55e;text-align:center;margin:24px 0">${code}</p>
      <p style="color:#64748b;font-size:13px">Mã hết hạn sau <strong>5 phút</strong>. Không chia sẻ mã cho người khác.</p>
    </div>
  `;
};

const sendVerificationEmail = async (to, code, purpose = 'reset') => {
  const transport = createTransport();
  if (!transport) {
    console.warn('⚠️ EMAIL chưa cấu hình — mã OTP (dev only):', code);
    return { sent: false, devCode: code };
  }

  const subject =
    purpose === 'register'
      ? 'Mã xác minh đăng ký — POT System'
      : 'Mã đặt lại mật khẩu — POT System';

  const text =
    purpose === 'register'
      ? `Mã xác minh đăng ký POT System: ${code}\nMã hết hạn sau 5 phút.`
      : `Mã đặt lại mật khẩu POT System: ${code}\nMã hết hạn sau 5 phút.`;

  try {
    await transport.sendMail({
      from: process.env.EMAIL_FROM || process.env.EMAIL_USER,
      to: to.trim(),
      subject,
      text,
      html: buildHtml(code, purpose),
    });
    return { sent: true };
  } catch (err) {
    console.error('Gửi email thất bại:', err.message);
    return { sent: false, devCode: code, error: err.message };
  }
};

/** Kiểm tra kết nối SMTP (dùng script test:email) */
const verifySmtpConnection = async () => {
  const transport = createTransport();
  if (!transport) {
    return { ok: false, message: 'EMAIL_USER / EMAIL_PASS chưa cấu hình trong .env' };
  }
  await transport.verify();
  return { ok: true, message: 'Kết nối SMTP thành công' };
};

module.exports = { sendVerificationEmail, verifySmtpConnection, createTransport };
