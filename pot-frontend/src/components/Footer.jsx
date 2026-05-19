import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="app-footer">
      <span>© {new Date().getFullYear()} POT System — Nền tảng học tập trực tuyến</span>
      <span style={{ margin: '0 0.5rem' }}>·</span>
      <Link to="/">Trang chủ</Link>
      <Link to="/login">Đăng nhập</Link>
    </footer>
  );
}
