/**
 * NotificationPage.jsx — Danh sách thông báo
 * Thay thế: NotificationServlet + notificationList.jsp
 */
import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

export default function NotificationPage() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    api.get('/notifications')
      .then(r => setNotifications(r.data.data || []))
      .finally(() => setLoading(false));
  };
  useEffect(() => { load(); }, []);

  const markRead = async (id) => {
    try {
      await api.patch(`/notifications/${id}/read`);
      setNotifications(ns => ns.map(n => n.notificationId === id ? { ...n, status: 'Read' } : n));
    } catch { toast.error('Thất bại'); }
  };

  const markAll = async () => {
    try {
      await api.patch('/notifications/read-all');
      setNotifications(ns => ns.map(n => ({ ...n, status: 'Read' })));
      toast.success('Đã đánh dấu tất cả đã đọc');
    } catch { toast.error('Thất bại'); }
  };

  const unreadCount = notifications.filter(n => n.status === 'Unread').length;

  if (loading) return <div style={{ padding: '2rem', color: '#94a3b8' }}>Đang tải...</div>;

  return (
    <div style={{ padding: '2rem', maxWidth: 700, margin: '0 auto' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={{ color: '#38bdf8', fontSize: '1.4rem', fontWeight: 700 }}>
          🔔 Thông báo {unreadCount > 0 && <span style={{ background: '#ef4444', borderRadius: '50%', padding: '0.1rem 0.5rem', fontSize: '0.75rem', color: 'white', marginLeft: '0.4rem' }}>{unreadCount}</span>}
        </h1>
        {unreadCount > 0 && (
          <button onClick={markAll} style={{ padding: '0.4rem 1rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.5rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.85rem' }}>
            Đánh dấu tất cả đã đọc
          </button>
        )}
      </div>

      {notifications.length === 0 && (
        <div style={{ textAlign: 'center', padding: '3rem', color: '#64748b' }}>
          <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>🔕</div>
          <p>Bạn chưa có thông báo nào.</p>
        </div>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
        {notifications.map(n => (
          <div key={n.notificationId} onClick={() => n.status === 'Unread' && markRead(n.notificationId)}
            style={{
              background: n.status === 'Unread' ? 'rgba(56,189,248,0.08)' : 'rgba(255,255,255,0.04)',
              border: `1px solid ${n.status === 'Unread' ? 'rgba(56,189,248,0.25)' : 'rgba(255,255,255,0.08)'}`,
              borderRadius: '0.8rem', padding: '1rem 1.2rem', cursor: n.status === 'Unread' ? 'pointer' : 'default',
              transition: 'background 0.15s',
            }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '1rem' }}>
              <div style={{ flex: 1 }}>
                {n.title && <p style={{ fontWeight: 600, color: '#e2e8f0', marginBottom: '0.3rem', fontSize: '0.95rem' }}>{n.title}</p>}
                <p style={{ color: n.status === 'Unread' ? '#cbd5e1' : '#94a3b8', fontSize: '0.875rem', lineHeight: 1.6 }}>{n.message}</p>
                <p style={{ color: '#475569', fontSize: '0.75rem', marginTop: '0.4rem' }}>
                  {n.createdDate ? new Date(n.createdDate).toLocaleString('vi-VN') : ''}
                </p>
              </div>
              {n.status === 'Unread' && (
                <span style={{ width: 8, height: 8, borderRadius: '50%', background: '#38bdf8', flexShrink: 0, marginTop: '0.3rem' }} />
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

