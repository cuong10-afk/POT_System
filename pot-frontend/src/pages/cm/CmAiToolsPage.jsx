/**
 * CM AI — AIGenerateTestServlet, generate-questions
 */
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const inp = { width: '100%', padding: '0.6rem', marginBottom: '0.5rem', borderRadius: '0.5rem', border: '1px solid rgba(255,255,255,0.15)', background: 'rgba(255,255,255,0.06)', color: '#f1f5f9', boxSizing: 'border-box' };

export default function CmAiToolsPage() {
  const [qForm, setQForm] = useState({ lessonId: '', lessonContent: '', count: 5, level: 'Medium' });
  const [tForm, setTForm] = useState({ testName: '', subjectId: '', lessonContent: '', count: 10, duration: 30, level: 'Medium' });
  const [loading, setLoading] = useState('');

  useEffect(() => {
    try {
      const raw = sessionStorage.getItem('cm_ai_lesson');
      if (!raw) return;
      const { lessonId, lessonContent } = JSON.parse(raw);
      setQForm(f => ({ ...f, lessonId: lessonId || '', lessonContent: lessonContent || '' }));
      setTForm(f => ({ ...f, lessonContent: lessonContent || '' }));
      sessionStorage.removeItem('cm_ai_lesson');
    } catch { /* ignore */ }
  }, []);

  const genQuestions = async (e) => {
    e.preventDefault();
    setLoading('q');
    try {
      const res = await api.post('/ai/generate-questions', {
        lessonId: qForm.lessonId ? +qForm.lessonId : null,
        lessonContent: qForm.lessonContent,
        count: +qForm.count,
        level: qForm.level,
      });
      const n = res.data?.questionIds?.length ?? res.data?.data?.questionIds?.length ?? '?';
      toast.success(`Đã tạo ${n} câu hỏi AI`);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Lỗi tạo câu hỏi');
    } finally { setLoading(''); }
  };

  const genTest = async (e) => {
    e.preventDefault();
    setLoading('t');
    try {
      const res = await api.post('/ai/generate-test', {
        testName: tForm.testName,
        subjectId: tForm.subjectId ? +tForm.subjectId : null,
        lessonContent: tForm.lessonContent,
        count: +tForm.count,
        duration: +tForm.duration,
        level: tForm.level,
      });
      const testId = res.data?.testId ?? res.data?.data?.testId;
      toast.success(testId ? `Đã tạo đề #${testId}` : 'Tạo đề thành công');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Lỗi tạo đề');
    } finally { setLoading(''); }
  };

  return (
    <div style={{ padding: '2rem', maxWidth: 720, margin: '0 auto' }}>
      <Link to="/cm" style={{ color: '#38bdf8', textDecoration: 'none', fontSize: '0.9rem' }}>← CM</Link>
      <h1 style={{ color: '#38bdf8', margin: '1rem 0' }}>🤖 Công cụ AI (CM)</h1>

      <section style={{ background: 'rgba(255,255,255,0.04)', padding: '1.25rem', borderRadius: '0.75rem', marginBottom: '1.5rem' }}>
        <h2 style={{ color: '#e2e8f0', fontSize: '1rem', marginBottom: '0.75rem' }}>Tạo câu hỏi từ nội dung bài học</h2>
        <form onSubmit={genQuestions}>
          <input style={inp} type="number" placeholder="Lesson ID (tùy chọn)" value={qForm.lessonId} onChange={e => setQForm(f => ({ ...f, lessonId: e.target.value }))} />
          <textarea required style={{ ...inp, minHeight: 120 }} placeholder="Dán nội dung bài học..." value={qForm.lessonContent} onChange={e => setQForm(f => ({ ...f, lessonContent: e.target.value }))} />
          <input style={inp} type="number" min={1} max={20} value={qForm.count} onChange={e => setQForm(f => ({ ...f, count: e.target.value }))} />
          <select style={inp} value={qForm.level} onChange={e => setQForm(f => ({ ...f, level: e.target.value }))}>
            <option value="Easy">Easy</option>
            <option value="Medium">Medium</option>
            <option value="Hard">Hard</option>
          </select>
          <button type="submit" disabled={loading === 'q'} style={{ padding: '0.6rem 1.2rem', background: '#0ea5e9', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer', fontWeight: 600 }}>
            {loading === 'q' ? 'Đang tạo...' : 'Tạo câu hỏi AI'}
          </button>
        </form>
      </section>

      <section style={{ background: 'rgba(255,255,255,0.04)', padding: '1.25rem', borderRadius: '0.75rem' }}>
        <h2 style={{ color: '#e2e8f0', fontSize: '1rem', marginBottom: '0.75rem' }}>Tạo bộ đề thi AI</h2>
        <form onSubmit={genTest}>
          <input required style={inp} placeholder="Tên đề thi" value={tForm.testName} onChange={e => setTForm(f => ({ ...f, testName: e.target.value }))} />
          <input style={inp} type="number" placeholder="Subject ID" value={tForm.subjectId} onChange={e => setTForm(f => ({ ...f, subjectId: e.target.value }))} />
          <textarea required style={{ ...inp, minHeight: 120 }} placeholder="Nội dung / đề cương..." value={tForm.lessonContent} onChange={e => setTForm(f => ({ ...f, lessonContent: e.target.value }))} />
          <input style={inp} type="number" value={tForm.count} onChange={e => setTForm(f => ({ ...f, count: e.target.value }))} />
          <input style={inp} type="number" value={tForm.duration} onChange={e => setTForm(f => ({ ...f, duration: e.target.value }))} />
          <button type="submit" disabled={loading === 't'} style={{ padding: '0.6rem 1.2rem', background: '#6366f1', border: 'none', borderRadius: '0.5rem', color: '#fff', cursor: 'pointer', fontWeight: 600 }}>
            {loading === 't' ? 'Đang tạo...' : 'Tạo đề AI (Pending duyệt)'}
          </button>
        </form>
      </section>
    </div>
  );
}
