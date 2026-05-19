# Services

Chứa nghiệp vụ nhiều bước, ví dụ:

- `packagePurchaseService.js` — trừ ví + StudentPackage + transactions (Phase 1)
- `vnpayService.js` — tạo URL thanh toán, verify callback (Phase 1)
- `emailService.js` — gửi OTP quên mật khẩu (Phase 1)

Routes chỉ validate input và gọi service.
