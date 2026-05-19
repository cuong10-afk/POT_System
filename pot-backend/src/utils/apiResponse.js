/**
 * Chuẩn hóa JSON response cho toàn API.
 * Dùng dần trong routes mới; routes cũ giữ format tương thích khi cần.
 */
const ok = (res, data = null, message = null, status = 200) => {
  const body = { success: true };
  if (message) body.message = message;
  if (data !== null && data !== undefined) body.data = data;
  return res.status(status).json(body);
};

const created = (res, data = null, message = 'Created') =>
  ok(res, data, message, 201);

const fail = (res, message, status = 400, errors = null) => {
  const body = { success: false, message };
  if (errors) body.errors = errors;
  return res.status(status).json(body);
};

const notFound = (res, message = 'Không tìm thấy') => fail(res, message, 404);

const unauthorized = (res, message = 'Bạn chưa đăng nhập') => fail(res, message, 401);

const forbidden = (res, message = 'Không có quyền truy cập') => fail(res, message, 403);

const serverError = (res, message = 'Lỗi server nội bộ') => fail(res, message, 500);

module.exports = {
  ok,
  created,
  fail,
  notFound,
  unauthorized,
  forbidden,
  serverError,
};
