
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Quên Mật Khẩu - Hệ Thống Học Tập Trực Tuyến</title>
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
            .forgot-password-container {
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
            .forgot-password-container h2 {
                margin-bottom: 25px;
                color: #1e293b;
                font-size: 26px;
                font-weight: 700;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 10px;
            }
            .forgot-password-container h2 i {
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
            .forgot-password-container button {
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
            .forgot-password-container button:hover {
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
                from { opacity: 0; }
                to { opacity: 1; }
            }
            @keyframes fadeOut {
                from { opacity: 1; }
                to { opacity: 0; }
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
        <div class="forgot-password-container">
            <h2><i class="fas fa-lock"></i> Quên Mật Khẩu ${param.role == 'ContentApprover' ? 'Content Approver' : 'Admin'}</h2>
            <form action="${pageContext.request.contextPath}/ForgotPasswordAdminServlet" method="post" onsubmit="return validateForgotPasswordForm()">
                <div class="input-group">
                    <input type="email" name="email" id="email" placeholder=" " required>
                    <label>Email</label>
                </div>
                <button type="button" onclick="sendVerificationCode()">Gửi Mã Xác Minh</button>
                <div class="input-group">
                    <input type="text" name="verificationCode" id="verificationCode" placeholder=" " required>
                    <label>Mã xác minh</label>
                </div>
                <div class="input-group password-container">
                    <input type="password" name="newPassword" id="newPassword" placeholder=" " required>
                    <label>Mật khẩu mới</label>
                    <span class="toggle-password" onclick="toggleNewPassword()">
                        <i class="fas fa-eye" id="newPasswordToggleIcon"></i>
                    </span>
                </div>
                <div class="input-group password-container">
                    <input type="password" name="confirmNewPassword" id="confirmNewPassword" placeholder=" " required>
                    <label>Xác nhận mật khẩu mới</label>
                    <span class="toggle-password" onclick="toggleConfirmNewPassword()">
                        <i class="fas fa-eye" id="confirmNewPasswordToggleIcon"></i>
                    </span>
                </div>
                <input type="hidden" name="action" value="verify">
                <input type="hidden" name="role" value="${param.role == 'ContentApprover' ? 'Content Approver' : 'Admin'}">
                <button type="submit">Xác Nhận</button>
            </form>
            <div class="error" id="errorMessage">${errorMessage}</div>
            <div class="success" id="successMessage">${successMessage}</div>
            <div class="footer-text">
                Đã có tài khoản? <a href="loginAdmin.jsp?role=${param.role == 'ContentApprover' ? 'ContentApprover' : 'Admin'}">Đăng nhập ngay</a>
                <p>Quên mật khẩu với vai trò khác: 
                    <a href="forgotPasswordAdmin.jsp?role=${param.role == 'ContentApprover' ? 'Admin' : 'ContentApprover'}">
                        ${param.role == 'ContentApprover' ? 'Admin' : 'Content Approver'}
                    </a>
                </p>
            </div>
        </div>

        <script>
            function checkEmailRegistered() {
                var email = document.getElementById("email").value;
                var role = "${param.role == 'ContentApprover' ? 'Content Approver' : 'Admin'}";
                var errorMessage = document.getElementById("errorMessage");
                var successMessage = document.getElementById("successMessage");

                if (!email || !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email)) {
                    errorMessage.textContent = "Vui lòng nhập email hợp lệ.";
                    errorMessage.style.display = "block";
                    successMessage.style.display = "none";
                    return false;
                }

                var xhr = new XMLHttpRequest();
                xhr.open("POST", "${pageContext.request.contextPath}/ForgotPasswordAdminServlet", true);
                xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
                xhr.onreadystatechange = function () {
                    if (xhr.readyState === 4 && xhr.status === 200) {
                        var response = JSON.parse(xhr.responseText);
                        if (response.success) {
                            sendVerificationCode();
                        } else {
                            errorMessage.textContent = response.message;
                            errorMessage.style.display = "block";
                            successMessage.style.display = "none";
                        }
                    } else if (xhr.readyState === 4) {
                        errorMessage.textContent = "Lỗi kết nối server. Vui lòng thử lại.";
                        errorMessage.style.display = "block";
                        successMessage.style.display = "none";
                    }
                };
                xhr.send("action=checkEmail&email=" + encodeURIComponent(email) + "&role=" + encodeURIComponent(role));
                return false;
            }

            function sendVerificationCode() {
                var email = document.getElementById("email").value;
                var role = "${param.role == 'ContentApprover' ? 'Content Approver' : 'Admin'}";
                var errorMessage = document.getElementById("errorMessage");
                var successMessage = document.getElementById("successMessage");

                var xhr = new XMLHttpRequest();
                xhr.open("POST", "${pageContext.request.contextPath}/ForgotPasswordAdminServlet", true);
                xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
                xhr.onreadystatechange = function () {
                    if (xhr.readyState === 4 && xhr.status === 200) {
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
                    } else if (xhr.readyState === 4) {
                        errorMessage.textContent = "Lỗi gửi mã xác minh. Vui lòng thử lại.";
                        errorMessage.style.display = "block";
                        successMessage.style.display = "none";
                    }
                };
                xhr.send("action=sendCode&email=" + encodeURIComponent(email) + "&role=" + encodeURIComponent(role));
            }

            function toggleNewPassword() {
                var passwordField = document.getElementById("newPassword");
                var toggleIcon = document.getElementById("newPasswordToggleIcon");
                if (passwordField.type === "password") {
                    passwordField.type = "text";
                    toggleIcon.className = "fas fa-eye-slash";
                } else {
                    passwordField.type = "password";
                    toggleIcon.className = "fas fa-eye";
                }
            }

            function toggleConfirmNewPassword() {
                var confirmPasswordField = document.getElementById("confirmNewPassword");
                var confirmToggleIcon = document.getElementById("confirmNewPasswordToggleIcon");
                if (confirmPasswordField.type === "password") {
                    confirmPasswordField.type = "text";
                    confirmToggleIcon.className = "fas fa-eye-slash";
                } else {
                    confirmPasswordField.type = "password";
                    confirmToggleIcon.className = "fas fa-eye";
                }
            }

            function validateForgotPasswordForm() {
                var email = document.getElementById("email").value;
                var verificationCode = document.getElementById("verificationCode").value;
                var newPassword = document.getElementById("newPassword").value;
                var confirmNewPassword = document.getElementById("confirmNewPassword").value;
                var errorMessage = document.getElementById("errorMessage");

                if (!email || !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email)) {
                    errorMessage.textContent = "Vui lòng nhập email hợp lệ.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (!verificationCode || verificationCode.length !== 6 || !/^\d{6}$/.test(verificationCode)) {
                    errorMessage.textContent = "Mã xác minh phải là 6 số.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (!newPassword || !/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/.test(newPassword)) {
                    errorMessage.textContent = "Mật khẩu mới phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.";
                    errorMessage.style.display = "block";
                    return false;
                }
                if (newPassword !== confirmNewPassword) {
                    errorMessage.textContent = "Mật khẩu xác nhận không khớp.";
                    errorMessage.style.display = "block";
                    return false;
                }
                return true;
            }

            window.onload = function () {
                var successMsg = document.getElementById("successMessage");
                var errorMsg = document.getElementById("errorMessage");
                if (successMsg && successMsg.style.display !== 'none') {
                    setTimeout(function () {
                        successMsg.style.animation = 'fadeOut 0.5s ease forwards';
                        setTimeout(function () {
                            successMsg.style.display = 'none';
                        }, 500);
                    }, 5000);
                }
                if (errorMsg && errorMsg.style.display !== 'none') {
                    setTimeout(function () {
                        errorMsg.style.animation = 'fadeOut 0.5s ease forwards';
                        setTimeout(function () {
                            errorMsg.style.display = 'none';
                        }, 500);
                    }, 5000);
                }
            };
        </script>
    </body>
</html>
