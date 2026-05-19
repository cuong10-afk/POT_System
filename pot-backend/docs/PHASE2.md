# Phase 2 — Content Manager & Content Approver

## Backend

### Phân quyền (`src/middleware/roles.js`)

| Middleware | Roles |
|------------|-------|
| `isEditor` | Admin, Content Manager |
| `isReviewer` | Admin, Content Approver |
| `isContentStaff` | Admin, CM, Approver |
| `isStaffAdmin` | Admin, Content Approver |

### Routes cập nhật

- **Grade** — POST/PUT/DELETE: Admin + Approver
- **Subject** — CRUD: Admin + CM + Approver
- **Chapter** — CRUD: Admin + CM
- **Lesson** — CRUD: CM (tạo → `Pending`), Approver duyệt; `GET /api/lessons/pending`, `PATCH /api/lessons/:id/status`
- **Question** — CRUD: Admin + CM; reports: Content Staff
- **Test** — (đã có) CM tạo `Pending`; `GET /api/tests/pending`, `PATCH /api/tests/:id/status`

## Frontend

### Content Manager (`/cm/*`)

- Dashboard `/cm`
- Tái sử dụng trang admin: subjects, chapters, lessons, questions, tests, reports

### Content Approver (`/approver/*`)

- Dashboard `/approver`
- Grades, subjects (trang admin)
- `ApproverLessonListPage`, `ApproverLessonReviewPage` — duyệt bài học
- `ApproverTestListPage` — duyệt đề thi pending

### Auth

- `AuthContext`: `isContentManager`, `isContentApprover`
- Login redirect theo role
- Navbar riêng cho CM / Approver

## Kiểm thử nhanh

1. Đăng nhập user role `Content Manager` → `/cm`
2. Tạo bài học mới → status `Pending`
3. Đăng nhập `Content Approver` → `/approver/lessons` → Duyệt
4. CM tạo đề thi → Approver duyệt tại `/approver/tests`
