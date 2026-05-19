/**
 * auth.routes.js — Đăng nhập, đăng ký, quên mật khẩu
 */
const express = require('express');
const router = express.Router();
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const userDao = require('../dao/userDao');
const walletDao = require('../dao/walletDao');
const { auth } = require('../middleware/auth');
const { sendVerificationEmail } = require('../services/emailService');
const { setCode, verifyCode } = require('../utils/verificationStore');
const { ok, fail, created } = require('../utils/apiResponse');
const {
  handleValidation,
  loginRules,
  registerRules,
  forgotPasswordRules,
} = require('../middleware/validate');

const getJwtSecret = () => {
  if (process.env.JWT_SECRET) return process.env.JWT_SECRET;
  if (process.env.NODE_ENV === 'production') {
    throw new Error('JWT_SECRET is required in production');
  }
  return 'dev_only_secret_minimum_32_characters_long';
};

const JWT_EXPIRES = process.env.JWT_EXPIRES_IN || process.env.JWT_EXPIRES || '7d';

const makeToken = (user) =>
  jwt.sign(
    { userId: user.userId, email: user.email, role: user.role, username: user.username },
    getJwtSecret(),
    { expiresIn: JWT_EXPIRES }
  );

const toPublicUser = (user) => ({
  userId: user.userId,
  fullName: user.fullName,
  email: user.email,
  username: user.username,
  role: user.role,
  phone: user.phone,
  image: user.image,
  status: user.status,
});

const findUserByLogin = async (login) => {
  const id = login.trim().toLowerCase();
  let user = await userDao.getUserByEmail(id);
  if (!user) user = await userDao.getUserByUsername(login.trim());
  return user;
};

const isActive = (status) => status && String(status).toLowerCase() === 'active';

// POST /api/auth/login — email hoặc username
router.post('/login', loginRules, handleValidation, async (req, res, next) => {
  try {
    const { email, username, password } = req.body;
    const login = email || username;
    if (!login || !password) return fail(res, 'Vui lòng nhập tài khoản và mật khẩu', 400);

    const user = await findUserByLogin(login);
    if (!user) return fail(res, 'Tài khoản hoặc mật khẩu không đúng', 401);
    if (!isActive(user.status)) return fail(res, 'Tài khoản đã bị vô hiệu hóa', 403);

    const match = await bcrypt.compare(password, user.password);
    if (!match) return fail(res, 'Tài khoản hoặc mật khẩu không đúng', 401);

    if (user.role === 'Parent') {
      await walletDao.createIfNotExists(user.userId, 0);
    }

    ok(res, { token: makeToken(user), user: toPublicUser(user) }, 'Đăng nhập thành công');
  } catch (err) { next(err); }
});

// POST /api/auth/send-verification — SendVerificationCodeServlet (register | reset)
router.post('/send-verification', async (req, res, next) => {
  try {
    const { email, purpose = 'register' } = req.body;
    if (!email?.trim()) return fail(res, 'Thiếu email', 400);

    const emailNorm = email.trim().toLowerCase();
    if (purpose === 'register' && (await userDao.emailExists(emailNorm))) {
      return fail(res, 'Email đã được sử dụng', 409);
    }
    if (purpose === 'reset') {
      const user = await userDao.getUserByEmail(emailNorm);
      if (!user) {
        return ok(res, null, 'Nếu email tồn tại, mã xác minh đã được gửi');
      }
    }

    const code = String(Math.floor(100000 + Math.random() * 900000));
    setCode(emailNorm, code, purpose);
    const result = await sendVerificationEmail(emailNorm, code, purpose);

    if (!result.sent) {
      const payload = { message: result.error || 'Không gửi được email. Kiểm tra cấu hình SMTP.' };
      if (process.env.NODE_ENV !== 'production' && result.devCode) {
        payload.devCode = result.devCode;
      }
      return fail(res, payload.message, 503, payload);
    }
    ok(res, { message: 'Mã xác minh đã được gửi tới email (hết hạn sau 5 phút)' });
  } catch (err) { next(err); }
});

// POST /api/auth/register
router.post('/register', registerRules, handleValidation, async (req, res, next) => {
  try {
    const { fullName, email, password, phone, role = 'Student', username, verificationCode } = req.body;

    const emailNorm = email.trim().toLowerCase();
    if (!verificationCode) {
      return fail(res, 'Vui lòng nhập mã xác minh email', 400);
    }
    if (!verifyCode(emailNorm, verificationCode, 'register')) {
      return fail(res, 'Mã xác minh không đúng hoặc đã hết hạn', 400);
    }
    if (await userDao.getUserByEmail(emailNorm)) return fail(res, 'Email đã được sử dụng', 409);

    const uname = (username || emailNorm.split('@')[0]).trim().toLowerCase();
    if (await userDao.usernameExists(uname)) return fail(res, 'Username đã tồn tại', 409);

    const hashed = await bcrypt.hash(password, 12);
    await userDao.insertUser({
      username: uname,
      fullName: fullName.trim(),
      email: emailNorm,
      password: hashed,
      phone: phone || null,
      role,
      status: 'active',
    });

    const newUser = await userDao.getUserByEmail(emailNorm);
    if (role === 'Parent') await walletDao.createIfNotExists(newUser.userId, 0);

    created(res, { token: makeToken(newUser), user: toPublicUser(newUser) }, 'Đăng ký thành công');
  } catch (err) { next(err); }
});

router.post('/logout', auth, (req, res) => {
  ok(res, null, 'Đăng xuất thành công');
});

router.get('/me', auth, async (req, res, next) => {
  try {
    const user = await userDao.getUserById(req.user.userId);
    if (!user) return fail(res, 'Không tìm thấy người dùng', 404);
    const { password: _, ...safeUser } = user;
    ok(res, safeUser);
  } catch (err) { next(err); }
});

router.post('/change-password', auth, async (req, res, next) => {
  try {
    const { oldPassword, newPassword } = req.body;
    if (!oldPassword || !newPassword) return fail(res, 'Thiếu thông tin', 400);

    const user = await userDao.getUserById(req.user.userId);
    const match = await bcrypt.compare(oldPassword, user.password);
    if (!match) return fail(res, 'Mật khẩu cũ không đúng', 401);

    await userDao.updatePassword(user.email, await bcrypt.hash(newPassword, 12));
    ok(res, null, 'Đổi mật khẩu thành công');
  } catch (err) { next(err); }
});

// POST /api/auth/forgot-password — gửi mã OTP
router.post('/forgot-password', forgotPasswordRules, handleValidation, async (req, res, next) => {
  try {
    const { email } = req.body;

    const user = await userDao.getUserByEmail(email.trim().toLowerCase());
    if (!user) {
      return ok(res, null, 'Nếu email tồn tại, mã xác minh đã được gửi');
    }

    const code = String(Math.floor(100000 + Math.random() * 900000));
    setCode(user.email, code, 'reset');
    const result = await sendVerificationEmail(user.email, code, 'reset');

    if (!result.sent) {
      const payload = { message: result.error || 'Không gửi được email' };
      if (process.env.NODE_ENV !== 'production' && result.devCode) {
        payload.devCode = result.devCode;
      }
      return fail(res, payload.message, 503, payload);
    }
    ok(res, { message: 'Mã xác minh đã được gửi tới email (hết hạn sau 5 phút)' });
  } catch (err) { next(err); }
});

// POST /api/auth/reset-password
router.post('/reset-password', async (req, res, next) => {
  try {
    const { email, code, newPassword } = req.body;
    if (!email || !code || !newPassword) return fail(res, 'Thiếu thông tin', 400);
    if (newPassword.length < 6) return fail(res, 'Mật khẩu mới tối thiểu 6 ký tự', 400);

    const emailNorm = email.trim().toLowerCase();
    if (!verifyCode(emailNorm, code, 'reset')) {
      return fail(res, 'Mã xác minh không đúng hoặc đã hết hạn', 400);
    }

    const user = await userDao.getUserByEmail(emailNorm);
    if (!user) return fail(res, 'Không tìm thấy tài khoản', 404);

    await userDao.updatePassword(emailNorm, await bcrypt.hash(newPassword, 12));
    ok(res, null, 'Đặt lại mật khẩu thành công');
  } catch (err) { next(err); }
});

// GET /api/auth/check-email?email= — AJAX kiểm tra email (CheckEmailServlet)
router.get('/check-email', async (req, res, next) => {
  try {
    const email = (req.query.email || '').trim().toLowerCase();
    if (!email) return fail(res, 'Thiếu email', 400);
    const exists = await userDao.emailExists(email);
    ok(res, { available: !exists });
  } catch (err) { next(err); }
});

module.exports = router;
