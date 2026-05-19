/**
 * Lưu mã OTP tạm thời (thay HttpSession Java).
 * TTL mặc định 5 phút.
 */
const store = new Map();
const TTL_MS = 5 * 60 * 1000;

const setCode = (email, code, purpose = 'reset') => {
  const key = `${purpose}:${email.toLowerCase().trim()}`;
  store.set(key, { code, expiresAt: Date.now() + TTL_MS });
};

const verifyCode = (email, code, purpose = 'reset') => {
  const key = `${purpose}:${email.toLowerCase().trim()}`;
  const entry = store.get(key);
  if (!entry) return false;
  if (Date.now() > entry.expiresAt) {
    store.delete(key);
    return false;
  }
  if (entry.code !== String(code).trim()) return false;
  store.delete(key);
  return true;
};

module.exports = { setCode, verifyCode };
