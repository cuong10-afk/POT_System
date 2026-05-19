/**
 * PageShell — layout thống nhất cho các trang nội bộ
 */
export default function PageShell({ title, subtitle, actions, children, wide = false }) {
  return (
    <div className={`page fade-in ${wide ? 'page-wide' : ''}`}>
      {(title || actions) && (
        <header className="page-header">
          <div>
            {title && <h1 className="page-title">{title}</h1>}
            {subtitle && <p className="page-subtitle">{subtitle}</p>}
          </div>
          {actions && <div className="page-actions">{actions}</div>}
        </header>
      )}
      {children}
    </div>
  );
}
