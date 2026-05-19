import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';

const sel = { padding: '0.55rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none', minWidth: 140 };

export default function StudentTestListPage() {
  const [grades, setGrades] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [tests, setTests] = useState([]);
  const [total, setTotal] = useState(0);
  const [subjectId, setSubjectId] = useState('');
  const [gradeId, setGradeId] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const [loading, setLoading] = useState(false);
  const pageSize = 10;

  useEffect(() => {
    api.get('/packages/my-grades').then(r => {
      const ids = unwrap(r) ?? r.data?.data ?? r.data ?? [];
      if (Array.isArray(ids) && ids.length) {
        api.get('/grades').then(gr => {
          const all = gr.data.data || [];
          setGrades(all.filter(g => ids.includes(g.gradeId)));
        });
      } else {
        api.get('/grades').then(gr => setGrades(gr.data.data || []));
      }
    }).catch(() => api.get('/grades').then(gr => setGrades(gr.data.data || [])));
  }, []);

  useEffect(() => {
    setSubjects([]);
    setSubjectId('');
    if (!gradeId) return;
    api.get(`/subjects?gradeId=${gradeId}&pageSize=100&status=Active`).then(r => setSubjects(r.data.data || []));
  }, [gradeId]);

  useEffect(() => {
    if (!subjectId) { setTests([]); setTotal(0); return; }
    setLoading(true);
    api.get(`/tests/subject/${subjectId}?search=${search}&page=${page}&pageSize=${pageSize}`)
      .then(r => { setTests(r.data.data || []); setTotal(r.data.total || 0); })
      .finally(() => setLoading(false));
  }, [subjectId, search, page]);

  return (
    <div style={{ padding: '2rem', maxWidth: 1000, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', fontSize: '1.4rem', fontWeight: 700, marginBottom: '1.5rem' }}>📝 Danh sách đề thi</h1>

      <div style={{ display: 'flex', gap: '0.8rem', flexWrap: 'wrap', marginBottom: '1.5rem' }}>
        <select style={sel} value={gradeId} onChange={e => { setGradeId(e.target.value); setPage(1); }}>
          <option value="">Chọn lớp</option>
          {grades.map(g => <option key={g.gradeId} value={g.gradeId}>{g.gradeName}</option>)}
        </select>
        <select style={sel} value={subjectId} onChange={e => { setSubjectId(e.target.value); setPage(1); }} disabled={!gradeId}>
          <option value="">Chọn môn</option>
          {subjects.map(s => <option key={s.subjectId} value={s.subjectId}>{s.subjectName}</option>)}
        </select>
        <input style={{ ...sel, flex: 1, minWidth: 160 }} placeholder="Tìm đề thi..." value={search}
          onChange={e => { setSearch(e.target.value); setPage(1); }} />
      </div>

      {!subjectId && <p style={{ color: '#64748b' }}>Chọn lớp và môn để xem đề thi.</p>}
      {loading && <p style={{ color: '#94a3b8' }}>Đang tải...</p>}

      <div style={{ display: 'grid', gap: '0.75rem' }}>
        {tests.map(t => (
          <div key={t.testId} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '0.8rem', padding: '1.2rem 1.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
            <div>
              <p style={{ fontWeight: 600, color: '#e2e8f0', margin: 0 }}>{t.testName}</p>
              <p style={{ fontSize: '0.8rem', color: '#64748b', margin: '0.25rem 0 0' }}>{t.type} · {t.duration} phút</p>
            </div>
            <Link to={`/tests/${t.testId}/take`} style={{ padding: '0.5rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', borderRadius: '0.5rem', color: '#fff', textDecoration: 'none', fontWeight: 600, fontSize: '0.9rem' }}>
              Làm bài →
            </Link>
          </div>
        ))}
      </div>

      {subjectId && !loading && tests.length === 0 && <p style={{ color: '#64748b' }}>Không có đề thi.</p>}
      {total > pageSize && (
        <div style={{ marginTop: '1rem', display: 'flex', gap: '0.5rem' }}>
          <button type="button" disabled={page <= 1} onClick={() => setPage(p => p - 1)}>Trước</button>
          <span style={{ color: '#94a3b8' }}>Trang {page} / {Math.ceil(total / pageSize)}</span>
          <button type="button" disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)}>Sau</button>
        </div>
      )}
    </div>
  );
}
