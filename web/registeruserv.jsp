<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - Cyborg</title>
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            background: linear-gradient(135deg, #f9e8e8 0%, #f4d4d4 100%);
            font-family: 'Poppins', sans-serif;
            color: #2a0040;
            display: flex;
            justify-content: center;
            align-items: flex-start;
            min-height: 100vh;
            padding: 20px;
        }

        /* Header */
        .header-area {
            background: #ffffff;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            z-index: 1000;
            padding: 10px 0;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
        }

        .main-nav {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 20px;
        }

        .main-nav .logo img {
            height: 40px;
            transition: transform 0.3s ease;
        }

        .main-nav .logo img:hover {
            transform: scale(1.05);
        }

        .main-nav .nav {
            list-style: none;
            display: flex;
            margin: 0;
            padding: 0;
        }

        .main-nav .nav li {
            margin-left: 25px;
        }

        .main-nav .nav li a {
            color: #e75485;
            text-decoration: none;
            font-weight: 500;
            font-size: 15px;
            transition: color 0.3s ease;
        }

        .main-nav .nav li a:hover {
            color: #c63e6b;
        }

        /* Register Container */
        .register-container {
            background: url('assets/images/cosmic-login-bg.jpg') no-repeat center center;
            background-size: cover;
            padding: 2.5rem;
            border-radius: 20px;
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
            width: 100%;
            max-width: 670px;
            margin-top: 50px;
            margin-bottom: 40px;
            text-align: center;
            position: relative;
            animation: fadeIn 0.5s ease-in-out;
        }

        .register-container::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(255, 255, 255, 0.85);
            border-radius: 20px;
            z-index: 1;
        }

        .register-content {
            position: relative;
            z-index: 2;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }

        /* Logo */
        .register-content img {
/*            padding-top: -100px;*/
            width: 180px;
            margin-bottom: 1rem;
            transition: transform 0.3s ease;
        }

        .register-content img:hover {
            transform: scale(1.05);
        }

        h2 {
            color: #2a0040;
            font-weight: 600;
            font-size: 28px;
            margin-bottom: 1.5rem;
        }

        /* Form */
        .form-group {
            margin-bottom: 1.5rem;
            text-align: left;
        }

        .form-group label {
            color: #2a0040;
            font-weight: 500;
            font-size: 14px;
            margin-bottom: 0.5rem;
            display: block;
        }

        .form-control {
            background: #fff;
            border: 1px solid #e0e0e0;
            color: #333;
            border-radius: 10px;
            padding: 12px 15px 12px 45px; /* Tăng padding-left để dành chỗ cho icon */
            width: 100%;
            font-size: 14px;
            transition: all 0.3s ease;
        }

        .form-control:focus {
            border-color: #e75485;
            box-shadow: 0 0 8px rgba(231, 84, 133, 0.2);
            outline: none;
        }

        .form-control::placeholder {
            color: #b0b0b0;
            font-style: italic;
        }

        .input-group {
            position: relative;
            display: flex;
            align-items: center;
        }

        .input-group i {
            position: absolute;
            left: 15px;
            top: 50%;
            transform: translateY(-50%);
            color: #e75485;
            font-size: 16px; /* Tăng kích thước icon một chút */
            z-index: 3; /* Đảm bảo icon không bị che */
        }

        .form-control.input-with-icon {
            padding-left: 45px; /* Đồng bộ với padding của .form-control */
        }

        /* Custom Radio Buttons */
        .role-options {
            display: flex;
            flex-wrap: wrap;
            gap: 15px;
            margin-bottom: 1.5rem;
        }

        .role-options label {
            display: flex;
            align-items: center;
            font-size: 14px;
            color: #2a0040;
            cursor: pointer;
            position: relative;
            padding-left: 30px;
            user-select: none;
        }

        .role-options input[type="radio"] {
            display: none;
        }

        .role-options label::before {
            content: '';
            position: absolute;
            left: 0;
            top: 50%;
            transform: translateY(-50%);
            width: 18px;
            height: 18px;
            border: 2px solid #e75485;
            border-radius: 50%;
            background: #fff;
            transition: all 0.3s ease;
        }

        .role-options input[type="radio"]:checked + label::before {
            background: #e75485;
            border-color: #e75485;
            box-shadow: inset 0 0 0 3px #fff;
        }

        .role-options label:hover::before {
            border-color: #c63e6b;
        }

        /* Verification Group */
        .verification-group {
            background: #f9e8e8;
            padding: 15px;
            border: 1px solid #e75485;
            border-radius: 10px;
            margin-bottom: 1.5rem;
        }

        .verification-note {
            color: #2a0040;
            font-size: 12px;
            margin-top: 0.5rem;
        }

        /* Buttons */
        .btn-primary {
            background: #e75485;
            border: none;
            padding: 12px;
            width: 100%;
            font-weight: 500;
            border-radius: 30px;
            font-size: 15px;
            color: #fff;
            cursor: pointer;
            transition: all 0.3s ease;
        }

        .btn-primary:hover {
            background: #c63e6b;
            transform: translateY(-2px);
            box-shadow: 0 4px 10px rgba(231, 84, 133, 0.3);
        }

        .btn-link {
            color: #e75485;
            text-decoration: none;
            font-size: 14px;
            font-weight: 500;
            transition: all 0.3s ease;
        }

        .btn-link:hover {
            color: #c63e6b;
            text-decoration: underline;
        }

        /* Notification */
        .notification-container {
            position: fixed;
            top: 80px;
            left: 50%;
            transform: translateX(-50%);
            z-index: 1000;
            background: rgba(255, 255, 255, 0.95);
            padding: 10px 20px;
            border-radius: 8px;
            width: 90%;
            max-width: 500px;
            text-align: center;
            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
        }

        .error-message, .success-message {
            font-size: 13px;
            margin: 0;
            padding: 10px;
            border-radius: 5px;
        }

        .error-message {
            background: #ffe6e6;
            color: #d43f6f;
            border: 1px solid #d43f6f;
        }

        .success-message {
            background: #e6f4e6;
            color: #28a745;
            border: 1px solid #28a745;
        }

        /* Hidden Fields */
        #mentorFields, #parentFields {
            display: none;
        }

        /* Responsive Design */
        @media (max-width: 768px) {
            .register-container {
                padding: 1.5rem;
                max-width: 100%;
                margin-top: 70px;
            }

            h2 {
                font-size: 24px;
            }

            .form-control {
                font-size: 13px;
                padding: 10px 15px 10px 40px; /* Điều chỉnh padding trên mobile */
            }

            .input-group i {
                font-size: 14px; /* Giảm kích thước icon trên mobile */
                left: 12px;
            }

            .form-control.input-with-icon {
                padding-left: 40px;
            }

            .role-options label {
                font-size: 13px;
                padding-left: 25px;
            }

            .role-options label::before {
                width: 16px;
                height: 16px;
            }

            .btn-primary {
                font-size: 14px;
                padding: 10px;
            }
        }
    </style>
    <script>
        window.onload = function() {
            let role = '<%= request.getParameter("role") != null ? request.getParameter("role") : (session.getAttribute("role") != null ? session.getAttribute("role") : "Mentee") %>';
            document.querySelector('input[name="role"][value="' + role + '"]').checked = true;
            toggleRoleFields(role);
        };

        function toggleRoleFields(role) {
            document.getElementById('contentManagerFields').style.display = (role === 'Content Manager') ? 'block' : 'none';
            document.getElementById('parentFields').style.display = (role === 'Parent') ? 'block' : 'none';
        }

        function validateRegisterForm() {
            const errorContainer = document.querySelector('.notification-container');
            let errorMessages = [];
            const errorMessage = document.querySelector('.error-message');
            const successMessage = document.querySelector('.success-message');

            if (errorMessage) errorMessage.remove();
            if (successMessage) successMessage.remove();

            const username = document.forms["registerForm"]["username"].value;
            const email = document.forms["registerForm"]["email"].value;
            const password = document.forms["registerForm"]["password"].value;
            const confirmPassword = document.forms["registerForm"]["confirmPassword"].value;
            const phone = document.forms["registerForm"]["phone"].value;
            const dob = document.forms["registerForm"]["dob"].value;
            const role = document.querySelector('input[name="role"]:checked') ? document.querySelector('input[name="role"]:checked').value : '';
            const verificationCode = document.forms["registerForm"]["verificationCode"].value;

            const usernameRegex = /^[a-zA-Z0-9_]{6,20}$/;
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
            const phoneRegex = /^0\d{9}$/;
            const codeRegex = /^\d{6}$/;

            if (!usernameRegex.test(username)) {
                errorMessages.push("Username must be 6-20 characters, containing only letters, numbers, and underscores.");
            }
            if (!emailRegex.test(email)) {
                errorMessages.push("Invalid email format.");
            }
            if (!passwordRegex.test(password)) {
                errorMessages.push("Password must be at least 8 characters, containing uppercase, lowercase, numbers, and special characters.");
            }
            if (password !== confirmPassword) {
                errorMessages.push("Confirm password does not match.");
            }
            if (!phoneRegex.test(phone)) {
                errorMessages.push("Phone number must be 10 digits and start with 0.");
            }
            if (!dob) {
                errorMessages.push("Date of birth is required.");
            } else {
                const today = new Date();
                const dobDate = new Date(dob);
                if (dobDate > today) {
                    errorMessages.push("Date of birth cannot be in the future.");
                }
            }
            if (!role) {
                errorMessages.push("Please select a role.");
            }
            if (!codeRegex.test(verificationCode)) {
                errorMessages.push("Verification code must be 6 digits.");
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
            const email = document.forms["registerForm"]["email"].value;
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            const errorMessage = document.querySelector('.error-message');
            const successMessage = document.querySelector('.success-message');
            const notificationContainer = document.querySelector('.notification-container');

            if (errorMessage) errorMessage.remove();
            if (successMessage) successMessage.remove();

            if (!emailRegex.test(email)) {
                const errorDiv = document.createElement('p');
                errorDiv.className = 'error-message';
                errorDiv.innerText = "Please enter a valid email before sending the verification code.";
                notificationContainer.appendChild(errorDiv);
                return;
            }

            const xhr = new XMLHttpRequest();
            xhr.open("POST", "SendVerificationCodeServlet", true);
            xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");

            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4) {
                    const responseDiv = document.createElement('p');
                    if (xhr.status === 200) {
                        responseDiv.className = 'success-message';
                        responseDiv.innerText = "Verification code has been sent to your email. The code expires in 5 minutes.";
                    } else {
                        responseDiv.className = 'error-message';
                        responseDiv.innerText = "An error occurred while sending the verification code. Please try again.";
                    }
                    notificationContainer.appendChild(responseDiv);
                }
            };

            const data = "email=" + encodeURIComponent(email);
            xhr.send(data);
        }
    </script>
</head>
<body>
    <header class="header-area">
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
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
    </header>

    <div class="register-container">
        <div class="register-content">
            <div class="notification-container">
                <% if (request.getAttribute("error") != null) { %>
                    <p class="error-message"><%= request.getAttribute("error") %></p>
                <% } %>
                <% if (request.getAttribute("success") != null) { %>
                    <p class="success-message"><%= request.getAttribute("success") %></p>
                <% } %>
            </div>
            <h2>Register an Account</h2>
            <img src="assets/images/logo.png" alt="Cyborg Logo">
            
            <form name="registerForm" action="RegisterUserServlet" method="post" onsubmit="return validateRegisterForm()">
                <div class="form-group">
                    <label>Select Role:</label>
                    <div class="role-options">
                        <input type="radio" name="role" value="Mentee" id="role-mentee" onchange="toggleRoleFields('Mentee')" checked>
                        <label for="role-mentee">Mentee (Student)</label>
                        <input type="radio" name="role" value="Parent" id="role-parent" onchange="toggleRoleFields('Parent')">
                        <label for="role-parent">Parent</label>
                        <input type="radio" name="role" value="Content Manager" id="role-content-manager" onchange="toggleRoleFields('Content Manager')">
                        <label for="role-content-manager">Content Manager</label>
                    </div>
                </div>
                <div class="form-group">
                    <label>Username</label>
                    <div class="input-group">
                        <i class="fas fa-user"></i>
                        <input type="text" name="username" class="form-control input-with-icon" placeholder="Enter username" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <div class="input-group">
                        <i class="fas fa-envelope"></i>
                        <input type="email" name="email" class="form-control input-with-icon" placeholder="Enter email" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Password</label>
                    <div class="input-group">
                        <i class="fas fa-lock"></i>
                        <input type="password" name="password" class="form-control input-with-icon" placeholder="Enter password" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Confirm Password</label>
                    <div class="input-group">
                        <i class="fas fa-lock"></i>
                        <input type="password" name="confirmPassword" class="form-control input-with-icon" placeholder="Confirm password" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Full Name</label>
                    <div class="input-group">
                        <i class="fas fa-user"></i>
                        <input type="text" name="fullName" class="form-control input-with-icon" placeholder="Enter full name" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Phone Number</label>
                    <div class="input-group">
                        <i class="fas fa-phone"></i>
                        <input type="text" name="phone" class="form-control input-with-icon" placeholder="Enter phone number" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Date of Birth</label>
                    <div class="input-group">
                        <i class="fas fa-calendar-alt"></i>
                        <input type="date" name="dob" class="form-control input-with-icon" required>
                    </div>
                </div>
                <div class="form-group" id="contentManagerFields" style="display: none;">
                    <label>Specialization</label>
                    <div class="input-group">
                        <i class="fas fa-briefcase"></i>
                        <input type="text" name="specialization" class="form-control input-with-icon" placeholder="Enter specialization">
                    </div>
                </div>
                <div class="form-group" id="parentFields" style="display: none;">
                    <!-- Thêm các trường phụ cho Parent nếu cần -->
                </div>
                <div class="form-group verification-group">
                    <label>Verification Code</label>
                    <div class="input-group">
                        <i class="fas fa-key"></i>
                        <input type="text" name="verificationCode" class="form-control input-with-icon" placeholder="Enter 6-digit code" required>
                    </div>
                    <p class="verification-note">Enter the 6-digit verification code sent to your email. The code expires in 5 minutes.</p>
                    <button type="button" class="btn btn-primary mt-2" onclick="sendVerificationCode()">Send Verification Code</button>
                </div>
                <button type="submit" class="btn btn-primary">Register</button>
                <p class="mt-3">Already have an account? <a href="loginuserv.jsp" class="btn-link">Login now</a></p>
            </form>
        </div>
    </div>
</body>
</html>