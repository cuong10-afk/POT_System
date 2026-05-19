import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';

export default function GradeBrowsePage() {
  const [grades, setGrades] = useState([]);

  useEffect(() => {
    api.get('/grades/active').then(r => setGrades(r.data?.data || []));
  }, []);

  return (
    <div style={{ padding: '2rem', maxWidth: 900, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', marginBottom: '1.5rem' }}>Chọn lớp học</h1>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(200px,1fr))', gap: '1rem' }}>
        {grades.map(g => (
          <Link key={g.gradeId} to={`/lessons?gradeId=${g.gradeId}`} style={{
            display: 'block', padding: '1.25rem', borderRadius: '0.75rem',
            background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)',
            color: '#e2e8f0', textDecoration: 'none', textAlign: 'center', fontWeight: 600,
          }}>
            {g.gradeName}
          </Link>
        ))}
      </div>
    </div>
  );
}
