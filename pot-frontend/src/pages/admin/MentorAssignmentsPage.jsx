import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';
import toast from 'react-hot-toast';

export default function MentorAssignmentsPage() {
  const [list, setList] = useState([]);
  const [mentors, setMentors] = useState([]);
  const [form, setForm] = useState({ mentorId: '', menteeId: '', subjectId: '' });

  const load = () => {
    api.get('/mentor/assignments').then(r => setList(unwrap(r) || []));
    api.get('/users/mentors').then(r => setMentors(r.data?.data || []));
  };
  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    try {
      await api.post('/mentor/assignments', {
        mentorId: +form.mentorId,
        menteeId: +form.menteeId,
        subjectId: +form.subjectId,
      });
      toast.success('Đã gán mentor');
      setForm({ mentorId: '', menteeId: '', subjectId: '' });
      load();
    } catch (err) { toast.error(err.response?.data?.message || 'Lỗi'); }
  };

  return (
    <div style={{ padding: '2rem', maxWidth: 900, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', marginBottom: '1rem' }}>Gán Mentor</h1>
      <form onSubmit={submit} style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '1.5rem' }}>
        <select required value={form.mentorId} onChange={e => setForm(f => ({ ...f, mentorId: e.target.value }))} style={{ padding: '0.5rem', minWidth: 160 }}>
          <option value="">Chọn mentor</option>
          {mentors.map(m => <option key={m.userId} value={m.userId}>{m.fullName}</option>)}
        </select>
        <input required type="number" placeholder="Mentee ID" value={form.menteeId} onChange={e => setForm(f => ({ ...f, menteeId: e.target.value }))} style={{ padding: '0.5rem', width: 120 }} />
        <input required type="number" placeholder="Subject ID" value={form.subjectId} onChange={e => setForm(f => ({ ...f, subjectId: e.target.value }))} style={{ padding: '0.5rem', width: 120 }} />
        <button type="submit" style={{ padding: '0.5rem 1rem', background: '#0ea5e9', border: 'none', borderRadius: '0.4rem', color: '#fff', cursor: 'pointer' }}>Gán</button>
      </form>
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>{['ID', 'Mentor', 'Mentee', 'Môn', 'Trạng thái'].map(h => (
            <th key={h} style={{ textAlign: 'left', padding: '0.5rem', color: '#64748b', borderBottom: '1px solid rgba(255,255,255,0.1)' }}>{h}</th>
          ))}</tr>
        </thead>
        <tbody>
          {list.map(a => (
            <tr key={a.assignmentId}>
              <td style={{ padding: '0.5rem', color: '#e2e8f0' }}>{a.assignmentId}</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{a.mentorId}</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{a.menteeId}</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{a.subjectId}</td>
              <td style={{ padding: '0.5rem', color: '#94a3b8' }}>{a.status}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
