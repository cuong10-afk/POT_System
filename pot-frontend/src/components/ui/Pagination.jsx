export default function Pagination({ page, pageSize, total, onPageChange }) {
  if (!total || total <= pageSize) return null;
  const totalPages = Math.ceil(total / pageSize);
  return (
    <div className="pagination">
      <button type="button" className="btn btn-secondary btn-sm" disabled={page <= 1} onClick={() => onPageChange(page - 1)}>
        ← Trước
      </button>
      <span className="pagination-info">Trang {page} / {totalPages}</span>
      <button type="button" className="btn btn-secondary btn-sm" disabled={page >= totalPages} onClick={() => onPageChange(page + 1)}>
        Sau →
      </button>
    </div>
  );
}
