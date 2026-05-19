export default function EmptyState({ icon = '📭', title = 'Không có dữ liệu', description }) {
  return (
    <div className="empty-state card">
      <div className="empty-state-icon">{icon}</div>
      <p style={{ fontWeight: 600, color: 'var(--text)', marginBottom: '0.35rem' }}>{title}</p>
      {description && <p style={{ fontSize: '0.85rem' }}>{description}</p>}
    </div>
  );
}
