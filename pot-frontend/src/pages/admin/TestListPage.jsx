import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  h1: { color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1.5rem' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.75rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)' },
  badge: (ok) => ({ padding: '0.2rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.75rem', fontWeight: 600, background: ok ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)', color: ok ? '#22c55e' : '#ef4444' }),
  input: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none', minWidth: 160 },
  select: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  addBtn: { padding: '0.5rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 },
};

export default function TestListPage() {
  const [tests,    setTests]   = useState([]);
  const [total,    setTotal]   = useState(0);
  const [filter,   setFilter]  = useState({ search: '', status: '' });
  const [page,     setPage]    = useState(1);
  const [showForm, setShowForm] = useState(false);
  const [editId,   setEditId]  = useState(null);
  const [form,     setForm]    = useState({ testName: '', type: 'Subject Test', duration: 45, status: 'Active' });
  const pageSize = 12;

  const load = async () => {
    const { data } = await api.get(`/tests?search=${filter.search}&status=${filter.status}&page=${page}&pageSize=${pageSize}`);
    setTests(data.data || []); setTotal(data.total || 0);
  };
  useEffect(() => { load(); }, [filter, page]);

  const save = async (e) => {
    e.preventDefault();
    try {
      if (editId) { await api.put(`/tests/${editId}`, form); toast.success('Cập nhật thành công'); }
      else        { await api.post('/tests', form); toast.success('Thêm thành công'); }
      load(); setShowForm(false); setEditId(null);
      setForm({ testName: '', type: 'Subject Test', duration: 45, status: 'Active' });
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const del = async (id) => {
    if (!confirm('Xóa đề thi này?')) return;
    try { await api.delete(`/tests/${id}`); toast.success('Đã xóa'); load(); }
    catch (err) { toast.error(err.response?.data?.message || 'Không thể xóa'); }
  };

  const startEdit = (t) => {
    setForm({ testName: t.testName, type: t.type, duration: t.duration, status: t.status });
    setEditId(t.testId); setShowForm(true);
  };

  return (
    <div style={s.page}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={s.h1}>📝 Quản lý Đề thi ({total})</h1>
        <button style={s.addBtn} onClick={() => { setShowForm(true); setEditId(null); }}>+ Thêm đề thi</button>
      </div>

      <div style={{ display: 'flex', gap: '0.8rem', marginBottom: '1.2rem' }}>
        <input style={s.input} placeholder="Tìm tên đề thi..." value={filter.search}
          onChange={e => { setFilter(f => ({ ...f, search: e.target.value })); setPage(1); }} />
        <select style={s.select} value={filter.status} onChange={e => { setFilter(f => ({ ...f, status: e.target.value })); setPage(1); }}>
          <option value="">Tất cả</option>
          <option value="Active">Active</option>
          <option value="Inactive">Inactive</option>
        </select>
      </div>

      {showForm && (
        <form onSubmit={save} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem', display: 'flex', gap: '0.8rem', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <input required style={{ ...s.input, flex: 1, minWidth: 220 }} placeholder="Tên đề thi" value={form.testName}
            onChange={e => setForm(f => ({ ...f, testName: e.target.value }))} />
          <select style={s.select} value={form.type} onChange={e => setForm(f => ({ ...f, type: e.target.value }))}>
            {['Subject Test','Quiz lesson','Practice','Exam'].map(t => <option key={t} value={t}>{t}</option>)}
          </select>
          <input type="number" style={{ ...s.input, width: 80 }} placeholder="Phút" value={form.duration}
            onChange={e => setForm(f => ({ ...f, duration: +e.target.value }))} />
          <select style={s.select} value={form.status} onChange={e => setForm(f => ({ ...f, status: e.target.value }))}>
            <option value="Active">Active</option>
            <option value="Inactive">Inactive</option>
          </select>
          <button type="submit" style={{ padding: '0.6rem 1.2rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 }}>Lưu</button>
          <button type="button" onClick={() => setShowForm(false)} style={{ padding: '0.6rem 1rem', background: 'rgba(100,116,139,0.2)', border: '1px solid rgba(100,116,139,0.3)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
        </form>
      )}

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead><tr>{['ID','Tên đề thi','Loại','Thời gian','Trạng thái','Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr></thead>
        <tbody>
          {tests.map(t => (
            <tr key={t.testId}>
              <td style={{ ...s.td, color: '#64748b', fontSize: '0.85rem' }}>{t.testId}</td>
              <td style={s.td}>{t.testName}</td>
              <td style={{ ...s.td, color: '#94a3b8', fontSize: '0.85rem' }}>{t.type}</td>
              <td style={{ ...s.td, color: '#94a3b8' }}>{t.duration} phút</td>
              <td style={s.td}><span style={s.badge(t.status === 'Active')}>{t.status}</span></td>
              <td style={s.td}>
                <Link to={`/admin/tests/${t.testId}/questions`} style={{ padding: '0.25rem 0.6rem', background: 'rgba(34,197,94,0.15)', border: '1px solid rgba(34,197,94,0.3)', borderRadius: '0.3rem', color: '#22c55e', fontSize: '0.78rem', marginRight: '0.3rem', textDecoration: 'none' }}>Câu hỏi</Link>
                <button onClick={() => startEdit(t)} style={{ padding: '0.25rem 0.6rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.78rem', marginRight: '0.3rem' }}>Sửa</button>
                <button onClick={() => del(t.testId)} style={{ padding: '0.25rem 0.6rem', background: 'rgba(239,68,68,0.15)', border: '1px solid rgba(239,68,68,0.3)', borderRadius: '0.3rem', color: '#ef4444', cursor: 'pointer', fontSize: '0.78rem' }}>Xóa</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

