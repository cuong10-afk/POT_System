/**
 * Role constants — khớp với cột [User].role trong SQL Server (POT gốc).
 */
const ROLES = Object.freeze({
  ADMIN: 'Admin',
  CONTENT_MANAGER: 'Content Manager',
  CONTENT_APPROVER: 'Content Approver',
  STUDENT: 'Student',
  PARENT: 'Parent',
  MENTOR: 'Mentor',
});

/** Role được phép đăng nhập portal người dùng (không gồm Admin). */
const USER_PORTAL_ROLES = [
  ROLES.STUDENT,
  ROLES.PARENT,
  ROLES.CONTENT_MANAGER,
];

/** Role được phép đăng nhập portal quản trị / duyệt nội dung. */
const ADMIN_PORTAL_ROLES = [
  ROLES.ADMIN,
  ROLES.CONTENT_APPROVER,
];

/** Role được CRUD nội dung học (chapter, lesson, question, test). */
const CONTENT_EDITOR_ROLES = [
  ROLES.ADMIN,
  ROLES.CONTENT_MANAGER,
];

/** Role được duyệt nội dung. */
const CONTENT_REVIEWER_ROLES = [
  ROLES.ADMIN,
  ROLES.CONTENT_APPROVER,
];

/** Admin + CM + Approver — quản lý môn học, sửa bài khi duyệt. */
const CONTENT_STAFF_ROLES = [
  ROLES.ADMIN,
  ROLES.CONTENT_MANAGER,
  ROLES.CONTENT_APPROVER,
];

module.exports = {
  ROLES,
  USER_PORTAL_ROLES,
  ADMIN_PORTAL_ROLES,
  CONTENT_EDITOR_ROLES,
  CONTENT_REVIEWER_ROLES,
  CONTENT_STAFF_ROLES,
};
