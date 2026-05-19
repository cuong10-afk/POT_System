/**
 * TestResultPage.jsx — Xem kết quả bài thi chi tiết
 * Thay thế: TestResultServlet + testResult.jsp
 */
import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../../api/axiosConfig';

export default function TestResultPage() {
  const { attemptId } = useParams();
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get(`/tests/attempts/${attemptId}`)
      .then(r => setData(r.data))
      .catch(() => navigate('/learning-stats'))
      .finally(() => setLoading(false));
  }, [attemptId]);

  if (loading) return <div style={{ padding: '2rem', color: '#94a3b8' }}>Đang tải kết quả...</div>;
  if (!data) return null;

  const { attempt, results = [] } = data;
  const total    = results.length;
  const correct  = results.filter(r => r.isCorrect).length;
  const score    = attempt?.totalScore ?? correct;
  const pct      = total > 0 ? Math.round((correct / total) * 100) : 0;
  const passed   = pct >= 60;

  const duration = attempt?.startTime && attempt?.endTime
    ? Math.round((new Date(attempt.endTime) - new Date(attempt.startTime)) / 60000)
    : null;

  return (
    <div style={{ padding: '2rem', maxWidth: 820, margin: '0 auto' }}>
      {/* Back */}
      <button onClick={() => navigate(-1)} style={{ background: 'none', border: 'none', color: '#38bdf8', cursor: 'pointer', marginBottom: '1.5rem', fontSize: '0.9rem' }}>
        ← Quay lại
      </button>

      {/* Score Hero */}
      <div style={{ background: passed ? 'linear-gradient(135deg,rgba(34,197,94,0.15),rgba(16,185,129,0.1))' : 'linear-gradient(135deg,rgba(239,68,68,0.15),rgba(220,38,38,0.1))', border: `1px solid ${passed ? 'rgba(34,197,94,0.4)' : 'rgba(239,68,68,0.4)'}`, borderRadius: '1.2rem', padding: '2rem', textAlign: 'center', marginBottom: '2rem' }}>
        <div style={{ fontSize: '4rem', marginBottom: '0.5rem' }}>{passed ? '🏆' : '📚'}</div>
        <h1 style={{ color: passed ? '#22c55e' : '#ef4444', fontSize: '3rem', fontWeight: 900, margin: '0 0 0.5rem', lineHeight: 1 }}>
          {pct}%
        </h1>
        <p style={{ color: '#94a3b8', marginBottom: '1rem' }}>{correct}/{total} câu đúng • Điểm: <strong style={{ color: '#e2e8f0' }}>{score}</strong></p>
        {duration && <p style={{ color: '#64748b', fontSize: '0.85rem', margin: 0 }}>⏱ Thời gian: {duration} phút</p>}
        <p style={{ marginTop: '0.8rem', fontWeight: 700, fontSize: '1.1rem', color: passed ? '#22c55e' : '#ef4444' }}>
          {passed ? '✅ Đạt yêu cầu!' : '❌ Chưa đạt — Hãy ôn tập thêm!'}
        </p>
      </div>

      {/* Question Review */}
      {results.length > 0 && (
        <div>
          <h2 style={{ color: '#e2e8f0', fontSize: '1.1rem', fontWeight: 700, marginBottom: '1rem' }}>
            📋 Chi tiết từng câu
          </h2>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.8rem' }}>
            {results.map((r, idx) => (
              <div key={r.testResultId || idx} style={{ background: r.isCorrect ? 'rgba(34,197,94,0.08)' : 'rgba(239,68,68,0.08)', border: `1px solid ${r.isCorrect ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)'}`, borderRadius: '0.8rem', padding: '1.1rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.5rem' }}>
                  <p style={{ fontWeight: 600, color: '#e2e8f0', margin: 0, flex: 1, fontSize: '0.9rem' }}>
                    Câu {idx + 1}: {r.questionContent || `#${r.testQuestionId}`}
                  </p>
                  <span style={{ fontWeight: 700, fontSize: '1.1rem', marginLeft: '1rem', flexShrink: 0 }}>
                    {r.isCorrect ? '✅' : '❌'}
                  </span>
                </div>
                <div style={{ display: 'flex', gap: '1.5rem', fontSize: '0.82rem', color: '#94a3b8' }}>
                  <span>Đáp án bạn chọn: <strong style={{ color: r.isCorrect ? '#22c55e' : '#ef4444' }}>{r.answerText || '—'}</strong></span>
                  {!r.isCorrect && r.correctAnswer && (
                    <span>Đáp án đúng: <strong style={{ color: '#22c55e' }}>{r.correctAnswer}</strong></span>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Actions */}
      <div style={{ display: 'flex', gap: '1rem', marginTop: '2rem', justifyContent: 'center', flexWrap: 'wrap' }}>
        <Link to="/learning-stats" style={{ padding: '0.7rem 1.5rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.6rem', color: '#38bdf8', textDecoration: 'none', fontWeight: 600 }}>
          📊 Lịch sử học tập
        </Link>
        <Link to="/lessons" style={{ padding: '0.7rem 1.5rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.6rem', color: 'white', textDecoration: 'none', fontWeight: 600 }}>
          📚 Học bài tiếp
        </Link>
      </div>
    </div>
  );
}

