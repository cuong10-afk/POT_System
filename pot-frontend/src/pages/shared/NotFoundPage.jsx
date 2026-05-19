import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function NotFoundPage() {
  const { user } = useAuth();

  return (
    <div className="loading-screen" style={{ minHeight: 'calc(100vh - 60px)' }}>
      <div style={{ fontSize: '5rem', fontWeight: 800, color: 'var(--accent)', lineHeight: 1 }}>404</div>
      <h1 style={{ color: 'var(--text)', margin: '0.5rem 0' }}>Trang không tồn tại</h1>
      <p style={{ color: 'var(--text-dim)', marginBottom: '1.5rem' }}>Đường dẫn bạn truy cập không hợp lệ hoặc đã bị xóa.</p>
      <Link to={user ? '/dashboard' : '/'} className="btn btn-primary">Về trang chủ</Link>
    </div>
  );
}
