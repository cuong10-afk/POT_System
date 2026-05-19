import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';
import PageShell from '../../components/ui/PageShell';
import Pagination from '../../components/ui/Pagination';
import EmptyState from '../../components/ui/EmptyState';

function statusBadge(status) {
  if (status === 'Completed' || status === 'Approved') return 'badge-success';
  if (status === 'Rejected' || status === 'Failed') return 'badge-danger';
  return 'badge-warning';
}

export default function TransactionListPage() {
  const [txns, setTxns] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const pageSize = 12;

  const load = async () => {
    const { data } = await api.get(`/transactions?page=${page}&pageSize=${pageSize}`);
    setTxns(data.data || []);
    setTotal(data.total || 0);
  };

  useEffect(() => { load(); }, [page]);

  const approve = async (id) => {
    try {
      await api.patch(`/transactions/${id}/approve`);
      toast.success('Đã duyệt');
      load();
    } catch {
      toast.error('Thất bại');
    }
  };

  const reject = async (id) => {
    try {
      await api.patch(`/transactions/${id}/reject`);
      toast.success('Đã từ chối');
      load();
    } catch {
      toast.error('Thất bại');
    }
  };

  return (
    <PageShell title={`💰 Quản lý Giao dịch (${total})`} subtitle="Duyệt và theo dõi giao dịch hệ thống" wide>
      {txns.length === 0 ? (
        <EmptyState icon="💳" title="Chưa có giao dịch" />
      ) : (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                {['ID', 'User', 'Số tiền', 'Phương thức', 'Ngày', 'Trạng thái', 'Thao tác'].map(h => (
                  <th key={h}>{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {txns.map(t => (
                <tr key={t.transactionId}>
                  <td style={{ color: 'var(--text-dim)' }}>{t.transactionId}</td>
                  <td>{t.userId}</td>
                  <td style={{ color: '#22c55e', fontWeight: 700 }}>{t.amount?.toLocaleString('vi-VN')}đ</td>
                  <td style={{ color: 'var(--text-muted)' }}>{t.paymentMethod || '—'}</td>
                  <td style={{ color: 'var(--text-dim)', fontSize: '0.82rem' }}>
                    {t.transactionDate ? new Date(t.transactionDate).toLocaleDateString('vi-VN') : '—'}
                  </td>
                  <td><span className={statusBadge(t.status)}>{t.status}</span></td>
                  <td>
                    {t.status === 'Pending' && (
                      <>
                        <button type="button" className="btn btn-success btn-sm" style={{ marginRight: '0.35rem' }} onClick={() => approve(t.transactionId)}>Duyệt</button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => reject(t.transactionId)}>Từ chối</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <Pagination page={page} pageSize={pageSize} total={total} onPageChange={setPage} />
    </PageShell>
  );
}
