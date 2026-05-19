import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';
import toast from 'react-hot-toast';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  h1: { color: '#a78bfa', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1.5rem' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.75rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)' },
  btn: (c) => ({ padding: '0.35rem 0.75rem', marginRight: '0.4rem', background: `rgba(${c},0.15)`, border: `1px solid rgba(${c},0.35)`, borderRadius: '0.35rem', color: `rgb(${c})`, cursor: 'pointer', fontSize: '0.8rem', fontWeight: 600 }),
};

export default function ApproverTestListPage() {
  const [tests, setTests] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const pageSize = 15;
  const load = async () => {
    const res = await api.get(`/tests/pending?page=${page}&pageSize=${pageSize}`);
    const body = unwrap(res) ?? res.data;
    setTests(body.data || body.tests || []);
    setTotal(body.total || 0);
  };

  useEffect(() => { load(); }, [page]);

  const setStatus = async (testId, status) => {
    try {
      await api.patch(`/tests/${testId}/status`, { status });
      toast.success(status === 'Active' ? 'Đã duyệt đề thi' : 'Đã từ chối');
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Thất bại');
    }
  };

  return (
    <div style={s.page}>
      <h1 style={s.h1}>📝 Đề thi chờ duyệt ({total})</h1>
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>{['ID', 'Tên', 'Loại', 'Thời gian', 'Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr>
        </thead>
        <tbody>
          {tests.length === 0 && (
            <tr><td colSpan={5} style={{ ...s.td, textAlign: 'center', color: '#64748b' }}>Không có đề thi chờ duyệt</td></tr>
          )}
          {tests.map(t => (
            <tr key={t.testId}>
              <td style={s.td}>{t.testId}</td>
              <td style={s.td}>{t.testName}</td>
              <td style={s.td}>{t.type}</td>
              <td style={s.td}>{t.duration} phút</td>
              <td style={s.td}>
                <Link to={`/approver/tests/${t.testId}`} style={{ ...s.btn('56,189,248'), textDecoration: 'none', display: 'inline-block' }}>Xem</Link>
                <button type="button" style={s.btn('34,197,94')} onClick={() => setStatus(t.testId, 'Active')}>Duyệt</button>
                <button type="button" style={s.btn('239,68,68')} onClick={() => setStatus(t.testId, 'Rejected')}>Từ chối</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {total > pageSize && (
        <div style={{ marginTop: '1rem', display: 'flex', gap: '0.5rem' }}>
          <button type="button" disabled={page <= 1} onClick={() => setPage(p => p - 1)}>Trước</button>
          <span style={{ color: '#94a3b8' }}>Trang {page}</span>
          <button type="button" disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)}>Sau</button>
        </div>
      )}
    </div>
  );
}


