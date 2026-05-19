/**
 * AdminDashboardPage.jsx — Dashboard admin với thống kê tổng quan
 * Thay thế: incomeManagementAdm.jsp + SystemStatsChatServlet
 */
import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';

const StatCard = ({ icon, label, value, color, sub }) => (
  <div style={{
    background: 'rgba(255,255,255,0.05)', border: `1px solid ${color}33`,
    borderRadius: '1rem', padding: '1.5rem', display: 'flex', flexDirection: 'column', gap: '0.4rem',
    position: 'relative', overflow: 'hidden',
  }}>
    <div style={{ position: 'absolute', top: '1rem', right: '1.2rem', fontSize: '2rem', opacity: 0.2 }}>{icon}</div>
    <span style={{ color: '#64748b', fontSize: '0.8rem', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.05em' }}>{label}</span>
    <span style={{ color, fontSize: '2rem', fontWeight: 800, lineHeight: 1 }}>{value}</span>
    {sub && <span style={{ color: '#475569', fontSize: '0.78rem' }}>{sub}</span>}
  </div>
);

export default function AdminDashboardPage() {
  const [stats,    setStats]    = useState(null);
  const [users,    setUsers]    = useState(null);
  const [txns,     setTxns]     = useState([]);
  const [reports,  setReports]  = useState([]);
  const [loading,  setLoading]  = useState(true);

  const [income, setIncome] = useState(0);
  const [sysMsg, setSysMsg] = useState('');
  const [sysReply, setSysReply] = useState('');
  const [sysLoading, setSysLoading] = useState(false);

  useEffect(() => {
    Promise.allSettled([
      api.get('/users?pageSize=1').then(r => setUsers(r.data)),
      api.get('/transactions?pageSize=5').then(r => setTxns(r.data.data || [])),
      api.get('/questions/reports/list?pageSize=5').then(r => setReports(r.data.data || [])),
      api.get('/ai/stats-summary').then(r => setIncome(r.data.totalIncome || 0)).catch(() => {}),
    ]).finally(() => setLoading(false));
  }, []);

  if (loading) return (
    <div style={{ padding: '2rem', color: '#94a3b8', textAlign: 'center' }}>
      <div style={{ fontSize: '2rem', marginBottom: '1rem' }}>⚙️</div>
      <p>Đang tải dữ liệu...</p>
    </div>
  );

  const totalUsers = users?.total || 0;
  const totalTxns  = txns.length;
  const pendingReports = reports.filter(r => r.status === 'Pending').length;

  return (
    <div style={{ padding: '2rem', maxWidth: 1100, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', fontSize: '1.6rem', fontWeight: 800, marginBottom: '2rem' }}>
        📊 Admin Dashboard
      </h1>

      {/* Stats Grid */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(220px,1fr))', gap: '1rem', marginBottom: '2rem' }}>
        <StatCard icon="👥" label="Tổng người dùng" value={totalUsers} color="#38bdf8" sub="Tất cả roles" />
        <StatCard icon="💵" label="Tổng doanh thu" value={`${Number(income).toLocaleString('vi-VN')}đ`} color="#22c55e" sub="Giao dịch Completed" />
        <StatCard icon="💰" label="Giao dịch gần đây" value={totalTxns} color="#0ea5e9" sub="5 giao dịch mới nhất" />
        <StatCard icon="❗" label="Báo cáo chờ xử lý" value={pendingReports} color="#f59e0b" sub="Cần xem xét" />
        <StatCard icon="🤖" label="AI Chat" value="Gemini" color="#a78bfa" sub="Tích hợp sẵn" />
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
        {/* Recent Transactions */}
        <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem' }}>
          <h2 style={{ color: '#e2e8f0', fontSize: '1rem', fontWeight: 700, marginBottom: '1rem' }}>💰 Giao dịch gần đây</h2>
          {txns.length === 0 ? (
            <p style={{ color: '#475569', textAlign: 'center', padding: '1rem' }}>Chưa có giao dịch</p>
          ) : txns.map(t => (
            <div key={t.transactionId} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.6rem 0', borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
              <div>
                <p style={{ color: '#e2e8f0', fontSize: '0.85rem', margin: 0 }}>ID #{t.transactionId}</p>
                <p style={{ color: '#64748b', fontSize: '0.75rem', margin: 0 }}>{t.paymentMethod}</p>
              </div>
              <div style={{ textAlign: 'right' }}>
                <p style={{ color: '#22c55e', fontWeight: 700, fontSize: '0.9rem', margin: 0 }}>{(t.amount || 0).toLocaleString('vi-VN')}đ</p>
                <span style={{ padding: '0.1rem 0.5rem', borderRadius: '0.3rem', fontSize: '0.7rem', fontWeight: 600, background: t.status === 'Approved' ? 'rgba(34,197,94,0.2)' : t.status === 'Rejected' ? 'rgba(239,68,68,0.2)' : 'rgba(250,204,21,0.2)', color: t.status === 'Approved' ? '#22c55e' : t.status === 'Rejected' ? '#ef4444' : '#facc15' }}>{t.status}</span>
              </div>
            </div>
          ))}
          <a href="/admin/transactions" style={{ display: 'block', textAlign: 'center', color: '#38bdf8', fontSize: '0.82rem', marginTop: '0.8rem', textDecoration: 'none' }}>Xem tất cả →</a>
        </div>

        {/* Recent Reports */}
        <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem' }}>
          <h2 style={{ color: '#e2e8f0', fontSize: '1rem', fontWeight: 700, marginBottom: '1rem' }}>❗ Báo cáo câu hỏi</h2>
          {reports.length === 0 ? (
            <p style={{ color: '#475569', textAlign: 'center', padding: '1rem' }}>Không có báo cáo nào</p>
          ) : reports.map(r => (
            <div key={r.reportId} style={{ padding: '0.6rem 0', borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
              <p style={{ color: '#e2e8f0', fontSize: '0.82rem', margin: '0 0 0.2rem' }}>
                Câu hỏi #{r.questionId}
              </p>
              <p style={{ color: '#94a3b8', fontSize: '0.75rem', margin: 0, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{r.reason}</p>
            </div>
          ))}
          <a href="/admin/reports" style={{ display: 'block', textAlign: 'center', color: '#38bdf8', fontSize: '0.82rem', marginTop: '0.8rem', textDecoration: 'none' }}>Xem tất cả →</a>
        </div>
      </div>

      {/* System stats chat — systemChat.jsp */}
      <div style={{ marginTop: '1.5rem', background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(167,139,250,0.25)', borderRadius: '1rem', padding: '1.5rem' }}>
        <h2 style={{ color: '#a78bfa', fontSize: '1rem', fontWeight: 700, marginBottom: '0.75rem' }}>🤖 Hỏi đáp thống kê hệ thống</h2>
        <form onSubmit={async (e) => {
          e.preventDefault();
          if (!sysMsg.trim()) return;
          setSysLoading(true);
          setSysReply('');
          try {
            const { data } = await api.post('/ai/system-chat', { message: sysMsg });
            setSysReply(data.reply || data.data?.reply || '—');
          } catch {
            setSysReply('Không kết nối được AI.');
          } finally { setSysLoading(false); }
        }} style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.75rem' }}>
          <input value={sysMsg} onChange={e => setSysMsg(e.target.value)} placeholder="VD: Tổng doanh thu tháng này?" style={{ flex: 1, padding: '0.6rem', borderRadius: '0.5rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9' }} />
          <button type="submit" disabled={sysLoading} style={{ padding: '0.6rem 1rem', background: '#a78bfa', border: 'none', borderRadius: '0.5rem', color: '#1e1b4b', fontWeight: 600, cursor: 'pointer' }}>
            {sysLoading ? '...' : 'Hỏi'}
          </button>
        </form>
        {sysReply && <p style={{ color: '#cbd5e1', fontSize: '0.9rem', lineHeight: 1.6, margin: 0, whiteSpace: 'pre-wrap' }}>{sysReply}</p>}
      </div>

      {/* Quick links */}
      <div style={{ marginTop: '1.5rem', background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem' }}>
        <h2 style={{ color: '#e2e8f0', fontSize: '1rem', fontWeight: 700, marginBottom: '1rem' }}>⚡ Quản lý nhanh</h2>
        <div style={{ display: 'flex', gap: '0.8rem', flexWrap: 'wrap' }}>
          {[
            { to: '/admin/grades',       label: '🎓 Lớp học' },
            { to: '/admin/subjects',     label: '📖 Môn học' },
            { to: '/admin/chapters',     label: '📑 Chương' },
            { to: '/admin/questions',    label: '❓ Câu hỏi' },
            { to: '/admin/tests',        label: '📝 Đề thi' },
            { to: '/admin/users',        label: '👥 Người dùng' },
            { to: '/admin/packages',     label: '📦 Gói học' },
            { to: '/admin/transactions', label: '💰 Giao dịch' },
            { to: '/admin/income',       label: '📈 Doanh thu' },
            { to: '/admin/reports',      label: '❗ Báo cáo' },
          ].map(l => (
            <a key={l.to} href={l.to} style={{ padding: '0.5rem 1rem', background: 'rgba(56,189,248,0.1)', border: '1px solid rgba(56,189,248,0.2)', borderRadius: '0.5rem', color: '#38bdf8', textDecoration: 'none', fontSize: '0.85rem', fontWeight: 500, transition: 'background 0.15s' }}>
              {l.label}
            </a>
          ))}
        </div>
      </div>
    </div>
  );
}

