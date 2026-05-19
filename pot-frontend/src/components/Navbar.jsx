/**
 * Navbar.jsx — Thanh điều hướng (responsive + mobile menu)
 */
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { getHomePathForRole } from '../utils/roleRedirect';
import { useState, useEffect } from 'react';
import api from '../api/axiosConfig';
import toast from 'react-hot-toast';
import './Navbar.css';

export default function Navbar() {
  const { user, logout, isAdmin, isParent, isContentManager, isContentApprover, isMentor } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [unread, setUnread] = useState(0);
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => {
    setMenuOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    if (!user) return;
    const fetch = () => api.get('/notifications/unread-count').then(r => setUnread(r.data.count || 0)).catch(() => {});
    fetch();
    const t = setInterval(fetch, 60000);
    return () => clearInterval(t);
  }, [user]);

  if (!user) return null;

  const handleLogout = async () => {
    await logout();
    toast.success('Đã đăng xuất');
    navigate('/login');
  };

  const isActive = (path) => (location.pathname.startsWith(path) ? 'nav-link active' : 'nav-link');

  const adminLinks = [
    { to: '/admin/grades', label: '🎓 Lớp' },
    { to: '/admin/subjects', label: '📖 Môn' },
    { to: '/admin/chapters', label: '📑 Chương' },
    { to: '/admin/lessons-mgmt', label: '📄 Bài học' },
    { to: '/admin/users', label: '👥 Users' },
    { to: '/admin/questions', label: '❓ Câu hỏi' },
    { to: '/admin/tests', label: '📝 Đề thi' },
    { to: '/admin/packages', label: '📦 Gói' },
    { to: '/admin/transactions', label: '💰 GD' },
    { to: '/admin/income', label: '📈 DT' },
    { to: '/admin/reports', label: '❗ BC' },
    { to: '/admin/mentor-assignments', label: '🧑‍🏫 Mentor' },
    { to: '/admin/wallet-topup', label: '💵 Nạp ví' },
    { to: '/admin/wallet-transactions', label: '📋 Ví GD' },
    { to: '/admin/cv', label: '📄 CV' },
  ];

  const studentLinks = [
    { to: '/dashboard', label: '🏠 Trang chủ' },
    { to: '/grades', label: '🎓 Lớp học' },
    { to: '/lessons', label: '📚 Bài học' },
    { to: '/tests', label: '📝 Đề thi' },
    { to: '/practice-history', label: '📜 Lịch sử' },
    { to: '/learning-stats', label: '📊 Thống kê' },
    { to: '/ai-chat', label: '🤖 AI' },
  ];

  const parentLinks = [
    { to: '/packages', label: '🏠 Trang chủ' },
    { to: '/packages', label: '📦 Gói học' },
    { to: '/wallet', label: '💳 Ví' },
    { to: '/link-student', label: '🔗 Học sinh' },
  ];

  const cmLinks = [
    { to: '/cm', label: '🏠 CM' },
    { to: '/cm/subjects', label: '📖 Môn' },
    { to: '/cm/chapters', label: '📑 Chương' },
    { to: '/cm/lessons', label: '📄 Bài học' },
    { to: '/cm/questions', label: '❓ Câu hỏi' },
    { to: '/cm/tests', label: '📝 Đề thi' },
    { to: '/cm/reports', label: '❗ BC' },
    { to: '/cm/ai-tools', label: '🤖 AI' },
  ];

  const approverLinks = [
    { to: '/approver', label: '🏠 Duyệt' },
    { to: '/approver/grades', label: '🎓 Lớp' },
    { to: '/approver/subjects', label: '📖 Môn' },
    { to: '/approver/lessons', label: '📄 Bài học' },
    { to: '/approver/tests', label: '📝 Đề thi' },
    { to: '/approver/reports', label: '❗ BC' },
  ];

  const mentorLinks = [
    { to: '/mentor', label: '🏠 Mentor' },
    { to: '/profile', label: '👤 Hồ sơ' },
    { to: '/notifications', label: '🔔 Thông báo' },
  ];

  const links = isAdmin ? adminLinks
    : isContentManager ? cmLinks
    : isContentApprover ? approverLinks
    : isParent ? parentLinks
    : isMentor ? mentorLinks
    : studentLinks;

  const homePath = user ? getHomePathForRole(user.role) : '/';

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <Link to={homePath} className="brand-link">🎓 POT</Link>
        <button
          type="button"
          className="navbar-toggle"
          aria-label="Mở menu"
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen(o => !o)}
        >
          {menuOpen ? '✕' : '☰'}
        </button>
      </div>

      <div className={`navbar-drawer ${menuOpen ? 'open' : ''}`}>
        <div className="navbar-links">
          {links.map(l => (
            <Link key={l.to} to={l.to} className={isActive(l.to)}>{l.label}</Link>
          ))}
        </div>

        <div className="navbar-user">
          <Link to="/notifications" className="notif-bell" title="Thông báo">
            🔔
            {unread > 0 && <span className="notif-badge">{unread > 9 ? '9+' : unread}</span>}
          </Link>
          <Link to="/profile" className="user-chip">
            <span className="user-avatar">{user.fullName?.charAt(0).toUpperCase()}</span>
            <span className="user-name">{user.fullName}</span>
            <span className="user-role">{user.role}</span>
          </Link>
          <button type="button" onClick={handleLogout} className="logout-btn">Đăng xuất</button>
        </div>
      </div>
    </nav>
  );
}
