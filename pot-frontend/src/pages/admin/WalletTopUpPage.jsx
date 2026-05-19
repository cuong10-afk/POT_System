import { useState } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

export default function WalletTopUpPage() {
  const [userId, setUserId] = useState('');
  const [amount, setAmount] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await api.post('/wallet/topup', { userId: +userId, amount: +amount });
      toast.success('Nạp ví thành công');
      setUserId('');
      setAmount('');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Lỗi');
    } finally { setLoading(false); }
  };

  return (
    <div style={{ padding: '2rem', maxWidth: 480, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', marginBottom: '1rem' }}>Nạp ví Parent (Admin)</h1>
      <form onSubmit={submit} style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        <input required type="number" placeholder="Parent User ID" value={userId} onChange={e => setUserId(e.target.value)} style={{ padding: '0.6rem', borderRadius: '0.5rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9' }} />
        <input required type="number" placeholder="Số tiền (VND)" value={amount} onChange={e => setAmount(e.target.value)} style={{ padding: '0.6rem', borderRadius: '0.5rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9' }} />
        <button type="submit" disabled={loading} style={{ padding: '0.7rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: '#fff', fontWeight: 600, cursor: 'pointer' }}>
          {loading ? 'Đang nạp...' : 'Nạp tiền'}
        </button>
      </form>
    </div>
  );
}
