import { Link, useLocation } from 'react-router-dom';
import './Navbar.css';

export default function PublicNavbar() {
  const location = useLocation();
  const isAuth = ['/login', '/register', '/forgot-password', '/reset-password'].includes(location.pathname);

  return (
    <nav className="navbar navbar-public">
      <div className="navbar-brand">
        <Link to="/" className="brand-link">🎓 POT System</Link>
      </div>
      <div className="navbar-links navbar-links-public">
        {!isAuth && (
          <>
            <Link to="/login" className="nav-link">Đăng nhập</Link>
            <Link to="/register" className="btn btn-primary" style={{ padding: '0.4rem 1rem', fontSize: '0.85rem' }}>Đăng ký</Link>
          </>
        )}
        {isAuth && <Link to="/" className="nav-link">← Trang chủ</Link>}
      </div>
    </nav>
  );
}
