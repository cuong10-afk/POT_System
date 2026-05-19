const { body, validationResult } = require('express-validator');
const { fail } = require('../utils/apiResponse');

const handleValidation = (req, res, next) => {
  const errors = validationResult(req);
  if (!errors.isEmpty()) {
    const first = errors.array()[0];
    return fail(res, first.msg || 'Dữ liệu không hợp lệ', 400);
  }
  next();
};

const loginRules = [
  body('password').trim().notEmpty().withMessage('Mật khẩu không được để trống'),
  body().custom((_, { req }) => {
    if (!req.body.email && !req.body.username) {
      throw new Error('Vui lòng nhập email hoặc username');
    }
    return true;
  }),
];

const registerRules = [
  body('fullName').trim().isLength({ min: 2, max: 100 }).withMessage('Họ tên không hợp lệ'),
  body('email').trim().isEmail().withMessage('Email không hợp lệ').normalizeEmail(),
  body('password').isLength({ min: 6, max: 128 }).withMessage('Mật khẩu tối thiểu 6 ký tự'),
  body('role').optional().isIn(['Student', 'Parent']).withMessage('Role đăng ký không hợp lệ'),
];

const forgotPasswordRules = [
  body('email').trim().isEmail().withMessage('Email không hợp lệ').normalizeEmail(),
];

module.exports = {
  handleValidation,
  loginRules,
  registerRules,
  forgotPasswordRules,
};
