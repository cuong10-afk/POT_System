/**
 * package.routes.js — Thay thế PackageServlet + StudentPackageServlet
 */
const express       = require('express');
const router        = express.Router();
const packageDao    = require('../dao/packageDao');
const studentPackageDao = require('../dao/studentPackageDao');
const { purchasePackage, PurchaseError } = require('../services/packagePurchaseService');
const { auth }      = require('../middleware/auth');
const { requireRole } = require('../middleware/roleCheck');
const { ROLES } = require('../constants/roles');
const { ok, created, fail } = require('../utils/apiResponse');

const isAuth  = [auth];
const isAdmin = [auth, requireRole('Admin')];
const isParent = [auth, requireRole(ROLES.PARENT)];

// GET /api/packages — public
router.get('/', async (req, res, next) => {
  try {
    const packages = await packageDao.selectAll();
    res.json({ data: packages });
  } catch (err) { next(err); }
});

// GET /api/packages/admin — Admin danh sách có phân trang
router.get('/admin/list', ...isAdmin, async (req, res, next) => {
  try {
    const { page = 1, pageSize = 10, searchId, searchDuration, searchPrice, searchStatus } = req.query;
    const filters = {};
    if (searchId) filters.searchId = +searchId;
    if (searchDuration) filters.searchDuration = +searchDuration;
    if (searchPrice) filters.searchPrice = +searchPrice;
    if (searchStatus) filters.searchStatus = searchStatus;
    const [data, total] = await Promise.all([
      packageDao.selectPaginated(+page, +pageSize, filters),
      packageDao.getTotal(filters),
    ]);
    res.json({ data, total, page: +page, pageSize: +pageSize });
  } catch (err) { next(err); }
});

// GET /api/packages/active
router.get('/active', async (req, res, next) => {
  try {
    const packages = await packageDao.getActive();
    res.json({ data: packages });
  } catch (err) { next(err); }
});

// POST /api/packages/purchase — Mua gói (trừ ví ngay, tạo StudentPackage)
router.post('/purchase', ...isParent, async (req, res, next) => {
  try {
    const { packageId, studentId, gradeId } = req.body;
    if (!packageId || !studentId || !gradeId) {
      return fail(res, 'Thiếu packageId, studentId hoặc gradeId', 400);
    }
    const result = await purchasePackage({
      parentId: req.user.userId,
      studentId: parseInt(studentId, 10),
      packageId: parseInt(packageId, 10),
      gradeId: parseInt(gradeId, 10),
    });
    return created(res, result, `Mua gói "${result.packageName}" thành công`);
  } catch (err) {
    if (err instanceof PurchaseError) {
      return fail(res, err.message, err.status);
    }
    next(err);
  }
});

// GET /api/packages/my-grades — Học sinh (đặt trước /:id)
router.get('/my-grades', auth, async (req, res, next) => {
  try {
    if (req.user.role !== ROLES.STUDENT) {
      return fail(res, 'Chỉ dành cho học sinh', 403);
    }
    const gradeIds = await studentPackageDao.getAccessibleGradeIds(req.user.userId);
    ok(res, gradeIds);
  } catch (err) { next(err); }
});

// GET /api/packages/student/:studentId/subjects
router.get('/student/:studentId/subjects', ...isAuth, async (req, res, next) => {
  try {
    const sid = parseInt(req.params.studentId, 10);
    const { gradeId } = req.query;
    if (!gradeId) return res.status(400).json({ message: 'Thiếu gradeId' });
    if (req.user.role === 'Student' && req.user.userId !== sid) {
      return fail(res, 'Không có quyền', 403);
    }
    if (req.user.role === 'Parent') {
      const userDao = require('../dao/userDao');
      const linked = await userDao.getLinkedStudents(req.user.userId);
      if (!linked.some(s => s.userId === sid)) {
        return fail(res, 'Học sinh không thuộc tài khoản phụ huynh', 403);
      }
    }
    const subjectIds = await studentPackageDao.getAccessibleSubjectIds(sid, +gradeId);
    res.json({ data: subjectIds });
  } catch (err) { next(err); }
});

router.get('/student/:studentId/grades', ...isAuth, async (req, res, next) => {
  try {
    const sid = parseInt(req.params.studentId, 10);
    if (req.user.role === 'Student' && req.user.userId !== sid) {
      return fail(res, 'Không có quyền', 403);
    }
    if (req.user.role === 'Parent') {
      const userDao = require('../dao/userDao');
      const linked = await userDao.getLinkedStudents(req.user.userId);
      if (!linked.some(s => s.userId === sid)) {
        return fail(res, 'Học sinh không thuộc tài khoản phụ huynh', 403);
      }
    }
    const gradeIds = await studentPackageDao.getAccessibleGradeIds(sid);
    ok(res, gradeIds);
  } catch (err) { next(err); }
});

router.get('/student/:studentId', ...isAuth, async (req, res, next) => {
  try {
    const sid = parseInt(req.params.studentId, 10);
    if (req.user.role === 'Student' && req.user.userId !== sid) {
      return fail(res, 'Không có quyền', 403);
    }
    if (req.user.role === 'Parent') {
      const userDao = require('../dao/userDao');
      const linked = await userDao.getLinkedStudents(req.user.userId);
      if (!linked.some(s => s.userId === sid)) {
        return fail(res, 'Học sinh không thuộc tài khoản phụ huynh', 403);
      }
    }
    const pkgs = await studentPackageDao.getByStudentId(sid);
    res.json({ data: pkgs });
  } catch (err) { next(err); }
});

// GET /api/packages/:id
router.get('/:id', async (req, res, next) => {
  try {
    const pkg = await packageDao.getById(parseInt(req.params.id));
    if (!pkg) return res.status(404).json({ message: 'Không tìm thấy gói' });
    res.json(pkg);
  } catch (err) { next(err); }
});

// POST /api/packages — Admin
router.post('/', ...isAdmin, async (req, res, next) => {
  try {
    const { packageName, price, duration, description, status = 'Active' } = req.body;
    if (!packageName || price == null || !duration)
      return res.status(400).json({ message: 'Thiếu thông tin bắt buộc' });
    await packageDao.insert({ packageName, price: +price, duration: +duration, description, status });
    res.status(201).json({ message: 'Thêm gói thành công' });
  } catch (err) { next(err); }
});

// PUT /api/packages/:id — Admin
router.put('/:id', ...isAdmin, async (req, res, next) => {
  try {
    const { packageName, price, duration, description, status } = req.body;
    await packageDao.update({ packageId: parseInt(req.params.id), packageName, price: +price, duration: +duration, description, status });
    res.json({ message: 'Cập nhật gói thành công' });
  } catch (err) { next(err); }
});

module.exports = router;
