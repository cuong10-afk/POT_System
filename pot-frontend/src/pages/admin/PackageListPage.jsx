import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  h1: { color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1.5rem' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.75rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)' },
  input: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  btn: { padding: '0.5rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 },
};

const BLANK = { packageName: '', price: '', duration: '', status: 'Active' };

export default function AdminPackageListPage() {
  const [pkgs, setPkgs] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [form, setForm] = useState(BLANK);
  const pageSize = 12;

  const load = async () => {
    const { data } = await api.get(`/packages/admin/list?page=${page}&pageSize=${pageSize}`);
    setPkgs(data.data || []);
    setTotal(data.total || 0);
  };

  useEffect(() => { load(); }, [page]);

  const save = async (e) => {
    e.preventDefault();
    try {
      const body = { ...form, price: +form.price, duration: +form.duration };
      if (editId) {
        await api.put(`/packages/${editId}`, body);
        toast.success('Cập nhật gói thành công');
      } else {
        await api.post('/packages', body);
        toast.success('Thêm gói thành công');
      }
      load();
      setShowForm(false);
      setEditId(null);
      setForm(BLANK);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Thất bại');
    }
  };

  const startEdit = (p) => {
    setForm({
      packageName: p.packageName,
      price: String(p.price),
      duration: String(p.duration),
      status: (p.status || 'active').toLowerCase() === 'active' ? 'Active' : 'Inactive',
    });
    setEditId(p.packageId);
    setShowForm(true);
  };

  return (
    <div style={s.page}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={s.h1}>📦 Quản lý Gói học ({total})</h1>
        <button type="button" style={s.btn} onClick={() => { setShowForm(true); setEditId(null); setForm(BLANK); }}>+ Thêm gói</button>
      </div>

      {showForm && (
        <form onSubmit={save} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem', display: 'flex', gap: '0.8rem', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <input required style={{ ...s.input, flex: 1, minWidth: 180 }} placeholder="Tên gói" value={form.packageName} onChange={e => setForm(f => ({ ...f, packageName: e.target.value }))} />
          <input required type="number" style={{ ...s.input, width: 120 }} placeholder="Giá (VNĐ)" value={form.price} onChange={e => setForm(f => ({ ...f, price: e.target.value }))} />
          <input required type="number" style={{ ...s.input, width: 100 }} placeholder="Ngày" value={form.duration} onChange={e => setForm(f => ({ ...f, duration: e.target.value }))} />
          <select style={s.input} value={form.status} onChange={e => setForm(f => ({ ...f, status: e.target.value }))}>
            <option value="Active">Active</option>
            <option value="Inactive">Inactive</option>
          </select>
          <button type="submit" style={{ ...s.btn, background: '#22c55e' }}>Lưu</button>
          <button type="button" onClick={() => setShowForm(false)} style={{ padding: '0.5rem 1rem', background: 'transparent', border: '1px solid rgba(100,116,139,0.4)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
        </form>
      )}

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>{['ID', 'Tên gói', 'Giá', 'Thời hạn', 'Trạng thái', 'Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr>
        </thead>
        <tbody>
          {pkgs.map(p => (
            <tr key={p.packageId}>
              <td style={s.td}>{p.packageId}</td>
              <td style={s.td}>{p.packageName}</td>
              <td style={{ ...s.td, color: '#22c55e', fontWeight: 600 }}>{Number(p.price).toLocaleString('vi-VN')}đ</td>
              <td style={s.td}>{p.duration} ngày</td>
              <td style={s.td}>{p.status}</td>
              <td style={s.td}>
                <button type="button" onClick={() => startEdit(p)} style={{ padding: '0.25rem 0.6rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.78rem' }}>Sửa</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {total > pageSize && (
        <div style={{ marginTop: '1rem', display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
          <button type="button" disabled={page <= 1} onClick={() => setPage(p => p - 1)}>Trước</button>
          <span style={{ color: '#94a3b8' }}>Trang {page}</span>
          <button type="button" disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)}>Sau</button>
        </div>
      )}
    </div>
  );
}
