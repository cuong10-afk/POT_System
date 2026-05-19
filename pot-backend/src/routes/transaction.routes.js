/**
 * transaction.routes.js — Thay thế TransactionServlet
 */
const express        = require('express');
const router         = express.Router();
const transactionDao = require('../dao/transactionDao');
const { auth }       = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');

const isAuth  = [auth];
const isAdmin = [auth, requireRole('Admin')];

const MONTH_LABELS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

// GET /api/transactions/income — Admin thống kê doanh thu (IncomeManagementAdmServlet)
router.get('/income', ...isAdmin, async (req, res, next) => {
  try {
    const now = new Date();
    const filterType = req.query.filterType || 'year';
    const year = parseInt(req.query.year, 10) || now.getFullYear();
    const month = parseInt(req.query.month, 10) || now.getMonth() + 1;
    const week = parseInt(req.query.week, 10) || getWeekNumber(now);

    const totalIncome = await transactionDao.getTotalIncome();
    let labels = [];
    let data = [];

    if (filterType === 'month') {
      const weekly = await transactionDao.getWeeklyIncomeInMonth(year, month);
      labels = weekly.map(w => `Tuần ${w.week}`);
      data = weekly.map(w => w.total);
    } else if (filterType === 'week') {
      const daily = await transactionDao.getDailyIncomeInWeek(year, week);
      labels = daily.map(d => d.label);
      data = daily.map(d => d.total);
    } else {
      data = await transactionDao.getMonthlyIncomeInYear(year);
      labels = MONTH_LABELS;
    }

    res.json({ totalIncome, labels, data, filterType, year, month, week });
  } catch (err) { next(err); }
});

function getWeekNumber(d) {
  const date = new Date(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()));
  const dayNum = date.getUTCDay() || 7;
  date.setUTCDate(date.getUTCDate() + 4 - dayNum);
  const yearStart = new Date(Date.UTC(date.getUTCFullYear(), 0, 1));
  return Math.ceil((((date - yearStart) / 86400000) + 1) / 7);
}

// GET /api/transactions/my — lịch sử giao dịch của user
router.get('/my', ...isAuth, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10 } = req.query;
    const [data, total] = await Promise.all([
      transactionDao.getByUserId(req.user.userId, {}, +page, +pageSize),
      transactionDao.countByUserId(req.user.userId),
    ]);
    res.json({ data, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/transactions — Admin
router.get('/', ...isAdmin, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10 } = req.query;
    const [data, total] = await Promise.all([
      transactionDao.selectPaginated(+page, +pageSize),
      transactionDao.countFiltered(),
    ]);
    res.json({ data, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/transactions/:id
router.get('/:id', ...isAuth, async (req, res, next) => {
  try {
    const txn = await transactionDao.selectById(parseInt(req.params.id));
    if (!txn) return res.status(404).json({ message: 'Không tìm thấy giao dịch' });
    if (req.user.role !== 'Admin' && txn.userId !== req.user.userId) {
      return res.status(403).json({ success: false, message: 'Không có quyền xem giao dịch này' });
    }
    res.json(txn);
  } catch (err) { next(err); }
});

// POST /api/transactions — Tạo giao dịch
router.post('/', ...isAuth, async (req, res, next) => {
  try {
    const { packageId, amount, paymentMethod = 'Wallet' } = req.body;
    if (!packageId || !amount)
      return res.status(400).json({ message: 'Thiếu thông tin giao dịch' });
    await transactionDao.insert({
      userId:       req.user.userId,
      packageId:    +packageId,
      amount:       +amount,
      paymentMethod,
      status:       'Pending',
    });
    res.status(201).json({ message: 'Tạo giao dịch thành công' });
  } catch (err) { next(err); }
});

// PATCH /api/transactions/:id/approve
router.patch('/:id/approve', ...isAdmin, async (req, res, next) => {
  try {
    const txn = await transactionDao.selectById(parseInt(req.params.id));
    if (!txn) return res.status(404).json({ message: 'Không tìm thấy giao dịch' });
    await transactionDao.updateTransaction({ ...txn, status: 'Approved' });
    res.json({ message: 'Duyệt giao dịch thành công' });
  } catch (err) { next(err); }
});

// PUT /api/transactions/:id — Admin sửa giao dịch (EditTransactionServlet)
router.put('/:id', ...isAdmin, async (req, res, next) => {
  try {
    const id = parseInt(req.params.id, 10);
    const txn = await transactionDao.selectById(id);
    if (!txn) return res.status(404).json({ message: 'Không tìm thấy giao dịch' });
    const { status, amount, paymentMethod } = req.body;
    await transactionDao.updateTransaction({
      ...txn,
      status: status ?? txn.status,
      amount: amount != null ? +amount : txn.amount,
      paymentMethod: paymentMethod ?? txn.paymentMethod,
    });
    res.json({ message: 'Cập nhật giao dịch thành công' });
  } catch (err) { next(err); }
});

// PATCH /api/transactions/:id/reject
router.patch('/:id/reject', ...isAdmin, async (req, res, next) => {
  try {
    const txn = await transactionDao.selectById(parseInt(req.params.id));
    if (!txn) return res.status(404).json({ message: 'Không tìm thấy giao dịch' });
    await transactionDao.updateTransaction({ ...txn, status: 'Rejected' });
    res.json({ message: 'Từ chối giao dịch thành công' });
  } catch (err) { next(err); }
});

module.exports = router;
