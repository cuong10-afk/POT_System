/**
 * LearningStatsPage — LearningStatsServlet + LearningStatsStd5Servlet
 */
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';

export default function LearningStatsPage() {
  const [tab, setTab] = useState('history');
  const [stats, setStats] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [byGrade, setByGrade] = useState([]);
  const [bySubject, setBySubject] = useState([]);
  const [selectedGrade, setSelectedGrade] = useState('');
  const [loading, setLoading] = useState(true);
  const pageSize = 10;

  useEffect(() => {
    if (tab === 'history') {
      setLoading(true);
      api.get(`/tests/my-history?page=${page}&pageSize=${pageSize}`)
        .then(r => { setStats(r.data.data || []); setTotal(r.data.total || 0); })
        .finally(() => setLoading(false));
    } else if (tab === 'grade' || tab === 'subject') {
      api.get('/tests/stats/by-grade').then(r => setByGrade(unwrap(r)?.data || unwrap(r) || []));
    }
  }, [tab, page]);

  useEffect(() => {
    if (tab === 'subject' && selectedGrade) {
      api.get(`/tests/stats/by-subject?gradeId=${selectedGrade}`)
        .then(r => setBySubject(unwrap(r)?.data || unwrap(r) || []));
    }
  }, [tab, selectedGrade]);

  const avgScore = stats.length > 0 ? (stats.reduce((acc, s) => acc + (s.totalScore || 0), 0) / stats.length).toFixed(1) : 0;
  const completed = stats.filter(s => s.status === 'Completed').length;

  return (
    <div style={{ padding: '2rem', maxWidth: 900, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', fontSize: '1.4rem', fontWeight: 700, marginBottom: '1rem' }}>📊 Thống kê học tập</h1>

      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', flexWrap: 'wrap' }}>
        {[['history', 'Lịch sử'], ['grade', 'Theo lớp'], ['subject', 'Theo môn']].map(([k, label]) => (
          <button key={k} type="button" onClick={() => setTab(k)} style={{
            padding: '0.5rem 1rem', borderRadius: '0.5rem', border: 'none', cursor: 'pointer',
            background: tab === k ? '#0ea5e9' : 'rgba(255,255,255,0.08)', color: tab === k ? '#fff' : '#94a3b8',
          }}>{label}</button>
        ))}
      </div>

      {tab === 'history' && (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(160px,1fr))', gap: '1rem', marginBottom: '1.5rem' }}>
            {[
              { label: 'Tổng bài làm', value: total, icon: '📝' },
              { label: 'Hoàn thành', value: completed, icon: '✅' },
              { label: 'Điểm TB', value: avgScore, icon: '⭐' },
            ].map(c => (
              <div key={c.label} style={{ background: 'rgba(255,255,255,0.05)', borderRadius: '1rem', padding: '1rem', textAlign: 'center' }}>
                <div style={{ fontSize: '1.5rem' }}>{c.icon}</div>
                <div style={{ fontSize: '1.4rem', fontWeight: 700, color: '#38bdf8' }}>{c.value}</div>
                <div style={{ fontSize: '0.8rem', color: '#64748b' }}>{c.label}</div>
              </div>
            ))}
          </div>
          {loading ? <p style={{ color: '#94a3b8' }}>Đang tải...</p> : (
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr>{['Đề thi', 'Điểm', 'Xem'].map(h => (
                  <th key={h} style={{ padding: '0.6rem', color: '#64748b', textAlign: 'left', borderBottom: '1px solid rgba(255,255,255,0.1)' }}>{h}</th>
                ))}</tr>
              </thead>
              <tbody>
                {stats.map(s => (
                  <tr key={s.attemptId}>
                    <td style={{ padding: '0.6rem', color: '#e2e8f0' }}>{s.test?.testName || `#${s.testId}`}</td>
                    <td style={{ padding: '0.6rem', color: '#22c55e' }}>{s.totalScore}</td>
                    <td style={{ padding: '0.6rem' }}>
                      <Link to={`/tests/result/${s.attemptId}`} style={{ color: '#38bdf8' }}>Chi tiết</Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </>
      )}

      {tab === 'grade' && (
        <div style={{ display: 'grid', gap: '0.75rem' }}>
          {byGrade.map(g => (
            <div key={g.gradeId} style={{ padding: '1rem', background: 'rgba(255,255,255,0.05)', borderRadius: '0.75rem' }}>
              <strong style={{ color: '#e2e8f0' }}>{g.gradeName}</strong>
              <p style={{ color: '#94a3b8', margin: '0.25rem 0 0', fontSize: '0.9rem' }}>
                {g.attemptCount} bài · Điểm TB: {g.avgScore}
              </p>
            </div>
          ))}
        </div>
      )}

      {tab === 'subject' && (
        <>
          <select value={selectedGrade} onChange={e => setSelectedGrade(e.target.value)} style={{ marginBottom: '1rem', padding: '0.5rem', minWidth: 200 }}>
            <option value="">Chọn lớp</option>
            {byGrade.map(g => <option key={g.gradeId} value={g.gradeId}>{g.gradeName}</option>)}
          </select>
          <div style={{ display: 'grid', gap: '0.75rem' }}>
            {bySubject.map(s => (
              <div key={s.subjectId} style={{ padding: '1rem', background: 'rgba(255,255,255,0.05)', borderRadius: '0.75rem' }}>
                <strong style={{ color: '#e2e8f0' }}>{s.subjectName}</strong>
                <p style={{ color: '#94a3b8', margin: '0.25rem 0 0', fontSize: '0.9rem' }}>
                  {s.attemptCount} bài · Điểm TB: {s.avgScore}
                </p>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}
