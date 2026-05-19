import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';

export default function WalletTransactionsPage() {
  const [txns, setTxns] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [status, setStatus] = useState('');

  useEffect(() => {
    api.get(`/wallet/admin/transactions?page=${page}&pageSize=15&status=${status}`)
      .then(r => {
        const d = unwrap(r);
        setTxns(d?.data || []);
        setTotal(d?.total || 0);
      });
  }, [page, status]);

  return (
    <div style={{ padding: '2rem', maxWidth: 1000, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', marginBottom: '1rem' }}>Giao dịch ví ({total})</h1>
      <select value={status} onChange={e => { setStatus(e.target.value); setPage(1); }} style={{ marginBottom: '1rem', padding: '0.5rem' }}>
        <option value="">Tất cả</option>
        <option value="Completed">Completed</option>
        <option value="Pending">Pending</option>
        <option value="Failed">Failed</option>
      </select>
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>{['ID', 'Số tiền', 'Loại', 'Trạng thái', 'Ngày'].map(h => (
            <th key={h} style={{ textAlign: 'left', padding: '0.5rem', color: '#64748b', borderBottom: '1px solid rgba(255,255,255,0.1)' }}>{h}</th>
          ))}</tr>
        </thead>
        <tbody>
          {txns.map(t => (
            <tr key={t.transactionId}>
              <td style={{ padding: '0.5rem', color: '#e2e8f0' }}>{t.transactionId}</td>
              <td style={{ padding: '0.5rem', color: '#22c55e' }}>{(t.amount || 0).toLocaleString('vi-VN')}đ</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{t.transactionType}</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{t.status}</td>
              <td style={{ padding: '0.5rem', color: '#64748b', fontSize: '0.85rem' }}>{t.createdAt ? new Date(t.createdAt).toLocaleString('vi-VN') : '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
