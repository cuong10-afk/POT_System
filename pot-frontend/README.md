# pot-frontend — POT System (React + Vite)

Giao diện thay thế 95 JSP của project Java **POT_System**.

## Yêu cầu

- Node.js 18+
- **pot-backend** đang chạy tại `http://localhost:5000`

## Cài đặt

```bash
cd pot-frontend
npm install
cp .env.example .env
npm run dev
```

Mở: `http://localhost:5173`

## Biến môi trường

| Biến | Mô tả |
|------|--------|
| `VITE_API_URL` | URL API, mặc định `http://localhost:5000/api` |

## Build production

```bash
npm run build
npm run preview
```

Deploy thư mục `dist/` lên Vercel/Netlify; set `VITE_API_URL` trỏ tới API production.

## Cấu trúc

```
src/
  api/axiosConfig.js   — Axios + JWT interceptor
  context/AuthContext.jsx
  components/          — Navbar, ProtectedRoute
  pages/
    auth/              — Login, Register
    student/           — Dashboard, lessons, tests
    parent/            — Packages, wallet, link student
    admin/             — CRUD quản trị
    shared/            — Profile, notifications, AI chat
```

Tài liệu migration: `../pot-backend/docs/MIGRATION_MAP.md`
