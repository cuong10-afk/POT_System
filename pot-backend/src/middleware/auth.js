/**
 * auth.js — JWT Authentication Middleware
 * Thay thế: AuthenticationFilter.java + HttpSession
 *
 * Java cũ:
 *   HttpSession session = request.getSession(false);
 *   User user = (User) session.getAttribute("user");
 *   if (user == null) response.sendRedirect("loginuserv.jsp");
 *
 * Node.js mới:
 *   Client gửi JWT token trong header: Authorization: Bearer <token>
 *   Middleware verify token → gán req.user cho các route tiếp theo
 */
const jwt = require('jsonwebtoken');
require('dotenv').config();

/**
 * Middleware xác thực JWT — bắt buộc đăng nhập
 * Dùng cho các route cần login (thay session.getAttribute("user") != null)
 */
const verifyToken = (req, res, next) => {
  const authHeader = req.headers['authorization'];
  const token = authHeader && authHeader.split(' ')[1]; // "Bearer <token>"

  if (!token) {
    return res.status(401).json({
      success: false,
      message: 'Bạn chưa đăng nhập. Vui lòng đăng nhập để tiếp tục.',
    });
  }

  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded; // { userId, username, role, email, ... }
    next();
  } catch (err) {
    if (err.name === 'TokenExpiredError') {
      return res.status(401).json({
        success: false,
        message: 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
      });
    }
    return res.status(403).json({
      success: false,
      message: 'Token không hợp lệ.',
    });
  }
};

/**
 * Middleware xác thực tuỳ chọn (optional)
 * Dùng cho các route public nhưng vẫn muốn biết user là ai nếu đã login
 * Ví dụ: trang index.jsp — hiển thị khác nhau cho logged/unlogged user
 */
const optionalAuth = (req, res, next) => {
  const authHeader = req.headers['authorization'];
  const token = authHeader && authHeader.split(' ')[1];

  if (!token) {
    req.user = null;
    return next();
  }

  try {
    req.user = jwt.verify(token, process.env.JWT_SECRET);
  } catch {
    req.user = null;
  }
  next();
};

/**
 * Helper: tạo JWT token khi user đăng nhập thành công
 * Thay thế: session.setAttribute("user", user)
 *
 * @param {Object} user - User object từ database
 * @returns {string} JWT token
 */
const generateToken = (user) => {
  return jwt.sign(
    {
      userId: user.user_id,
      username: user.username,
      email: user.email,
      role: user.role,
      fullName: user.full_name,
    },
    process.env.JWT_SECRET,
    { expiresIn: process.env.JWT_EXPIRES_IN || '7d' }
  );
};

module.exports = { verifyToken, auth: verifyToken, optionalAuth, generateToken };
