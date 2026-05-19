/**
 * LessonListAdminPage.jsx — Quản lý bài học
 * Thay thế: LessonListServlet + AddLessonServlet + EditLessonServlet
 */
import { useState, useEffect, useCallback } from 'react';
import { Link, useLocation } from 'react-router-dom';
import api from '../../api/axiosConfig';
import toast from 'react-hot-toast';

const sty = {
  th:  { padding: '0.8rem 1rem', color: '#64748b', fontWeight: 600, textAlign: 'left', fontSize: '0.8rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  td:  { padding: '0.7rem 1rem', color: '#e2e8f0', borderBottom: '1px solid rgba(255,255,255,0.05)', fontSize: '0.875rem' },
  inp: { padding: '0.55rem 0.9rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.5rem', color: '#f1f5f9', outline: 'none' },
  btn: (c) => ({ padding: '0.28rem 0.6rem', background: `rgba(${c},0.15)`, border: `1px solid rgba(${c},0.3)`, borderRadius: '0.3rem', cursor: 'pointer', fontSize: '0.78rem', fontWeight: 500 }),
};

const BLANK = { lessonName: '', chapterId: '', contentText: '', fileUrl: '', status: 'Active' };

export default function LessonListAdminPage() {
  const location = useLocation();
  const isCm = location.pathname.startsWith('/cm');
  const [lessons,  setLessons]  = useState([]);
  const [chapters, setChapters] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [total,    setTotal]    = useState(0);
  const [filter,   setFilter]   = useState({ search: '', subjectId: '', chapterId: '', status: '' });
  const [page,     setPage]     = useState(1);
  const [showForm, setShowForm] = useState(false);
  const [editId,   setEditId]   = useState(null);
  const [form,     setForm]     = useState(BLANK);
  const [formSubj, setFormSubj] = useState('');
  const [formCh,   setFormCh]   = useState([]);
  const pageSize = 12;

  const load = useCallback(() => {
    api.get(`/lessons?search=${filter.search}&subjectId=${filter.subjectId}&chapterId=${filter.chapterId}&status=${filter.status}&page=${page}&pageSize=${pageSize}`)
      .then(r => { setLessons(r.data.data || []); setTotal(r.data.total || 0); });
  }, [filter, page]);

  useEffect(() => { load(); }, [load]);
  useEffect(() => { api.get('/subjects?pageSize=200').then(r => setSubjects(r.data.data || [])); }, []);
  useEffect(() => {
    if (!filter.subjectId) { setChapters([]); return; }
    api.get(`/chapters/subject/${filter.subjectId}`).then(r => setChapters(r.data.data || []));
  }, [filter.subjectId]);
  useEffect(() => {
    if (!formSubj) { setFormCh([]); return; }
    api.get(`/chapters/subject/${formSubj}`).then(r => setFormCh(r.data.data || []));
  }, [formSubj]);

  const save = async (e) => {
    e.preventDefault();
    if (!form.chapterId) return toast.error('Chọn chương');
    try {
      if (editId) { await api.put(`/lessons/${editId}`, form); toast.success('Cập nhật thành công'); }
      else        { await api.post('/lessons', form);           toast.success('Thêm thành công'); }
      load(); setShowForm(false); setEditId(null); setForm(BLANK); setFormSubj('');
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const startEdit = (l) => {
    setForm({ lessonName: l.lessonName, chapterId: String(l.chapterId), contentText: l.contentText || '', fileUrl: l.fileUrl || '', status: l.status });
    setFormSubj(String(l.subjectId || ''));
    setEditId(l.lessonId); setShowForm(true);
  };

  const toggle = async (l) => {
    try {
      if (l.status === 'Active') { await api.patch(`/lessons/${l.lessonId}/inactive`); toast.success('Đã vô hiệu hóa'); }
      else                       { await api.patch(`/lessons/${l.lessonId}/recover`);  toast.success('Đã khôi phục'); }
      load();
    } catch (err) { toast.error(err.response?.data?.message || 'Thất bại'); }
  };

  const del = async (id) => {
    if (!confirm('Xóa bài học này?')) return;
    try { await api.delete(`/lessons/${id}`); toast.success('Đã xóa'); load(); }
    catch (err) { toast.error(err.response?.data?.message || 'Không thể xóa'); }
  };

  return (
    <div style={{ padding: '2rem', maxWidth: 1100, margin: '0 auto' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h1 style={{ color: '#38bdf8', fontSize: '1.5rem', fontWeight: 700 }}>📖 Quản lý Bài học ({total})</h1>
        <button onClick={() => { setShowForm(true); setEditId(null); setForm(BLANK); setFormSubj(''); }}
          style={{ padding: '0.5rem 1.2rem', background: 'linear-gradient(135deg,#0ea5e9,#6366f1)', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 }}>
          + Thêm bài học
        </button>
      </div>

      {/* Filters */}
      <div style={{ display: 'flex', gap: '0.7rem', marginBottom: '1.2rem', flexWrap: 'wrap' }}>
        <input style={{ ...sty.inp, flex: 1, minWidth: 180 }} placeholder="Tìm tên bài học..." value={filter.search}
          onChange={e => { setFilter(f => ({ ...f, search: e.target.value })); setPage(1); }} />
        <select style={sty.inp} value={filter.subjectId}
          onChange={e => { setFilter(f => ({ ...f, subjectId: e.target.value, chapterId: '' })); setPage(1); }}>
          <option value="">Tất cả môn</option>
          {subjects.map(s => <option key={s.subjectId} value={s.subjectId}>{s.subjectName}</option>)}
        </select>
        {chapters.length > 0 && (
          <select style={sty.inp} value={filter.chapterId}
            onChange={e => { setFilter(f => ({ ...f, chapterId: e.target.value })); setPage(1); }}>
            <option value="">Tất cả chương</option>
            {chapters.map(c => <option key={c.chapterId} value={c.chapterId}>{c.chapterName}</option>)}
          </select>
        )}
        <select style={sty.inp} value={filter.status}
          onChange={e => { setFilter(f => ({ ...f, status: e.target.value })); setPage(1); }}>
          <option value="">Tất cả trạng thái</option>
          <option value="Active">Active</option>
          <option value="Inactive">Inactive</option>
        </select>
      </div>

      {/* Form */}
      {showForm && (
        <form onSubmit={save} style={{ background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '1rem', padding: '1.5rem', marginBottom: '1.5rem' }}>
          <h3 style={{ color: '#e2e8f0', marginBottom: '1rem', fontSize: '1rem' }}>{editId ? 'Chỉnh sửa bài học' : 'Thêm bài học mới'}</h3>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.8rem' }}>
            <input required style={{ ...sty.inp, gridColumn: '1/-1' }} placeholder="Tên bài học *" value={form.lessonName}
              onChange={e => setForm(f => ({ ...f, lessonName: e.target.value }))} />
            <select required style={sty.inp} value={formSubj} onChange={e => { setFormSubj(e.target.value); setForm(f => ({ ...f, chapterId: '' })); }}>
              <option value="">-- Chọn môn học *</option>
              {subjects.map(s => <option key={s.subjectId} value={s.subjectId}>{s.subjectName}</option>)}
            </select>
            <select required style={sty.inp} value={form.chapterId} onChange={e => setForm(f => ({ ...f, chapterId: e.target.value }))}>
              <option value="">-- Chọn chương *</option>
              {formCh.map(c => <option key={c.chapterId} value={c.chapterId}>{c.chapterName}</option>)}
            </select>
            <textarea rows={4} style={{ ...sty.inp, gridColumn: '1/-1', resize: 'vertical', fontFamily: 'inherit', lineHeight: 1.6 }}
              placeholder="Nội dung bài học..." value={form.contentText}
              onChange={e => setForm(f => ({ ...f, contentText: e.target.value }))} />
            <input style={sty.inp} placeholder="URL tài liệu (PDF/link)" value={form.fileUrl}
              onChange={e => setForm(f => ({ ...f, fileUrl: e.target.value }))} />
            <select style={sty.inp} value={form.status} onChange={e => setForm(f => ({ ...f, status: e.target.value }))}>
              <option value="Active">Active</option>
              <option value="Inactive">Inactive</option>
            </select>
          </div>
          <div style={{ display: 'flex', gap: '0.8rem', marginTop: '1rem' }}>
            <button type="submit" style={{ padding: '0.6rem 1.5rem', background: '#22c55e', border: 'none', borderRadius: '0.5rem', color: 'white', cursor: 'pointer', fontWeight: 600 }}>Lưu</button>
            <button type="button" onClick={() => setShowForm(false)} style={{ padding: '0.6rem 1.2rem', background: 'rgba(100,116,139,0.2)', border: '1px solid rgba(100,116,139,0.3)', borderRadius: '0.5rem', color: '#94a3b8', cursor: 'pointer' }}>Hủy</button>
          </div>
        </form>
      )}

      {/* Table */}
      <div style={{ overflowX: 'auto' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead><tr>{['ID','Tên bài học','Chương','Môn học','Trạng thái','Thao tác'].map(h => <th key={h} style={sty.th}>{h}</th>)}</tr></thead>
          <tbody>
            {lessons.map(l => (
              <tr key={l.lessonId}>
                <td style={{ ...sty.td, color: '#64748b' }}>{l.lessonId}</td>
                <td style={sty.td}>{l.lessonName}</td>
                <td style={{ ...sty.td, color: '#94a3b8', fontSize: '0.82rem' }}>{l.chapterName || `#${l.chapterId}`}</td>
                <td style={{ ...sty.td, color: '#7dd3fc', fontSize: '0.82rem' }}>{l.subjectName || '—'}</td>
                <td style={sty.td}>
                  <span style={{ padding: '0.2rem 0.6rem', borderRadius: '0.3rem', fontSize: '0.73rem', fontWeight: 700, background: l.status === 'Active' ? 'rgba(34,197,94,0.2)' : 'rgba(239,68,68,0.2)', color: l.status === 'Active' ? '#22c55e' : '#ef4444' }}>
                    {l.status}
                  </span>
                </td>
                <td style={sty.td}>
                  {isCm && (
                    <Link to={`/cm/lessons/${l.lessonId}`} style={{ ...sty.btn('167,139,250'), color: '#a78bfa', marginRight: '0.3rem', textDecoration: 'none', display: 'inline-block' }}>Chi tiết</Link>
                  )}
                  <button onClick={() => startEdit(l)} style={{ ...sty.btn('56,189,248'), color: '#38bdf8', marginRight: '0.3rem' }}>Sửa</button>
                  <button onClick={() => toggle(l)} style={{ ...sty.btn(l.status === 'Active' ? '239,68,68' : '34,197,94'), color: l.status === 'Active' ? '#ef4444' : '#22c55e', marginRight: '0.3rem' }}>
                    {l.status === 'Active' ? 'Vô hiệu' : 'Khôi phục'}
                  </button>
                  {l.status === 'Inactive' && (
                    <button onClick={() => del(l.lessonId)} style={{ ...sty.btn('239,68,68'), color: '#ef4444' }}>Xóa</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {lessons.length === 0 && <p style={{ color: '#64748b', textAlign: 'center', padding: '2rem' }}>Không có bài học.</p>}

      {/* Pagination */}
      <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '1.5rem' }}>
        <button disabled={page === 1} onClick={() => setPage(p => p - 1)}
          style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page === 1 ? 'not-allowed' : 'pointer', opacity: page === 1 ? 0.4 : 1 }}>← Trước</button>
        <span style={{ padding: '0.4rem 1rem', color: '#94a3b8' }}>Trang {page} / {Math.ceil(total / pageSize) || 1}</span>
        <button disabled={page * pageSize >= total} onClick={() => setPage(p => p + 1)}
          style={{ padding: '0.4rem 1rem', background: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.15)', borderRadius: '0.4rem', color: '#e2e8f0', cursor: page * pageSize >= total ? 'not-allowed' : 'pointer', opacity: page * pageSize >= total ? 0.4 : 1 }}>Sau →</button>
      </div>
    </div>
  );
}

