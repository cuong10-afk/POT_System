/**
 * TakeTestPage.jsx — Làm bài thi với timer đếm ngược
 * Thay thế: TakeTestServlet + QuizSubmitServlet + takeTest.jsp
 */
import { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

export default function TakeTestPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [test,       setTest]       = useState(null);
  const [questions,  setQuestions]  = useState([]);
  const [answers,    setAnswers]    = useState({});
  const [attemptId,  setAttemptId]  = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [timeLeft,   setTimeLeft]   = useState(null);
  const [current,    setCurrent]    = useState(0);
  const timerRef = useRef(null);

  useEffect(() => {
    Promise.all([
      api.get(`/tests/${id}`).then(r => { setTest(r.data); return r.data; }),
      api.get(`/tests/${id}/questions`).then(r => { const qs = r.data.data || []; setQuestions(qs); return qs; }),
      api.post(`/tests/${id}/start`).then(r => { setAttemptId(r.data.attemptId || r.data.attempt?.attemptId); }),
    ]).then(([t]) => {
      if (t?.duration) setTimeLeft(t.duration * 60);
    }).catch(() => navigate('/lessons'));
  }, [id]);

  // Countdown timer
  useEffect(() => {
    if (timeLeft === null || timeLeft <= 0) return;
    timerRef.current = setInterval(() => {
      setTimeLeft(prev => {
        if (prev <= 1) {
          clearInterval(timerRef.current);
          handleSubmit(true); // Auto-submit
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(timerRef.current);
  }, [timeLeft !== null && timeLeft > 0 ? 'running' : 'stopped']);

  const formatTime = (s) => {
    const m = Math.floor(s / 60), sec = s % 60;
    return `${String(m).padStart(2,'0')}:${String(sec).padStart(2,'0')}`;
  };

  const handleSubmit = async (auto = false) => {
    if (submitting) return;
    if (!auto && !confirm(`Bạn đã trả lời ${Object.keys(answers).length}/${questions.length} câu. Nộp bài?`)) return;
    clearInterval(timerRef.current);
    setSubmitting(true);
    try {
      const ans = questions.map(q => ({
        testQuestionId: q.testQuestionId,
        answerText:     answers[q.testQuestionId] || '',
        isCorrect:      answers[q.testQuestionId] === q.correctAnswer,
      }));
      const totalScore = ans.filter(a => a.isCorrect).length;
      await api.post(`/tests/attempts/${attemptId}/submit`, { answers: ans, totalScore });
      toast.success(auto ? '⏰ Hết giờ — đã nộp bài!' : '✅ Nộp bài thành công!');
      navigate(`/tests/result/${attemptId}`);
    } catch {
      toast.error('Nộp bài thất bại — thử lại');
    } finally { setSubmitting(false); }
  };

  if (!test || questions.length === 0) {
    return (
      <div style={{ padding: '3rem', textAlign: 'center', color: '#94a3b8' }}>
        <div style={{ fontSize: '2rem', marginBottom: '1rem' }}>⚙️</div>
        <p>Đang tải đề thi...</p>
      </div>
    );
  }

  const pct      = Math.round((Object.keys(answers).length / questions.length) * 100);
  const timePct  = timeLeft !== null && test.duration ? Math.round((timeLeft / (test.duration * 60)) * 100) : 100;
  const timeWarn = timeLeft !== null && timeLeft < 120; // < 2 phút

  const q = questions[current];
  const opts = (q.answer || '').split('|').map(o => o.trim()).filter(Boolean);
  const selected = answers[q.testQuestionId];

  return (
    <div style={{ maxWidth: 860, margin: '0 auto', padding: '1.5rem' }}>
      {/* Header */}
      <div style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1rem 1.5rem', marginBottom: '1.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h1 style={{ color: '#e2e8f0', fontSize: '1.1rem', fontWeight: 700, margin: 0 }}>{test.testName}</h1>
          <p style={{ color: '#64748b', fontSize: '0.8rem', margin: '0.2rem 0 0' }}>{questions.length} câu hỏi</p>
        </div>
        {/* Timer */}
        {timeLeft !== null && (
          <div style={{ textAlign: 'center', background: timeWarn ? 'rgba(239,68,68,0.15)' : 'rgba(255,255,255,0.07)', border: `1px solid ${timeWarn ? 'rgba(239,68,68,0.4)' : 'rgba(255,255,255,0.15)'}`, borderRadius: '0.8rem', padding: '0.5rem 1.2rem', animation: timeWarn ? 'pulse 1s infinite' : 'none' }}>
            <p style={{ color: '#64748b', fontSize: '0.7rem', margin: 0 }}>Thời gian còn lại</p>
            <p style={{ color: timeWarn ? '#ef4444' : '#38bdf8', fontSize: '1.6rem', fontWeight: 800, margin: 0, fontFamily: 'monospace' }}>{formatTime(timeLeft)}</p>
          </div>
        )}
      </div>

      {/* Progress bar */}
      <div style={{ display: 'flex', gap: '1rem', alignItems: 'center', marginBottom: '1.5rem' }}>
        <div style={{ flex: 1, height: 6, background: 'rgba(255,255,255,0.1)', borderRadius: '3px', overflow: 'hidden' }}>
          <div style={{ height: '100%', width: `${pct}%`, background: 'linear-gradient(90deg,#0ea5e9,#6366f1)', borderRadius: '3px', transition: 'width 0.3s' }} />
        </div>
        <span style={{ color: '#64748b', fontSize: '0.78rem', whiteSpace: 'nowrap' }}>{Object.keys(answers).length}/{questions.length} đã trả lời</span>
      </div>

      {/* Question number dots */}
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem', marginBottom: '1.5rem' }}>
        {questions.map((_, i) => (
          <button key={i} onClick={() => setCurrent(i)}
            style={{ width: 34, height: 34, borderRadius: '0.4rem', border: 'none', cursor: 'pointer', fontSize: '0.8rem', fontWeight: 600,
              background: i === current ? '#38bdf8' : answers[questions[i].testQuestionId] ? 'rgba(34,197,94,0.3)' : 'rgba(255,255,255,0.08)',
              color:      i === current ? '#0f172a'  : answers[questions[i].testQuestionId] ? '#22c55e'             : '#94a3b8',
            }}>
            {i + 1}
          </button>
        ))}
      </div>

      {/* Current Question */}
      <div style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1.1rem', padding: '1.8rem', marginBottom: '1.2rem' }}>
        <p style={{ color: '#94a3b8', fontSize: '0.8rem', marginBottom: '0.8rem' }}>Câu {current + 1} / {questions.length}</p>
        <p style={{ color: '#e2e8f0', fontSize: '1rem', fontWeight: 600, lineHeight: 1.7, marginBottom: '1.5rem' }}>
          {q.questionContent}
        </p>

        {opts.length > 0 ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
            {opts.map(opt => {
              const val = opt.split('.')[0].trim();
              const isChosen = selected === val;
              return (
                <label key={opt} style={{ display: 'flex', alignItems: 'flex-start', gap: '0.8rem', padding: '0.8rem 1.1rem', borderRadius: '0.7rem', cursor: 'pointer', border: `1px solid ${isChosen ? 'rgba(56,189,248,0.5)' : 'rgba(255,255,255,0.08)'}`, background: isChosen ? 'rgba(56,189,248,0.15)' : 'rgba(255,255,255,0.03)', transition: 'all 0.12s' }}>
                  <input type="radio" name={`q${q.testQuestionId}`} value={val} checked={isChosen}
                    onChange={() => setAnswers(a => ({ ...a, [q.testQuestionId]: val }))}
                    style={{ marginTop: '0.15rem', accentColor: '#38bdf8', width: 16, height: 16, flexShrink: 0 }} />
                  <span style={{ color: isChosen ? '#e2e8f0' : '#94a3b8', fontSize: '0.9rem', lineHeight: 1.5 }}>{opt}</span>
                </label>
              );
            })}
          </div>
        ) : (
          <input value={answers[q.testQuestionId] || ''} onChange={e => setAnswers(a => ({ ...a, [q.testQuestionId]: e.target.value }))}
            placeholder="Nhập đáp án..." style={{ width: '100%', padding: '0.7rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', boxSizing: 'border-box' }} />
        )}
      </div>

      {/* Nav buttons */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <button onClick={() => setCurrent(c => Math.max(0, c - 1))} disabled={current === 0}
          style={{ padding: '0.6rem 1.4rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.6rem', color: '#e2e8f0', cursor: current === 0 ? 'not-allowed' : 'pointer', opacity: current === 0 ? 0.4 : 1 }}>
          ← Câu trước
        </button>

        {current < questions.length - 1 ? (
          <button onClick={() => setCurrent(c => c + 1)}
            style={{ padding: '0.6rem 1.4rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.6rem', color: '#38bdf8', cursor: 'pointer', fontWeight: 600 }}>
            Câu sau →
          </button>
        ) : (
          <button onClick={() => handleSubmit(false)} disabled={submitting}
            style={{ padding: '0.6rem 1.8rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.6rem', color: 'white', cursor: 'pointer', fontWeight: 700, fontSize: '1rem', opacity: submitting ? 0.6 : 1 }}>
            {submitting ? 'Đang nộp...' : '📤 Nộp bài'}
          </button>
        )}
      </div>

      {/* Submit anywhere */}
      {current < questions.length - 1 && (
        <div style={{ textAlign: 'center', marginTop: '1rem' }}>
          <button onClick={() => handleSubmit(false)} disabled={submitting}
            style={{ padding: '0.5rem 1.5rem', background: 'rgba(34,197,94,0.15)', border: '1px solid rgba(34,197,94,0.3)', borderRadius: '0.5rem', color: '#22c55e', cursor: 'pointer', fontSize: '0.85rem', fontWeight: 600 }}>
            📤 Nộp bài ngay
          </button>
        </div>
      )}

      <style>{`
        @keyframes pulse { 0%,100%{opacity:1} 50%{opacity:0.6} }
      `}</style>
    </div>
  );
}

