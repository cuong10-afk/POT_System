import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './landing.css';

const FEATURES = [
  { icon: '📚', title: 'Học bài', desc: 'Video, tài liệu và quiz theo chương trình' },
  { icon: '📝', title: 'Làm đề', desc: 'Đề thi môn học, luyện tập và thống kê điểm' },
  { icon: '🤖', title: 'AI hỗ trợ', desc: 'Chat AI và câu hỏi cá nhân hóa' },
  { icon: '👨‍👩‍👧', title: 'Phụ huynh', desc: 'Mua gói học, ví điện tử VNPay' },
];

export default function LandingPage() {
  const { user } = useAuth();

  return (
    <div className="landing">
      <div className="landing-inner">
        <div className="landing-hero-icon">🎓</div>
        <h1 className="landing-title">POT System</h1>
        <p className="landing-desc">
          Nền tảng học tập trực tuyến thông minh — bài học, đề thi, AI tutor và quản lý gói học cho học sinh & phụ huynh.
        </p>
        <div className="landing-cta">
          {user ? (
            <Link to="/dashboard" className="btn btn-primary">Vào hệ thống</Link>
          ) : (
            <>
              <Link to="/login" className="btn btn-primary">Đăng nhập</Link>
              <Link to="/register" className="btn btn-secondary">Đăng ký</Link>
            </>
          )}
        </div>
        <div className="landing-features">
          {FEATURES.map(f => (
            <article key={f.title} className="landing-feature">
              <div className="landing-feature-icon">{f.icon}</div>
              <h3>{f.title}</h3>
              <p>{f.desc}</p>
            </article>
          ))}
        </div>
      </div>
    </div>
  );
}
