# Controllers (tùy chọn)

Khi một file trong `src/routes/` quá dài (>150 dòng), tách handler sang đây:

```
routes/lesson.routes.js  →  gọi lessonController.list, .create, ...
controllers/lessonController.js
```

**Giai đoạn 0:** Logic vẫn nằm trong `routes/`. Refactor dần từ Phase 1 (purchase, VNPay).
