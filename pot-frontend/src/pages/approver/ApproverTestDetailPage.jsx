import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

export default function ApproverTestDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [test, setTest] = useState(null);
  const [questions, setQuestions] = useState([]);

  useEffect(() => {
    Promise.all([
      api.get(`/tests/${id}`).then(r => setTest(r.data?.data ?? r.data)),
      api.get(`/tests/${id}/questions`).then(r => setQuestions(r.data?.data || [])),
    ]).catch(() => toast.error('Không tải được đề'));
  }, [id]);

  const setStatus = async (status) => {
    try {
      await api.patch(`/tests/${id}/status`, { status });
      toast.success(status === 'Active' ? 'Đã duyệt' : 'Đã từ chối');
      navigate('/approver/tests');
    } catch { toast.error('Lỗi'); }
  };

  if (!test) return <p style={{ padding: '2rem', color: '#94a3b8' }}>Đang tải...</p>;

  return (
    <div style={{ padding: '2rem', maxWidth: 800, margin: '0 auto' }}>
      <button type="button" onClick={() => navigate('/approver/tests')} style={{ background: 'none', border: 'none', color: '#38bdf8', cursor: 'pointer', marginBottom: '1rem' }}>← Danh sách</button>
      <h1 style={{ color: '#38bdf8' }}>{test.testName}</h1>
      <p style={{ color: '#94a3b8' }}>{test.type} · {test.duration} phút · {test.status}</p>
      <h3 style={{ color: '#e2e8f0', marginTop: '1.5rem' }}>Câu hỏi ({questions.length})</h3>
      <ol style={{ color: '#cbd5e1' }}>
        {questions.map((q, i) => <li key={q.testQuestionId || i} style={{ marginBottom: '0.5rem' }}>{q.questionContent || `Câu #${q.questionId}`}</li>)}
      </ol>
      {test.status === 'Pending' && (
        <div style={{ marginTop: '1.5rem', display: 'flex', gap: '0.5rem' }}>
          <button type="button" onClick={() => setStatus('Active')} style={{ padding: '0.6rem 1.2rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer' }}>Duyệt</button>
          <button type="button" onClick={() => setStatus('Rejected')} style={{ padding: '0.6rem 1.2rem', background: '#ef4444', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer' }}>Từ chối</button>
        </div>
      )}
    </div>
  );
}
