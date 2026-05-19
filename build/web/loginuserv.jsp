<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login - Cyborg</title>
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <style>
        body {
            background: #f9e8e8;
            font-family: 'Poppins', sans-serif;
            color: #333;
            min-height: 100vh;
            margin: 0;
            display: flex;
            justify-content: center;
            align-items: center;
            overflow: hidden;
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
        .login-container {
            background: url('assets/images/cosmic-login-bg.jpg') no-repeat center center;
            background-size: cover;
            padding: 2.5rem;
            border-radius: 15px;
            box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
            width: 100%;
            max-width: 450px;
            text-align: center;
            animation: fadeIn 0.5s ease-in;
            position: relative;
            overflow: hidden;
        }
        .login-container::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(255, 255, 255, 0.7);
            z-index: 1;
        }
        .login-content {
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
        .error-message {
            color: #d43f6f;
            font-size: 0.9rem;
            margin-top: 10px;
            text-align: center;
        }
        h2 {
            color: #2a0040;
            font-weight: 700;
            margin-bottom: 1.5rem;
            font-size: 24px;
        }
        p {
            font-size: 14px;
            margin-top: 1rem;
            color: #666;
        }
        
        .login-content img{
            width:130px;
            margin-bottom:4px;
        }
    </style>
</head>
<body>
    <!-- Navigation bar -->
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
                            <li><a href="registeruserv.jsp">Register</a></li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
    </header>
    
    <!-- Login form -->
    <div class="login-container">
        <div class="login-content">
            <h2>Login to <img src="assets/images/logo.png" alt="Cyborg Logo"></h2>
            <form action="LoginUserServlet" method="post">
                <div class="form-group">
                    <label>Username</label>
                    <div class="input-group">
                        <i class="fas fa-user"></i>
                        <input type="text" name="username" class="form-control input-with-icon" placeholder="Enter username" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Password</label>
                    <div class="input-group">
                        <i class="fas fa-lock"></i>
                        <input type="password" name="password" class="form-control input-with-icon" placeholder="Enter password" required>
                    </div>
                </div>
                <button type="submit" class="btn btn-primary">Login</button>
                <a href="forgetpassworduserv.jsp" class="btn-link d-block mt-2">Forgot Password?</a>
                <p>Don't have an account? <a href="registeruserv.jsp" class="btn-link">Register now</a></p>
            </form>
            <% if (request.getAttribute("error") != null) { %>
                <p class="error-message"><%= request.getAttribute("error") %></p>
            <% } %>
        </div>
    </div>
</body>
</html>