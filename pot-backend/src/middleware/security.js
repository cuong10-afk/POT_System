/**
 * security.js — Helmet, rate limit, production checks
 */
const helmet = require('helmet');
const rateLimit = require('express-rate-limit');

const isProd = process.env.NODE_ENV === 'production';

function assertProductionSecrets() {
  const secret = process.env.JWT_SECRET || '';
  if (!isProd) return;
  if (!secret || secret.length < 32 || secret.includes('change_this')) {
    throw new Error('JWT_SECRET phải được cấu hình (≥32 ký tự) trong production');
  }
}

function applySecurity(app) {
  assertProductionSecrets();

  app.disable('x-powered-by');

  app.use(helmet({
    crossOriginResourcePolicy: { policy: 'cross-origin' },
    contentSecurityPolicy: isProd ? undefined : false,
  }));

  const apiLimiter = rateLimit({
    windowMs: 15 * 60 * 1000,
    max: isProd ? 300 : 1000,
    standardHeaders: true,
    legacyHeaders: false,
    message: { success: false, message: 'Quá nhiều yêu cầu. Vui lòng thử lại sau.' },
  });

  const authLimiter = rateLimit({
    windowMs: 15 * 60 * 1000,
    max: isProd ? 30 : 200,
    standardHeaders: true,
    legacyHeaders: false,
    message: { success: false, message: 'Quá nhiều lần đăng nhập. Thử lại sau 15 phút.' },
  });

  app.use('/api/', apiLimiter);
  app.use('/api/auth/login', authLimiter);
  app.use('/api/auth/register', authLimiter);
  app.use('/api/auth/forgot-password', authLimiter);
}

module.exports = { applySecurity, assertProductionSecrets };
