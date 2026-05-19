/**
 * LessonDetailPage.jsx — Chi tiết bài học
 * Thay thế: LessonDetailStdServlet + lessonDetailStd.jsp
 */
import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

// Chuyển YouTube URL sang embed
function getYouTubeId(url) {
  if (!url) return null;
  const m = url.match(/(?:youtu\.be\/|youtube\.com(?:\/embed\/|\/v\/|\/watch\?v=|\/watch\?.+&v=))([\w-]{11})/);
  return m ? m[1] : null;
}

// Render đoạn văn xuống dòng
function RichText({ text }) {
  if (!text) return <p style={{ color: '#475569' }}>Chưa có nội dung bài học.</p>;
  return (
    <div style={{ color: '#d1d5db', lineHeight: 1.9, fontSize: '0.95rem' }}>
      {text.split('\n').map((line, i) =>
        line.trim() === '' ? <br key={i} /> : <p key={i} style={{ margin: '0 0 0.6rem' }}>{line}</p>
      )}
    </div>
  );
}

export default function LessonDetailPage() {
  const { id }     = useParams();
  const navigate   = useNavigate();
  const [lesson,   setLesson]   = useState(null);
  const [quiz,     setQuiz]     = useState(null);
  const [qCount,   setQCount]   = useState(0);
  const [loading,  setLoading]  = useState(true);
  const [tab,      setTab]      = useState('content'); // 'content' | 'video'
  const [questions, setQuestions] = useState([]);
  const [showReport, setShowReport] = useState(false);
  const [reportQId, setReportQId] = useState('');
  const [reportReason, setReportReason] = useState('');
  const [aiLoading, setAiLoading] = useState(false);

  useEffect(() => {
    setLoading(true);
    Promise.allSettled([
      api.get(`/lessons/${id}`).then(r => setLesson(r.data)),
      api.get(`/tests/lesson/${id}/quiz`).then(r => setQuiz(r.data)).catch(() => {}),
      // Đếm câu hỏi của lesson
      api.get(`/questions?lessonId=${id}&pageSize=50`).then(r => {
        setQCount(r.data.total || 0);
        setQuestions(r.data.data || []);
      }).catch(() => {}),
    ]).finally(() => setLoading(false));
  }, [id]);

  if (loading) return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh', color: '#94a3b8', flexDirection: 'column', gap: '1rem' }}>
      <div style={{ fontSize: '2rem' }}>📖</div>
      <p>Đang tải bài học...</p>
    </div>
  );

  if (!lesson) return (
    <div style={{ padding: '2rem', textAlign: 'center', color: '#64748b' }}>
      <p>Không tìm thấy bài học</p>
      <button onClick={() => navigate(-1)} style={{ marginTop: '1rem', color: '#38bdf8', background: 'none', border: 'none', cursor: 'pointer' }}>← Quay lại</button>
    </div>
  );

  const ytId = getYouTubeId(lesson.videoUrl);
  const hasVideo = Boolean(ytId || lesson.videoUrl);
  const hasPdf   = Boolean(lesson.fileUrl);

  return (
    <div style={{ maxWidth: 900, margin: '0 auto', padding: '2rem' }}>
      {/* Back */}
      <button onClick={() => navigate(-1)} style={{ background: 'none', border: 'none', color: '#38bdf8', cursor: 'pointer', marginBottom: '1rem', fontSize: '0.875rem', display: 'flex', alignItems: 'center', gap: '0.3rem' }}>
        ← Quay lại
      </button>

      {/* Title block */}
      <div style={{ marginBottom: '1.5rem' }}>
        <h1 style={{ color: '#f1f5f9', fontSize: '1.6rem', fontWeight: 800, margin: '0 0 0.5rem' }}>
          {lesson.lessonName}
        </h1>
        <div style={{ display: 'flex', gap: '0.8rem', flexWrap: 'wrap', alignItems: 'center' }}>
          {lesson.subjectName && (
            <span style={{ padding: '0.2rem 0.7rem', background: 'rgba(56,189,248,0.15)', borderRadius: '0.4rem', color: '#7dd3fc', fontSize: '0.78rem', fontWeight: 500 }}>
              📖 {lesson.subjectName}
            </span>
          )}
          {lesson.chapterName && (
            <span style={{ padding: '0.2rem 0.7rem', background: 'rgba(99,102,241,0.15)', borderRadius: '0.4rem', color: '#a5b4fc', fontSize: '0.78rem', fontWeight: 500 }}>
              📑 {lesson.chapterName}
            </span>
          )}
          {qCount > 0 && (
            <span style={{ padding: '0.2rem 0.7rem', background: 'rgba(245,158,11,0.15)', borderRadius: '0.4rem', color: '#fcd34d', fontSize: '0.78rem', fontWeight: 500 }}>
              ❓ {qCount} câu hỏi
            </span>
          )}
        </div>
      </div>

      {/* Tab selector — show only if video exists */}
      {hasVideo && (
        <div style={{ display: 'flex', gap: '0.3rem', marginBottom: '1.2rem', background: 'rgba(255,255,255,0.04)', borderRadius: '0.7rem', padding: '0.3rem', border: '1px solid rgba(255,255,255,0.08)' }}>
          {[['content','📄 Nội dung'], ['video','🎥 Video']].map(([key, label]) => (
            <button key={key} onClick={() => setTab(key)}
              style={{ flex: 1, padding: '0.5rem', background: tab === key ? 'rgba(56,189,248,0.2)' : 'transparent', border: tab === key ? '1px solid rgba(56,189,248,0.35)' : '1px solid transparent', borderRadius: '0.5rem', color: tab === key ? '#38bdf8' : '#64748b', cursor: 'pointer', fontWeight: tab === key ? 600 : 400, fontSize: '0.875rem', transition: 'all 0.15s' }}>
              {label}
            </button>
          ))}
        </div>
      )}

      {/* Video embed */}
      {tab === 'video' && hasVideo && (
        <div style={{ marginBottom: '1.5rem', borderRadius: '1rem', overflow: 'hidden', background: '#000', aspectRatio: '16/9' }}>
          {ytId ? (
            <iframe
              src={`https://www.youtube.com/embed/${ytId}?rel=0&modestbranding=1`}
              title={lesson.lessonName}
              style={{ width: '100%', height: '100%', border: 'none' }}
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
              allowFullScreen
            />
          ) : (
            <video src={lesson.videoUrl} controls style={{ width: '100%', height: '100%' }} />
          )}
        </div>
      )}

      {/* Content */}
      {tab === 'content' && (
        <div style={{ background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem', padding: '1.8rem', marginBottom: '1.5rem', minHeight: 200 }}>
          <RichText text={lesson.contentText} />
        </div>
      )}

      {/* Attachments */}
      {hasPdf && (
        <div style={{ marginBottom: '1.5rem' }}>
          <a href={lesson.fileUrl} target="_blank" rel="noreferrer"
            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem', padding: '0.6rem 1.2rem', background: 'rgba(99,102,241,0.15)', border: '1px solid rgba(99,102,241,0.3)', borderRadius: '0.6rem', color: '#a5b4fc', textDecoration: 'none', fontSize: '0.875rem', fontWeight: 600 }}>
            📎 Tải tài liệu đính kèm
          </a>
        </div>
      )}

      {/* Action buttons */}
      <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', padding: '1.2rem', background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: '1rem' }}>
        <div style={{ flex: 1, minWidth: 200 }}>
          <h3 style={{ color: '#94a3b8', fontSize: '0.8rem', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.05em', margin: '0 0 0.5rem' }}>Luyện tập</h3>
          {quiz ? (
            <button onClick={() => navigate(`/tests/${quiz.testId}/take`)}
              style={{ width: '100%', padding: '0.8rem 1.5rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.7rem', color: 'white', fontWeight: 700, cursor: 'pointer', fontSize: '0.95rem', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem' }}>
              🎯 Làm Quiz bài này
              <span style={{ fontSize: '0.75rem', background: 'rgba(255,255,255,0.2)', padding: '0.1rem 0.5rem', borderRadius: '0.3rem' }}>{quiz.duration} phút</span>
            </button>
          ) : (
            <div style={{ padding: '0.7rem 1rem', background: 'rgba(100,116,139,0.1)', border: '1px solid rgba(100,116,139,0.2)', borderRadius: '0.7rem', color: '#64748b', fontSize: '0.85rem', textAlign: 'center' }}>
              📭 Chưa có quiz cho bài này
            </div>
          )}
        </div>

        {qCount > 0 && (
          <div style={{ flex: 1, minWidth: 200 }}>
            <h3 style={{ color: '#94a3b8', fontSize: '0.8rem', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.05em', margin: '0 0 0.5rem' }}>Câu hỏi ôn tập</h3>
            <Link to="/ai-chat" state={{ lessonContext: lesson.contentText?.slice(0, 500) }} style={{ width: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', padding: '0.8rem 1.5rem', background: 'rgba(167,139,250,0.15)', border: '1px solid rgba(167,139,250,0.3)', borderRadius: '0.7rem', color: '#a78bfa', textDecoration: 'none', fontWeight: 600, fontSize: '0.9rem', marginBottom: '0.5rem' }}>
              🤖 Hỏi AI về bài này
            </Link>
            <button type="button" disabled={aiLoading} onClick={async () => {
              setAiLoading(true);
              try {
                await api.post('/ai/personalized-practice', {
                  lessonId: +id,
                  lessonContent: lesson.contentText || lesson.lessonName,
                  count: 5,
                });
                toast.success('Đã tạo 5 câu luyện tập AI — xem trong lịch sử / đề thi');
              } catch (err) {
                toast.error(err.response?.data?.message || 'Không tạo được câu hỏi AI');
              } finally { setAiLoading(false); }
            }} style={{ width: '100%', padding: '0.65rem 1rem', background: 'rgba(34,197,94,0.15)', border: '1px solid rgba(34,197,94,0.35)', borderRadius: '0.7rem', color: '#4ade80', cursor: 'pointer', fontWeight: 600, fontSize: '0.85rem', marginBottom: '0.5rem' }}>
              {aiLoading ? 'Đang tạo...' : '✨ Luyện tập AI (AICreateQuestionStd)'}
            </button>
            <button type="button" onClick={() => setShowReport(true)} style={{ width: '100%', padding: '0.65rem 1rem', background: 'rgba(239,68,68,0.12)', border: '1px solid rgba(239,68,68,0.35)', borderRadius: '0.7rem', color: '#f87171', cursor: 'pointer', fontWeight: 600, fontSize: '0.85rem' }}>
              ❗ Báo cáo câu hỏi sai
            </button>
          </div>
        )}
      </div>

      {showReport && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.6)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100, padding: '1rem' }} onClick={() => setShowReport(false)}>
          <div style={{ background: '#1e293b', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '1rem', padding: '1.5rem', maxWidth: 420, width: '100%' }} onClick={e => e.stopPropagation()}>
            <h3 style={{ color: '#f1f5f9', margin: '0 0 1rem' }}>Báo cáo câu hỏi</h3>
            <select value={reportQId} onChange={e => setReportQId(e.target.value)} style={{ width: '100%', padding: '0.6rem', marginBottom: '0.75rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9' }}>
              <option value="">Chọn câu hỏi</option>
              {questions.map(q => (
                <option key={q.questionId} value={q.questionId}>#{q.questionId} — {(q.questionContent || '').slice(0, 60)}</option>
              ))}
            </select>
            <textarea value={reportReason} onChange={e => setReportReason(e.target.value)} placeholder="Mô tả lỗi (đáp án sai, đề không rõ...)" rows={4} style={{ width: '100%', padding: '0.6rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', resize: 'vertical' }} />
            <div style={{ display: 'flex', gap: '0.5rem', marginTop: '1rem' }}>
              <button type="button" onClick={async () => {
                if (!reportQId || !reportReason.trim()) return toast.error('Chọn câu hỏi và nhập lý do');
                try {
                  await api.post(`/questions/${reportQId}/report`, { reason: reportReason });
                  toast.success('Đã gửi báo cáo');
                  setShowReport(false);
                  setReportReason('');
                  setReportQId('');
                } catch (err) {
                  toast.error(err.response?.data?.message || 'Gửi thất bại');
                }
              }} style={{ flex: 1, padding: '0.6rem', background: '#ef4444', border: 'none', borderRadius: '0.5rem', color: '#fff', fontWeight: 600, cursor: 'pointer' }}>Gửi</button>
              <button type="button" onClick={() => setShowReport(false)} style={{ padding: '0.6rem 1rem', background: 'transparent', border: '1px solid rgba(100,116,139,0.4)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
            </div>
          </div>
        </div>
      )}

      {/* Navigation — next/prev lesson */}
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: '1rem' }}>
        <Link to="/lessons" style={{ color: '#64748b', textDecoration: 'none', fontSize: '0.85rem' }}>
          📚 Về danh sách bài học →
        </Link>
      </div>
    </div>
  );
}

