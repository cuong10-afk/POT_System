# Phase 3 — Admin packages/income, student pages, landing

## Backend

| API | Mô tả |
|-----|--------|
| `GET /api/packages/admin/list` | Admin: danh sách gói có phân trang |
| `GET /api/transactions/income` | Admin: biểu đồ doanh thu (`filterType=year\|month\|week`) |
| `GET /api/ai/stats-summary` | Admin: tổng doanh thu, users, giao dịch gần đây |
| `POST /api/questions/:id/report` | Học sinh báo cáo câu hỏi (đã có, FE Phase 3) |

`transactionDao`: thêm `getDailyIncomeInWeek`.

## Frontend

| Trang | Route |
|-------|--------|
| Landing (public) | `/` |
| Admin gói học | `/admin/packages` |
| Admin doanh thu | `/admin/income` |
| Học sinh — danh sách đề | `/tests` |
| Báo cáo câu hỏi | Modal trong `/lessons/:id` |

Navbar: student thêm Đề thi, Lịch sử; admin thêm Gói học, Doanh thu.

## Kiểm thử

1. Admin → `/admin/packages` — CRUD gói
2. Admin → `/admin/income` — xem biểu đồ theo năm/tháng/tuần
3. Student → `/tests` — chọn lớp/môn, làm đề
4. Student → bài học → Báo cáo câu hỏi sai
5. Trang chủ `/` khi chưa đăng nhập
