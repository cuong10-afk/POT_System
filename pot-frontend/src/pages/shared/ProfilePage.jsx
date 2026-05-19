/**
 * ProfilePage.jsx — Xem hồ sơ cá nhân đầy đủ
 * Thay thế: ProfileServlet + profile.jsp
 */
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axiosConfig';

const Row = ({ label, value }) => (
  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.75rem 0', borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
    <span style={{ color: '#64748b', fontSize: '0.875rem', minWidth: 120 }}>{label}</span>
    <span style={{ color: '#e2e8f0', fontWeight: 500, textAlign: 'right' }}>{value || <span style={{ color: '#475569' }}>Chưa cập nhật</span>}</span>
  </div>
);

export default function ProfilePage() {
  const { user: authUser, isParent, isMentor } = useAuth();
  const [user,    setUser]    = useState(authUser);
  const [loading, setLoading] = useState(true);
  const [linkedStudents, setLinkedStudents] = useState([]);
  const [cvs, setCvs] = useState([]);
  const [cvPath, setCvPath] = useState('');

  useEffect(() => {
    if (!authUser?.userId) return;
    api.get(`/users/${authUser.userId}`)
      .then(r => setUser({ ...authUser, ...r.data }))
      .catch(() => setUser(authUser))
      .finally(() => setLoading(false));
    if (isParent) {
      api.get('/users/my-students').then(r => setLinkedStudents(r.data?.data || []));
    }
    if (isMentor) {
      api.get('/cv/my').then(r => setCvs(r.data?.data ?? r.data ?? []));
    }
  }, [authUser?.userId, isParent, isMentor]);

  const roleColor = {
    Admin: '#ef4444', Student: '#22c55e', Parent: '#f59e0b',
    Mentor: '#a78bfa', 'Content Manager': '#38bdf8', 'Content Approver': '#fb923c',
  };

  const avatarLetter = user?.fullName?.charAt(0).toUpperCase() || '?';

  return (
    <div style={{ padding: '2rem', maxWidth: 640, margin: '0 auto' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={{ color: '#38bdf8', fontSize: '1.4rem', fontWeight: 700 }}>👤 Hồ sơ cá nhân</h1>
        <Link to="/profile/edit" style={{ padding: '0.45rem 1rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.5rem', color: '#38bdf8', textDecoration: 'none', fontSize: '0.85rem', fontWeight: 600 }}>
          ✏️ Chỉnh sửa
        </Link>
      </div>

      {loading ? <p style={{ color: '#94a3b8' }}>Đang tải...</p> : (
        <>
          {/* Avatar & Name */}
          <div style={{ background: 'linear-gradient(135deg,rgba(14,165,233,0.15),rgba(99,102,241,0.15))', border: '1px solid rgba(99,102,241,0.25)', borderRadius: '1.2rem', padding: '2rem', marginBottom: '1.2rem', display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
            {user?.imagePath ? (
              <img src={user.imagePath} alt="avatar" style={{ width: 72, height: 72, borderRadius: '50%', objectFit: 'cover', border: '3px solid rgba(56,189,248,0.4)' }} />
            ) : (
              <div style={{ width: 72, height: 72, borderRadius: '50%', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '2rem', fontWeight: 800, color: 'white', flexShrink: 0 }}>
                {avatarLetter}
              </div>
            )}
            <div>
              <h2 style={{ color: '#e2e8f0', fontSize: '1.3rem', fontWeight: 700, margin: '0 0 0.3rem' }}>{user?.fullName}</h2>
              <p style={{ margin: '0 0 0.4rem', color: '#94a3b8', fontSize: '0.875rem' }}>{user?.email}</p>
              <span style={{ padding: '0.2rem 0.7rem', borderRadius: '0.4rem', fontSize: '0.75rem', fontWeight: 700, background: `${roleColor[user?.role] || '#64748b'}20`, color: roleColor[user?.role] || '#64748b' }}>
                {user?.role}
              </span>
            </div>
          </div>

          {/* Info Box */}
          <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.2rem' }}>
            <h3 style={{ color: '#94a3b8', fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', letterSpacing: '0.08em', marginBottom: '0.5rem' }}>Thông tin cá nhân</h3>
            <Row label="Số điện thoại" value={user?.phone} />
            <Row label="Ngày sinh"     value={user?.dob ? new Date(user.dob).toLocaleDateString('vi-VN') : null} />
            <Row label="Chuyên môn"    value={user?.specialization} />
            <Row label="Trạng thái"    value={
              <span style={{ padding: '0.15rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.75rem', fontWeight: 700, background: user?.status === 'Active' ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)', color: user?.status === 'Active' ? '#22c55e' : '#ef4444' }}>
                {user?.status}
              </span>
            } />
          </div>

          {isParent && (
            <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.2rem' }}>
              <h3 style={{ color: '#94a3b8', fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', marginBottom: '0.5rem' }}>Học sinh liên kết</h3>
              {linkedStudents.length === 0 ? (
                <p style={{ color: '#64748b', fontSize: '0.9rem' }}>Chưa có — <Link to="/link-student" style={{ color: '#38bdf8' }}>Liên kết ngay</Link></p>
              ) : (
                linkedStudents.map(s => <p key={s.userId} style={{ color: '#e2e8f0', margin: '0.25rem 0' }}>{s.fullName} ({s.email})</p>)
              )}
            </div>
          )}

          {isMentor && (
            <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.2rem' }}>
              <h3 style={{ color: '#94a3b8', fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', marginBottom: '0.5rem' }}>CV của tôi</h3>
              {cvs.map(c => <p key={c.cvId} style={{ color: '#94a3b8', fontSize: '0.85rem' }}>{c.filePath} — {c.status}</p>)}
              <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.5rem' }}>
                <input value={cvPath} onChange={e => setCvPath(e.target.value)} placeholder="URL hoặc /uploads/cv.pdf" style={{ flex: 1, padding: '0.5rem', borderRadius: '0.4rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9' }} />
                <button type="button" onClick={async () => {
                  try {
                    await api.post('/cv/my', { filePath: cvPath });
                    const r = await api.get('/cv/my');
                    setCvs(r.data?.data ?? r.data ?? []);
                    setCvPath('');
                  } catch { /* toast optional */ }
                }} style={{ padding: '0.5rem 1rem', background: '#6366f1', border: 'none', borderRadius: '0.4rem', color: '#fff', cursor: 'pointer' }}>Gửi CV</button>
              </div>
            </div>
          )}

          {/* Quick Actions */}
          <div style={{ display: 'flex', gap: '0.8rem', flexWrap: 'wrap' }}>
            <Link to="/profile/edit" style={{ flex: 1, padding: '0.7rem', background: 'rgba(56,189,248,0.1)', border: '1px solid rgba(56,189,248,0.2)', borderRadius: '0.6rem', color: '#38bdf8', textDecoration: 'none', textAlign: 'center', fontWeight: 600, fontSize: '0.875rem' }}>
              ✏️ Chỉnh sửa hồ sơ
            </Link>
            <Link to="/notifications" style={{ flex: 1, padding: '0.7rem', background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '0.6rem', color: '#94a3b8', textDecoration: 'none', textAlign: 'center', fontWeight: 600, fontSize: '0.875rem' }}>
              🔔 Thông báo
            </Link>
          </div>
        </>
      )}
    </div>
  );
}

