import { useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { apiMessage } from '../../api/apiHelpers';
import toast from 'react-hot-toast';
import './Auth.css';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [sent, setSent] = useState(false);
  const [devCode, setDevCode] = useState('');

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await api.post('/auth/forgot-password', { email });
      setSent(true);
      toast.success(res.data?.message || 'Đã gửi mã xác minh — kiểm tra hộp thư');
    } catch (err) {
      const dev = err.response?.data?.errors?.devCode;
      if (dev) {
        setSent(true);
        setDevCode(dev);
        toast.error('Không gửi email — dùng mã dev bên dưới');
      } else {
        toast.error(apiMessage(err));
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h2>Quên mật khẩu</h2>
        {sent ? (
          <>
            <p style={{ color: '#94a3b8', fontSize: '0.9rem' }}>Kiểm tra email của bạn. Mã hết hạn sau 5 phút.</p>
            {devCode && <p style={{ color: '#facc15', fontSize: '0.85rem' }}>Dev OTP: <strong>{devCode}</strong></p>}
            <Link to={`/reset-password?email=${encodeURIComponent(email)}`} className="btn-primary" style={{ display: 'inline-block', marginTop: '1rem', textAlign: 'center' }}>
              Nhập mã đặt lại MK
            </Link>
          </>
        ) : (
          <form onSubmit={submit}>
            <div className="form-group">
              <label>Email</label>
              <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} placeholder="email@example.com" />
            </div>
            <button type="submit" className="btn-primary" disabled={loading}>{loading ? 'Đang gửi...' : 'Gửi mã'}</button>
          </form>
        )}
        <p className="auth-footer"><Link to="/login">← Đăng nhập</Link></p>
      </div>
    </div>
  );
}

