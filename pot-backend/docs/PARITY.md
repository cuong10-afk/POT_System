# Đối chiếu chức năng với POT_System (Java)

**Mục tiêu:** Gần nhất có thể với bản gốc, **không** bao gồm Phase 6 (Docker/deploy).

**Cập nhật:** 2026-05-19

---

## Đã bổ sung trong đợt parity

### Backend API mới / mở rộng

| Tính năng Java | API Node |
|----------------|----------|
| Parent tìm HS theo email | `GET /api/users/search-student?email=` |
| DeleteUserServlet | `DELETE /api/users/:id` |
| manageTestQuestionServlet | `GET/POST/DELETE /api/tests/:id/questions` (+ nội dung câu hỏi) |
| Mentor: progress, schedule, chat | `/api/mentor/assignments/:id/*` |
| LearningStatsStd5Servlet | `GET /api/tests/stats/by-grade`, `by-subject` |
| TransactionHistoryServlet (filter) | `GET /api/wallet/my/transactions?page&status` |
| walletTransactionList.jsp | `GET /api/wallet/admin/transactions` |
| EditTransactionServlet | `PUT /api/transactions/:id` |
| SystemStatsChatServlet | `POST /api/ai/system-chat` |
| WalletTopUpServlet | `POST /api/wallet/topup` (đã có, thêm FE) |

### Frontend mới

| JSP / flow Java | React |
|-----------------|-------|
| Link student (Parent) | `LinkStudentPage` → `search-student` |
| manageTestQuestions.jsp | `ManageTestQuestionsPage` — `/admin/tests/:id/questions`, `/cm/tests/:id/questions` |
| Admin add user | Form trong `UserListPage` |
| Admin mentor assign | `MentorAssignmentsPage` |
| Admin wallet top-up | `WalletTopUpPage` |
| Admin wallet transactions | `WalletTransactionsPage` |
| Mentor dashboard + detail | `/mentor`, `/mentor/assignments/:id` (chat, lịch, tiến độ) |
| testDetailApprover.jsp | `ApproverTestDetailPage` |
| learningStats_grade/subject Std5 | Tab trong `LearningStatsPage` |
| gradeListInterface | `GradeBrowsePage` — `/grades` |
| AICreateQuestionStdServlet | Nút luyện tập AI trên `LessonDetailPage` |

---

## Bổ sung đợt 2 (2026-05-19)

| Tính năng | Trạng thái |
|-----------|------------|
| OTP đăng ký + check-email | ✅ `POST /auth/send-verification`, RegisterPage |
| CM AI tools UI | ✅ `/cm/ai-tools` |
| CM lesson detail + chat AI | ✅ `/cm/lessons/:id` |
| Admin system stats chat | ✅ Widget trên Admin Dashboard |
| CV Mentor + Admin duyệt | ✅ `/api/cv`, Profile Mentor, `/admin/cv` |
| Báo cáo thống kê | ✅ Stats trên ReportListPage |
| AI chat ngữ cảnh bài học | ✅ `location.state.lessonContext` |

## Còn khác biệt nhỏ (chấp nhận được)

| Mục | Ghi chú |
|-----|---------|
| Portal login Admin riêng URL | Dùng chung `/login` + redirect role |
| Upload file CV multipart | Dùng URL/path (static `/uploads`) |
| Một số JSP add/edit tách file | Gộp modal trong list (UX tương đương) |

---

## Kiểm tra

```bash
cd pot-backend && npm test    # 13/13
cd pot-frontend && npm run build
```

Xem thêm: `AUDIT.md`, `MIGRATION_MAP.md`
