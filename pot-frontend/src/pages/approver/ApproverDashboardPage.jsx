import { Link } from 'react-router-dom';

const links = [
  { to: '/approver/grades', label: '🎓 Quản lý lớp' },
  { to: '/approver/subjects', label: '📖 Môn học' },
  { to: '/approver/lessons', label: '📄 Duyệt bài học' },
  { to: '/approver/tests', label: '📝 Duyệt đề thi' },
  { to: '/approver/reports', label: '❗ Báo cáo câu hỏi' },
];

export default function ApproverDashboardPage() {
  return (
    <div style={{ padding: '2rem', maxWidth: 720, margin: '0 auto' }}>
      <h1 style={{ color: '#a78bfa', marginBottom: '0.5rem' }}>Content Approver</h1>
      <p style={{ color: '#94a3b8', marginBottom: '2rem' }}>
        Duyệt bài học và đề thi do Content Manager tạo, quản lý cấu trúc lớp / môn học.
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


