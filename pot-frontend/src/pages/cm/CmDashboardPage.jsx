import { Link } from 'react-router-dom';

const links = [
  { to: '/cm/subjects', label: '📖 Môn học' },
  { to: '/cm/chapters', label: '📑 Chương' },
  { to: '/cm/lessons', label: '📄 Bài học' },
  { to: '/cm/questions', label: '❓ Câu hỏi' },
  { to: '/cm/tests', label: '📝 Đề thi' },
  { to: '/cm/reports', label: '❗ Báo cáo câu hỏi' },
  { to: '/cm/ai-tools', label: '🤖 Công cụ AI' },
];

export default function CmDashboardPage() {
  return (
    <div style={{ padding: '2rem', maxWidth: 720, margin: '0 auto' }}>
      <h1 style={{ color: '#38bdf8', marginBottom: '0.5rem' }}>Content Manager</h1>
      <p style={{ color: '#94a3b8', marginBottom: '2rem' }}>
        Tạo và chỉnh sửa nội dung học. Bài học và đề thi mới sẽ ở trạng thái <strong>Pending</strong> chờ duyệt.
      </p>
      <div style={{ display: 'grid', gap: '0.75rem' }}>
        {links.map(l => (
          <Link key={l.to} to={l.to} style={{
            display: 'block', padding: '1rem 1.25rem', borderRadius: '0.75rem',
            background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)',
            color: '#e2e8f0', textDecoration: 'none', fontWeight: 500,
          }}>{l.label}</Link>
        ))}
      </div>
    </div>
  );
}


