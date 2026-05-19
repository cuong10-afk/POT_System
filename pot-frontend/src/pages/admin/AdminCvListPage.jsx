import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';
import toast from 'react-hot-toast';

export default function AdminCvListPage() {
  const [list, setList] = useState([]);

  const load = () => api.get('/cv').then(r => setList(unwrap(r) || []));

  useEffect(() => { load(); }, []);

  const setStatus = async (cvId, status) => {
    try {
      await api.patch(`/cv/${cvId}/status`, { status });
      toast.success('Đã cập nhật');
      load();
    } catch { toast.error('Lỗi'); }
  };

  return (
    <div style={{ padding: '2rem', maxWidth: 900, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', marginBottom: '1rem' }}>Duyệt CV Mentor</h1>
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>{['ID', 'User', 'File', 'Trạng thái', 'Thao tác'].map(h => (
            <th key={h} style={{ textAlign: 'left', padding: '0.5rem', color: '#64748b', borderBottom: '1px solid rgba(255,255,255,0.1)' }}>{h}</th>
          ))}</tr>
        </thead>
        <tbody>
          {list.map(c => (
            <tr key={c.cvId}>
              <td style={{ padding: '0.5rem', color: '#e2e8f0' }}>{c.cvId}</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{c.userId}</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}><a href={c.filePath} target="_blank" rel="noreferrer" style={{ color: '#38bdf8' }}>{c.filePath}</a></td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{c.status}</td>
              <td style={{ padding: '0.5rem' }}>
                {c.status === 'Pending' && (
                  <>
                    <button type="button" onClick={() => setStatus(c.cvId, 'Approved')} style={{ marginRight: 4, color: '#22c55e', background: 'none', border: 'none', cursor: 'pointer' }}>Duyệt</button>
                    <button type="button" onClick={() => setStatus(c.cvId, 'Rejected')} style={{ color: '#ef4444', background: 'none', border: 'none', cursor: 'pointer' }}>Từ chối</button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
