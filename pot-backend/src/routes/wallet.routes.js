/**
 * wallet.routes.js — Ví phụ huynh + VNPay
 */
const express = require('express');
const router = express.Router();
const walletDao = require('../dao/walletDao');
const walletTransactionDao = require('../dao/walletTransactionDao');
const { createPaymentUrl, verifyReturnUrl, getClientIp } = require('../services/vnpayService');
const { auth } = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');
const { ROLES } = require('../constants/roles');
const { ok, fail } = require('../utils/apiResponse');

const isAuth = [auth];
const isAdmin = [auth, requireRole('Admin')];
const isParent = [auth, requireRole(ROLES.PARENT)];

// GET /api/wallet/my
router.get('/my', ...isAuth, async (req, res, next) => {
  try {
    const wallet = await walletDao.getByParentId(req.user.userId);
    if (!wallet) {
      await walletDao.createIfNotExists(req.user.userId, 0);
      const newWallet = await walletDao.getByParentId(req.user.userId);
      return ok(res, newWallet || { balance: 0 });
    }
    ok(res, wallet);
  } catch (err) { next(err); }
});

// GET /api/wallet/my/transactions — Parent lịch sử ví (TransactionHistoryServlet)
router.get('/my/transactions', ...isAuth, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10, status, transactionType, startDate, endDate } = req.query;
    const filters = { status, transactionType, startDate, endDate };
    const [data, total] = await Promise.all([
      walletTransactionDao.getByUserId(req.user.userId, filters, +page, +pageSize),
      walletTransactionDao.countByUserId(req.user.userId, filters),
    ]);
    ok(res, { data, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/wallet/admin/transactions — Admin (walletTransactionList.jsp)
router.get('/admin/transactions', ...isAdmin, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 15, status, transactionType, startDate, endDate, transactionId } = req.query;
    const filters = { status, transactionType, startDate, endDate, transactionId };
    const [data, total] = await Promise.all([
      walletTransactionDao.getAll(filters, +page, +pageSize),
      walletTransactionDao.countAll(filters),
    ]);
    ok(res, { data, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/wallet/balance
router.get('/balance', ...isAuth, async (req, res, next) => {
  try {
    const balance = await walletDao.getBalanceByUserId(req.user.userId);
    ok(res, { balance: balance === 'Not found' ? 0 : parseFloat(balance) });
  } catch (err) { next(err); }
});

// POST /api/wallet/topup — Admin nạp tay
router.post('/topup', ...isAdmin, async (req, res, next) => {
  try {
    const { userId, amount } = req.body;
    if (!userId || !amount || amount <= 0) return fail(res, 'Thông tin không hợp lệ', 400);
    await walletDao.createIfNotExists(+userId, 0);
    const wallet = await walletDao.getByParentId(+userId);
    if (!wallet) return fail(res, 'Không tìm thấy ví', 404);
    await walletDao.updateBalance(wallet.walletId, (wallet.balance || 0) + +amount);
    ok(res, null, 'Nạp tiền thành công');
  } catch (err) { next(err); }
});

// POST /api/wallet/vnpay/create — Tạo URL thanh toán VNPay
router.post('/vnpay/create', ...isParent, async (req, res, next) => {
  try {
    const amount = parseFloat(req.body.amount);
    if (!amount || amount < 10000) {
      return fail(res, 'Số tiền nạp tối thiểu 10,000đ', 400);
    }

    await walletDao.createIfNotExists(req.user.userId, 0);
    const wallet = await walletDao.getByParentId(req.user.userId);
    if (!wallet) return fail(res, 'Không tìm thấy ví', 404);

    const txnId = await walletTransactionDao.insert({
      walletId: wallet.walletId,
      amount,
      transactionType: 'TopUp',
      status: 'Pending',
      createdAt: new Date(),
    });

    if (txnId < 1) return fail(res, 'Không tạo được giao dịch', 500);

    const paymentUrl = createPaymentUrl({
      amount,
      txnRef: txnId,
      ipAddr: getClientIp(req),
      orderInfo: `Nap vi POT #${txnId}`,
      bankCode: req.body.bankCode,
      locale: req.body.locale || 'vn',
    });

    ok(res, { paymentUrl, walletTransactionId: txnId, amount });
  } catch (err) {
    if (err.message?.includes('VNPay')) return fail(res, err.message, 503);
    next(err);
  }
});

// GET /api/wallet/vnpay/return — Callback từ VNPay (không cần JWT)
router.get('/vnpay/return', async (req, res) => {
  const frontend = (process.env.FRONTEND_URL || 'http://localhost:5173').replace(/\/$/, '');
  const redirect = (params) => {
    const q = new URLSearchParams(params).toString();
    res.redirect(`${frontend}/wallet/payment-result?${q}`);
  };

  try {
    if (!verifyReturnUrl(req.query)) {
      return redirect({ success: '0', message: 'Chữ ký không hợp lệ' });
    }

    const txnRef = parseInt(req.query.vnp_TxnRef, 10);
    const txnStatus = req.query.vnp_TransactionStatus;
    const order = await walletTransactionDao.getById(txnRef);

    if (!order) {
      return redirect({ success: '0', message: 'Không tìm thấy giao dịch' });
    }

    if (order.status === 'Completed') {
      return redirect({ success: '1', amount: order.amount, message: 'Đã xử lý trước đó' });
    }

    if (txnStatus === '00') {
      const wallet = await walletDao.getById(order.walletId);
      if (!wallet) {
        await walletTransactionDao.updateStatus(txnRef, 'Failed');
        return redirect({ success: '0', message: 'Không tìm thấy ví' });
      }
      const newBalance = (wallet.balance || 0) + order.amount;
      await walletDao.updateBalance(wallet.walletId, newBalance);
      await walletTransactionDao.updateStatus(txnRef, 'Completed');
      return redirect({ success: '1', amount: order.amount, balance: newBalance });
    }

    await walletTransactionDao.updateStatus(txnRef, 'Failed');
    return redirect({ success: '0', message: 'Thanh toán thất bại hoặc đã hủy' });
  } catch (err) {
    console.error('VNPay return error:', err);
    return redirect({ success: '0', message: 'Lỗi xử lý thanh toán' });
  }
});

module.exports = router;
