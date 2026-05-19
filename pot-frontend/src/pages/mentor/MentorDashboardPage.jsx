import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';
import PageShell from '../../components/ui/PageShell';
import LoadingSpinner from '../../components/ui/LoadingSpinner';

export default function MentorDashboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/mentor/my-mentees')
      .then(res => setData(unwrap(res)))
      .catch(err => setError(err.response?.data?.message || 'Không tải được danh sách'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;
  if (error) {
    return (
      <PageShell title="Mentor" subtitle={error}>
        <p style={{ color: '#f87171' }}>{error}</p>
      </PageShell>
    );
  }

  const { assignments = [], menteeNames = [] } = data || {};

  return (
    <PageShell title="Mentor" subtitle="Học sinh được gán cho bạn">
      {assignments.length === 0 ? (
        <p style={{ color: '#94a3b8' }}>Chưa có học sinh nào được Admin gán.</p>
      ) : (
        <>
          <p style={{ color: '#94a3b8', marginBottom: '1rem' }}>Học sinh: {menteeNames.join(', ')}</p>
          <div style={{ display: 'grid', gap: '0.75rem' }}>
            {assignments.map(a => (
              <Link key={a.assignmentId} to={`/mentor/assignments/${a.assignmentId}`} style={{
                display: 'block', padding: '1rem 1.25rem', borderRadius: '0.75rem',
                background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)',
                color: '#e2e8f0', textDecoration: 'none',
              }}>
                <strong>Phân công #{a.assignmentId}</strong>
                <p style={{ margin: '0.25rem 0 0', fontSize: '0.85rem', color: '#94a3b8' }}>
                  Mentee {a.menteeId} · Môn {a.subjectId} · {a.status}
                </p>
              </Link>
            ))}
          </div>
        </>
      )}
    </PageShell>
  );
}
