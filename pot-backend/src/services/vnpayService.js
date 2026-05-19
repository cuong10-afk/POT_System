const crypto = require('crypto');
const querystring = require('querystring');

const sortObject = (obj) => {
  const sorted = {};
  Object.keys(obj).sort().forEach((k) => { sorted[k] = obj[k]; });
  return sorted;
};

const hmacSHA512 = (secret, data) =>
  crypto.createHmac('sha512', secret).update(data, 'utf8').digest('hex');

/**
 * Tạo URL thanh toán VNPay (sandbox/production qua .env).
 */
const createPaymentUrl = ({ amount, txnRef, ipAddr, orderInfo, bankCode, locale = 'vn' }) => {
  const tmnCode = process.env.VNPAY_TMN_CODE;
  const secret = process.env.VNPAY_HASH_SECRET;
  const payUrl = process.env.VNPAY_URL || 'https://sandbox.vnpayment.vn/paymentv2/vpcpay.html';
  const returnUrl = process.env.VNPAY_RETURN_URL;

  if (!tmnCode || !secret || !returnUrl) {
    throw new Error('VNPay chưa được cấu hình (VNPAY_TMN_CODE, VNPAY_HASH_SECRET, VNPAY_RETURN_URL)');
  }

  const now = new Date();
  const pad = (n) => String(n).padStart(2, '0');
  const createDate =
    `${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}` +
    `${pad(now.getHours())}${pad(now.getMinutes())}${pad(now.getSeconds())}`;

  const expire = new Date(now.getTime() + 15 * 60 * 1000);
  const expireDate =
    `${expire.getFullYear()}${pad(expire.getMonth() + 1)}${pad(expire.getDate())}` +
    `${pad(expire.getHours())}${pad(expire.getMinutes())}${pad(expire.getSeconds())}`;

  let vnpParams = {
    vnp_Version: '2.1.0',
    vnp_Command: 'pay',
    vnp_TmnCode: tmnCode,
    vnp_Amount: String(Math.round(amount * 100)),
    vnp_CurrCode: 'VND',
    vnp_TxnRef: String(txnRef),
    vnp_OrderInfo: orderInfo || `Nap vi POT ${txnRef}`,
    vnp_OrderType: 'other',
    vnp_Locale: locale,
    vnp_ReturnUrl: returnUrl,
    vnp_IpAddr: ipAddr || '127.0.0.1',
    vnp_CreateDate: createDate,
    vnp_ExpireDate: expireDate,
  };

  if (bankCode) vnpParams.vnp_BankCode = bankCode;

  vnpParams = sortObject(vnpParams);

  const signData = Object.keys(vnpParams)
    .map((k) => `${k}=${encodeURIComponent(vnpParams[k]).replace(/%20/g, '+')}`)
    .join('&');

  const secureHash = hmacSHA512(secret, signData);
  return `${payUrl}?${signData}&vnp_SecureHash=${secureHash}`;
};

/**
 * Xác minh chữ ký callback từ VNPay.
 */
const verifyReturnUrl = (query) => {
  const secret = process.env.VNPAY_HASH_SECRET;
  const secureHash = query.vnp_SecureHash;
  if (!secureHash || !secret) return false;

  const params = { ...query };
  delete params.vnp_SecureHash;
  delete params.vnp_SecureHashType;

  const sorted = sortObject(params);
  const signData = Object.keys(sorted)
    .filter((k) => sorted[k] != null && sorted[k] !== '')
    .map((k) => `${k}=${encodeURIComponent(String(sorted[k])).replace(/%20/g, '+')}`)
    .join('&');

  return hmacSHA512(secret, signData) === secureHash;
};

const getClientIp = (req) =>
  req.headers['x-forwarded-for']?.split(',')[0]?.trim() ||
  req.socket?.remoteAddress ||
  '127.0.0.1';

module.exports = { createPaymentUrl, verifyReturnUrl, getClientIp };
