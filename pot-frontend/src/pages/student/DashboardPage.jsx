/**
 * DashboardPage.jsx — Trang chủ học sinh
 * Thay thế: index.jsp + LearningStatsServlet
 */
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axiosConfig';

export default function DashboardPage() {
  const { user } = useAuth();
  const [stats,   setStats]   = useState(null);
  const [lessons, setLessons] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.allSettled([
      api.get('/tests/my-history?page=1&pageSize=5').then(r => setStats(r.data)),
      api.get('/lessons?page=1&pageSize=6&status=Active').then(r => setLessons(r.data.data || [])),
    ]).finally(() => setLoading(false));
  }, []);

  const totalAttempts = stats?.total || 0;
  const recentAttempts = stats?.data || [];
  const avgScore = recentAttempts.length > 0
    ? (recentAttempts.reduce((a, s) => a + (s.totalScore || 0), 0) / recentAttempts.length).toFixed(1)
    : 0;
  const completed = recentAttempts.filter(s => s.status === 'Completed').length;

  const hour = new Date().getHours();
  const greeting = hour < 12 ? 'Chào buổi sáng' : hour < 18 ? 'Chào buổi chiều' : 'Chào buổi tối';

  return (
    <div style={{ padding: '2rem', maxWidth: 1100, margin: '0 auto' }}>
      {/* Welcome Banner */}
      <div style={{ background: 'linear-gradient(135deg,rgba(14,165,233,0.2),rgba(99,102,241,0.2))', border: '1px solid rgba(99,102,241,0.3)', borderRadius: '1.2rem', padding: '2rem', marginBottom: '2rem', position: 'relative', overflow: 'hidden' }}>
        <div style={{ position: 'absolute', top: '-20px', right: '-20px', fontSize: '8rem', opacity: 0.07 }}>🎓</div>
        <h1 style={{ color: '#e2e8f0', fontSize: '1.6rem', fontWeight: 800, margin: 0 }}>
          {greeting}, <span style={{ color: '#38bdf8' }}>{user?.fullName}!</span> 👋
        </h1>
        <p style={{ color: '#94a3b8', marginTop: '0.5rem', marginBottom: '1.2rem' }}>Hôm nay bạn sẽ học gì?</p>
        <div style={{ display: 'flex', gap: '0.8rem', flexWrap: 'wrap' }}>
          <Link to="/lessons" style={{ padding: '0.6rem 1.4rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', borderRadius: '0.6rem', color: 'white', textDecoration: 'none', fontWeight: 600, fontSize: '0.9rem' }}>
            📚 Học bài ngay
          </Link>
          <Link to="/tests" style={{ padding: '0.6rem 1.4rem', background: 'rgba(255,255,255,0.1)', border: '1px solid rgba(255,255,255,0.2)', borderRadius: '0.6rem', color: '#e2e8f0', textDecoration: 'none', fontWeight: 600, fontSize: '0.9rem' }}>
            📝 Làm đề thi
          </Link>
          <Link to="/ai-chat" style={{ padding: '0.6rem 1.4rem', background: 'rgba(255,255,255,0.1)', border: '1px solid rgba(255,255,255,0.2)', borderRadius: '0.6rem', color: '#e2e8f0', textDecoration: 'none', fontWeight: 600, fontSize: '0.9rem' }}>
            🤖 Hỏi AI
          </Link>
        </div>
      </div>

      {/* Stats Row */}
      {!loading && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(180px,1fr))', gap: '1rem', marginBottom: '2rem' }}>
          {[
            { icon: '📝', label: 'Bài đã làm', value: totalAttempts, color: '#38bdf8' },
            { icon: '✅', label: 'Hoàn thành',  value: completed,     color: '#22c55e' },
            { icon: '⭐', label: 'Điểm TB',     value: avgScore,      color: '#f59e0b' },
          ].map(c => (
            <div key={c.label} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', padding: '1.2rem', textAlign: 'center' }}>
              <div style={{ fontSize: '1.6rem' }}>{c.icon}</div>
              <div style={{ fontSize: '1.8rem', fontWeight: 800, color: c.color, lineHeight: 1.2 }}>{c.value}</div>
              <div style={{ fontSize: '0.78rem', color: '#64748b', marginTop: '0.2rem' }}>{c.label}</div>
            </div>
          ))}
          <Link to="/learning-stats" style={{ background: 'rgba(99,102,241,0.1)', border: '1px solid rgba(99,102,241,0.2)', borderRadius: '1rem', padding: '1.2rem', textAlign: 'center', textDecoration: 'none', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: '0.3rem' }}>
            <div style={{ fontSize: '1.6rem' }}>📊</div>
            <div style={{ fontSize: '0.85rem', fontWeight: 600, color: '#a5b4fc' }}>Xem chi tiết</div>
          </Link>
        </div>
      )}

      {/* Recent Lessons */}
      <div style={{ marginBottom: '2rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
          <h2 style={{ color: '#e2e8f0', fontSize: '1.1rem', fontWeight: 700 }}>📚 Bài học gần đây</h2>
          <Link to="/lessons" style={{ color: '#38bdf8', fontSize: '0.85rem', textDecoration: 'none' }}>Xem tất cả →</Link>
        </div>
        {loading ? <p style={{ color: '#475569' }}>Đang tải...</p> : (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(280px,1fr))', gap: '1rem' }}>
            {lessons.slice(0, 6).map(l => (
              <Link key={l.lessonId} to={`/lessons/${l.lessonId}`} style={{ textDecoration: 'none' }}>
                <div style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '0.8rem', padding: '1.2rem', transition: 'border-color 0.15s, background 0.15s', cursor: 'pointer' }}
                  onMouseEnter={e => { e.currentTarget.style.borderColor = 'rgba(56,189,248,0.4)'; e.currentTarget.style.background = 'rgba(56,189,248,0.07)'; }}
                  onMouseLeave={e => { e.currentTarget.style.borderColor = 'rgba(255,255,255,0.08)'; e.currentTarget.style.background = 'rgba(255,255,255,0.05)'; }}>
                  <div style={{ fontSize: '1.5rem', marginBottom: '0.5rem' }}>📖</div>
                  <h3 style={{ color: '#e2e8f0', fontSize: '0.9rem', fontWeight: 600, margin: '0 0 0.3rem' }}>{l.lessonName}</h3>
                  <p style={{ color: '#64748b', fontSize: '0.78rem', margin: 0 }}>{l.contentText?.substring(0, 60) || 'Nhấn để xem nội dung'}...</p>
                </div>
              </Link>
            ))}
          </div>
        )}
      </div>

      {/* Recent History */}
      {recentAttempts.length > 0 && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h2 style={{ color: '#e2e8f0', fontSize: '1.1rem', fontWeight: 700 }}>📜 Bài thi gần đây</h2>
            <Link to="/learning-stats" style={{ color: '#38bdf8', fontSize: '0.85rem', textDecoration: 'none' }}>Xem tất cả →</Link>
          </div>
          <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', overflow: 'hidden' }}>
            {recentAttempts.slice(0, 5).map((s, i) => (
              <div key={s.attemptId} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.9rem 1.2rem', borderBottom: i < 4 ? '1px solid rgba(255,255,255,0.05)' : 'none' }}>
                <div>
                  <p style={{ color: '#e2e8f0', margin: 0, fontSize: '0.875rem', fontWeight: 500 }}>{s.testName || `Bài thi #${s.testId}`}</p>
                  <p style={{ color: '#64748b', margin: '0.2rem 0 0', fontSize: '0.75rem' }}>{s.endTime ? new Date(s.endTime).toLocaleDateString('vi-VN') : 'Đang làm'}</p>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.8rem' }}>
                  {s.status === 'Completed' && (
                    <span style={{ fontWeight: 800, fontSize: '1.1rem', color: (s.totalScore || 0) >= 7 ? '#22c55e' : '#ef4444' }}>
                      {s.totalScore}đ
                    </span>
                  )}
                  {s.status === 'Completed' ? (
                    <Link to={`/tests/result/${s.attemptId}`} style={{ padding: '0.25rem 0.6rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', textDecoration: 'none', fontSize: '0.78rem' }}>Xem →</Link>
                  ) : (
                    <Link to={`/tests/${s.testId}/take`} style={{ padding: '0.25rem 0.6rem', background: 'rgba(250,204,21,0.15)', border: '1px solid rgba(250,204,21,0.3)', borderRadius: '0.3rem', color: '#facc15', textDecoration: 'none', fontSize: '0.78rem' }}>Tiếp tục</Link>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

