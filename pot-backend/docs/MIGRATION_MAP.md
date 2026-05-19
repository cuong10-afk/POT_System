# Bản đồ migration: POT Java → Node API

**Cập nhật:** Audit 2026-05-19 (sau Phase 1–5)

**Chú thích:**  
`Done` — API + FE tương đương  
`Partial` — Có nhưng thiếu chi tiết hoặc khác Java  
`Missing` — Chưa có  

---

## Auth & User

| Java Servlet | Node API | Status |
|--------------|----------|--------|
| LoginUserServlet | `POST /api/auth/login` (email hoặc username) | Done |
| LoginAdminServlet | Cùng login, redirect FE theo role | Done |
| RegisterUserServlet | `POST /api/auth/register` | Done |
| RegisterAdminServlet | `POST /api/users` (Admin) | Partial |
| LogoutServlet | `POST /api/auth/logout` | Done |
| ChangePasswordServlet | `POST /api/auth/change-password` | Done |
| ForgotPassword / Reset | `POST forgot-password`, `reset-password` | Done |
| CheckEmailServlet | `GET /api/auth/check-email` | Done |
| CheckUserRoleServlet | Role trong JWT + `/api/auth/me` | Partial |
| ProfileServlet / EditProfile | `GET /api/auth/me`, `PUT /api/users/:id` | Done |
| UserList / Add / Edit / Delete | `/api/users` CRUD | Done (Admin FE) |
| LinkStudent / ListLinkedStudents | `POST/DELETE link-student`, `GET my-students` | Done (Parent FE) |

---

## Grade / Subject / Chapter / Lesson

| Java Servlet | Node API | Status |
|--------------|----------|--------|
| Grade CRUD | `/api/grades` | Done |
| Subject CRUD + by grade | `/api/subjects` | Done |
| Chapter CRUD + by subject | `/api/chapters` | Done |
| Lesson CRUD + pending duyệt | `/api/lessons` | Done |
| Lesson student + package gate | `GET /lessons`, `/:id`, `chapter/:id`, `subject/:id` | Done |
| CM / Approver portals | FE `/cm`, `/approver` | Done |

---

## Question & Report

| Java Servlet | Node API | Status |
|--------------|----------|--------|
| Question CRUD | `/api/questions` | Done |
| ReportQuestionServlet | `POST /api/questions/:id/report` | Done |
| ReviewReport / SearchReport | `GET/PUT /api/questions/reports/*` | Done |
| viewQuestionReportStatistics | `GET /api/questions/reports/stats` | Done |

---

## Test & Practice

| Java Servlet | Node API | Status |
|--------------|----------|--------|
| Test list / CRUD | `/api/tests` | Done |
| Test approver | `GET pending`, `PATCH status` | Done |
| Take test / submit | `POST start`, `POST submit` | Done |
| Test result | `GET /api/tests/attempts/:id` (ownership) | Done |
| Practice history / learning stats | `/api/tests/my-history`, `stats/learning` | Partial (FE detail thiếu) |
| AI generate test/questions | `/api/ai/generate-*` (CM/Admin only) | Done |

---

## Package, Wallet, Transaction

| Java Servlet | Node API | Status |
|--------------|----------|--------|
| Package CRUD | `/api/packages` | Done |
| PurchasePackageServlet | `POST /api/packages/purchase` | Done |
| VNPay return | `/api/packages/vnpay-return` | Done |
| Wallet / topup | `/api/wallet` | Done |
| Transactions | `/api/transactions` (ownership GET) | Done |
| IncomeManagementAdmServlet | `/api/packages/income/*` | Done |

---

## Notification & AI

| Java Servlet | Node API | Status |
|--------------|----------|--------|
| NotificationServlet | `/api/notifications` | Done |
| AIChatServlet | `POST /api/ai/chat` | Done |
| SystemStatsChatServlet | `GET /api/ai/stats-summary` | Partial |
| Personalized practice | `POST /api/ai/personalized-practice` | Done |

---

## Mentor

| Java Servlet | Node API | Status |
|--------------|----------|--------|
| MentorAssignment* | `GET /api/mentor/my-mentees`, Admin assignments | Partial |
| MentorProgress* | DAO có, route Missing | Missing |
| Mentor dashboard JSP | FE `/mentor` | Partial |

---

## Chưa migrate

| Module | Ghi chú |
|--------|---------|
| ChatDAO / chat JSP | Missing |
| ScheduleDAO | Missing |
| CVDAO | Missing |
| Một số servlet AJAX nhỏ | Gộp vào REST hoặc bỏ |

---

## Frontend React (tóm tắt)

| Khu vực | Path | Status |
|---------|------|--------|
| Landing | `/` | Done |
| Auth | `/login`, `/register`, forgot/reset | Done |
| Student | `/dashboard`, `/lessons`, `/tests`, … | Done (role guard Student) |
| Parent | `/packages`, `/wallet`, `/link-student` | Done |
| Admin | `/admin/*` | Done |
| CM | `/cm/*` | Done |
| Approver | `/approver/*` | Done |
| Mentor | `/mentor` | Partial |
