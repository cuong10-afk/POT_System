import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

export default function GradeListPage() {
  const [grades, setGrades] = useState([]);
  const [form, setForm]     = useState({ gradeName: '', status: 'Active' });
  const [editId, setEditId] = useState(null);
  const [showForm, setShowForm] = useState(false);

  const load = () => api.get('/grades').then(r => setGrades(r.data.data || []));
  useEffect(() => { load(); }, []);

  const save = async (e) => {
    e.preventDefault();
    try {
      if (editId) { await api.put(`/grades/${editId}`, form); toast.success('Cập nhật thành công'); }
      else        { await api.post('/grades', form); toast.success('Thêm thành công'); }
      load(); setShowForm(false); setForm({ gradeName: '', status: 'Active' }); setEditId(null);
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const del = async (id) => {
    if (!confirm('Xóa lớp này?')) return;
    try { await api.delete(`/grades/${id}`); toast.success('Đã xóa'); load(); }
    catch (err) { toast.error(err.response?.data?.message || 'Không thể xóa'); }
  };

  const startEdit = (g) => { setForm({ gradeName: g.gradeName, status: g.status }); setEditId(g.gradeId); setShowForm(true); };

  return (
    <div style={{ padding: '2rem', maxWidth: 900, margin: '0 auto' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={{ color: '#38bdf8' }}>📚 Quản lý Lớp học</h1>
        <button onClick={() => { setShowForm(true); setEditId(null); setForm({ gradeName: '', status: 'Active' }); }}
          style={{ padding: '0.6rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 }}>
          + Thêm lớp
        </button>
      </div>

      {showForm && (
        <form onSubmit={save} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem' }}>
          <h3 style={{ color: '#e2e8f0', marginBottom: '1rem' }}>{editId ? 'Chỉnh sửa' : 'Thêm lớp mới'}</h3>
          <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
            <input required value={form.gradeName} onChange={e => setForm(f => ({ ...f, gradeName: e.target.value }))}
              placeholder="Tên lớp (VD: Lớp 10)"
              style={{ flex: 1, padding: '0.6rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', minWidth: 200 }} />
            <select value={form.status} onChange={e => setForm(f => ({ ...f, status: e.target.value }))}
              style={{ padding: '0.6rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9' }}>
              <option value="Active">Active</option>
              <option value="Inactive">Inactive</option>
            </select>
            <button type="submit" style={{ padding: '0.6rem 1.2rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 }}>Lưu</button>
            <button type="button" onClick={() => setShowForm(false)} style={{ padding: '0.6rem 1.2rem', background: 'rgba(255,255,255,0.1)', border: '1px solid rgba(255,255,255,0.2)', borderRadius: '0.5rem', color: '#e2e8f0', cursor: 'pointer' }}>Hủy</button>
          </div>
        </form>
      )}

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ borderBottom: '1px solid rgba(255,255,255,0.1)' }}>
            {['ID', 'Tên lớp', 'Trạng thái', 'Hành động'].map(h => (
              <th key={h} style={{ padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.85rem' }}>{h}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {grades.map(g => (
            <tr key={g.gradeId} style={{ borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
              <td style={{ padding: '0.8rem 1rem', color: '#64748b' }}>{g.gradeId}</td>
              <td style={{ padding: '0.8rem 1rem', color: '#e2e8f0', fontWeight: 500 }}>{g.gradeName}</td>
              <td style={{ padding: '0.8rem 1rem' }}>
                <span style={{ padding: '0.2rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.78rem', fontWeight: 600,
                  background: g.status === 'Active' ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)',
                  color: g.status === 'Active' ? '#22c55e' : '#ef4444' }}>{g.status}</span>
              </td>
              <td style={{ padding: '0.8rem 1rem', display: 'flex', gap: '0.5rem' }}>
                <button onClick={() => startEdit(g)} style={{ padding: '0.3rem 0.8rem', background: 'rgba(56,189,248,0.2)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.8rem' }}>Sửa</button>
                <button onClick={() => del(g.gradeId)} style={{ padding: '0.3rem 0.8rem', background: 'rgba(239,68,68,0.2)', border: '1px solid rgba(239,68,68,0.3)', borderRadius: '0.3rem', color: '#ef4444', cursor: 'pointer', fontSize: '0.8rem' }}>Xóa</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

