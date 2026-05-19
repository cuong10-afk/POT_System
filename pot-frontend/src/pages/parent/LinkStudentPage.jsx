/**
 * LinkStudentPage.jsx — Phụ huynh liên kết học sinh
 * Thay thế: LinkStudentServletlprv + ListLinkedStudentsServletlprv
 */
import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import { useAuth } from '../../context/AuthContext';
import toast from 'react-hot-toast';

export default function LinkStudentPage() {
  const { user } = useAuth();
  const [students,  setStudents]  = useState([]);
  const [email,     setEmail]     = useState('');
  const [searching, setSearching] = useState(false);
  const [found,     setFound]     = useState(null);
  const [linking,   setLinking]   = useState(false);

  const loadLinked = () => {
    api.get('/users/my-students').then(r => setStudents(r.data.data || []));
  };
  useEffect(() => { loadLinked(); }, []);

  const searchStudent = async (e) => {
    e.preventDefault();
    if (!email.trim()) return;
    setSearching(true); setFound(null);
    try {
      // Tìm user theo email qua API users
      const { data } = await api.get(`/users/search-student?email=${encodeURIComponent(email.trim())}`);
      const student = data?.data ?? data;
      if (student?.userId) setFound(student);
      else toast.error('Không tìm thấy học sinh với email này');
    } catch { toast.error('Lỗi tìm kiếm'); }
    finally { setSearching(false); }
  };

  const linkStudent = async () => {
    if (!found) return;
    setLinking(true);
    try {
      // POST /api/users/link-student với parentId và studentId
      await api.post('/users/link-student', { parentId: user.userId, studentId: found.userId });
      toast.success(`Đã liên kết với ${found.fullName}!`);
      setFound(null); setEmail(''); loadLinked();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Không thể liên kết. Học sinh có thể đã được liên kết.');
    } finally { setLinking(false); }
  };

  const unlink = async (studentId) => {
    if (!confirm('Hủy liên kết với học sinh này?')) return;
    try {
      await api.delete(`/users/link-student/${studentId}`);
      toast.success('Đã hủy liên kết'); loadLinked();
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const inputStyle = { flex: 1, padding: '0.7rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.6rem', color: '#f1f5f9', fontSize: '0.95rem', outline: 'none' };

  return (
    <div style={{ padding: '2rem', maxWidth: 700, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', fontSize: '1.4rem', fontWeight: 700, marginBottom: '1.5rem' }}>
        🔗 Liên kết Học sinh
      </h1>

      {/* Search & Link */}
      <div style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem' }}>
        <h3 style={{ color: '#e2e8f0', marginBottom: '1rem', fontSize: '0.95rem' }}>Tìm học sinh theo email</h3>
        <form onSubmit={searchStudent} style={{ display: 'flex', gap: '0.8rem' }}>
          <input type="email" required value={email} onChange={e => setEmail(e.target.value)}
            placeholder="Email của học sinh..." style={inputStyle} />
          <button type="submit" disabled={searching}
            style={{ padding: '0.7rem 1.5rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.6rem', color: 'white', fontWeight: 600, cursor: 'pointer', whiteSpace: 'nowrap', opacity: searching ? 0.6 : 1 }}>
            {searching ? 'Tìm...' : '🔍 Tìm kiếm'}
          </button>
        </form>

        {found && (
          <div style={{ marginTop: '1rem', background: 'rgba(56,189,248,0.1)', border: '1px solid rgba(56,189,248,0.25)', borderRadius: '0.8rem', padding: '1rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div>
              <p style={{ color: '#e2e8f0', fontWeight: 600, margin: 0 }}>{found.fullName}</p>
              <p style={{ color: '#64748b', fontSize: '0.82rem', margin: '0.2rem 0 0' }}>{found.email}</p>
            </div>
            <button onClick={linkStudent} disabled={linking}
              style={{ padding: '0.5rem 1.2rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: 'white', fontWeight: 600, cursor: 'pointer', opacity: linking ? 0.6 : 1 }}>
              {linking ? 'Đang liên kết...' : '✅ Liên kết'}
            </button>
          </div>
        )}
      </div>

      {/* Linked Students List */}
      <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', padding: '1.5rem' }}>
        <h3 style={{ color: '#e2e8f0', marginBottom: '1rem', fontSize: '0.95rem' }}>
          Danh sách học sinh đã liên kết ({students.length})
        </h3>
        {students.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '2rem', color: '#475569' }}>
            <div style={{ fontSize: '2.5rem', marginBottom: '0.5rem' }}>👨‍👧</div>
            <p>Chưa liên kết với học sinh nào</p>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
            {students.map(s => (
              <div key={s.userId} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.8rem 1rem', background: 'rgba(255,255,255,0.04)', borderRadius: '0.6rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.8rem' }}>
                  <div style={{ width: 36, height: 36, borderRadius: '50%', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 700, color: 'white' }}>
                    {s.fullName?.charAt(0).toUpperCase()}
                  </div>
                  <div>
                    <p style={{ color: '#e2e8f0', fontWeight: 600, margin: 0, fontSize: '0.9rem' }}>{s.fullName}</p>
                    <p style={{ color: '#64748b', margin: '0.1rem 0 0', fontSize: '0.78rem' }}>{s.email}</p>
                  </div>
                </div>
                <button onClick={() => unlink(s.userId)}
                  style={{ padding: '0.3rem 0.8rem', background: 'rgba(239,68,68,0.15)', border: '1px solid rgba(239,68,68,0.3)', borderRadius: '0.4rem', color: '#ef4444', cursor: 'pointer', fontSize: '0.8rem' }}>
                  Hủy liên kết
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

