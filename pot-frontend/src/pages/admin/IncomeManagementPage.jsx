import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';

const s = {
  page: { padding: '2rem', maxWidth: 1000, margin: '0 auto' },
  h1: { color: '#22c55e', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1rem' },
  select: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9' },
};

function BarChart({ labels, data }) {
  const max = Math.max(...data, 1);
  return (
    <div style={{ display: 'flex', alignItems: 'flex-end', gap: '0.5rem', height: 220, marginTop: '1.5rem', padding: '0 0.5rem' }}>
      {labels.map((label, i) => (
        <div key={label + i} style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '0.35rem' }}>
          <div style={{
            width: '100%', maxWidth: 48, height: `${(data[i] / max) * 180}px`,
            minHeight: data[i] > 0 ? 4 : 0,
            background: 'linear-gradient(180deg,#22c55e,#0ea5e9)', borderRadius: '0.35rem 0.35rem 0 0',
          }} title={`${Number(data[i]).toLocaleString('vi-VN')}đ`} />
          <span style={{ fontSize: '0.65rem', color: '#64748b', textAlign: 'center' }}>{label}</span>
        </div>
      ))}
    </div>
  );
}

export default function IncomeManagementPage() {
  const now = new Date();
  const [filterType, setFilterType] = useState('year');
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [week, setWeek] = useState(1);
  const [chart, setChart] = useState({ labels: [], data: [], totalIncome: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    const q = new URLSearchParams({ filterType, year, month, week });
    api.get(`/transactions/income?${q}`)
      .then(r => setChart(r.data))
      .finally(() => setLoading(false));
  }, [filterType, year, month, week]);

  return (
    <div style={s.page}>
      <h1 style={s.h1}>💰 Quản lý Doanh thu</h1>
      <p style={{ color: '#94a3b8', marginBottom: '1.5rem' }}>
        Tổng doanh thu (Completed):{' '}
        <strong style={{ color: '#22c55e', fontSize: '1.25rem' }}>
          {Number(chart.totalIncome || 0).toLocaleString('vi-VN')}đ
        </strong>
      </p>

      <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', marginBottom: '1rem' }}>
        <select style={s.select} value={filterType} onChange={e => setFilterType(e.target.value)}>
          <option value="year">Theo năm</option>
          <option value="month">Theo tháng</option>
          <option value="week">Theo tuần</option>
        </select>
        <input type="number" style={s.select} value={year} onChange={e => setYear(+e.target.value)} />
        {filterType === 'month' && (
          <select style={s.select} value={month} onChange={e => setMonth(+e.target.value)}>
            {Array.from({ length: 12 }, (_, i) => i + 1).map(m => (
              <option key={m} value={m}>Tháng {m}</option>
            ))}
          </select>
        )}
        {filterType === 'week' && (
          <input type="number" style={s.select} min={1} max={53} value={week} onChange={e => setWeek(+e.target.value)} placeholder="Tuần" />
        )}
      </div>

      {loading ? (
        <p style={{ color: '#94a3b8' }}>Đang tải biểu đồ...</p>
      ) : (
        <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', padding: '1.5rem' }}>
          <BarChart labels={chart.labels || []} data={chart.data || []} />
        </div>
      )}
    </div>
  );
}
