import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  h1: { color: '#a78bfa', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1.5rem' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.75rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)' },
  link: { color: '#38bdf8', textDecoration: 'none', fontWeight: 500 },
};

export default function ApproverLessonListPage() {
  const [lessons, setLessons] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const pageSize = 15;

  useEffect(() => {
    api.get(`/lessons/pending?page=${page}&pageSize=${pageSize}`)
      .then(res => {
        const body = unwrap(res) ?? res.data;
        setLessons(body.data || body.lessons || []);
        setTotal(body.total || 0);
      });
  }, [page]);

  return (
    <div style={s.page}>
      <h1 style={s.h1}>📄 Bài học chờ duyệt ({total})</h1>
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>{['ID', 'Tên bài', 'Chương', 'Môn', 'Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr>
        </thead>
        <tbody>
          {lessons.length === 0 && (
            <tr><td colSpan={5} style={{ ...s.td, textAlign: 'center', color: '#64748b' }}>Không có bài học chờ duyệt</td></tr>
          )}
          {lessons.map(l => (
            <tr key={l.lessonId}>
              <td style={s.td}>{l.lessonId}</td>
              <td style={s.td}>{l.lessonName}</td>
              <td style={s.td}>{l.chapterName || l.chapterId}</td>
              <td style={s.td}>{l.subjectName || '—'}</td>
              <td style={s.td}>
                <Link to={`/approver/lessons/${l.lessonId}`} style={s.link}>Xem & duyệt →</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}


