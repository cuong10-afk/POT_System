import { useSearchParams, Link } from 'react-router-dom';

const fmt = (n) => (n || 0).toLocaleString('vi-VN');

export default function PaymentResultPage() {
  const [params] = useSearchParams();
  const success = params.get('success') === '1';
  const amount = params.get('amount');
  const balance = params.get('balance');
  const message = params.get('message');

  return (
    <div style={{ padding: '2rem', maxWidth: 480, margin: '4rem auto', textAlign: 'center' }}>
      <div style={{ fontSize: '4rem', marginBottom: '1rem' }}>{success ? '✅' : '❌'}</div>
      <h1 style={{ color: success ? '#22c55e' : '#ef4444', marginBottom: '0.5rem' }}>
        {success ? 'Nạp tiền thành công' : 'Thanh toán thất bại'}
      </h1>
      {amount && success && <p style={{ color: '#94a3b8' }}>+{fmt(amount)}đ vào ví</p>}
      {balance && success && <p style={{ color: '#64748b', fontSize: '0.9rem' }}>Số dư mới: {fmt(balance)}đ</p>}
      {message && !success && <p style={{ color: '#94a3b8' }}>{decodeURIComponent(message)}</p>}
      <div style={{ marginTop: '2rem', display: 'flex', gap: '1rem', justifyContent: 'center' }}>
        <Link to="/wallet" style={{ padding: '0.6rem 1.2rem', background: '#0ea5e9', color: '#fff', borderRadius: '0.5rem', textDecoration: 'none' }}>Về ví</Link>
        <Link to="/packages" style={{ padding: '0.6rem 1.2rem', border: '1px solid rgba(255,255,255,0.2)', color: '#e2e8f0', borderRadius: '0.5rem', textDecoration: 'none' }}>Mua gói học</Link>
      </div>
    </div>
  );
}

