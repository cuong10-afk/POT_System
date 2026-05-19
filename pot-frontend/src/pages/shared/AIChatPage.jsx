/**
 * AIChatPage.jsx — Tích hợp Gemini AI Chat
 * Thay thế: AIChatServlet.java + testAIChat.jsp
 */
import { useState, useRef, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import api from '../../api/axiosConfig';
import './AIChatPage.css';

export default function AIChatPage() {
  const location = useLocation();
  const lessonContext = location.state?.lessonContext;
  const [messages, setMessages] = useState([
    { role: 'assistant', content: lessonContext
      ? 'Tôi đã nhận ngữ cảnh bài học. Hãy hỏi về nội dung bài này! 🎓'
      : 'Xin chào! Tôi là trợ lý AI của POT System. Hãy hỏi tôi bất cứ điều gì về bài học, câu hỏi ôn tập, hoặc giải thích kiến thức nhé! 🎓' }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const bottomRef = useRef(null);

  useEffect(() => { bottomRef.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages]);

  const send = async (e) => {
    e.preventDefault();
    const text = input.trim();
    if (!text || loading) return;
    setInput('');
    setMessages(m => [...m, { role: 'user', content: text }]);
    setLoading(true);
    try {
      // Gửi 5 tin nhắn gần nhất làm context
      const history = messages.slice(-5).map(m => `${m.role === 'user' ? 'Học sinh' : 'AI'}: ${m.content}`).join('\n');
      const ctx = [lessonContext, history].filter(Boolean).join('\n\n');
      const { data } = await api.post('/ai/chat', {
        message: text,
        context: ctx || undefined,
      });
      setMessages(m => [...m, { role: 'assistant', content: data.reply || data.response || 'Không có phản hồi.' }]);
    } catch {
      setMessages(m => [...m, { role: 'assistant', content: '❌ Lỗi kết nối AI. Vui lòng thử lại.' }]);
    } finally { setLoading(false); }
  };

  return (
    <div className="ai-chat-container">
      <div className="ai-chat-header">
        <div className="ai-avatar">🤖</div>
        <div>
          <h2>AI Trợ lý học tập</h2>
          <p>Powered by Gemini AI</p>
        </div>
      </div>

      <div className="ai-chat-messages">
        {messages.map((m, i) => (
          <div key={i} className={`msg ${m.role}`}>
            <div className="msg-bubble">
              {m.content.split('\n').map((line, j) => (
                <span key={j}>{line}{j < m.content.split('\n').length - 1 && <br />}</span>
              ))}
            </div>
          </div>
        ))}
        {loading && (
          <div className="msg assistant">
            <div className="msg-bubble typing">
              <span className="dot" /><span className="dot" /><span className="dot" />
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      <form onSubmit={send} className="ai-chat-input">
        <input value={input} onChange={e => setInput(e.target.value)}
          placeholder="Nhập câu hỏi của bạn..." disabled={loading} />
        <button type="submit" disabled={loading || !input.trim()}>
          {loading ? '...' : '➤'}
        </button>
      </form>
    </div>
  );
}

