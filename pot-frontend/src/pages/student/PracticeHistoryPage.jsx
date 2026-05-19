import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';

export default function PracticeHistoryPage() {
  const [stats, setStats] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/tests/my-history').then(r => setStats(r.data.data || [])).finally(() => setLoading(false));
  }, []);

  if (loading) return <div style={{ padding: '2rem', color: '#94a3b8' }}>Đang tải lịch sử...</div>;

  return (
    <div style={{ padding: '2rem', maxWidth: 900, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', marginBottom: '1.5rem' }}>📜 Lịch sử làm bài</h1>
      {stats.length === 0 && <p style={{ color: '#64748b' }}>Bạn chưa làm bài kiểm tra nào.</p>}
      {stats.map(a => (
        <div key={a.attemptId} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '0.8rem', padding: '1.2rem 1.5rem', marginBottom: '0.8rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <p style={{ fontWeight: 600, color: '#e2e8f0' }}>{a.test?.testName || `Bài thi #${a.testId}`}</p>
            <p style={{ fontSize: '0.8rem', color: '#64748b' }}>
              {a.endTime ? new Date(a.endTime).toLocaleDateString('vi-VN') : '—'} | Điểm: {a.totalScore}
            </p>
          </div>
          <Link to={`/tests/result/${a.attemptId}`}
            style={{ padding: '0.4rem 1rem', background: 'rgba(56,189,248,0.2)', borderRadius: '0.4rem', color: '#38bdf8', textDecoration: 'none', fontSize: '0.85rem' }}>
            Xem kết quả
          </Link>
        </div>
      ))}
    </div>
  );
}

