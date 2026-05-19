# Database — POT System

## Database name

`OnlineLearningDB11` — cùng database với project Java **POT_System** (`DBContext.java`).

## Cách có schema + dữ liệu

1. **Đã chạy POT Java trước đó:** Dùng lại SQL Server local, không cần script mới.
2. **Máy mới:** Export backup `.bak` từ máy team hoặc chạy script SQL mà nhóm SWP391 đã có (file `.sql` trong tài liệu đồ án).
3. **Kiểm tra kết nối:**
   ```bash
   cd pot-backend
   cp .env.example .env
   # Sửa DB_USER, DB_PASSWORD
   npm run check:db
   ```

## Bảng chính (tham chiếu migration)

| Nhóm | Bảng |
|------|------|
| User | `[User]`, Wallet, WalletTransaction |
| Nội dung | Grade, Subject, Chapter, Lesson, Question |
| Kiểm tra | Test, TestQuestion, TestAttempt, TestQuestionResult |
| Gói học | Package, StudentPackage, Transaction |
| Khác | Notification, QuestionReport, MentorAssignment, MentorProgress |

## Lưu ý cột User

- Java POT login user bằng **username**; API Node hiện dùng **email**.
- Nếu user cũ chỉ có `username`, cần cập nhật `email` hoặc bổ sung login bằng username (Phase 1).

## Azure SQL (deploy)

Trong `.env`:

```
DB_SERVER=your-server.database.windows.net
DB_ENCRYPT=true
```

Firewall: cho phép IP máy deploy / App Service.
