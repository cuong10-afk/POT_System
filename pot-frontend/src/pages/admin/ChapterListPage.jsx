import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  h1: { color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1.5rem' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.75rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)' },
  badge: (ok) => ({ padding: '0.2rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.75rem', fontWeight: 600, background: ok ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)', color: ok ? '#22c55e' : '#ef4444' }),
  input: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none', minWidth: 180 },
  select: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  addBtn: { padding: '0.5rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 },
  editBtn: { padding: '0.25rem 0.6rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.78rem', marginRight: '0.3rem' },
  delBtn:  { padding: '0.25rem 0.6rem', background: 'rgba(239,68,68,0.15)',  border: '1px solid rgba(239,68,68,0.3)',  borderRadius: '0.3rem', color: '#ef4444',  cursor: 'pointer', fontSize: '0.78rem' },
  recoverBtn: { padding: '0.25rem 0.6rem', background: 'rgba(34,197,94,0.15)', border: '1px solid rgba(34,197,94,0.3)', borderRadius: '0.3rem', color: '#22c55e', cursor: 'pointer', fontSize: '0.78rem', marginRight: '0.3rem' },
};

export default function ChapterListPage() {
  const [chapters, setChapters] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [total,    setTotal]    = useState(0);
  const [filter,   setFilter]   = useState({ search: '', subjectId: '', status: '' });
  const [page,     setPage]     = useState(1);
  const [showForm, setShowForm] = useState(false);
  const [editId,   setEditId]   = useState(null);
  const [form,     setForm]     = useState({ chapterName: '', subjectId: '' });
  const pageSize = 12;

  const load = async () => {
    const { data } = await api.get(`/chapters?search=${filter.search}&subjectId=${filter.subjectId}&status=${filter.status}&page=${page}&pageSize=${pageSize}`);
    setChapters(data.data || []); setTotal(data.total || 0);
  };

  useEffect(() => { api.get('/subjects/all').then(r => setSubjects(r.data.data || [])).catch(() => api.get('/subjects?pageSize=200').then(r => setSubjects(r.data.data || []))); }, []);
  useEffect(() => { load(); }, [filter, page]);

  const save = async (e) => {
    e.preventDefault();
    try {
      if (editId) { await api.put(`/chapters/${editId}`, form); toast.success('Cập nhật thành công'); }
      else        { await api.post('/chapters', form);           toast.success('Thêm thành công'); }
      load(); setShowForm(false); setEditId(null); setForm({ chapterName: '', subjectId: '' });
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const del = async (id) => {
    if (!confirm('Xóa chương này?')) return;
    try { await api.delete(`/chapters/${id}`); toast.success('Đã xóa'); load(); }
    catch (err) { toast.error(err.response?.data?.message || 'Không thể xóa'); }
  };

  const toggleInactive = async (ch) => {
    try {
      if (ch.status === 'Active') { await api.patch(`/chapters/${ch.chapterId}/inactive`); toast.success('Đã vô hiệu hóa'); }
      else                        { await api.patch(`/chapters/${ch.chapterId}/recover`);  toast.success('Đã khôi phục'); }
      load();
    } catch { toast.error('Thất bại'); }
  };

  const startEdit = (ch) => {
    setForm({ chapterName: ch.chapterName, subjectId: String(ch.subjectId) });
    setEditId(ch.chapterId); setShowForm(true);
  };

  return (
    <div style={s.page}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={s.h1}>📑 Quản lý Chương ({total})</h1>
        <button style={s.addBtn} onClick={() => { setShowForm(true); setEditId(null); setForm({ chapterName: '', subjectId: '' }); }}>+ Thêm chương</button>
      </div>

      {/* Filters */}
      <div style={{ display: 'flex', gap: '0.8rem', marginBottom: '1.2rem', flexWrap: 'wrap' }}>
        <input style={s.input} placeholder="Tìm tên chương..." value={filter.search}
          onChange={e => { setFilter(f => ({ ...f, search: e.target.value })); setPage(1); }} />
        <select style={s.select} value={filter.subjectId} onChange={e => { setFilter(f => ({ ...f, subjectId: e.target.value })); setPage(1); }}>
          <option value="">Tất cả môn học</option>
          {subjects.map(s => <option key={s.subjectId} value={s.subjectId}>{s.subjectName}</option>)}
        </select>
        <select style={s.select} value={filter.status} onChange={e => { setFilter(f => ({ ...f, status: e.target.value })); setPage(1); }}>
          <option value="">Tất cả trạng thái</option>
          <option value="Active">Active</option>
          <option value="Inactive">Inactive</option>
        </select>
      </div>

      {/* Add/Edit Form */}
      {showForm && (
        <form onSubmit={save} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem', display: 'flex', gap: '0.8rem', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <input required style={{ ...s.input, flex: 1 }} placeholder="Tên chương" value={form.chapterName}
            onChange={e => setForm(f => ({ ...f, chapterName: e.target.value }))} />
          <select required style={s.select} value={form.subjectId} onChange={e => setForm(f => ({ ...f, subjectId: e.target.value }))}>
            <option value="">-- Chọn môn học --</option>
            {subjects.map(s => <option key={s.subjectId} value={s.subjectId}>{s.subjectName}</option>)}
          </select>
          <button type="submit" style={{ padding: '0.6rem 1.2rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 }}>Lưu</button>
          <button type="button" onClick={() => setShowForm(false)} style={{ padding: '0.6rem 1rem', background: 'rgba(100,116,139,0.2)', border: '1px solid rgba(100,116,139,0.3)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
        </form>
      )}

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead><tr>{['ID', 'Tên chương', 'Môn học', 'Trạng thái', 'Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr></thead>
        <tbody>
          {chapters.map(ch => (
            <tr key={ch.chapterId}>
              <td style={{ ...s.td, color: '#64748b' }}>{ch.chapterId}</td>
              <td style={s.td}>{ch.chapterName}</td>
              <td style={{ ...s.td, color: '#94a3b8', fontSize: '0.85rem' }}>{ch.subjectName || ch.subjectId}</td>
              <td style={s.td}><span style={s.badge(ch.status === 'Active')}>{ch.status}</span></td>
              <td style={s.td}>
                <button style={s.editBtn} onClick={() => startEdit(ch)}>Sửa</button>
                <button style={ch.status === 'Active' ? s.delBtn : s.recoverBtn} onClick={() => toggleInactive(ch)}>
                  {ch.status === 'Active' ? 'Vô hiệu' : 'Khôi phục'}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '1.5rem' }}>
        <button disabled={page === 1} onClick={() => setPage(p => p - 1)} style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page === 1 ? 'not-allowed' : 'pointer', opacity: page === 1 ? 0.4 : 1 }}>← Trước</button>
        <span style={{ padding: '0.4rem 1rem', color: '#94a3b8' }}>Trang {page} / {Math.ceil(total / pageSize) || 1}</span>
        <button disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)} style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page * pageSize >= total ? 'not-allowed' : 'pointer', opacity: page * pageSize >= total ? 0.4 : 1 }}>Sau →</button>
      </div>
    </div>
  );
}

