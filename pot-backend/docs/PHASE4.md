# Phase 4 — UI hoàn thiện

## Design system (`pot-frontend`)

- **`src/components/ui/ui.css`** — nút, form, bảng, modal, pagination, loading
- **`PageShell`** — header trang thống nhất
- **`LoadingSpinner`**, **`EmptyState`**, **`Pagination`**

## Layout

- **`AppLayout`** — Navbar / PublicNavbar + Footer + ScrollToTop
- **`PublicNavbar`** — landing & auth (đăng nhập / đăng ký)
- **`Footer`** — trang công khai

## Responsive

- Navbar **mobile menu** (☰) cho admin nhiều mục
- Landing CSS riêng (`landing.css`)
- `index.html`: title, meta, `lang="vi"`

## Cải thiện UX

- Toast dark theme
- ProtectedRoute dùng spinner
- 404 page cải thiện
- `TransactionListPage` mẫu dùng PageShell + data-table

## Tiếp theo (Phase 5–6)

- Test tự động, hardening bảo mật
- Docker / deploy production
