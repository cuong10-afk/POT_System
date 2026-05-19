/**
 * LessonListPage.jsx — Danh sách bài học
 * Thay thế: LessonListStdServlet + lessonListStd.jsp
 */
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';

export default function LessonListPage() {
  const [grades,   setGrades]   = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [chapters, setChapters] = useState([]);
  const [lessons,  setLessons]  = useState([]);
  const [total,    setTotal]    = useState(0);
  const [filter,   setFilter]   = useState({ gradeId: '', subjectId: '', chapterId: '', search: '' });
  const [page,     setPage]     = useState(1);
  const [loading,  setLoading]  = useState(false);
  const pageSize = 9;

  // Load grades
  useEffect(() => { api.get('/grades').then(r => setGrades(r.data.data || [])); }, []);

  // Load subjects when grade changes
  useEffect(() => {
    setSubjects([]); setChapters([]);
    setFilter(f => ({ ...f, subjectId: '', chapterId: '' }));
    if (filter.gradeId) {
      api.get(`/subjects?gradeId=${filter.gradeId}&pageSize=100`).then(r => setSubjects(r.data.data || []));
    }
  }, [filter.gradeId]);

  // Load chapters when subject changes
  useEffect(() => {
    setChapters([]);
    setFilter(f => ({ ...f, chapterId: '' }));
    if (filter.subjectId) {
      api.get(`/chapters/subject/${filter.subjectId}`).then(r => setChapters(r.data.data || []));
    }
  }, [filter.subjectId]);

  // Load lessons
  useEffect(() => {
    setLoading(true);
    const params = new URLSearchParams();
    if (filter.gradeId)   params.set('gradeId',   filter.gradeId);
    if (filter.subjectId) params.set('subjectId', filter.subjectId);
    if (filter.chapterId) params.set('chapterId', filter.chapterId);
    if (filter.search)    params.set('search',    filter.search);
    params.set('status',   'Active');
    params.set('page',     page);
    params.set('pageSize', pageSize);
    api.get(`/lessons?${params}`)
      .then(r => { setLessons(r.data.data || []); setTotal(r.data.total || 0); })
      .finally(() => setLoading(false));
  }, [filter, page]);

  const sel = { padding: '0.55rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none', minWidth: 140 };

  return (
    <div style={{ padding: '2rem', maxWidth: 1100, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', fontSize: '1.4rem', fontWeight: 700, marginBottom: '1.5rem' }}>📚 Bài học</h1>

      {/* Filters */}
      <div style={{ display: 'flex', gap: '0.8rem', marginBottom: '1.5rem', flexWrap: 'wrap', alignItems: 'center' }}>
        <input value={filter.search} onChange={e => { setFilter(f => ({ ...f, search: e.target.value })); setPage(1); }}
          placeholder="Tìm bài học..." style={{ ...sel, flex: 1, minWidth: 200 }} />
        <select style={sel} value={filter.gradeId} onChange={e => { setFilter(f => ({ ...f, gradeId: e.target.value })); setPage(1); }}>
          <option value="">Tất cả lớp</option>
          {grades.map(g => <option key={g.gradeId} value={g.gradeId}>{g.gradeName}</option>)}
        </select>
        {subjects.length > 0 && (
          <select style={sel} value={filter.subjectId} onChange={e => { setFilter(f => ({ ...f, subjectId: e.target.value })); setPage(1); }}>
            <option value="">Tất cả môn</option>
            {subjects.map(s => <option key={s.subjectId} value={s.subjectId}>{s.subjectName}</option>)}
          </select>
        )}
        {chapters.length > 0 && (
          <select style={sel} value={filter.chapterId} onChange={e => { setFilter(f => ({ ...f, chapterId: e.target.value })); setPage(1); }}>
            <option value="">Tất cả chương</option>
            {chapters.map(c => <option key={c.chapterId} value={c.chapterId}>{c.chapterName}</option>)}
          </select>
        )}
      </div>

      {/* Lesson Grid */}
      {loading ? <p style={{ color: '#94a3b8' }}>Đang tải...</p> : (
        <>
          <p style={{ color: '#64748b', fontSize: '0.85rem', marginBottom: '1rem' }}>Tìm thấy {total} bài học</p>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(300px,1fr))', gap: '1rem' }}>
            {lessons.map(l => (
              <Link key={l.lessonId} to={`/lessons/${l.lessonId}`} style={{ textDecoration: 'none' }}>
                <div style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '0.9rem', padding: '1.3rem', height: '100%', transition: 'all 0.15s', cursor: 'pointer' }}
                  onMouseEnter={e => { e.currentTarget.style.borderColor='rgba(56,189,248,0.4)'; e.currentTarget.style.background='rgba(56,189,248,0.07)'; e.currentTarget.style.transform='translateY(-2px)'; }}
                  onMouseLeave={e => { e.currentTarget.style.borderColor='rgba(255,255,255,0.08)'; e.currentTarget.style.background='rgba(255,255,255,0.05)'; e.currentTarget.style.transform='none'; }}>
                  <div style={{ fontSize: '1.8rem', marginBottom: '0.6rem' }}>📖</div>
                  <h3 style={{ color: '#e2e8f0', fontSize: '0.95rem', fontWeight: 600, margin: '0 0 0.5rem', lineHeight: 1.4 }}>{l.lessonName}</h3>
                  <p style={{ color: '#64748b', fontSize: '0.78rem', margin: '0 0 0.8rem', lineHeight: 1.5, overflow: 'hidden', display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical' }}>
                    {l.contentText || 'Nhấn để xem nội dung bài học'}
                  </p>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    {l.chapterName && <span style={{ padding: '0.15rem 0.5rem', background: 'rgba(99,102,241,0.2)', borderRadius: '0.3rem', color: '#a5b4fc', fontSize: '0.7rem' }}>{l.chapterName}</span>}
                    {l.subjectName && <span style={{ padding: '0.15rem 0.5rem', background: 'rgba(56,189,248,0.15)', borderRadius: '0.3rem', color: '#7dd3fc', fontSize: '0.7rem' }}>{l.subjectName}</span>}
                  </div>
                </div>
              </Link>
            ))}
          </div>

          {lessons.length === 0 && (
            <div style={{ textAlign: 'center', padding: '3rem', color: '#64748b' }}>
              <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>🔍</div>
              <p>Không tìm thấy bài học nào</p>
            </div>
          )}

          {/* Pagination */}
          {total > pageSize && (
            <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '2rem' }}>
              <button disabled={page === 1} onClick={() => setPage(p => p - 1)}
                style={{ padding: '0.5rem 1.2rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page === 1 ? 'not-allowed' : 'pointer', opacity: page === 1 ? 0.4 : 1 }}>← Trước</button>
              <span style={{ padding: '0.5rem 1rem', color: '#94a3b8' }}>Trang {page} / {Math.ceil(total / pageSize)}</span>
              <button disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)}
                style={{ padding: '0.5rem 1.2rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page * pageSize >= total ? 'not-allowed' : 'pointer', opacity: page * pageSize >= total ? 0.4 : 1 }}>Sau →</button>
            </div>
          )}
        </>
      )}
    </div>
  );
}

