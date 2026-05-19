import { useState, useEffect } from 'react';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const s = {
  page: { padding: '2rem', maxWidth: 1100, margin: '0 auto' },
  h1: { color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700, marginBottom: '1.5rem' },
  th: { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td: { padding: '0.75rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)', verticalAlign: 'top', maxWidth: 300 },
  badge: (ok) => ({ padding: '0.2rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.75rem', fontWeight: 600, background: ok ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)', color: ok ? '#22c55e' : '#ef4444' }),
  input: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  select: { padding: '0.5rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  addBtn: { padding: '0.5rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 },
  editBtn: { padding: '0.25rem 0.6rem', background: 'rgba(56,189,248,0.15)', border: '1px solid rgba(56,189,248,0.3)', borderRadius: '0.3rem', color: '#38bdf8', cursor: 'pointer', fontSize: '0.78rem', marginRight: '0.3rem' },
  delBtn:  { padding: '0.25rem 0.6rem', background: 'rgba(239,68,68,0.15)',  border: '1px solid rgba(239,68,68,0.3)',  borderRadius: '0.3rem', color: '#ef4444',  cursor: 'pointer', fontSize: '0.78rem' },
};

export default function QuestionListPage() {
  const [questions, setQuestions] = useState([]);
  const [total,     setTotal]     = useState(0);
  const [filter,    setFilter]    = useState({ search: '', status: '', level: '' });
  const [page,      setPage]      = useState(1);
  const [showForm,  setShowForm]  = useState(false);
  const [editId,    setEditId]    = useState(null);
  const [form,      setForm]      = useState({ questionContent: '', answer: '', correctAnswer: '', level: 'Easy', lessonId: '', status: 'Active' });
  const pageSize = 15;

  const load = async () => {
    const { data } = await api.get(`/questions?search=${filter.search}&status=${filter.status}&level=${filter.level}&page=${page}&pageSize=${pageSize}`);
    setQuestions(data.data || []); setTotal(data.total || 0);
  };
  useEffect(() => { load(); }, [filter, page]);

  const save = async (e) => {
    e.preventDefault();
    try {
      if (editId) { await api.put(`/questions/${editId}`, form); toast.success('Cập nhật thành công'); }
      else        { await api.post('/questions', form); toast.success('Thêm thành công'); }
      load(); setShowForm(false); setEditId(null);
      setForm({ questionContent: '', answer: '', correctAnswer: '', level: 'Easy', lessonId: '', status: 'Active' });
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const del = async (id) => {
    if (!confirm('Xóa câu hỏi này?')) return;
    try { await api.patch(`/questions/${id}/status`, { status: 'Inactive' }); toast.success('Đã xóa'); load(); }
    catch { toast.error('Không thể xóa'); }
  };

  const startEdit = (q) => {
    setForm({ questionContent: q.questionContent, answer: q.answer || '', correctAnswer: q.correctAnswer, level: q.level || 'Easy', lessonId: q.lessonId || '', status: q.status });
    setEditId(q.questionId); setShowForm(true);
  };

  return (
    <div style={s.page}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={s.h1}>❓ Quản lý Câu hỏi ({total})</h1>
        <button style={s.addBtn} onClick={() => { setShowForm(true); setEditId(null); }}>+ Thêm câu hỏi</button>
      </div>

      {/* Filters */}
      <div style={{ display: 'flex', gap: '0.8rem', marginBottom: '1.2rem' }}>
        <input style={s.input} placeholder="Tìm nội dung câu hỏi..." value={filter.search}
          onChange={e => { setFilter(f => ({ ...f, search: e.target.value })); setPage(1); }} />
        <select style={s.select} value={filter.level} onChange={e => { setFilter(f => ({ ...f, level: e.target.value })); setPage(1); }}>
          <option value="">Tất cả mức độ</option>
          <option value="Easy">Dễ</option>
          <option value="Medium">Trung bình</option>
          <option value="Hard">Khó</option>
        </select>
        <select style={s.select} value={filter.status} onChange={e => { setFilter(f => ({ ...f, status: e.target.value })); setPage(1); }}>
          <option value="">Tất cả trạng thái</option>
          <option value="Active">Active</option>
          <option value="Inactive">Inactive</option>
        </select>
      </div>

      {/* Add/Edit Form */}
      {showForm && (
        <form onSubmit={save} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem' }}>
          <h3 style={{ color: '#e2e8f0', marginBottom: '1rem' }}>{editId ? 'Chỉnh sửa câu hỏi' : 'Thêm câu hỏi mới'}</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.8rem' }}>
            <textarea required rows={3} value={form.questionContent} onChange={e => setForm(f => ({ ...f, questionContent: e.target.value }))}
              placeholder="Nội dung câu hỏi..."
              style={{ padding: '0.7rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', resize: 'vertical', fontFamily: 'inherit' }} />
            <textarea rows={3} value={form.answer} onChange={e => setForm(f => ({ ...f, answer: e.target.value }))}
              placeholder="Các đáp án (A. ... | B. ... | C. ... | D. ...)"
              style={{ padding: '0.7rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', resize: 'vertical', fontFamily: 'inherit' }} />
            <div style={{ display: 'flex', gap: '0.8rem', flexWrap: 'wrap' }}>
              <input required value={form.correctAnswer} onChange={e => setForm(f => ({ ...f, correctAnswer: e.target.value }))}
                placeholder="Đáp án đúng (VD: A)" style={{ ...s.input, flex: 1 }} />
              <select style={s.select} value={form.level} onChange={e => setForm(f => ({ ...f, level: e.target.value }))}>
                <option value="Easy">Dễ</option>
                <option value="Medium">Trung bình</option>
                <option value="Hard">Khó</option>
              </select>
              <select style={s.select} value={form.status} onChange={e => setForm(f => ({ ...f, status: e.target.value }))}>
                <option value="Active">Active</option>
                <option value="Inactive">Inactive</option>
              </select>
            </div>
            <div style={{ display: 'flex', gap: '0.8rem' }}>
              <button type="submit" style={{ padding: '0.6rem 1.5rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 }}>Lưu</button>
              <button type="button" onClick={() => setShowForm(false)} style={{ padding: '0.6rem 1.2rem', background: 'rgba(100,116,139,0.2)', border: '1px solid rgba(100,116,139,0.3)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
            </div>
          </div>
        </form>
      )}

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead><tr>{['ID','Nội dung','Đáp án đúng','Mức độ','Trạng thái','Thao tác'].map(h => <th key={h} style={s.th}>{h}</th>)}</tr></thead>
        <tbody>
          {questions.map(q => (
            <tr key={q.questionId}>
              <td style={{ ...s.td, color: '#64748b', fontSize: '0.85rem' }}>{q.questionId}</td>
              <td style={{ ...s.td, fontSize: '0.85rem' }}>{q.questionContent?.substring(0, 80)}{q.questionContent?.length > 80 ? '...' : ''}</td>
              <td style={{ ...s.td, color: '#22c55e', fontWeight: 600 }}>{q.correctAnswer}</td>
              <td style={s.td}><span style={{ fontSize: '0.75rem', color: q.level === 'Easy' ? '#22c55e' : q.level === 'Medium' ? '#f59e0b' : '#ef4444' }}>{q.level}</span></td>
              <td style={s.td}><span style={s.badge(q.status === 'Active')}>{q.status}</span></td>
              <td style={s.td}>
                <button style={s.editBtn} onClick={() => startEdit(q)}>Sửa</button>
                <button style={s.delBtn}  onClick={() => del(q.questionId)}>Xóa</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {/* Pagination */}
      <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '1.5rem' }}>
        {[...Array(Math.min(Math.ceil(total / pageSize), 10))].map((_, i) => (
          <button key={i} onClick={() => setPage(i + 1)}
            style={{ padding: '0.4rem 0.8rem', background: page === i + 1 ? 'rgba(56,189,248,0.3)' : 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: page === i + 1 ? '#38bdf8' : '#e2e8f0', cursor: 'pointer' }}>
            {i + 1}
          </button>
        ))}
      </div>
    </div>
  );
}

