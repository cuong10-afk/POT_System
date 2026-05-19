import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';
import toast from 'react-hot-toast';

const inp = { width: '100%', padding: '0.6rem', marginBottom: '0.75rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9' };

export default function ApproverLessonReviewPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [form, setForm] = useState({ lessonName: '', chapterId: '', contentText: '', fileUrl: '', status: 'Pending' });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get(`/lessons/${id}`).then(res => {
      const lesson = unwrap(res) ?? res.data;
      setForm({
        lessonName: lesson.lessonName || '',
        chapterId: String(lesson.chapterId || ''),
        contentText: lesson.contentText || '',
        fileUrl: lesson.fileUrl || '',
        status: lesson.status || 'Pending',
      });
      setLoading(false);
    }).catch(() => setLoading(false));
  }, [id]);

  const save = async () => {
    try {
      await api.put(`/lessons/${id}`, form);
      toast.success('Đã lưu chỉnh sửa');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Lưu thất bại');
    }
  };

  const setStatus = async (status) => {
    try {
      await api.patch(`/lessons/${id}/status`, { status });
      toast.success(status === 'Active' ? 'Đã duyệt bài học' : status === 'Rejected' ? 'Đã từ chối' : 'Đã cập nhật');
      navigate('/approver/lessons');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Thất bại');
    }
  };

  if (loading) return <div style={{ padding: '2rem', color: '#94a3b8' }}>Đang tải...</div>;

  return (
    <div style={{ padding: '2rem', maxWidth: 800, margin: '0 auto' }}>
      <Link to="/approver/lessons" style={{ color: '#94a3b8' }}>← Danh sách chờ duyệt</Link>
      <h1 style={{ color: '#a78bfa', margin: '1rem 0' }}>Duyệt bài học #{id}</h1>

      <label style={{ color: '#94a3b8', fontSize: '0.85rem' }}>Tên bài học</label>
      <input style={inp} value={form.lessonName} onChange={e => setForm(f => ({ ...f, lessonName: e.target.value }))} />

      <label style={{ color: '#94a3b8', fontSize: '0.85rem' }}>Nội dung</label>
      <textarea style={{ ...inp, minHeight: 160 }} value={form.contentText} onChange={e => setForm(f => ({ ...f, contentText: e.target.value }))} />

      <label style={{ color: '#94a3b8', fontSize: '0.85rem' }}>File URL</label>
      <input style={inp} value={form.fileUrl} onChange={e => setForm(f => ({ ...f, fileUrl: e.target.value }))} />

      <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginTop: '1rem' }}>
        <button type="button" onClick={save} style={{ padding: '0.6rem 1.2rem', background: '#0ea5e9', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer' }}>Lưu chỉnh sửa</button>
        <button type="button" onClick={() => setStatus('Active')} style={{ padding: '0.6rem 1.2rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer' }}>Duyệt (Active)</button>
        <button type="button" onClick={() => setStatus('Rejected')} style={{ padding: '0.6rem 1.2rem', background: '#ef4444', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer' }}>Từ chối</button>
        <button type="button" onClick={() => setStatus('Inactive')} style={{ padding: '0.6rem 1.2rem', background: 'rgba(100,116,139,0.3)', border: '1px solid rgba(100,116,139,0.5)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Vô hiệu hóa</button>
      </div>
    </div>
  );
}


