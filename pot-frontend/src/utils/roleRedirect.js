/** Điều hướng sau đăng nhập / đăng ký theo role */
export function getHomePathForRole(role) {
  switch (role) {
    case 'Admin': return '/admin/grades';
    case 'Content Manager': return '/cm';
    case 'Content Approver': return '/approver';
    case 'Parent': return '/packages';
    case 'Mentor': return '/mentor';
    default: return '/dashboard';
  }
}
