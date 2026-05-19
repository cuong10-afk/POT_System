/**
 * lessonDetailCont.jsp — CM xem bài + AI
 */
import { useState, useEffect, useRef } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { unwrap } from '../../api/apiHelpers';
import toast from 'react-hot-toast';

export default function CmLessonDetailPage() {
  const { id } = useParams();
  const [lesson, setLesson] = useState(null);
  const [messages, setMessages] = useState([
    { role: 'assistant', content: 'Hỏi AI về nội dung bài học này để soạn câu hỏi hoặc giải thích.' },
  ]);
  const [input, setInput] = useState('');
  const [chatLoading, setChatLoading] = useState(false);
  const bottomRef = useRef(null);

  useEffect(() => {
    api.get(`/lessons/${id}`)
      .then(r => setLesson(unwrap(r) ?? r.data))
      .catch(() => toast.error('Không tải được bài học'));
  }, [id]);

  useEffect(() => { bottomRef.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages]);

  const sendChat = async (e) => {
    e.preventDefault();
    const text = input.trim();
    if (!text || chatLoading) return;
    setInput('');
    setMessages(m => [...m, { role: 'user', content: text }]);
    setChatLoading(true);
    try {
      const ctx = lesson?.contentText?.slice(0, 2000) || lesson?.lessonName || '';
      const { data } = await api.post('/ai/chat', { message: text, context: ctx });
      setMessages(m => [...m, { role: 'assistant', content: data.reply || data.data?.reply || '—' }]);
    } catch {
      setMessages(m => [...m, { role: 'assistant', content: 'Lỗi kết nối AI.' }]);
    } finally { setChatLoading(false); }
  };

  const fillAiTools = () => {
    sessionStorage.setItem('cm_ai_lesson', JSON.stringify({
      lessonId: id,
      lessonContent: lesson?.contentText || lesson?.lessonName || '',
    }));
    window.location.href = '/cm/ai-tools';
  };

  if (!lesson) return <p style={{ padding: '2rem', color: '#94a3b8' }}>Đang tải...</p>;

  return (
    <div style={{ padding: '2rem', maxWidth: 900, margin: '0 auto' }}>
      <Link to="/cm/lessons" style={{ color: '#38bdf8', textDecoration: 'none' }}>← Bài học</Link>
      <h1 style={{ color: '#38bdf8', margin: '1rem 0 0.5rem' }}>{lesson.lessonName}</h1>
      <p style={{ color: '#94a3b8', marginBottom: '1rem' }}>Trạng thái: {lesson.status}</p>

      <div style={{ background: 'rgba(255,255,255,0.04)', padding: '1.25rem', borderRadius: '0.75rem', marginBottom: '1.5rem', lineHeight: 1.7, color: '#cbd5e1', whiteSpace: 'pre-wrap' }}>
        {lesson.contentText || 'Chưa có nội dung.'}
      </div>

      <button type="button" onClick={fillAiTools} style={{ marginBottom: '1.5rem', padding: '0.6rem 1.2rem', background: '#6366f1', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer', fontWeight: 600 }}>
        🤖 Mở công cụ AI với nội dung bài này
      </button>

      <h3 style={{ color: '#e2e8f0', marginBottom: '0.5rem' }}>Chat AI</h3>
      <div style={{ background: 'rgba(0,0,0,0.25)', borderRadius: '0.75rem', padding: '1rem', maxHeight: 320, overflowY: 'auto', marginBottom: '0.5rem' }}>
        {messages.map((m, i) => (
          <p key={i} style={{ color: m.role === 'user' ? '#38bdf8' : '#94a3b8', fontSize: '0.9rem', margin: '0.35rem 0' }}>
            <strong>{m.role === 'user' ? 'Bạn' : 'AI'}:</strong> {m.content}
          </p>
        ))}
        <div ref={bottomRef} />
      </div>
      <form onSubmit={sendChat} style={{ display: 'flex', gap: '0.5rem' }}>
        <input value={input} onChange={e => setInput(e.target.value)} style={{ flex: 1, padding: '0.6rem', borderRadius: '0.5rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9' }} />
        <button type="submit" disabled={chatLoading} style={{ padding: '0.6rem 1rem', background: '#0ea5e9', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer' }}>Gửi</button>
      </form>
    </div>
  );
}
