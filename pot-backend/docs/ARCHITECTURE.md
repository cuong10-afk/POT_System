# Kiến trúc pot-backend

## Luồng request

```
Client (React)
    → Express (app.js)
    → middleware/auth.js, roleCheck.js
    → routes/*.routes.js
    → dao/*.js
    → SQL Server (mssql pool)
```

## Quy ước thư mục (Phase 0 → mở rộng dần)

| Thư mục | Vai trò |
|---------|---------|
| `src/routes/` | Định nghĩa URL + HTTP method, gọi service/dao |
| `src/dao/` | Truy vấn SQL (migrate từ `dal/*.java`) |
| `src/middleware/` | JWT, phân quyền role |
| `src/constants/` | Hằng số role, status |
| `src/utils/` | Helper dùng chung (`apiResponse`, …) |
| `src/controllers/` | *(tùy chọn)* Tách handler khỏi route khi file route > ~150 dòng |
| `src/services/` | *(tùy chọn)* Nghiệp vụ phức tạp (purchase, VNPay, email) |
| `uploads/` | File tĩnh phục vụ qua `/uploads` |

## Chuẩn response JSON

```json
{ "success": true, "data": {}, "message": "..." }
{ "success": false, "message": "..." }
```

Helper: `src/utils/apiResponse.js`

## Phân quyền

- `middleware/auth.js` — xác thực JWT, gắn `req.user`
- `middleware/roleCheck.js` — `requireRole('Admin', 'Content Manager')`
- Hằng role: `src/constants/roles.js`

## Map với Java cũ

| Java | Node |
|------|------|
| `@WebServlet` | `src/routes/*.routes.js` |
| `*DAO.java` | `src/dao/*Dao.js` |
| `HttpSession` | JWT + `Authorization: Bearer` |
| `request.getParameter` | `req.body` / `req.query` |
| JSP forward | React SPA gọi REST API |

Chi tiết từng Servlet: [MIGRATION_MAP.md](./MIGRATION_MAP.md)
