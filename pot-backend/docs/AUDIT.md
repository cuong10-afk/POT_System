# Audit migration POT_System → pot-backend / pot-frontend

**Ngày:** 2026-05-19  
**Phạm vi:** So sánh với Java gốc (`POT_System`), sửa lỗi bảo mật, route order, thiếu tính năng cốt lõi.

---

## Đã sửa trong đợt audit

### Backend — lỗi nghiêm trọng

| Vấn đề | Sửa |
|--------|-----|
| `GET /api/questions/reports/list` bị nuốt bởi `GET /:id` | Đặt route `/reports/*` **trước** `/:id` |
| `PATCH /notifications/read-all` sau `/:id/read` | Đặt `read-all` **trước** `/:id/read` |
| `GET /api/tests/attempts/:id` sau `GET /:id` | Đặt `/attempts/*` **trước** `/:id` |
| Transaction / test attempt / notification không kiểm tra owner | Thêm kiểm tra `userId` / Admin |
| Package `student/:id` Parent xem được mọi HS | Kiểm tra `getLinkedStudents` |
| Report gửi `reason` nhưng DAO cần `reportContent` | Map đúng field |
| AI `generate-questions` / `generate-test` mở cho Student | Chỉ Admin + Content Manager |
| Lesson `chapter/:id`, `subject/:id` không kiểm tra gói | Auth + kiểm tra grade theo package |

### Backend — bổ sung

- `GET /api/auth/check-email` (CheckEmailServlet)
- `GET /api/questions/reports/stats`
- `GET/POST /api/mentor/*` (my-mentees, assignments)

### Frontend

- Redirect sau login/register theo role (`roleRedirect.js`)
- Parent → `/packages`, Mentor → `/mentor`
- Route học sinh chỉ `roles={['Student']}`
- Trang `MentorDashboardPage`, navbar mentor
- Xóa file orphan `AdminPages.jsx`

---

## Còn thiếu so với Java (ưu tiên thấp / phase sau)

| Module Java | Ghi chú |
|-------------|---------|
| Chat (ChatDAO) | Chưa có API + FE |
| Schedule (ScheduleDAO) | Chưa có |
| CV upload (CVDAO) | Chưa có |
| Mentor progress chi tiết | Chỉ assignment cơ bản |
| RegisterAdminServlet | Admin tạo user qua `/api/users` |
| Forgot password Admin riêng | Dùng chung flow email |
| SystemStatsChatServlet đầy đủ | Có `GET /api/ai/stats-summary` một phần |
| Practice history detail page | API có, FE chưa chi tiết |
| Phase 6 Docker / deploy | Chưa làm |

---

## Kiểm tra sau audit

```bash
cd pot-backend && npm test
cd pot-frontend && npm run build
```

---

## Tham chiếu

- Bản đồ Servlet: `MIGRATION_MAP.md`
- Tiến độ phase: `../../SETUP.md`
