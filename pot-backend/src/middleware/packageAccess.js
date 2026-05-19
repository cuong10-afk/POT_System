/**
 * Kiểm tra học sinh có quyền truy cập grade/subject theo StudentPackage.
 * Admin / Content Manager / Approver bỏ qua.
 */
const studentPackageDao = require('../dao/studentPackageDao');
const { ROLES } = require('../constants/roles');

const skipRoles = new Set([
  ROLES.ADMIN,
  ROLES.CONTENT_MANAGER,
  ROLES.CONTENT_APPROVER,
  ROLES.PARENT,
]);

const requireStudentPackageAccess = async (req, res, next) => {
  try {
    if (!req.user) return res.status(401).json({ success: false, message: 'Bạn chưa đăng nhập' });
    if (skipRoles.has(req.user.role)) return next();

    if (req.user.role !== ROLES.STUDENT) return next();

    const gradeId = parseInt(req.query.gradeId || req.body?.gradeId, 10);
    const subjectId = parseInt(req.query.subjectId || req.body?.subjectId, 10);

    if (!gradeId && !subjectId) return next();

    const studentId = req.user.userId;

    if (gradeId) {
      const grades = await studentPackageDao.getAccessibleGradeIds(studentId);
      if (!grades.includes(gradeId)) {
        return res.status(403).json({
          success: false,
          message: 'Bạn chưa mua gói học cho lớp này. Vui lòng nhờ phụ huynh đăng ký gói.',
        });
      }
    }

    if (subjectId && gradeId) {
      const subjects = await studentPackageDao.getAccessibleSubjectIds(studentId, gradeId);
      if (!subjects.includes(subjectId)) {
        return res.status(403).json({
          success: false,
          message: 'Bạn chưa có quyền truy cập môn học này.',
        });
      }
    }

    next();
  } catch (err) {
    next(err);
  }
};

module.exports = { requireStudentPackageAccess };
