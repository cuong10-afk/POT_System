# Cài đặt pot-backend

## Yêu cầu

- Node.js **18+** (khuyến nghị 20 LTS)
- SQL Server + database **OnlineLearningDB11**
- npm

## Các bước

```bash
cd pot-backend
npm install
cp .env.example .env
# Chỉnh .env: DB_*, JWT_SECRET, FRONTEND_URL
npm run verify:env
npm run check:db
npm run dev
```

API: `http://localhost:5000/api`  
Health: `http://localhost:5000/api/health`

## Chạy cùng frontend

```bash
# Terminal 1 — backend
cd pot-backend && npm run dev

# Terminal 2 — frontend
cd pot-frontend
cp .env.example .env
npm install && npm run dev
```

Frontend: `http://localhost:5173`

## Scripts

| Lệnh | Mô tả |
|------|--------|
| `npm run dev` | Nodemon |
| `npm start` | Production |
| `npm run check:db` | Test kết nối SQL |
| `npm run verify:env` | Kiểm tra .env |

## Tài liệu liên quan

- [ARCHITECTURE.md](./ARCHITECTURE.md)
- [MIGRATION_MAP.md](./MIGRATION_MAP.md)
- [database/README.md](./database/README.md)
