const {
  ROLES,
  CONTENT_EDITOR_ROLES,
  CONTENT_REVIEWER_ROLES,
  CONTENT_STAFF_ROLES,
} = require('../constants/roles');
const { requireRole } = require('./roleCheck');
const { auth } = require('./auth');

const isAuth = [auth];
const isEditor = [auth, requireRole(...CONTENT_EDITOR_ROLES)];
const isReviewer = [auth, requireRole(...CONTENT_REVIEWER_ROLES)];
const isContentStaff = [auth, requireRole(...CONTENT_STAFF_ROLES)];
/** Admin + Content Approver — quản lý lớp (grade) */
const isStaffAdmin = [auth, requireRole(ROLES.ADMIN, ROLES.CONTENT_APPROVER)];
const isAdminOnly = [auth, requireRole(ROLES.ADMIN)];

module.exports = {
  ROLES,
  isAuth,
  isEditor,
  isReviewer,
  isContentStaff,
  isStaffAdmin,
  isAdminOnly,
};
