
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Nạp Tiền Vào Ví</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
        <style>
            body {
                font-family: 'Poppins', sans-serif;
                background-color: #f4f4f4;
                padding: 20px;
            }
            .container {
                max-width: 600px;
                margin: 50px auto;
                background: white;
                padding: 30px;
                border-radius: 15px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            }
            .wallet-balance {
                font-size: 24px;
                color: #28a745;
                text-align: center;
                margin-bottom: 20px;
            }
            .amount-options {
                display: flex;
                justify-content: space-between;
                margin-bottom: 20px;
            }
            .amount-option {
                flex: 1;
                margin: 0 5px;
                padding: 10px;
                background: #e0e7ff;
                border: 2px solid #ec6090;
                border-radius: 10px;
                text-align: center;
                cursor: pointer;
                transition: all 0.3s ease;
            }
            .amount-option:hover, .amount-option.active {
                background: #ec6090;
                color: white;
                border-color: #d5547e;
            }
            .form-label {
                font-weight: 500;
                color: #1e293b;
            }
            .btn-primary {
                background: linear-gradient(135deg, #ec6090, #e75485);
                border: none;
                padding: 12px 24px;
                border-radius: 25px;
                font-weight: 500;
            }
            .btn-primary:hover {
                background: linear-gradient(135deg, #e75485, #d94475);
            }
            .error-message {
                color: #dc3545;
                font-size: 14px;
                margin-top: 5px;
                display: none;
            }
        </style>
    </head>
    <body>
        <div class="container">
            <h2 class="text-center mb-4">Nạp Tiền Vào Ví</h2>

            <!-- Hiển thị số dư ví hiện tại -->
            <div class="wallet-balance">
                Số dư hiện tại: <strong>${param.balance != null ? param.balance : 0} VND</strong>
            </div>

            <!-- Thông báo lỗi (nếu có) -->
            <c:if test="${not empty error}">
                <div class="alert alert-danger text-center">${error}</div>
            </c:if>

            <form action="payment" method="post" id="paymentForm">
                <!-- Lựa chọn số tiền nạp -->
                <div class="mb-3">
                    <label class="form-label">Chọn số tiền nạp (VND):</label>
                    <div class="amount-options">
                        <div class="amount-option" data-amount="100000">100,000</div>
                        <div class="amount-option" data-amount="200000">200,000</div>
                        <div class="amount-option" data-amount="500000">500,000</div>
                        <div class="amount-option" data-amount="1000000">1,000,000</div>
                    </div>
                    <input type="number" name="totalBill" id="totalBill" class="form-control" placeholder="Hoặc nhập số tiền khác" required min="10000" step="1000">
                    <div id="amountError" class="error-message">Vui lòng nhập số tiền hợp lệ (tối thiểu 10,000 VND).</div>
                </div>

                <!-- Lựa chọn phương thức thanh toán -->
                <div class="mb-3">
                    <label class="form-label">Phương thức thanh toán:</label>
                    <select name="bankCode" class="form-select" >
                        <option value="">Khác</option>
                        <option value="VISA">Thẻ quốc tế Visa</option>
                        <option value="MASTERCARD">Thẻ quốc tế MasterCard</option>
                        <option value="JCB">Thẻ quốc tế JCB</option>           
                        <option value="NCB">Ngân hàng Quốc Dân (NCB)</option>
                        <option value="MBBANK">MBBank</option>
                        <option value="VCB">Vietcombank</option>
                        <option value="BIDV">BIDV</option>
                        <option value="VIETINBANK">VietinBank</option>
                        <option value="AGRIBANK">Agribank</option>
                        <option value="SCB">SCB</option>
                        <option value="IVB">Indovina Bank (IVB)</option>
                        <option value="VPBANK">VPBank</option>       
                    </select>
                </div>

                <!-- Nút nạp tiền -->
                <div class="text-center">
                    <button type="submit" class="btn btn-primary">Nạp Tiền</button>
                </div>
            </form>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            // Xử lý chọn số tiền nhanh
            const amountOptions = document.querySelectorAll('.amount-option');
            const totalBillInput = document.getElementById('totalBill');
            const amountError = document.getElementById('amountError');

            amountOptions.forEach(option => {
                option.addEventListener('click', () => {
                    amountOptions.forEach(opt => opt.classList.remove('active'));
                    option.classList.add('active');
                    totalBillInput.value = option.getAttribute('data-amount');
                    amountError.style.display = 'none';
                });
            });

            // Kiểm tra số tiền nhập vào
            document.getElementById('paymentForm').addEventListener('submit', (e) => {
                const amount = parseInt(totalBillInput.value);
                if (isNaN(amount) || amount < 10000) {
                    e.preventDefault();
                    amountError.style.display = 'block';
                }
            });
        </script>
    </body>
</html>