import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  h1: { color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1.5rem' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.8rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)', verticalAlign: 'middle' },
  badge: (color) => ({ padding: '0.2rem 0.7rem', borderRadius: '0.3rem', fontSize: '0.75rem', fontWeight: 600, background: color === 'green' ? 'rgba(34,197,94,0.2)' : color === 'blue' ? 'rgba(56,189,248,0.2)' : 'rgba(100,116,139,0.2)', color: color === 'green' ? '#22c55e' : color === 'blue' ? '#38bdf8' : '#94a3b8' }),
  btn: (color) => ({ padding: '0.3rem 0.8rem', background: `rgba(${color},0.15)`, border: `1px solid rgba(${color},0.3)`, borderRadius: '0.3rem', cursor: 'pointer', fontSize: '0.8rem', fontWeight: 500 }),
  input: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none', minWidth: 200 },
  select: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
};

export default function UserListPage() {
  const [users,   setUsers]  = useState([]);
  const [total,   setTotal]  = useState(0);
  const [filter,  setFilter] = useState({ search: '', role: '', status: '' });
  const [page,    setPage]   = useState(1);
  const [showCreate, setShowCreate] = useState(false);
  const [createForm, setCreateForm] = useState({ fullName: '', email: '', password: '', phone: '', role: 'Student' });
  const pageSize = 15;

  const load = async () => {
    const { data } = await api.get(`/users?search=${filter.search}&role=${filter.role}&status=${filter.status}&page=${page}&pageSize=${pageSize}`);
    setUsers(data.data || []); setTotal(data.total || 0);
  };

  useEffect(() => { load(); }, [filter, page]);

  const toggleStatus = async (u) => {
    try {
      await api.patch(`/users/${u.userId}/status`, { status: u.status === 'Active' ? 'Inactive' : 'Active' });
      toast.success('Cập nhật thành công'); load();
    } catch { toast.error('Thất bại'); }
  };

  const del = async (id) => {
    if (!confirm('Xóa người dùng này?')) return;
    try { await api.delete(`/users/${id}`); toast.success('Đã xóa'); load(); }
    catch (err) { toast.error(err.response?.data?.message || 'Không thể xóa'); }
  };

  const createUser = async (e) => {
    e.preventDefault();
    try {
      await api.post('/users', createForm);
      toast.success('Tạo người dùng thành công');
      setShowCreate(false);
      setCreateForm({ fullName: '', email: '', password: '', phone: '', role: 'Student' });
      load();
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const roleColor = (r) => r === 'Admin' ? 'blue' : r === 'Student' ? 'green' : 'gray';

  return (
    <div style={s.page}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
        <h1 style={{ ...s.h1, marginBottom: 0 }}>👥 Quản lý Người dùng ({total})</h1>
        <button type="button" onClick={() => setShowCreate(true)} style={{ padding: '0.5rem 1rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer', fontWeight: 600 }}>+ Tạo user</button>
      </div>
      {showCreate && (
        <form onSubmit={createUser} style={{ background: 'rgba(255,255,255,0.05)', padding: '1rem', borderRadius: '0.75rem', marginBottom: '1rem', display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
          <input required placeholder="Họ tên" value={createForm.fullName} onChange={e => setCreateForm(f => ({ ...f, fullName: e.target.value }))} style={s.input} />
          <input required type="email" placeholder="Email" value={createForm.email} onChange={e => setCreateForm(f => ({ ...f, email: e.target.value }))} style={s.input} />
          <input required type="password" placeholder="Mật khẩu" value={createForm.password} onChange={e => setCreateForm(f => ({ ...f, password: e.target.value }))} style={s.input} />
          <select value={createForm.role} onChange={e => setCreateForm(f => ({ ...f, role: e.target.value }))} style={s.select}>
            {['Student','Parent','Mentor','Content Manager','Content Approver','Admin'].map(r => <option key={r} value={r}>{r}</option>)}
          </select>
          <button type="submit" style={{ padding: '0.5rem 1rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer' }}>Lưu</button>
          <button type="button" onClick={() => setShowCreate(false)} style={{ padding: '0.5rem 1rem', background: 'transparent', border: '1px solid #64748b', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
        </form>
      )}

      <div style={{ display: 'flex', gap: '0.8rem', marginBottom: '1.2rem', flexWrap: 'wrap' }}>
        <input style={s.input} placeholder="Tìm tên / email..." value={filter.search}
          onChange={e => { setFilter(f => ({ ...f, search: e.target.value })); setPage(1); }} />
        <select style={s.select} value={filter.role} onChange={e => { setFilter(f => ({ ...f, role: e.target.value })); setPage(1); }}>
          <option value="">Tất cả role</option>
          {['Admin','Student','Parent','Mentor','Content Manager','Content Approver'].map(r => <option key={r} value={r}>{r}</option>)}
        </select>
        <select style={s.select} value={filter.status} onChange={e => { setFilter(f => ({ ...f, status: e.target.value })); setPage(1); }}>
          <option value="">Tất cả trạng thái</option>
          <option value="Active">Active</option>
          <option value="Inactive">Inactive</option>
        </select>
      </div>

      <div style={{ overflowX: 'auto' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr>{['ID','Họ tên','Email','Role','Trạng thái','Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr>
          </thead>
          <tbody>
            {users.map(u => (
              <tr key={u.userId}>
                <td style={{ ...s.td, color: '#64748b', fontSize: '0.85rem' }}>{u.userId}</td>
                <td style={s.td}>{u.fullName}</td>
                <td style={{ ...s.td, color: '#94a3b8', fontSize: '0.85rem' }}>{u.email}</td>
                <td style={s.td}><span style={s.badge(roleColor(u.role))}>{u.role}</span></td>
                <td style={s.td}><span style={s.badge(u.status === 'Active' ? 'green' : 'gray')}>{u.status}</span></td>
                <td style={s.td}>
                  <button onClick={() => toggleStatus(u)} style={{ ...s.btn(u.status === 'Active' ? '239,68,68' : '34,197,94'), color: u.status === 'Active' ? '#ef4444' : '#22c55e', marginRight: '0.3rem' }}>
                    {u.status === 'Active' ? 'Khóa' : 'Mở'}
                  </button>
                  <button onClick={() => del(u.userId)} style={{ ...s.btn('239,68,68'), color: '#ef4444' }}>Xóa</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Pagination */}
      <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '1.5rem' }}>
        <button disabled={page === 1} onClick={() => setPage(p => p - 1)}
          style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page === 1 ? 'not-allowed' : 'pointer', opacity: page === 1 ? 0.4 : 1 }}>
          ← Trước
        </button>
        <span style={{ padding: '0.4rem 1rem', color: '#94a3b8' }}>Trang {page} / {Math.ceil(total / pageSize) || 1}</span>
        <button disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)}
          style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page * pageSize >= total ? 'not-allowed' : 'pointer', opacity: page * pageSize >= total ? 0.4 : 1 }}>
          Sau →
        </button>
      </div>
    </div>
  );
}

