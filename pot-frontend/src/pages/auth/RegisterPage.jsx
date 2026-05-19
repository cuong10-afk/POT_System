import { useState, useCallback } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';
import { getHomePathForRole } from '../../utils/roleRedirect';
import './Auth.css';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '', email: '', password: '', phone: '', role: 'Student', verificationCode: '',
  });
  const [loading, setLoading] = useState(false);
  const [sendingCode, setSendingCode] = useState(false);
  const [emailHint, setEmailHint] = useState('');

  const checkEmail = useCallback(async (email) => {
    if (!email?.includes('@')) { setEmailHint(''); return; }
    try {
      const { data } = await api.get(`/auth/check-email?email=${encodeURIComponent(email.trim())}`);
      const available = data?.data?.available ?? data?.available;
      setEmailHint(available ? '✓ Email có thể dùng' : '✗ Email đã được đăng ký');
    } catch { setEmailHint(''); }
  }, []);

  const sendCode = async () => {
    if (!form.email.trim()) return toast.error('Nhập email trước');
    setSendingCode(true);
    try {
      const { data } = await api.post('/auth/send-verification', { email: form.email.trim(), purpose: 'register' });
      const body = data?.data ?? data;
      if (body?.devCode) {
        toast.success(`Email chưa gửi được — mã thử: ${body.devCode}`, { duration: 12000 });
      } else {
        toast.success(body?.message || 'Đã gửi mã xác minh — kiểm tra hộp thư (cả spam)');
      }
    } catch (err) {
      toast.error(err.response?.data?.message || 'Không gửi được mã');
    } finally { setSendingCode(false); }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const user = await register(form);
      toast.success('Đăng ký thành công!');
      navigate(getHomePathForRole(user.role));
    } catch (err) {
      toast.error(err.response?.data?.message || 'Đăng ký thất bại');
    } finally { setLoading(false); }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <div className="auth-logo"><h1>🎓 POT System</h1></div>
        <h2>Đăng ký tài khoản</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Họ và tên</label>
            <input required value={form.fullName}
              onChange={e => setForm(f => ({ ...f, fullName: e.target.value }))}
              placeholder="Nguyễn Văn A" />
          </div>
          <div className="form-group">
            <label>Email</label>
            <input type="email" required value={form.email}
              onChange={e => { setForm(f => ({ ...f, email: e.target.value })); checkEmail(e.target.value); }}
              onBlur={e => checkEmail(e.target.value)} />
            {emailHint && <small style={{ color: emailHint.startsWith('✓') ? '#22c55e' : '#f87171', display: 'block', marginTop: 4 }}>{emailHint}</small>}
          </div>
          <div className="form-group">
            <label>Mã xác minh email</label>
            <div style={{ display: 'flex', gap: '0.5rem' }}>
              <input required maxLength={6} value={form.verificationCode}
                onChange={e => setForm(f => ({ ...f, verificationCode: e.target.value }))}
                placeholder="6 số" style={{ flex: 1 }} />
              <button type="button" onClick={sendCode} disabled={sendingCode} className="btn-primary" style={{ whiteSpace: 'nowrap', padding: '0 1rem' }}>
                {sendingCode ? '...' : 'Gửi mã'}
              </button>
            </div>
          </div>
          <div className="form-group">
            <label>Mật khẩu</label>
            <input type="password" required minLength={6} value={form.password}
              onChange={e => setForm(f => ({ ...f, password: e.target.value }))} />
          </div>
          <div className="form-group">
            <label>Số điện thoại</label>
            <input value={form.phone} onChange={e => setForm(f => ({ ...f, phone: e.target.value }))} />
          </div>
          <div className="form-group">
            <label>Vai trò</label>
            <select value={form.role} onChange={e => setForm(f => ({ ...f, role: e.target.value }))}>
              <option value="Student">Học sinh</option>
              <option value="Parent">Phụ huynh</option>
            </select>
          </div>
          <button type="submit" className="btn-primary" disabled={loading}>
            {loading ? 'Đang đăng ký...' : 'Đăng ký'}
          </button>
        </form>
        <p className="auth-footer">Đã có tài khoản? <Link to="/login">Đăng nhập</Link></p>
      </div>
    </div>
  );
}
