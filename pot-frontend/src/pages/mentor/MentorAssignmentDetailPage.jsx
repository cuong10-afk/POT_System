import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';
import toast from 'react-hot-toast';

export default function MentorAssignmentDetailPage() {
  const { assignmentId } = useParams();
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [progressNote, setProgressNote] = useState('');
  const [schedule, setSchedule] = useState({ sessionDate: '', startTime: '', endTime: '' });
  const [chatMsg, setChatMsg] = useState('');

  const load = () => {
    api.get(`/mentor/assignments/${assignmentId}`)
      .then(r => setData(unwrap(r)))
      .catch(() => toast.error('Không tải được'));
  };

  useEffect(() => { load(); }, [assignmentId]);

  const addProgress = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/mentor/assignments/${assignmentId}/progress`, { progressNote });
      toast.success('Đã lưu tiến độ');
      setProgressNote('');
      load();
    } catch { toast.error('Lỗi'); }
  };

  const addSchedule = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/mentor/assignments/${assignmentId}/schedules`, schedule);
      toast.success('Đã thêm lịch');
      setSchedule({ sessionDate: '', startTime: '', endTime: '' });
      load();
    } catch { toast.error('Lỗi'); }
  };

  const sendChat = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/mentor/assignments/${assignmentId}/chat`, { message: chatMsg });
      setChatMsg('');
      load();
    } catch { toast.error('Lỗi gửi tin'); }
  };

  if (!data) return <p style={{ padding: '2rem', color: '#94a3b8' }}>Đang tải...</p>;

  const { assignment, progress = [], schedules = [], messages = [] } = data;

  return (
    <div style={{ padding: '2rem', maxWidth: 800, margin: '0 auto' }}>
      <button type="button" onClick={() => navigate('/mentor')} style={{ background: 'none', border: 'none', color: '#38bdf8', cursor: 'pointer', marginBottom: '1rem' }}>← Mentor</button>
      <h1 style={{ color: '#38bdf8' }}>Phân công #{assignment.assignmentId}</h1>
      <p style={{ color: '#94a3b8' }}>Mentee {assignment.menteeId} · Môn {assignment.subjectId}</p>

      <section style={{ marginTop: '1.5rem' }}>
        <h3 style={{ color: '#e2e8f0' }}>Tiến độ</h3>
        <form onSubmit={addProgress} style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.75rem' }}>
          <input value={progressNote} onChange={e => setProgressNote(e.target.value)} placeholder="Ghi chú tiến độ..." style={{ flex: 1, padding: '0.5rem', borderRadius: '0.4rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9' }} />
          <button type="submit" style={{ padding: '0.5rem 1rem', background: '#0ea5e9', border: 'none', borderRadius: '0.4rem', color: '#fff', cursor: 'pointer' }}>Lưu</button>
        </form>
        <ul style={{ color: '#cbd5e1', fontSize: '0.9rem' }}>
          {progress.map(p => <li key={p.progressId}>{p.progressNote} — {new Date(p.updateDate).toLocaleString('vi-VN')}</li>)}
        </ul>
      </section>

      <section style={{ marginTop: '1.5rem' }}>
        <h3 style={{ color: '#e2e8f0' }}>Lịch học</h3>
        <form onSubmit={addSchedule} style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.75rem' }}>
          <input type="date" required value={schedule.sessionDate} onChange={e => setSchedule(s => ({ ...s, sessionDate: e.target.value }))} style={{ padding: '0.5rem' }} />
          <input type="time" required value={schedule.startTime} onChange={e => setSchedule(s => ({ ...s, startTime: e.target.value }))} style={{ padding: '0.5rem' }} />
          <input type="time" required value={schedule.endTime} onChange={e => setSchedule(s => ({ ...s, endTime: e.target.value }))} style={{ padding: '0.5rem' }} />
          <button type="submit" style={{ padding: '0.5rem 1rem', background: '#6366f1', border: 'none', borderRadius: '0.4rem', color: '#fff', cursor: 'pointer' }}>Thêm lịch</button>
        </form>
        <ul style={{ color: '#cbd5e1', fontSize: '0.9rem' }}>
          {schedules.map(s => <li key={s.scheduleId}>{s.sessionDate} {s.startTime}-{s.endTime} ({s.status})</li>)}
        </ul>
      </section>

      <section style={{ marginTop: '1.5rem' }}>
        <h3 style={{ color: '#e2e8f0' }}>Chat</h3>
        <div style={{ maxHeight: 200, overflowY: 'auto', background: 'rgba(0,0,0,0.2)', padding: '0.75rem', borderRadius: '0.5rem', marginBottom: '0.5rem' }}>
          {messages.map(m => (
            <p key={m.chatId} style={{ margin: '0.25rem 0', color: '#94a3b8', fontSize: '0.85rem' }}>
              <strong>#{m.senderId}:</strong> {m.message}
            </p>
          ))}
        </div>
        <form onSubmit={sendChat} style={{ display: 'flex', gap: '0.5rem' }}>
          <input value={chatMsg} onChange={e => setChatMsg(e.target.value)} style={{ flex: 1, padding: '0.5rem', borderRadius: '0.4rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9' }} />
          <button type="submit" style={{ padding: '0.5rem 1rem', background: '#22c55e', border: 'none', borderRadius: '0.4rem', color: '#fff', cursor: 'pointer' }}>Gửi</button>
        </form>
      </section>
    </div>
  );
}
