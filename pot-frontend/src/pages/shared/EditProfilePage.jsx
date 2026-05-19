/**
 * EditProfilePage.jsx — Chỉnh sửa hồ sơ cá nhân
 * Thay thế: EditProfileServlet + editProfile.jsp
 */
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const inputStyle = { width: '100%', padding: '0.7rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.6rem', color: '#f1f5f9', fontSize: '0.95rem', outline: 'none', boxSizing: 'border-box' };

export default function EditProfilePage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName:       user?.fullName      || '',
    phone:          user?.phone         || '',
    dob:            user?.dob           || '',
    specialization: user?.specialization || '',
    imagePath:      user?.imagePath     || '',
  });
  const [loading, setLoading] = useState(false);
  const [pwForm, setPwForm] = useState({ oldPassword: '', newPassword: '', confirmPassword: '' });
  const [pwLoading, setPwLoading] = useState(false);

  const saveProfile = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await api.put(`/users/${user.userId}`, form);
      toast.success('Cập nhật hồ sơ thành công!');
      navigate('/profile');
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
    finally { setLoading(false); }
  };

  const changePassword = async (e) => {
    e.preventDefault();
    if (pwForm.newPassword !== pwForm.confirmPassword)
      return toast.error('Mật khẩu mới không khớp');
    if (pwForm.newPassword.length < 6)
      return toast.error('Mật khẩu phải ít nhất 6 ký tự');
    setPwLoading(true);
    try {
      await api.post('/auth/change-password', { oldPassword: pwForm.oldPassword, newPassword: pwForm.newPassword });
      toast.success('Đổi mật khẩu thành công!');
      setPwForm({ oldPassword: '', newPassword: '', confirmPassword: '' });
    } catch (err) { toast.error(err.response?.data?.message || 'Mật khẩu cũ không đúng'); }
    finally { setPwLoading(false); }
  };

  const box = { background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.2rem' };
  const label = { display: 'block', color: '#64748b', fontSize: '0.82rem', marginBottom: '0.4rem' };

  return (
    <div style={{ padding: '2rem', maxWidth: 580, margin: '0 auto' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1.5rem' }}>
        <button onClick={() => navigate('/profile')} style={{ background: 'none', border: 'none', color: '#38bdf8', cursor: 'pointer', fontSize: '0.9rem' }}>← Quay lại</button>
        <h1 style={{ color: '#38bdf8', fontSize: '1.3rem', fontWeight: 700 }}>✏️ Chỉnh sửa hồ sơ</h1>
      </div>

      {/* Profile Form */}
      <form onSubmit={saveProfile}>
        <div style={box}>
          <h3 style={{ color: '#e2e8f0', marginBottom: '1rem', fontSize: '1rem' }}>Thông tin cá nhân</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
            <div><label style={label}>Họ và tên *</label><input required style={inputStyle} value={form.fullName} onChange={e => setForm(f => ({ ...f, fullName: e.target.value }))} /></div>
            <div><label style={label}>Số điện thoại</label><input style={inputStyle} value={form.phone} onChange={e => setForm(f => ({ ...f, phone: e.target.value }))} /></div>
            <div><label style={label}>Ngày sinh</label><input type="date" style={inputStyle} value={form.dob} onChange={e => setForm(f => ({ ...f, dob: e.target.value }))} /></div>
            <div><label style={label}>Chuyên môn (Mentor)</label><input style={inputStyle} value={form.specialization} onChange={e => setForm(f => ({ ...f, specialization: e.target.value }))} placeholder="Toán, Lý, Hóa..." /></div>
            <div><label style={label}>URL ảnh đại diện</label><input style={inputStyle} value={form.imagePath} onChange={e => setForm(f => ({ ...f, imagePath: e.target.value }))} placeholder="https://..." /></div>
          </div>
        </div>
        <button type="submit" disabled={loading} style={{ width: '100%', padding: '0.8rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.6rem', color: 'white', fontWeight: 600, cursor: 'pointer', fontSize: '1rem', marginBottom: '1.2rem', opacity: loading ? 0.6 : 1 }}>
          {loading ? 'Đang lưu...' : 'Lưu thông tin'}
        </button>
      </form>

      {/* Change Password */}
      <form onSubmit={changePassword}>
        <div style={box}>
          <h3 style={{ color: '#e2e8f0', marginBottom: '1rem', fontSize: '1rem' }}>🔐 Đổi mật khẩu</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
            <div><label style={label}>Mật khẩu hiện tại</label><input type="password" required style={inputStyle} value={pwForm.oldPassword} onChange={e => setPwForm(f => ({ ...f, oldPassword: e.target.value }))} /></div>
            <div><label style={label}>Mật khẩu mới</label><input type="password" required minLength={6} style={inputStyle} value={pwForm.newPassword} onChange={e => setPwForm(f => ({ ...f, newPassword: e.target.value }))} /></div>
            <div><label style={label}>Xác nhận mật khẩu mới</label><input type="password" required style={inputStyle} value={pwForm.confirmPassword} onChange={e => setPwForm(f => ({ ...f, confirmPassword: e.target.value }))} /></div>
          </div>
        </div>
        <button type="submit" disabled={pwLoading} style={{ width: '100%', padding: '0.8rem', background: 'rgba(99,102,241,0.3)', border: '1px solid rgba(99,102,241,0.5)', borderRadius: '0.6rem', color: '#a5b4fc', fontWeight: 600, cursor: 'pointer', opacity: pwLoading ? 0.6 : 1 }}>
          {pwLoading ? 'Đang đổi...' : 'Đổi mật khẩu'}
        </button>
      </form>
    </div>
  );
}

