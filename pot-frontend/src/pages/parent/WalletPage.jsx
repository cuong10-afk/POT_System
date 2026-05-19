/**
 * WalletPage.jsx — Ví phụ huynh + nạp VNPay
 */
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap, apiMessage } from '../../api/apiHelpers';
import toast from 'react-hot-toast';

const QUICK = [50000, 100000, 200000, 500000];
const fmt = (n) => (n || 0).toLocaleString('vi-VN');

export default function WalletPage() {
  const [wallet, setWallet] = useState(null);
  const [txns, setTxns] = useState([]);
  const [amount, setAmount] = useState('');
  const [topping, setTopping] = useState(false);
  const [showForm, setShowForm] = useState(false);

  const load = () => {
    api.get('/wallet/my').then((r) => setWallet(unwrap(r) || r.data));
    api.get('/wallet/my/transactions?pageSize=20').then((r) => {
      const d = unwrap(r);
      setTxns(d?.data ?? (Array.isArray(d) ? d : []));
    });
  };

  useEffect(() => { load(); }, []);

  const topupVnpay = async (e) => {
    e.preventDefault();
    const n = parseInt(amount.replace(/\D/g, ''), 10);
    if (!n || n < 10000) return toast.error('Tối thiểu 10,000đ');
    setTopping(true);
    try {
      const res = await api.post('/wallet/vnpay/create', { amount: n });
      const data = unwrap(res);
      if (data?.paymentUrl) {
        window.location.href = data.paymentUrl;
      } else {
        toast.error('Không tạo được link thanh toán');
      }
    } catch (err) {
      toast.error(apiMessage(err));
    } finally {
      setTopping(false);
    }
  };

  const inp = { flex: 1, padding: '0.7rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.6rem', color: '#f1f5f9', outline: 'none' };

  return (
    <div style={{ padding: '2rem', maxWidth: 680, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', fontSize: '1.4rem', fontWeight: 700, marginBottom: '1.5rem' }}>💳 Ví của tôi</h1>

      <div style={{ background: 'linear-gradient(135deg,rgba(14,165,233,0.2),rgba(99,102,241,0.2))', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '1.2rem', padding: '2rem', marginBottom: '1.5rem', textAlign: 'center' }}>
        <p style={{ color: '#94a3b8', marginBottom: '0.3rem', fontSize: '0.85rem' }}>Số dư hiện tại</p>
        <p style={{ fontSize: '2.8rem', fontWeight: 900, color: '#22c55e', margin: '0 0 1.2rem' }}>{fmt(wallet?.balance)}đ</p>
        <button type="button" onClick={() => setShowForm((s) => !s)} style={{ padding: '0.6rem 1.5rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.6rem', color: 'white', fontWeight: 600, cursor: 'pointer' }}>
          + Nạp tiền (VNPay)
        </button>
      </div>

      {showForm && (
        <form onSubmit={topupVnpay} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.12)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem' }}>
          <h3 style={{ color: '#e2e8f0', fontSize: '1rem', marginBottom: '1rem' }}>Nạp tiền qua VNPay</h3>
          <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1rem' }}>
            {QUICK.map((a) => (
              <button key={a} type="button" onClick={() => setAmount(String(a))} style={{ padding: '0.4rem 0.9rem', borderRadius: '0.4rem', cursor: 'pointer', border: '1px solid rgba(255,255,255,0.15)', background: amount === String(a) ? 'rgba(56,189,248,0.3)' : 'transparent', color: '#94a3b8' }}>
                {fmt(a)}đ
              </button>
            ))}
          </div>
          <div style={{ display: 'flex', gap: '0.8rem' }}>
            <input value={amount} onChange={(e) => setAmount(e.target.value.replace(/\D/g, ''))} placeholder="Số tiền..." style={inp} />
            <button type="submit" disabled={topping} style={{ padding: '0.7rem 1.5rem', background: '#22c55e', border: 'none', borderRadius: '0.6rem', color: 'white', fontWeight: 600, cursor: 'pointer' }}>
              {topping ? '...' : 'Thanh toán'}
            </button>
          </div>
          <p style={{ color: '#475569', fontSize: '0.78rem', marginTop: '0.6rem' }}>Bạn sẽ được chuyển sang cổng VNPay (sandbox).</p>
        </form>
      )}

      <h2 style={{ color: '#e2e8f0', fontSize: '1rem', fontWeight: 700, marginBottom: '0.8rem' }}>📜 Lịch sử ví</h2>
      {txns.length === 0 ? (
        <p style={{ color: '#475569', textAlign: 'center', padding: '2rem' }}>Chưa có giao dịch</p>
      ) : (
        txns.map((t) => (
          <div key={t.transactionId} style={{ background: 'rgba(255,255,255,0.04)', borderRadius: '0.7rem', padding: '0.9rem 1.2rem', marginBottom: '0.5rem', display: 'flex', justifyContent: 'space-between' }}>
            <div>
              <p style={{ color: '#e2e8f0', margin: 0, fontSize: '0.875rem' }}>{t.transactionType || 'Giao dịch'}</p>
              <p style={{ color: '#64748b', fontSize: '0.75rem' }}>{t.createdAt ? new Date(t.createdAt).toLocaleString('vi-VN') : ''}</p>
            </div>
            <div style={{ textAlign: 'right' }}>
              <p style={{ fontWeight: 700, color: t.transactionType === 'Purchase' ? '#ef4444' : '#22c55e', margin: 0 }}>{fmt(t.amount)}đ</p>
              <span style={{ fontSize: '0.7rem', color: '#94a3b8' }}>{t.status}</span>
            </div>
          </div>
        ))
      )}
      <div style={{ marginTop: '1rem', textAlign: 'center' }}>
        <Link to="/packages" style={{ color: '#38bdf8', textDecoration: 'none' }}>📦 Mua gói học →</Link>
      </div>
    </div>
  );
}

