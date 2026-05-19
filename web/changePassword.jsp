<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Cyborg - Change Password</title>
        <!-- Bootstrap core CSS -->
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <!-- Additional CSS Files -->
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="assets/css/owl.css">
        <link rel="stylesheet" href="assets/css/animate.css">
        <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
        <style>
            .error-message {
                color: red;
                font-size: 18px;
                margin-top: 5px;
            }
            .success-message {
                color: green;
                font-size: 18px;
                margin-top: 5px;
            }
            .form-group {
                margin-bottom: 15px;
            }
            .form-group label {
                display: block;
                margin-bottom: 5px;
                color: #e75485;
                font-weight: 500;
            }
            .form-group input {
                width: 100%;
                padding: 8px;
                border-radius: 5px;
                border: 2px solid #ccc;
                background-color: #fff;
                color: #333;
            }
            .main-info form {
                margin-top: 20px;
            }
            .botton-submit button{
                border-radius: 15px;
            }
            .main-info .status {
                display: inline-block;
                background-color: #e75485;
                color: #fff;
                padding: 5px 10px;
                border-radius: 15px;
                font-size: 14px;
                margin-bottom: 10px;
            }
           

        </style>
    </head>
    <body>
        <!-- ***** Preloader Start ***** -->
        <div id="js-preloader" class="js-preloader">
            <div class="preloader-inner">
                <span class="dot"></span>
                <div class="dots">
                    <span></span>
                    <span></span>
                    <span></span>
                </div>
            </div>
        </div>
        <!-- ***** Preloader End ***** -->

        <!-- ***** Header Area Start ***** -->
        <%@include file="navbar.jsp" %>
        <!-- ***** Header Area End ***** -->

        <div class="container">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content">
                        <div class="row">
                            <div class="col-lg-12">
                                <div class="main-profile">
                                    <div class="row">
                                        <div class="col-lg-6">
                                            <img src="${user.image != null ? user.image : 'assets/images/profile.jpg'}" alt="Profile Picture" style="border-radius: 23px;">
                                        </div>
                                        <div class="col-lg-6 align-self-center">
                                            <div class="main-info header-text">
                                                <span class="status">${status}</span>
                                                <h4>Change Password</h4>
                                                <form action="ChangePasswordServlet" method="post" onsubmit="return validatePasswordForm()">
                                                    <div class="form-group">
                                                        <label for="oldPassword">Old Password:</label>
                                                        <input type="password" id="oldPassword" name="oldPassword" required>
                                                    </div>
                                                    <div class="form-group">
                                                        <label for="newPassword">New Password:</label>
                                                        <input type="password" id="newPassword" name="newPassword" required>
                                                    </div>
                                                    <div class="form-group">
                                                        <label for="confirmPassword">Confirm New Password:</label>
                                                        <input type="password" id="confirmPassword" name="confirmPassword" required>
                                                    </div>
                                                    <div id="passwordError" class="error-message">
                                                        <c:if test="${not empty error}">
                                                            ${error}
                                                        </c:if>
                                                    </div>
                                                    <div id="successMessage" class="success-message">
                                                        <c:if test="${not empty success}">
                                                            ${success}
                                                        </c:if>
                                                    </div>
                                                    <div class="main-border-button">
                                                        <div class="botton-submit">
                                                            <button type="submit">Update Password</button>
                                                        </div>

                                                    </div>
                                                    <div class="main-border-button">
                                                        <a href="profile">Back to Profile</a>
                                                    </div>
                                                </form>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        

        <!-- Scripts -->
        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
        <script src="assets/js/isotope.min.js"></script>
        <script src="assets/js/owl-carousel.js"></script>
        <script src="assets/js/tabs.js"></script>
        <script src="assets/js/popup.js"></script>
        <script src="assets/js/custom.js"></script>
        <script>
                                                    function validatePasswordForm() {
                                                        var oldPassword = document.getElementById("oldPassword").value;
                                                        var newPassword = document.getElementById("newPassword").value;
                                                        var confirmPassword = document.getElementById("confirmPassword").value;
                                                        var passwordError = document.getElementById("passwordError");

                                                        if (oldPassword === newPassword) {
                                                            passwordError.textContent = "New password cannot be the same as the old password.";
                                                            return false;
                                                        }

                                                        if (newPassword !== confirmPassword) {
                                                            passwordError.textContent = "New password and confirm password do not match.";
                                                            return false;
                                                        }

                                                        if (newPassword.length < 8) {
                                                            passwordError.textContent = "New password must be at least 8 characters long.";
                                                            return false;
                                                        }

                                                        var passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
                                                        if (!passwordRegex.test(newPassword)) {
                                                            passwordError.textContent = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character.";
                                                            return false;
                                                        }

                                                        passwordError.textContent = "";
                                                        return true;
                                                    }
        </script>
    </body>
</html>