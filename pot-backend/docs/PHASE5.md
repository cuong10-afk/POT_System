# Phase 5 — Test & bảo mật

## Bảo mật backend

| Thành phần | Mô tả |
|------------|--------|
| **helmet** | Security headers, ẩn `X-Powered-By` |
| **express-rate-limit** | Giới hạn API chung + auth (login/register/forgot) |
| **validate.js** | `express-validator` cho login, register, forgot-password |
| **createApp.js** | Tách app factory — test không cần listen DB |
| **Production** | Lỗi 500 không lộ stack; JWT_SECRET bắt buộc ≥32 ký tự |
| **Body limit** | JSON 2mb (giảm từ 10mb) |

## Scripts

```bash
npm run test            # Unit + HTTP smoke tests
npm run security:check  # Kiểm tra JWT, env production
npm run verify:env      # Biến môi trường bắt buộc
```

## Tests (`tests/`)

- `apiResponse.test.js` — helper response
- `roles.test.js` — hằng số phân quyền
- `http.security.test.js` — health, 404, 401, validation (supertest, không DB)

## Frontend

- Axios đã có interceptor 401 → logout (Phase trước)

## Tiếp theo — Phase 6

Docker, docker-compose, hướng dẫn deploy production.
