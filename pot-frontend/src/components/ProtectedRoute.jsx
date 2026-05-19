/**
 * ProtectedRoute.jsx — Bảo vệ route theo role
 * Thay thế: AuthenticationFilter.java
 */
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from './ui/LoadingSpinner';

/**
 * @param {string[]} roles — Nếu trống: chỉ cần đăng nhập
 */
export default function ProtectedRoute({ children, roles = [] }) {
  const { user, loading } = useAuth();

  if (loading) return <LoadingSpinner />;

  if (!user) return <Navigate to="/login" replace />;

  if (roles.length > 0 && !roles.includes(user.role)) {
    if (user.role === 'Admin') return <Navigate to="/admin/grades" replace />;
    if (user.role === 'Content Manager') return <Navigate to="/cm" replace />;
    if (user.role === 'Content Approver') return <Navigate to="/approver" replace />;
    if (user.role === 'Parent') return <Navigate to="/packages" replace />;
    if (user.role === 'Mentor') return <Navigate to="/mentor" replace />;
    return <Navigate to="/dashboard" replace />;
  }

  return children;
}
