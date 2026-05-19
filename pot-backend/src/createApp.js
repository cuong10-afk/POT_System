/**
 * createApp.js — Factory Express app (dùng cho server + tests)
 */
const express = require('express');
const cors = require('cors');
const path = require('path');
const { ok, fail } = require('./utils/apiResponse');
const { applySecurity } = require('./middleware/security');

function createApp() {
  const app = express();

  applySecurity(app);

  const origins = [
    process.env.FRONTEND_URL || 'http://localhost:5173',
    'http://localhost:3000',
  ].filter(Boolean);

  app.use(cors({
    origin: origins,
    credentials: true,
    methods: ['GET', 'POST', 'PUT', 'PATCH', 'DELETE', 'OPTIONS'],
    allowedHeaders: ['Content-Type', 'Authorization'],
  }));

  app.use(express.json({ limit: '2mb' }));
  app.use(express.urlencoded({ extended: true, limit: '2mb' }));
  app.use('/uploads', express.static(path.join(__dirname, '..', 'uploads')));

  app.get('/api/health', (req, res) => {
    ok(res, {
      timestamp: new Date().toISOString(),
      environment: process.env.NODE_ENV || 'development',
      database: process.env.DB_NAME || 'OnlineLearningDB11',
    }, 'POT System API đang chạy');
  });

  app.use('/api/auth', require('./routes/auth.routes'));
  app.use('/api/grades', require('./routes/grade.routes'));
  app.use('/api/subjects', require('./routes/subject.routes'));
  app.use('/api/chapters', require('./routes/chapter.routes'));
  app.use('/api/lessons', require('./routes/lesson.routes'));
  app.use('/api/questions', require('./routes/question.routes'));
  app.use('/api/tests', require('./routes/test.routes'));
  app.use('/api/packages', require('./routes/package.routes'));
  app.use('/api/wallet', require('./routes/wallet.routes'));
  app.use('/api/transactions', require('./routes/transaction.routes'));
  app.use('/api/users', require('./routes/user.routes'));
  app.use('/api/notifications', require('./routes/notification.routes'));
  app.use('/api/ai', require('./routes/ai.routes'));
  app.use('/api/mentor', require('./routes/mentor.routes'));
  app.use('/api/cv', require('./routes/cv.routes'));

  app.use((req, res) => {
    fail(res, `Route không tồn tại: ${req.method} ${req.originalUrl}`, 404);
  });

  app.use((err, req, res, next) => {
    if (process.env.NODE_ENV !== 'production') {
      console.error('❌ Lỗi server:', err.message);
      console.error(err.stack);
    } else {
      console.error('❌ Lỗi server:', err.message);
    }

    if (err.name === 'ValidationError' || err.type === 'entity.parse.failed') {
      return res.status(400).json({ success: false, message: 'Dữ liệu không hợp lệ' });
    }
    if (err.name === 'JsonWebTokenError' || err.name === 'TokenExpiredError') {
      return res.status(401).json({ success: false, message: 'Token không hợp lệ hoặc đã hết hạn' });
    }
    if (err.status === 429) {
      return res.status(429).json({ success: false, message: err.message || 'Quá nhiều yêu cầu' });
    }

    const message = process.env.NODE_ENV === 'production'
      ? 'Lỗi server nội bộ.'
      : (err.message || 'Lỗi server nội bộ.');

    res.status(err.status || 500).json({ success: false, message });
  });

  return app;
}

module.exports = { createApp };
