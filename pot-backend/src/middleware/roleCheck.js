/**
 * roleCheck.js — Role-Based Access Control Middleware
 * Thay thế: logic kiểm tra role trong từng Servlet
 *
 * Java cũ (trong mỗi Servlet):
 *   User user = (User) session.getAttribute("user");
 *   if (!"Admin".equalsIgnoreCase(user.getRole())) {
 *     response.sendRedirect("index.jsp");
 *     return;
 *   }
 *
 * Node.js mới: dùng middleware dùng chung cho mọi route
 *   router.post('/addGrade', verifyToken, roleCheck(['Admin']), handler)
 */

/**
 * Các role trong hệ thống POT (giữ nguyên từ Java):
 * - 'Admin'
 * - 'Content Manager'
 * - 'Content Approver'  (tên trong DB là 'Approver' hay 'Content Approver' — kiểm tra lại)
 * - 'Student'
 * - 'Parent'
 */
const { ROLES } = require('../constants/roles');

/**
 * Middleware kiểm tra role
 * @param {string[]} allowedRoles - Mảng các role được phép truy cập
 *
 * Ví dụ sử dụng:
 *   router.get('/gradeList', verifyToken, roleCheck(['Admin']), gradeController.list)
 *   router.get('/lessonList', verifyToken, roleCheck(['Student', 'Content Manager']), lessonController.list)
 */
const roleCheck = (allowedRoles) => {
  return (req, res, next) => {
    if (!req.user) {
      return res.status(401).json({
        success: false,
        message: 'Bạn chưa đăng nhập.',
      });
    }

    const userRole = req.user.role;
    if (!allowedRoles.includes(userRole)) {
      return res.status(403).json({
        success: false,
        message: `Bạn không có quyền truy cập tính năng này. Yêu cầu role: ${allowedRoles.join(', ')}`,
      });
    }

    next();
  };
};

/**
 * Middleware: chỉ chặn Admin không cho vào user portal
 * Tương đương LoginUserServlet.java:
 *   if ("Admin".equalsIgnoreCase(role)) { redirect to loginAdmin }
 */
const blockAdmin = (req, res, next) => {
  if (req.user && req.user.role === ROLES.ADMIN) {
    return res.status(403).json({
      success: false,
      message: 'Admin không thể truy cập khu vực này.',
    });
  }
  next();
};

module.exports = { roleCheck, requireRole: roleCheck, blockAdmin, ROLES };
