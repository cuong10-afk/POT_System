<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Cyborg - Edit Profile</title>
        <script src="/POT_System/assets/js/validation.js"></script>
        <!-- Bootstrap core CSS -->
        <link href="/POT_System/vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <!-- Additional CSS Files -->
        <link rel="stylesheet" href="/POT_System/assets/css/fontawesome.css">
        <link rel="stylesheet" href="/POT_System/assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="/POT_System/assets/css/owl.css">
        <link rel="stylesheet" href="/POT_System/assets/css/animate.css">
        <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
        <style>
            .form-group {
                margin-bottom: 20px;
            }
            .form-group label {
                color: #fff;
                font-size: 16px;
                margin-bottom: 5px;
                display: block;
            }
            .form-group input[type="text"],
            .form-group input[type="email"],
            .form-group input[type="date"],
            .form-group input[type="file"] {
                background: #1f2122;
                border: 1px solid #343536;
                border-radius: 5px;
                padding: 10px;
                color: #fff;
                width: 100%;
                font-family: 'Poppins', sans-serif;
                font-size: 16px;
            }
            .current-image {
                margin-top: 10px;
                max-width: 150px;
                border-radius: 15px;
            }
            .main-info p {
                color: #fff;
                font-size: 16px;
                margin-bottom: 10px;
            }
            .main-info span {
                background: #ec6090;
                color: #fff;
                padding: 5px 10px;
                border-radius: 5px;
                font-size: 14px;
            }
            .main-info h4 {
                color: #fff;
                font-size: 24px;
                margin-bottom: 15px;
            }
            .main-profile ul li {
                color: #fff;
                font-size: 16px;
                margin-bottom: 10px;
            }
            .main-profile ul li span {
                background: #343536;
                padding: 5px 10px;
                border-radius: 5px;
            }
            .clips p {
                color: #fff;
                font-size: 16px;
            }
            .main-button a,
            .main-border-button button {
                background: transparent;
                color: #e75e8d;
                padding: 10px 20px;
                border-radius: 20px;
                border: 2px solid #1f2122;
                text-decoration: none;
                font-family: 'Poppins', sans-serif;
                transition: background 0.3s ease;
            }
            .main-button a:hover,
            .main-border-button button:hover {
                background: #d45678;
                color: white;
            }
            .edit-item label {
                display: inline-block;
                width: 150px;
                color: #876a6a;
                font-size: 16px;
            }
            .edit-item input {
                display: inline-block;
                /*                width: calc(100% - 160px);*/
                width: 250px;
                margin-left: 10px;
                font-size: 16px;
            }
            .edit-item .file-input {
                width: calc(100% - 160px);
                margin-left: 10px;
            }
            .profile-form {
                min-height: 200px;
                overflow-y: auto;
                padding-bottom: 20px;
            }
            .main-profile ul {
                border-radius: 23px;
                padding: 30px;
                background-color: #ffe4e1;
                max-height: 570px;
                margin-top: 1px;
            }
            .main-profile img{
                margin-top: 25px;
            }
            .schedule{
                width: 50px;
            }
            input{
                background-color: transparent;
                border: none;

            }
            input:focus {
                background-color: transparent !important;
                outline: none;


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
                            <!-- ***** Banner Start ***** -->
                            <div class="row">
                                <div class="col-lg-12">
                                    <div class="main-profile">
                                        <div class="row">
                                            <div class="col-lg-4">
                                                <img src="${user.image != null ? user.image : 'assets/images/profile.jpg'}" alt="Profile Picture" style="border-radius: 23px;">
                                                <% if (request.getAttribute("errorMessage") != null) { %>
                                                <div style="color: red;">
                                                    <%= request.getAttribute("errorMessage") %>
                                                </div>
                                                <% } %>
                                            </div>
                                            <div class="col-lg-8 align-self-center">
                                                <div class="main-info header-text">
                                                    <form action="editProfile" method="post" enctype="multipart/form-data" class="mt-4 profile-form" onsubmit="return validateForm()" >
                                                        <ul class="list-unstyled">
                                                            <li class="edit-item">
                                                                <label>Full Name:</label>
                                                                <input type="text" name="fullName" id="fullName" value="${user.fullName}" required>
                                                            </li>
                                                            <li class="edit-item">
                                                                <label>Email:</label>
                                                                <input type="hidden" id="role" name="role" value="${user.role}">
                                                                <input type="email" name="email" id="email" value="${user.email}" required>
                                                            </li>
                                                            <li class="edit-item">
                                                                <label>Phone:</label>
                                                                <input type="text" name="phone" id="phone" value="${user.phone}">
                                                            </li>
                                                            <li class="edit-item">
                                                                <label>Date of Birth:</label>
                                                                <input class="schedule" type="date" name="dob" id="dob" value="${user.dob != null ? user.dob : ''}">
                                                            </li>
                                                            <c:if test="${user.role == 'Mentor'}">
                                                                <li class="edit-item">
                                                                    <label>Specialization:</label>
                                                                    <input type="text" name="specialization" value="${user.specialization}">
                                                                </li>
                                                                <li class="edit-item">
                                                                    <label>Work Time:</label>
                                                                    <input type="text" name="workTime" id="workTime" value="${user.workTime}">
                                                                </li>
                                                            </c:if>
                                                            <li class="edit-item">
                                                                <label>Avatar:</label>
                                                                <input type="file" name="image" accept="image/*" class="file-input">
                                                            </li>
                                                            <li class="main-border-button">
                                                                <button type="submit">Save Changes</button>
                                                            </li>
                                                        </ul>
                                                    </form>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="row">
                                            <div class="col-lg-12">
                                                <div class="clips">
                                                    <div class="row">
                                                        <div class="col-lg-12">
                                                            <div class="heading-section">
                                                                <h4><em>More</em> Information</h4>
                                                            </div>
                                                        </div>
                                                        <div class="col-lg-12">
                                                            <p class="text-white">Please fill in all information and choose a new photo if you want to update your avatar.</p>
                                                        </div>
                                                        <div class="col-lg-12">
                                                            <div class="main-border-button">
                                                                <a href="/POT_System/profile" class="btn">Return</a>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <!-- ***** Banner End ***** -->
                        </div>
                    </div>
                </div>
            </div>

            
            <script src="/POT_System/vendor/jquery/jquery.min.js"></script>
            <script src="/POT_System/vendor/bootstrap/js/bootstrap.min.js"></script>
            <script src="/POT_System/assets/js/isotope.min.js"></script>
            <script src="/POT_System/assets/js/owl-carousel.js"></script>
            <script src="/POT_System/assets/js/tabs.js"></script>
            <script src="/POT_System/assets/js/popup.js"></script>
            <script src="/POT_System/assets/js/custom.js"></script>
        </body>
    </html>