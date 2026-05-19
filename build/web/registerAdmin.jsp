
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Đăng Ký - Hệ Thống Học Tập Trực Tuyến</title>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
            }
            body {
                font-family: 'Roboto', sans-serif;
                height: 100vh;
                display: flex;
                justify-content: center;
                align-items: center;
                background: linear-gradient(135deg, #0f172a 0%, #1e3c72 100%);
                overflow: hidden;
                position: relative;
            }
            body::before {
                content: '';
                position: absolute;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: url('https://www.transparenttextures.com/patterns/white-diamond.png');
                opacity: 0.05;
                z-index: 0;
            }
            .register-container {
                background: #ffffff;
                padding: 40px 30px;
                border-radius: 15px;
                box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
                width: 100%;
                max-width: 450px;
                text-align: center;
                position: relative;
                z-index: 1;
                animation: slideUp 0.8s ease-out;
                border: 1px solid #e5e7eb;
            }
            @keyframes slideUp {
                from {
                    transform: translateY(50px);
                    opacity: 0;
                }
                to {
                    transform: translateY(0);
                    opacity: 1;
                }
            }
            .register-container h2 {
                margin-bottom: 25px;
                color: #1e293b;
                font-size: 26px;
                font-weight: 700;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 10px;
            }
            .register-container h2 i {
                color: #60a5fa;
            }
            .input-group {
                margin-bottom: 20px;
                position: relative;
            }
            .input-group input {
                width: 100%;
                padding: 12px 15px;
                border: 1px solid #d1d5db;
                border-radius: 8px;
                font-size: 16px;
                transition: all 0.3s ease;
                background: #f9fafb;
            }
            .input-group input:focus {
                outline: none;
                border-color: #60a5fa;
                box-shadow: 0 0 8px rgba(96, 165, 250, 0.3);
                background: #fff;
            }
            .input-group label {
                position: absolute;
                top: 50%;
                left: 15px;
                transform: translateY(-50%);
                color: #6b7280;
                font-size: 14px;
                pointer-events: none;
                transition: all 0.3s ease;
            }
            .input-group input:focus + label,
            .input-group input:not(:placeholder-shown) + label {
                top: 0;
                font-size: 12px;
                color: #60a5fa;
                background: #fff;
                padding: 0 5px;
                transform: translateY(-50%);
            }
            .password-container {
                position: relative;
            }
            .toggle-password {
                position: absolute;
                right: 15px;
                top: 50%;
                transform: translateY(-50%);
                cursor: pointer;
                color: #60a5fa;
                font-size: 18px;
                transition: color 0.3s ease;
            }
            .toggle-password:hover {
                color: #3b82f6;
            }
            .register-container button {
                width: 100%;
                padding: 12px;
                background: #60a5fa;
                border: none;
                border-radius: 8px;
                color: white;
                font-size: 16px;
                font-weight: 600;
                cursor: pointer;
                transition: all 0.3s ease;
                margin-top: 10px;
            }
            .register-container button:hover {
                background: #3b82f6;
                transform: translateY(-2px);
                box-shadow: 0 5px 15px rgba(59, 130, 246, 0.4);
            }
            .error {
                color: #ef4444;
                margin-top: 15px;
                font-size: 14px;
                display: ${errorMessage != null ? 'block' : 'none'};
                animation: fadeIn 0.5s ease;
            }
            .success {
                color: #22c55e;
                margin-top: 15px;
                font-size: 14px;
                display: ${successMessage != null ? 'block' : 'none'};
                animation: fadeIn 0.5s ease;
            }
            @keyframes fadeIn {
                from {
                    opacity: 0;
                }
                to {
                    opacity: 1;
                }
            }
            @keyframes fadeOut {
                from {
                    opacity: 1;
                }
                to {
                    opacity: 0;
                }
            }
            .footer-text {
                margin-top: 20px;
                font-size: 14px;
                color: #6b7280;
            }
            .footer-text a {
                color: #60a5fa;
                text-decoration: none;
                transition: color 0.3s ease;
            }
            .footer-text a:hover {
                color: #3b82f6;
                text-decoration: underline;
            }
        </style>
    </head>
    <body>
        <div class="register-container">
            <h2><i class="fas fa-user-plus"></i> Đăng Ký ${param.role == 'ContentApprover' ? 'Content Approver' : 'Admin'}</h2>
            <form action="${pageContext.request.contextPath}/RegisterAdminServlet" method="post" onsubmit="return validateRegisterForm()">
                <div class="input-group">
                    <input type="text" name="username" id="username" placeholder=" " required>
                    <label>Tên đăng nhập</label>
                </div>
                <div class="input-group">
                    <input type="email" name="email" id="email" placeholder=" " required>
                    <label>Email</label>
                </div>
                <div class="input-group password-container">
                    <input type="password" name="password" id="password" placeholder=" " required>
                    <label>Mật khẩu</label>
                    <span class="toggle-password" onclick="togglePassword()">
                        <i class="fas fa-eye" id="toggleIcon"></i>
                    </span>
                </div>
                <div class="input-group password-container">
                    <input type="password" name="confirmPassword" id="confirmPassword" placeholder=" " required>
                    <label>Xác nhận mật khẩu</label>
                    <span class="toggle-password" onclick="toggleConfirmPassword()">
                        <i class="fas fa-eye" id="confirmToggleIcon"></i>
                    </span>
                </div>
                <div class="input-group">
                    <input type="text" name="fullName" id="fullName" placeholder=" " required>
                    <label>Họ và tên</label>
                </div>
                <div class="input-group">
                    <input type="date" name="dob" id="dob" placeholder=" " required>
                    <label>Ngày sinh</label>
                </div>
                <div class="input-group">
                    <input type="text" name="phone" id="phone" placeholder=" " required>
                    <label>Số điện thoại</label>
                </div>
                <button type="button" onclick="sendVerificationCode()">Gửi Mã Xác Minh</button>
                <div class="input-group">
                    <input type="text" name="verificationCode" id="verificationCode" placeholder=" " required>
                    <label>Mã xác minh</label>
                </div>
                <input type="hidden" name="action" value="verify">
                <input type="hidden" name="role" value="${param.role == 'ContentApprover' ? 'Content Approver' : 'Admin'}">
                <button type="submit">Xác Nhận Đăng Ký</button>
            </form>
            <div class="error" id="errorMessage">${errorMessage}</div>
            <div class="success" id="successMessage">${successMessage}</div>
            <div class="footer-text">
                Đã có tài khoản? <a href="loginAdmin.jsp?role=${param.role == 'ContentApprover' ? 'ContentApprover' : 'Admin'}">Đăng nhập ngay</a>
                <p>Đăng ký với vai trò khác: 
                    <a href="registerAdmin.jsp?role=${param.role == 'ContentApprover' ? 'Admin' : 'ContentApprover'}">
                        ${param.role == 'ContentApprover' ? 'Admin' : 'Content Approver'}
                    </a>
                </p>
            </div>
        </div>

        <script>
            function togglePassword() {
                var passwordField = document.getElementById("password");
                var toggleIcon = document.getElementById("toggleIcon");
                if (passwordField.type === "password") {
                    passwordField.type = "text";
                    toggleIcon.className = "fas fa-eye-slash";
                } else {
                    passwordField.type = "password";
                    toggleIcon.className = "fas fa-eye";
                }
            }

            function toggleConfirmPassword() {
                var confirmPasswordField = document.getElementById("confirmPassword");
                var confirmToggleIcon = document.getElementById("confirmToggleIcon");
                if (confirmPasswordField.type === "password") {
                    confirmPasswordField.type = "text";
                    confirmToggleIcon.className = "fas fa-eye-slash";
                } else {
                    confirmPasswordField.type = "password";
                    confirmToggleIcon.className = "fas fa-eye";
                }
            }

            function checkEmailExists(email, callback) {
                var xhr = new XMLHttpRequest();
                xhr.open("POST", "${pageContext.request.contextPath}/RegisterAdminServlet", true);
                xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
                xhr.onreadystatechange = function () {
                    if (xhr.readyState === 4 && xhr.status === 200) {
                        var response = JSON.parse(xhr.responseText);
                        callback(response.exists);
                    }
                };
                xhr.send("action=checkEmail&email=" + encodeURIComponent(email));
            }

            function validateDob(dob) {
                var today = new Date();
                today.setHours(0, 0, 0, 0); // Reset time to midnight for accurate comparison
                var inputDate = new Date(dob);
                return inputDate <= today;
            }

            function sendVerificationCode() {
                var email = document.getElementById("email").value;
                var username = document.getElementById("username").value;
                var password = document.getElementById("password").value;
                var confirmPassword = document.getElementById("confirmPassword").value;
                var fullName = document.getElementById("fullName").value;
                var dob = document.getElementById("dob").value;
                var phone = document.getElementById("phone").value;
                var role = "${param.role == 'ContentApprover' ? 'Content Approver' : 'Admin'}";
                var errorMessage = document.getElementById("errorMessage");
                var successMessage = document.getElementById("successMessage");

                if (username.length < 6) {
                    errorMessage.textContent = "Tên đăng nhập phải có ít nhất 6 ký tự.";
                    errorMessage.style.display = "block";
                    return;
                }
                if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email)) {
                    errorMessage.textContent = "Email không hợp lệ.";
                    errorMessage.style.display = "block";
                    return;
                }
                if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/.test(password)) {
                    errorMessage.textContent = "Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.";
                    errorMessage.style.display = "block";
                    return;
                }
                if (password !== confirmPassword) {
                    errorMessage.textContent = "Mật khẩu xác nhận không khớp.";
                    errorMessage.style.display = "block";
                    return;
                }
                if (!/^[0][0-9]{9}$/.test(phone)) {
                    errorMessage.textContent = "Số điện thoại phải có 10 số và bắt đầu bằng 0.";
                    errorMessage.style.display = "block";
                    return;
                }
                if (!dob) {
                    errorMessage.textContent = "Vui lòng chọn ngày sinh.";
                    errorMessage.style.display = "block";
                    return;
                }
                if (!validateDob(dob)) {
                    errorMessage.textContent = "Ngày sinh không được vượt quá ngày hiện tại.";
                    errorMessage.style.display = "block";
                    return;
                }

                checkEmailExists(email, function (emailExists) {
                    if (emailExists) {
                        errorMessage.textContent = "Email đã được đăng ký.";
                        errorMessage.style.display = "block";
                        successMessage.style.display = "none";
                        return;
                    }

                    var xhr = new XMLHttpRequest();
                    xhr.open("POST", "${pageContext.request.contextPath}/RegisterAdminServlet", true);
                    xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
                    xhr.onreadystatechange = function () {
                        if (xhr.readyState === 4) {
                            if (xhr.status === 200) {
                                var response = JSON.parse(xhr.responseText);
                                if (response.success) {
                                    successMessage.textContent = response.message;
                                    successMessage.style.display = "block";
                                    errorMessage.style.display = "none";
                                } else {
                                    errorMessage.textContent = response.message;
                                    errorMessage.style.display = "block";
                                    successMessage.style.display = "none";
                                }
                            } else {
                                errorMessage.textContent = "Có lỗi xảy ra khi gửi mã xác minh. Vui lòng thử lại.";
                                errorMessage.style.display = "block";
                                successMessage.style.display = "none";
                            }
                        }
                    };
                    var params = "action=sendCode&username=" + encodeURIComponent(username) +
                            "&email=" + encodeURIComponent(email) +
                            "&password=" + encodeURIComponent(password) +
                            "&confirmPassword=" + encodeURIComponent(confirmPassword) +
                            "&fullName=" + encodeURIComponent(fullName) +
                            "&dob=" + encodeURIComponent(dob) +
                            "&phone=" + encodeURIComponent(phone) +
                            "&role=" + encodeURIComponent(role);
                    xhr.send(params);
                });
            }

            function validateRegisterForm() {
                var username = document.getElementById("username");
                var email = document.getElementById("email");
                var password = document.getElementById("password");
                var confirmPassword = document.getElementById("confirmPassword");
                var phone = document.getElementById("phone");
                var dob = document.getElementById("dob");
                var verificationCode = document.getElementById("verificationCode");
                var errorMessage = document.getElementById("errorMessage");

                if (username.value.length < 6) {
                    errorMessage.textContent = "Tên đăng nhập phải có ít nhất 6 ký tự.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email.value)) {
                    errorMessage.textContent = "Email không hợp lệ.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/.test(password.value)) {
                    errorMessage.textContent = "Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (password.value !== confirmPassword.value) {
                    errorMessage.textContent = "Mật khẩu xác nhận không khớp.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (!/^[0][0-9]{9}$/.test(phone.value)) {
                    errorMessage.textContent = "Số điện thoại phải có 10 số và bắt đầu bằng 0.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (!dob.value) {
                    errorMessage.textContent = "Vui lòng chọn ngày sinh.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (!validateDob(dob.value)) {
                    errorMessage.textContent = "Ngày sinh không được vượt quá ngày hiện tại.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (verificationCode.value.length !== 6 || !/^\d{6}$/.test(verificationCode.value)) {
                    errorMessage.textContent = "Mã xác minh phải là 6 số.";
                    errorMessage.style.display = "block";
                    return false;
                }
                return true;
            }

            window.onload = function () {
                var successMsg = document.getElementById("successMessage");
                if (successMsg && successMsg.style.display !== 'none') {
                    setTimeout(function () {
                        successMsg.style.animation = 'fadeOut 0.5s ease forwards';
                        setTimeout(function () {
                            successMsg.style.display = 'none';
                        }, 500);
                    }, 5000);
                }
            };
        </script>
    </body>
</html>
