/**
 * ReportListPage.jsx — Quản lý báo cáo câu hỏi
 * Thay thế: SearchReportServlet + ReviewReportServlet + ViewReportedQuestionServlet
 */
import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const s = {
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.75rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)', fontSize: '0.875rem' },
  badge: (c) => ({ padding: '0.2rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.72rem', fontWeight: 700,
    background: c === 'Pending' ? 'rgba(250,204,21,0.2)' : c === 'Resolved' ? 'rgba(34,197,94,0.2)' : 'rgba(100,116,139,0.2)',
    color:      c === 'Pending' ? '#facc15'              : c === 'Resolved' ? '#22c55e'              : '#64748b' }),
};

export default function ReportListPage() {
  const [reports,    setReports]    = useState([]);
  const [total,      setTotal]      = useState(0);
  const [page,       setPage]       = useState(1);
  const [resolving,  setResolving]  = useState(null); // reportId đang mở modal
  const [editForm,   setEditForm]   = useState({ newContent: '', newAnswer: '', newCorrectAnswer: '', status: 'Resolved' });
  const [stats, setStats] = useState(null);
  const pageSize = 10;

  useEffect(() => {
    api.get('/questions/reports/stats').then(r => setStats(r.data?.data ?? r.data)).catch(() => {});
  }, []);

  const load = () => {
    api.get(`/questions/reports/list?page=${page}&pageSize=${pageSize}`)
      .then(r => { setReports(r.data.data || []); setTotal(r.data.total || 0); });
  };

  useEffect(() => { load(); }, [page]);

  const openResolve = (r) => {
    setResolving(r);
    setEditForm({ newContent: r.questionContent || '', newAnswer: r.answer || '', newCorrectAnswer: r.correctAnswer || '', status: 'Resolved' });
  };

  const submitResolve = async () => {
    try {
      await api.put(`/questions/reports/${resolving.reportId}/resolve`, editForm);
      toast.success('Đã xử lý báo cáo');
      setResolving(null); load();
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const dismiss = async (reportId) => {
    try {
      await api.put(`/questions/reports/${reportId}/resolve`, { status: 'Dismissed' });
      toast.success('Đã bỏ qua báo cáo'); load();
    } catch { toast.error('Thất bại'); }
  };

  return (
    <div style={{ padding: '2rem', maxWidth: 1100, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1rem' }}>
        ❗ Báo cáo câu hỏi ({total})
      </h1>

      {stats && (
        <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', marginBottom: '1.25rem' }}>
          {['Pending', 'Resolved', 'Rejected', 'total'].filter(k => stats[k] != null).map(k => (
            <span key={k} style={{ padding: '0.4rem 0.9rem', background: 'rgba(255,255,255,0.06)', borderRadius: '0.5rem', color: '#94a3b8', fontSize: '0.85rem' }}>
              {k}: <strong style={{ color: '#e2e8f0' }}>{stats[k]}</strong>
            </span>
          ))}
        </div>
      )}

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>{['ID','Câu hỏi ID','Nội dung câu hỏi','Lý do báo cáo','Ngày báo','Trạng thái','Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr>
        </thead>
        <tbody>
          {reports.map(r => (
            <tr key={r.reportId}>
              <td style={{ ...s.td, color: '#64748b' }}>{r.reportId}</td>
              <td style={{ ...s.td, color: '#94a3b8' }}>#{r.questionId}</td>
              <td style={s.td}>
                <span title={r.questionContent} style={{ display: 'block', maxWidth: 250, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {r.questionContent || '—'}
                </span>
              </td>
              <td style={s.td}>
                <span title={r.reason} style={{ display: 'block', maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {r.reason || '—'}
                </span>
              </td>
              <td style={{ ...s.td, color: '#64748b', fontSize: '0.78rem' }}>
                {r.reportDate ? new Date(r.reportDate).toLocaleDateString('vi-VN') : '—'}
              </td>
              <td style={s.td}><span style={s.badge(r.status)}>{r.status}</span></td>
              <td style={s.td}>
                {r.status === 'Pending' && (
                  <>
                    <button onClick={() => openResolve(r)}
                      style={{ padding: '0.25rem 0.6rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.78rem', marginRight: '0.3rem' }}>
                      Xử lý
                    </button>
                    <button onClick={() => dismiss(r.reportId)}
                      style={{ padding: '0.25rem 0.6rem', background: 'rgba(100,116,139,0.15)', border: '1px solid rgba(100,116,139,0.3)', borderRadius: '0.3rem', color: '#94a3b8', cursor: 'pointer', fontSize: '0.78rem' }}>
                      Bỏ qua
                    </button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {reports.length === 0 && <p style={{ color: '#64748b', textAlign: 'center', padding: '2rem' }}>Không có báo cáo nào.</p>}

      <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '1.5rem' }}>
        <button disabled={page === 1} onClick={() => setPage(p => p - 1)}
          style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page === 1 ? 'not-allowed' : 'pointer', opacity: page === 1 ? 0.4 : 1 }}>← Trước</button>
        <span style={{ padding: '0.4rem 1rem', color: '#94a3b8' }}>Trang {page} / {Math.ceil(total / pageSize) || 1}</span>
        <button disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)}
          style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page * pageSize >= total ? 'not-allowed' : 'pointer', opacity: page * pageSize >= total ? 0.4 : 1 }}>Sau →</button>
      </div>

      {/* Resolve Modal */}
      {resolving && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.7)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 999 }}>
          <div style={{ background: '#1e293b', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '1rem', padding: '2rem', width: '90%', maxWidth: 540 }}>
            <h3 style={{ color: '#38bdf8', marginBottom: '1.2rem' }}>🔧 Xử lý báo cáo #{resolving.reportId}</h3>
            <p style={{ color: '#94a3b8', fontSize: '0.85rem', marginBottom: '1rem' }}>Lý do: <strong style={{ color: '#e2e8f0' }}>{resolving.reason}</strong></p>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.8rem' }}>
              <label style={{ color: '#64748b', fontSize: '0.8rem' }}>Nội dung câu hỏi mới (tuỳ chọn)</label>
              <textarea rows={3} value={editForm.newContent} onChange={e => setEditForm(f => ({ ...f, newContent: e.target.value }))}
                style={{ padding: '0.7rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', resize: 'vertical', fontFamily: 'inherit' }} />
              <div style={{ display: 'flex', gap: '0.8rem' }}>
                <div style={{ flex: 1 }}>
                  <label style={{ color: '#64748b', fontSize: '0.8rem', display: 'block', marginBottom: '0.3rem' }}>Đáp án mới (A|B|C|D)</label>
                  <input value={editForm.newAnswer} onChange={e => setEditForm(f => ({ ...f, newAnswer: e.target.value }))}
                    style={{ width: '100%', padding: '0.6rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', boxSizing: 'border-box' }} />
                </div>
                <div>
                  <label style={{ color: '#64748b', fontSize: '0.8rem', display: 'block', marginBottom: '0.3rem' }}>Đáp án đúng</label>
                  <input value={editForm.newCorrectAnswer} onChange={e => setEditForm(f => ({ ...f, newCorrectAnswer: e.target.value }))}
                    style={{ width: 80, padding: '0.6rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9' }} />
                </div>
              </div>
              <div style={{ display: 'flex', gap: '0.8rem', justifyContent: 'flex-end', marginTop: '0.5rem' }}>
                <button onClick={() => setResolving(null)}
                  style={{ padding: '0.6rem 1.2rem', background: 'rgba(100,116,139,0.2)', border: '1px solid rgba(100,116,139,0.3)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
                <button onClick={submitResolve}
                  style={{ padding: '0.6rem 1.5rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', fontWeight: 600, cursor: 'pointer' }}>Xác nhận xử lý</button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

