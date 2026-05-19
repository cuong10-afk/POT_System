import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  header: { display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' },
  h1: { color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700 },
  badge: (ok) => ({ padding: '0.2rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.75rem', fontWeight: 600, background: ok ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)', color: ok ? '#22c55e' : '#ef4444' }),
  table: { width: '100%', borderCollapse: 'collapse' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.8rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)' },
  addBtn: { padding: '0.5rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 },
  editBtn: { padding: '0.3rem 0.7rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.8rem', marginRight: '0.3rem' },
  delBtn:  { padding: '0.3rem 0.7rem', background: 'rgba(239,68,68,0.15)', border: '1px solid rgba(239,68,68,0.3)',  borderRadius: '0.3rem', color: '#ef4444',  cursor: 'pointer', fontSize: '0.8rem' },
  form: { background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem', display: 'flex', gap: '0.8rem', flexWrap: 'wrap', alignItems: 'flex-end' },
  input: { flex: 1, minWidth: 180, padding: '0.6rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  select: { padding: '0.6rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  saveBtn: { padding: '0.6rem 1.2rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 },
  cancelBtn: { padding: '0.6rem 1.2rem', background: 'rgba(100,116,139,0.2)', border: '1px solid rgba(100,116,139,0.3)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' },
};

export default function SubjectListPage() {
  const [subjects, setSubjects] = useState([]);
  const [grades,   setGrades]   = useState([]);
  const [form,     setForm]     = useState({ subjectName: '', gradeId: '', status: 'Active' });
  const [editId,   setEditId]   = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [filter,   setFilter]   = useState({ search: '', gradeId: '' });

  const load = () => {
    api.get(`/subjects?search=${filter.search}&gradeId=${filter.gradeId}&pageSize=100`).then(r => setSubjects(r.data.data || []));
  };
  useEffect(() => { api.get('/grades').then(r => setGrades(r.data.data || [])); }, []);
  useEffect(() => { load(); }, [filter]);

  const save = async (e) => {
    e.preventDefault();
    try {
      if (editId) { await api.put(`/subjects/${editId}`, form); toast.success('Cập nhật thành công'); }
      else        { await api.post('/subjects', form); toast.success('Thêm thành công'); }
      load(); setShowForm(false); setEditId(null); setForm({ subjectName: '', gradeId: '', status: 'Active' });
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const del = async (id) => {
    if (!confirm('Xóa môn học này?')) return;
    try { await api.delete(`/subjects/${id}`); toast.success('Đã xóa'); load(); }
    catch (err) { toast.error(err.response?.data?.message || 'Không thể xóa'); }
  };

  const startEdit = (s) => {
    setForm({ subjectName: s.subjectName, gradeId: String(s.gradeId), status: s.status || 'Active' });
    setEditId(s.subjectId); setShowForm(true);
  };

  return (
    <div style={s.page}>
      <div style={s.header}>
        <h1 style={s.h1}>📖 Quản lý Môn học</h1>
        <button style={s.addBtn} onClick={() => { setShowForm(true); setEditId(null); setForm({ subjectName: '', gradeId: '', status: 'Active' }); }}>+ Thêm môn</button>
      </div>

      {/* Filter bar */}
      <div style={{ display: 'flex', gap: '0.8rem', marginBottom: '1.2rem' }}>
        <input style={{ ...s.input, flex: 0, minWidth: 220 }} placeholder="Tìm kiếm..." value={filter.search}
          onChange={e => setFilter(f => ({ ...f, search: e.target.value }))} />
        <select style={s.select} value={filter.gradeId} onChange={e => setFilter(f => ({ ...f, gradeId: e.target.value }))}>
          <option value="">Tất cả lớp</option>
          {grades.map(g => <option key={g.gradeId} value={g.gradeId}>{g.gradeName}</option>)}
        </select>
      </div>

      {showForm && (
        <form onSubmit={save} style={s.form}>
          <input required style={s.input} placeholder="Tên môn học" value={form.subjectName}
            onChange={e => setForm(f => ({ ...f, subjectName: e.target.value }))} />
          <select required style={s.select} value={form.gradeId} onChange={e => setForm(f => ({ ...f, gradeId: e.target.value }))}>
            <option value="">-- Chọn lớp --</option>
            {grades.map(g => <option key={g.gradeId} value={g.gradeId}>{g.gradeName}</option>)}
          </select>
          <select style={s.select} value={form.status} onChange={e => setForm(f => ({ ...f, status: e.target.value }))}>
            <option value="Active">Active</option>
            <option value="Inactive">Inactive</option>
          </select>
          <button type="submit" style={s.saveBtn}>Lưu</button>
          <button type="button" style={s.cancelBtn} onClick={() => setShowForm(false)}>Hủy</button>
        </form>
      )}

      <table style={s.table}>
        <thead>
          <tr>{['ID', 'Tên môn', 'Lớp', 'Trạng thái', 'Hành động'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr>
        </thead>
        <tbody>
          {subjects.map(sub => (
            <tr key={sub.subjectId}>
              <td style={{ ...s.td, color: '#64748b' }}>{sub.subjectId}</td>
              <td style={s.td}>{sub.subjectName}</td>
              <td style={{ ...s.td, color: '#94a3b8' }}>{sub.gradeName || sub.gradeId}</td>
              <td style={s.td}><span style={s.badge(sub.status === 'Active')}>{sub.status}</span></td>
              <td style={s.td}>
                <button style={s.editBtn} onClick={() => startEdit(sub)}>Sửa</button>
                <button style={s.delBtn}  onClick={() => del(sub.subjectId)}>Xóa</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {subjects.length === 0 && <p style={{ color: '#64748b', textAlign: 'center', padding: '2rem' }}>Không có dữ liệu.</p>}
    </div>
  );
}

