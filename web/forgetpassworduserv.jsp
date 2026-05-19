<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Forgot Password - Cyborg</title>
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <style>
        /* Existing styles remain unchanged */
        body {
            background: #f9e8e8;
            font-family: 'Poppins', sans-serif;
            color: #333;
            min-height: 100vh;
            margin: 0;
            display: flex;
            justify-content: center;
            align-items: center;
            position: relative;
        }
        .header-area {
            background: #ffffff;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            z-index: 1000;
            padding: 15px 0;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
        }
        .main-nav .logo img {
            height: 40px;
        }
        .forget-password-content img {
            height: 40px;
            margin-top: -60px;
        }
        .main-nav {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 15px;
        }
        .main-nav .nav {
            list-style: none;
            display: flex;
            margin: 0;
            padding: 0;
        }
        .main-nav .nav li {
            margin-left: 20px;
        }
        .main-nav .nav li a {
            color: #e75485;
            text-decoration: none;
            font-weight: 500;
            font-size: 16px;
            transition: all 0.3s ease;
        }
        .main-nav .nav li a:hover {
            color: #d43f6f;
        }
        .forget-password-container {
            background: url('assets/images/cosmic-login-bg.jpg') no-repeat center center;
            background-size: cover;
            padding: 2.5rem;
            padding-bottom: 60px;
            border-radius: 15px;
            box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
            width: 100%;
            margin-top:80px;
            margin-bottom:120px;
            max-width: 600px;
            text-align: center;
            animation: fadeIn 0.5s ease-in;
            position: relative;
        }
        .forget-password-container::before {
            content: '';
            border-radius: 15px;
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(255, 255, 255, 0.7);
            z-index: 1;
        }
        .forget-password-content {
            position: relative;
            z-index: 2;
        }
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .form-group {
            margin-bottom: 1.5rem;
            text-align: left;
            margin-top:-10px;
        }
        .form-group label {
            color: #2a0040;
            font-weight: 500;
            display: block;
            margin-bottom: 0.5rem;
        }
        .form-control {
            background: #f9e8e8;
            border: 1px solid #e75485;
            color: #333;
            border-radius: 8px;
            padding: 12px 15px 12px 40px;
            width: 100%;
            font-size: 16px;
            transition: all 0.3s ease;
        }
        .form-control:focus {
            background: #fff;
            border-color: #d43f6f;
            box-shadow: 0 0 5px rgba(231, 84, 133, 0.3);
            outline: none;
        }
        .form-control::placeholder {
            color: #a0a0a0;
        }
        .input-group {
            position: relative;
        }
        .input-group i {
            position: absolute;
            left: 15px;
            top: 50%;
            transform: translateY(-50%);
            color: #e75485;
        }
        .form-control.input-with-icon {
            padding-left: 40px;
        }
        .btn-primary {
            background: #e75485;
            border: none;
            padding: 12px;
            width: 100%;
            font-weight: 600;
            border-radius: 25px;
            font-size: 16px;
            color: #fff;
            cursor: pointer;
            transition: all 0.3s ease;
        }
        .btn-primary:hover {
            background: #d43f6f;
            transform: translateY(-2px);
        }
        .btn-link {
            color: #e75485;
            text-decoration: none;
            font-size: 14px;
            transition: all 0.3s ease;
        }
        .btn-link:hover {
            color: #d43f6f;
        }
        .error-message, .success-message {
            font-size: 18px;
            margin-top: 10px;
            text-align: center;
        }
        .error-message {
            color: #d43f6f;
        }
        .success-message {
            color: #28a745;
        }
        h2 {
            color: #2a0040;
            font-weight: 700;
            margin-bottom: 1.5rem;
            font-size: 24px;
        }
        .verification-note {
            color: #2a0040;
            font-size: 12px;
            margin-top: 0.5rem;
            text-align: left;
        }
        .verification-group {
            background: #f9e8e8;
            padding: 15px;
            border: 1px solid #e75485;
            border-radius: 10px;
            margin-bottom: 1.5rem;
        }
    </style>
    <script>
    function validateForgetPasswordForm() {
        const errorContainer = document.querySelector('.forget-password-content');
        let errorMessages = [];
        const errorMessage = document.querySelector('.error-message');
        const successMessage = document.querySelector('.success-message');

        // Clear old messages
        if (errorMessage) errorMessage.remove();
        if (successMessage) successMessage.remove();

        const email = document.forms["forgetPasswordForm"]["email"].value;
        const verificationCode = document.forms["forgetPasswordForm"]["verificationCode"].value;
        const newPassword = document.forms["forgetPasswordForm"]["newPassword"].value;
        const confirmNewPassword = document.forms["forgetPasswordForm"]["confirmNewPassword"].value;

        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
        const codeRegex = /^\d{6}$/;

        if (!emailRegex.test(email)) {
            errorMessages.push("Invalid email format.");
        }
        if (!codeRegex.test(verificationCode)) {
            errorMessages.push("Verification code must be 6 digits.");
        }
        if (!passwordRegex.test(newPassword)) {
            errorMessages.push("New password must be at least 8 characters, containing uppercase, lowercase, numbers, and special characters.");
        }
        if (newPassword !== confirmNewPassword) {
            errorMessages.push("Confirm password does not match.");
        }

        if (errorMessages.length > 0) {
            const errorDiv = document.createElement('p');
            errorDiv.className = 'error-message';
            errorDiv.innerHTML = errorMessages.join('<br>');
            errorContainer.appendChild(errorDiv);
            return false;
        }
        return true;
    }

    function sendVerificationCode() {
        const email = document.forms["forgetPasswordForm"]["email"].value;
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        const errorMessage = document.querySelector('.error-message');
        const successMessage = document.querySelector('.success-message');

        // Clear old messages
        if (errorMessage) errorMessage.remove();
        if (successMessage) successMessage.remove();

        if (!emailRegex.test(email)) {
            const errorDiv = document.createElement('p');
            errorDiv.className = 'error-message';
            errorDiv.innerText = "Please enter a valid email before sending the verification code.";
            document.querySelector('.forget-password-content').appendChild(errorDiv);
            return;
        }

        // Check user role via AJAX
        const xhrCheck = new XMLHttpRequest();
        xhrCheck.open("POST", "CheckUserRoleServlet", true);
        xhrCheck.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");

        xhrCheck.onreadystatechange = function() {
            if (xhrCheck.readyState === 4 && xhrCheck.status === 200) {
                const response = JSON.parse(xhrCheck.responseText);
                const responseDiv = document.createElement('p');

                if (response.isValid) {
                    // Email is valid and not Admin, proceed to send verification code
                    const xhrSend = new XMLHttpRequest();
                    xhrSend.open("POST", "SendVerificationCodeServlet", true);
                    xhrSend.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");

                    xhrSend.onreadystatechange = function() {
                        if (xhrSend.readyState === 4) {
                            const sendResponseDiv = document.createElement('p');
                            if (xhrSend.status === 200) {
                                sendResponseDiv.className = 'success-message';
                                sendResponseDiv.innerText = "Verification code has been sent to your email. The code expires in 5 minutes.";
                            } else {
                                sendResponseDiv.className = 'error-message';
                                sendResponseDiv.innerText = "An error occurred while sending the verification code. Please try again.";
                            }
                            document.querySelector('.forget-password-content').appendChild(sendResponseDiv);
                        }
                    };

                    const data = "email=" + encodeURIComponent(email);
                    xhrSend.send(data);
                } else {
                    // Email is invalid or belongs to Admin
                    responseDiv.className = 'error-message';
                    responseDiv.innerText = response.message;
                    document.querySelector('.forget-password-content').appendChild(responseDiv);
                }
            } else if (xhrCheck.readyState === 4) {
                const responseDiv = document.createElement('p');
                responseDiv.className = 'error-message';
                responseDiv.innerText = "An error occurred while checking the email. Please try again.";
                document.querySelector('.forget-password-content').appendChild(responseDiv);
            }
        };

        const data = "email=" + encodeURIComponent(email);
        xhrCheck.send(data);
    }
</script>
</head>
<body>
    <header class="header-area header-sticky">
        <div class="container">
            <div class="row">
                <div class="col-12">
                    <nav class="main-nav">
                        <a href="index.jsp" class="logo">
                            <img src="assets/images/logo.png" alt="Cyborg Logo">
                        </a>
                        <ul class="nav">
                            <li><a href="index.jsp">Home</a></li>
                            <li><a href="loginuserv.jsp">Login</a></li>
                            <li><a href="registeruserv.jsp">Register</a></li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
    </header>

    <div class="forget-password-container">
        <div class="forget-password-content">
            <h2>Forgot Password</h2>
            <h1><img src="assets/images/logo.png" alt="Cyborg Logo"></h1>
            <form name="forgetPasswordForm" action="ResetPasswordServlet" method="post" onsubmit="return validateForgetPasswordForm()">
                <div class="form-group">
                    <label>Email</label>
                    <div class="input-group">
                        <i class="fas fa-envelope"></i>
                        <input type="email" name="email" class="form-control input-with-icon" placeholder="Enter email" required>
                    </div>
                </div>
                <div class="form-group verification-group">
                    <label>Verification Code</label>
                    <div class="input-group">
                        <i class="fas fa-key"></i>
                        <input type="text" name="verificationCode" class="form-control input-with-icon" placeholder="Enter 6-digit verification code" required>
                    </div>
                    <p class="verification-note">Enter the 6-digit verification code sent to your email. The code expires in 5 minutes.</p>
                    <button type="button" class="btn btn-primary mt-2" onclick="sendVerificationCode()">Send Verification Code</button>
                </div>
                <div class="form-group">
                    <label>New Password</label>
                    <div class="input-group">
                        <i class="fas fa-lock"></i>
                        <input type="password" name="newPassword" class="form-control input-with-icon" placeholder="Enter new password" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Confirm New Password</label>
                    <div class="input-group">
                        <i class="fas fa-lock"></i>
                        <input type="password" name="confirmNewPassword" class="form-control input-with-icon" placeholder="Confirm new password" required>
                    </div>
                </div>
                <button type="submit" class="btn btn-primary">Reset Password</button>
                <p>Already have an account? <a href="loginuserv.jsp" class="btn-link">Login now</a></p>
            </form>
            <% if (request.getAttribute("error") != null) { %>
                <p class="error-message"><%= request.getAttribute("error") %></p>
            <% } %>
            <% if (request.getAttribute("success") != null) { %>
                <p class="success-message"><%= request.getAttribute("success") %></p>
<!--                <a href="loginuserv.jsp" class="btn btn-primary mt-2">Return to Login Page</a>-->
            <% } %>
        </div>
    </div>
</body>
</html>