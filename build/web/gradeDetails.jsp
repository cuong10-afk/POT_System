<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Grade Details - Cyborg</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="assets/css/owl.css">
        <link rel="stylesheet" href="assets/css/animate.css">
        <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
        <style>
            .grade-details {
                background-color: #1f2122;
                padding: 20px;
                border-radius: 10px;
                margin-top: 20px;
            }
            .grade-details h4 {
                color: #e75e8d;
                font-family: 'Poppins', sans-serif;
            }
            .grade-details p {
                color: #fff;
                font-size: 16px;
            }
            .subject-list {
                margin-top: 20px;
            }
            .subject-item {
                background-color: #27292a;
                padding: 15px;
                border-radius: 8px;
                margin-bottom: 10px;
            }
            .subject-item h5 {
                color: #fff;
                margin: 0;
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
        <%
            model.User user = (model.User) session.getAttribute("user");
            if (user != null) {
        %>
        <%@include file="navbar.jsp" %>
        <% } else { %>
        <header class="header-area header-sticky">
            <div class="container">
                <div class="row">
                    <div class="col-12">
                        <nav class="main-nav">
                            <a href="index.jsp" class="logo">
                                <img src="assets/images/logo.png" alt="">
                            </a>
                            <div class="search-input">
                                <form id="search" action="#">
                                    <input type="text" placeholder="Type Something" id="searchText" name="searchKeyword" onkeypress="handle" />
                                    <i class="fa fa-search"></i>
                                </form>
                            </div>
                            <ul class="nav">
                                <li><a href="index.jsp">Home</a></li>
                                <li class="nav-item dropdown">
                                    <a class="nav-link dropdown-toggle" href="#" id="gradesDropdown" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                                        Grades
                                    </a>
                                    <ul class="dropdown-menu" aria-labelledby="gradesDropdown">
                                        <c:forEach var="grade" items="${grades}">
                                            <li><a class="dropdown-item" href="gradeDetails.jsp?gradeId=${grade.gradeId}">${grade.gradeName}</a></li>
                                        </c:forEach>
                                    </ul>
                                </li>
                                <li><a href="browse.html">Browse</a></li>
                                <li><a href="details.html">Details</a></li>
                                <li><a href="streams.html">Streams</a></li>
                                <li><a href="loginuserv.jsp" 
                                       style="display: inline-block;
                                       background-color: #e75485;
                                       color: white;
                                       padding: 10px 20px;
                                       border-radius: 25px;
                                       text-decoration: none;
                                       font-weight: 500;
                                       font-family: Arial, sans-serif;">
                                        Signup / Login
                                    </a></li>
                            </ul>
                            <a class='menu-trigger'>
                                <span>Menu</span>
                            </a>
                        </nav>
                    </div>
                </div>
            </div>
        </header>
        <% } %>
        <!-- ***** Header Area End ***** -->

        <div class="container">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content">
                        <div class="grade-details">
                            <h4>Grade Details</h4>
                            <p><strong>Name:</strong> ${grade.gradeName}</p>
                            <p><strong>Status:</strong> ${grade.status}</p>
                            <p><strong>Inactive Date:</strong> ${grade.inactiveDate != null ? grade.inactiveDate : 'N/A'}</p>
                            <div class="subject-list">
                                <h4>Subjects</h4>
                                <c:forEach var="subject" items="${subjects}">
                                    <div class="subject-item">
                                        <h5>${subject.subjectName}</h5>
                                        <p>Status: ${subject.status}</p>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <footer>
            <div class="container">
                <div class="row">
                    <div class="col-lg-12">
                        <p>Copyright © 2036 <a href="#">Cyborg Gaming</a> Company. All rights reserved.
                            <br>Design: <a href="https://templatemo.com" target="_blank" title="free CSS templates">TemplateMo</a></p>
                    </div>
                </div>
            </div>
        </footer>

        <!-- Scripts -->
        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
        <script src="assets/js/isotope.min.js"></script>
        <script src="assets/js/owl-carousel.js"></script>
        <script src="assets/js/tabs.js"></script>
        <script src="assets/js/popup.js"></script>
        <script src="assets/js/custom.js"></script>
    </body>
</html>