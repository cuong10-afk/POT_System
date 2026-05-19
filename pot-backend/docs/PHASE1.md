# Giai đoạn 1 — Hoàn thành

## API mới

| Method | Endpoint                    | Mô tả                                                 |
| ------ | --------------------------- | ----------------------------------------------------- |
| POST   | `/api/packages/purchase`    | Mua gói (Parent): trừ ví, StudentPackage, Transaction |
| POST   | `/api/wallet/vnpay/create`  | Tạo URL nạp tiền VNPay                                |
| GET    | `/api/wallet/vnpay/return`  | Callback VNPay → redirect frontend                    |
| POST   | `/api/auth/forgot-password` | Gửi OTP email                                         |
| POST   | `/api/auth/reset-password`  | Đặt lại MK với OTP                                    |
| GET    | `/api/packages/my-grades`   | Lớp học sinh được học                                 |

## Cấu hình VNPay (.env)

```
VNPAY_TMN_CODE=4YUP19I4
VNPAY_HASH_SECRET=MDUIFDCRAKLNBPOFIAFNEKFRNMFBYEPX
VNPAY_URL=https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
VNPAY_RETURN_URL=http://localhost:5000/api/wallet/vnpay/return
```

## Frontend

- `/packages` — mua gói + chọn lớp
- `/wallet` — nạp VNPay
- `/wallet/payment-result` — kết quả thanh toán
- `/forgot-password`, `/reset-password`
- Login: email hoặc username

## Kiểm tra nhanh

1. Parent login → Wallet → nạp VNPay (sandbox)
2. Parent → Packages → chọn HS + lớp → mua gói
3. Student login → Lessons (cần `gradeId` query khi lọc)
