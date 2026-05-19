
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Kết Quả Giao Dịch</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <style>
        body {
            font-family: 'Poppins', sans-serif;
            background: linear-gradient(135deg, #f4f4f4, #e0e7ff);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        .container {
            max-width: 500px;
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
            text-align: center;
        }
        .icon {
            font-size: 60px;
            margin-bottom: 20px;
        }
        .success { color: #28a745; }
        .error { color: #dc3545; }
        .pending { color: #ffc107; }
        h3 {
            font-weight: bold;
            margin-bottom: 15px;
        }
        .btn-action {
            background: linear-gradient(135deg, #ec6090, #e75485);
            border: none;
            padding: 10px 20px;
            border-radius: 25px;
            color: white;
            font-weight: 500;
            margin: 5px;
            text-decoration: none;
            display: inline-block;
        }
        .btn-action:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
        }
        .contact-info {
            font-size: 18px;
            margin-top: 15px;
        }
        .contact-info strong {
            color: #dc3545;
            font-size: 20px;
        }
    </style>
</head>
<body>
    <div class="container">
        <!-- Thông báo lỗi -->
        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>

        <!-- Giao dịch thành công -->
        <c:if test="${transResult}">
            <i class="fas fa-check-circle icon success"></i>
            <h3 class="success">Giao dịch thành công!</h3>
            <p class="contact-info">Cảm ơn bạn đã nạp tiền. Số dư ví của bạn đã được cập nhật.</p>
            <p class="contact-info">Liên hệ hỗ trợ: <strong>0383459560</strong></p>
        </c:if>

        <!-- Giao dịch thất bại -->
        <c:if test="${transResult == false}">
            <i class="fas fa-times-circle icon error"></i>
            <h3 class="error">Giao dịch thất bại!</h3>
            <p class="contact-info">Đã có lỗi xảy ra. Vui lòng thử lại hoặc liên hệ hỗ trợ.</p>
            <p class="contact-info">Liên hệ hỗ trợ: <strong>0383459560</strong></p>
        </c:if>

        <!-- Đang xử lý giao dịch -->
        <c:if test="${transResult == null}">
            <i class="fas fa-spinner fa-spin icon pending"></i>
            <h3 class="pending">Đang xử lý giao dịch...</h3>
            <p class="contact-info">Chúng tôi đã tiếp nhận yêu cầu nạp tiền. Vui lòng chờ xác nhận.</p>
            <p class="contact-info">Liên hệ hỗ trợ: <strong>0383459560</strong></p>
        </c:if>

        <!-- Nút hành động -->
        <div class="mt-4">
            <a href="profile" class="btn-action">Xem số dư ví</a>
            <a href="transactionHistory" class="btn-action">Lịch sử giao dịch</a>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
