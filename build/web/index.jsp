<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page import="dal.GradeDAO" %>
<%@ page import="model.Grade" %>
<%@ page import="dal.LessonDAO" %>
<%@ page import="model.Lesson" %>
<%@ page import="dal.PackageDAO" %>
<%@ page import="model.Package" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <meta name="description" content="Cyborg - Nền tảng học tập trực tuyến hàng đầu với khóa học chất lượng cao.">
    <meta name="keywords" content="học trực tuyến, khóa học, cyborg, giáo dục">
    <meta name="author" content="Cyborg Team">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <title>Cyborg - Awesome HTML5 Template</title>
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <link rel="stylesheet" href="assets/css/owl.css">
    <link rel="stylesheet" href="assets/css/animate.css">
    <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <style>
        .debug-text {
            color: red;
            font-size: 12px;
            position: absolute;
            top: 10px;
            right: 10px;
        }
        .grade-item {
            margin-left:12%;
            width:300px;
        }
        .package-item{
            width:300px;
            height:350px;
        }
        .grade-item, .package-item, .lesson-item, .testimonial-item {
            background-color: #e0e7ff;
            padding: 25px;
            border-radius: 15px;
            margin-bottom: 30px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            transition: all 0.3s ease;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            min-height: 180px;
        }
        .grade-item:hover, .package-item:hover, .lesson-item:hover, .testimonial-item:hover {
            transform: translateY(-5px);
            background-color: #ffe4e6;
        }
        .lesson-item {
            background: linear-gradient(145deg, #ffffff, #f0f4ff);
            min-height: 240px;
            border-left: 4px solid #ec6090;
            position: relative;
            overflow: hidden;
        }
        .lesson-item:hover {
            transform: translateY(-5px) scale(1.02);
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
            background: linear-gradient(145deg, #ffe4e6, #fff0f5);
        }
        .package-item {
            background: linear-gradient(145deg, #f0f4ff, #e0e7ff);
            border-left: 4px solid #10b981;
        }
        .package-item:hover {
            transform: translateY(-5px) scale(1.02);
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
            background: linear-gradient(145deg, #d1fae5, #a7f3d0);
        }
        .grade-item .grade-image, .package-item .package-image, .lesson-item .lesson-image {
            width: 100%;
            height: 200px;
            object-fit: cover;
            border-radius: 10px;
            margin-bottom: 15px;
            background-color: #f0f0f0;
        }
        .grade-item h4, .package-item h4, .lesson-item h4, .testimonial-item h4 {
            color: #1e293b;
            margin: 0;
            font-size: 18px;
            font-weight: 600;
            font-family: 'Poppins', sans-serif;
            line-height: 1.4;
        }
        .grade-item p, .package-item p, .lesson-item p, .testimonial-item p {
            color: #ec6090;
            font-size: 14px;
            margin: 8px 0 0;
            font-family: 'Poppins', sans-serif;
        }
        .grade-item .view-subjects, .package-item .view-details, .lesson-item .view-content, .cta-button {
            background: linear-gradient(135deg, #ec6090, #e75485);
            color: #ffffff;
            text-decoration: none;
            padding: 10px 20px;
            border-radius: 25px;
            font-family: 'Poppins', sans-serif;
            font-weight: 500;
            font-size: 14px;
            transition: all 0.3s ease;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
            display: inline-block;
            text-align: center;
        }
        .package-item .view-details {
            background: linear-gradient(135deg, #10b981, #059669);
        }
        .grade-item .view-subjects:hover, .package-item .view-details:hover, .lesson-item .view-content:hover, .cta-button:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.05);
            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.2);
        }
        .package-item .view-details:hover {
            background: linear-gradient(135deg, #059669, #047857);
        }
        .welcome-section {
            margin-top:-200px;
            background: linear-gradient(135deg, #ec6090, #1e293b);
            color: #ffffff;
            padding: 50px 0;
            text-align: center;
            border-radius: 15px;
            margin-bottom: 40px;
        }
        .welcome-section h3 {
            font-size: 28px;
            font-weight: 700;
            margin-bottom: 20px;
        }
        .welcome-section p {
            font-size: 16px;
            margin-bottom: 30px;
        }
        .stats-box {
            display: flex;
            justify-content: space-around;
            flex-wrap: wrap;
        }
        .stat-item {
            flex: 1;
            min-width: 200px;
            margin: 10px;
            text-align: center;
        }
        .stat-item h5 {
            font-size: 24px;
            font-weight: 700;
            margin-bottom: 10px;
        }
        .stat-item p {
            font-size: 14px;
            color: #d1fae5;
        }
        .testimonial-section {
            padding: 40px 0;
            background-color: #f8f9fa;
            border-radius: 15px;
            margin-bottom: 40px;
        }
        .testimonial-item {
            background: linear-gradient(145deg, #ffffff, #f0f4ff);
            min-height: 200px;
            text-align: center;
        }
        .testimonial-item p {
            color: #1e293b;
            font-style: italic;
        }
        .testimonial-item .author {
            color: #ec6090;
            font-weight: 600;
            margin-top: 10px;
        }
        .swiper-container {
            width: 100%;
            padding: 20px 0;
        }
        .swiper-slide {
            display: flex;
            justify-content: center;
        }
        .cta-section {
            background: linear-gradient(135deg, #10b981, #059669);
            color: #ffffff;
            padding: 50px 0;
            text-align: center;
            border-radius: 15px;
            margin-bottom: 40px;
        }
        .cta-section h3 {
            font-size: 28px;
            font-weight: 700;
            margin-bottom: 20px;
        }
        .btn-primary {
            background: linear-gradient(135deg, #ec6090, #e75485);
            border: none;
        }
        .btn-primary:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
        }
        .btn-outline-light {
            border-color: #ffffff;
            color: #ffffff;
        }
        .btn-outline-light:hover {
            background-color: #ffffff;
            color: #ec6090;
        }
        .about-section .img-fluid {
            max-height: 400px;
            object-fit: cover;
        }
        .special-offers .package-item {
            min-height: 350px;
        }
        .breadcrumbs .breadcrumb {
            background: transparent;
            padding: 0;
            margin: 0;
        }
        .breadcrumbs .breadcrumb-item a {
            color: #ec6090;
        }
        .breadcrumbs .breadcrumb-item a:hover {
            color: #e75485;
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
                <div class="page-content ">
                    <!-- ***** Banner Start ***** -->
                    <div class="main-banner" style="background: url('assets/images/banner-bg.jpg') no-repeat center center; border-radius:0px;background-size: cover; height: 400px; position: relative;background: linear-gradient(135deg, #1e293b, #2d3748);">
                        <div class="overlay" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0, 0, 0, 0.5);"></div>
                        <div class="row" style="position: relative; z-index: 1; height: 100%;">
                            <div class="col-lg-7 d-flex align-items-center">
                                <div class="header-text">
                                    <h6 class="text-white">Welcome to</h6>
                                    <h1 class="text-white"><em>Cyborg</em> - The Future of Learning</h1>
                                    <p class="text-white">Discover a modern learning experience.</p>
                                    <div class="main-button">
                                        <a href="loginuserv.jsp" class="btn btn-primary btn-lg">Get Started</a>
                                        <a href="packageList" class="btn btn-outline-light btn-lg ms-2">View Courses</a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <!-- ***** Banner End ***** -->

                    <!-- ***** About Us Section Start ***** -->
                    <div class="about-section py-5">
                        <div class="container" >
                            <div class="row align-items-center">
                                <div class="col-lg-6">
                                    <img src="assets/images/about-us.jpg" alt="About Us" class="img-fluid rounded shadow-sm" style="max-height: 400px; object-fit: cover; margin-top: -250px;">
                                </div>
                                <div class="col-lg-6">
                                    <h2 class="text-primary">About Us</h2>
                                    <p>Cyborg is a leading online learning platform, delivering a modern learning experience with advanced technology. We are committed to helping learners achieve their personal and professional goals through diverse courses and a team of expert instructors.</p>
                                    <ul class="list-unstyled">
                                        <li><i class="fas fa-check-circle text-success"></i> 500+ Courses</li>
                                        <li><i class="fas fa-check-circle text-success"></i> 100+ Instructors</li>
                                        <li><i class="fas fa-check-circle text-success"></i> 24/7 Support</li>
                                    </ul>
<!--                                    <a href="#" class="btn btn-outline-primary mt-3">Learn More</a>-->
                                </div>
                            </div>
                        </div>
                    </div>
                    <!-- ***** About Us Section End ***** -->

                    <!-- ***** Welcome Section Start ***** -->
                    <div class="welcome-section">
                        <h3>Why Choose Cyborg?</h3>
                        <p>We provide a top-tier learning experience with outstanding benefits.</p>
                        <div class="stats-box">
                            <div class="stat-item">
                                <h5>10,000+</h5>
                                <p>Enrolled Students</p>
                            </div>
                            <div class="stat-item">
                                <h5>500+</h5>
                                <p>Diverse Courses</p>
                            </div>
                            <div class="stat-item">
                                <h5>100+</h5>
                                <p>Expert Instructors</p>
                            </div>
                        </div>
                    </div>
                    <!-- ***** Welcome Section End ***** -->

                    <!-- ***** Featured Grades Start ***** -->
                    <div class="most-popular">
                        <div class="row">
                            <div class="col-lg-12">
                                <div class="heading-section">
                                    <h4><em>Featured</em> Grades</h4>
                                </div>
                                <%
                                    GradeDAO gradeDAO = new GradeDAO();
                                    try {
                                        List<Grade> grades = gradeDAO.selectAll();
                                        if (grades != null && !grades.isEmpty()) {
                                            int limit = Math.min(3, grades.size());
                                            grades = grades.subList(0, limit);
                                %>
                                <div class="row">
                                    <% for (Grade grade : grades) { %>
                                        <div class="col-lg-4 col-sm-6">
                                            <div class="grade-item">
                                                <img src="<%= grade.getImageUrl() != null && !grade.getImageUrl().isEmpty() ? grade.getImageUrl() : "assets/images/placeholder-grade.jpg" %>" alt="<%= grade.getGradeName() != null ? grade.getGradeName() : "Grade" %>" class="grade-image">
                                                <div class="grade-content">
                                                    <div>
                                                        <h4><%= grade.getGradeName() %></h4>
                                                        <p>Status: <%= grade.getStatus() %></p>
                                                    </div>
                                                    <div>
                                                        <a href="subjectListByGrade?gradeId=<%= grade.getGradeId() %>" class="view-subjects">View Subjects</a>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    <% } %>
                                </div>
                                <%
                                        } else {
                                %>
                                <p>No grades available.</p>
                                <%
                                        }
                                    } catch (java.sql.SQLException e) {
                                        e.printStackTrace();
                                %>
                                <p style="color: red;">Error loading grades: <%= e.getMessage() %></p>
                                <%
                                    }
                                %>
                                <div class="col-lg-12">
                                    <div class="main-button">
                                        <a href="gradeListInterface">View More</a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <!-- ***** Featured Grades End ***** -->

                    <!-- ***** Featured Packages Start ***** -->
                    <div class="most-popular">
                        <div class="row">
                            <div class="col-lg-12">
                                <div class="heading-section">
                                    <h4><em>Featured</em> Packages</h4>
                                </div>
                                <%
                                    PackageDAO packageDAO = new PackageDAO();
                                    try {
                                        List<Package> packages = packageDAO.selectAll();
                                        System.out.println("Packages size: " + (packages != null ? packages.size() : "null"));
                                        if (packages != null && !packages.isEmpty()) {
                                            int limit = Math.min(3, packages.size());
                                            packages = packages.subList(0, limit);
                                %>
                                <div class="swiper-container">
                                    <div class="swiper-wrapper">
                                        <% for (Package pkg : packages) { %>
                                            <div class="swiper-slide">
                                                <div class="package-item">
                                                    <img src="<%= pkg.getImageUrl() != null && !pkg.getImageUrl().isEmpty() ? pkg.getImageUrl() : "assets/images/placeholder-package.jpg" %>" alt="<%= pkg.getPackageName() != null ? pkg.getPackageName() : "Package" %>" class="package-image">
                                                    <div class="package-content">
                                                        <div>
                                                            <h4><%= pkg.getPackageName() != null ? pkg.getPackageName() : "No Name" %></h4>
                                                            <p>Status: <%= pkg.getStatus() != null ? pkg.getStatus() : "Undefined" %></p>
                                                            <p>Price: <%= pkg.getPrice() %> USD</p>
                                                            <p>Duration: <%= pkg.getDuration() %> days</p>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        <% } %>
                                    </div>
                                    <div class="swiper-pagination"></div>
                                    <div class="swiper-button-prev"></div>
                                    <div class="swiper-button-next"></div>
                                </div>
                                <%
                                        } else {
                                %>
                                <p>No packages available.</p>
                                <p style="color: red;">Debug: Check database or connection.</p>
                                <%
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                %>
                                <p style="color: red;">Error loading packages: <%= e.getMessage() %></p>
                                <%
                                    }
                                %>
                                <div class="col-lg-12">
                                    <div class="main-button">
                                        <a href="packageList">View More</a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <!-- ***** Featured Packages End ***** -->

                    <!-- ***** Testimonials Start ***** -->
                    <div class="testimonial-section">
                        <div class="row">
                            <div class="col-lg-12">
                                <div class="heading-section">
                                    <h4><em>Testimonials</em> from Students</h4>
                                </div>
                                <div class="row">
                                    <div class="col-lg-4 col-sm-6">
                                        <div class="testimonial-item">
                                            <p>"The courses are clear and practical, helping me improve my skills quickly!"</p>
                                            <p class="author">John Smith</p>
                                        </div>
                                    </div>
                                    <div class="col-lg-4 col-sm-6">
                                        <div class="testimonial-item">
                                            <p>"Dedicated instructors and rich content. Well worth joining!"</p>
                                            <p class="author">Emma Johnson</p>
                                        </div>
                                    </div>
                                    <div class="col-lg-4 col-sm-6">
                                        <div class="testimonial-item">
                                            <p>"Cyborg helped me discover my passion for learning. Amazing!"</p>
                                            <p class="author">Michael Brown</p>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <!-- ***** Testimonials End ***** -->

                    <!-- ***** CTA Section Start ***** -->
                    <div class="cta-section">
                        <h3>Start Your Learning Journey Today!</h3>
                        <a href="registeruserv.jsp" class="cta-button">Sign Up Now</a>
                    </div>
                    <!-- ***** CTA Section End ***** -->
                </div>
            </div>
        </div>
    </div>

    <!-- ***** Footer Start ***** -->
    <footer style="margin-top:20px;background: linear-gradient(135deg, #1e293b, #2d3748); padding: 40px 0; font-family: 'Poppins', sans-serif;">
        <div class="container">
            <div class="row text-center text-md-start">
                <!-- About Section -->
                <div class="col-12 col-md-4 mb-4 mb-md-0">
                    <h5 style="font-size: 18px; font-weight: 600; margin-bottom: 15px; color: #ffffff; ">About Cyborg</h5>
                    <p style="font-size: 14px; line-height: 1.6; color: #ffffff; text-align: left;">
                        Cyborg is a leading online learning platform offering high-quality courses to empower your personal and professional growth.
                    </p>
                </div>

                <!-- Contact Section -->
                <div class="col-12 col-md-4 mb-4 mb-md-0">
                    <h5 style="font-size: 18px; font-weight: 600; margin-bottom: 15px; color: #ffffff;">Contact Us</h5>
                    <p style="font-size: 14px; margin: 8px 0; color: #ffffff; text-align: left;">
                        <i class="fas fa-envelope" style="margin-right: 10px;"></i> support@cyborg.com
                    </p>
                    <p style="font-size: 14px; margin: 8px 0; color: #ffffff; text-align: left;">
                        <i class="fas fa-phone" style="margin-right: 10px;"></i> +84 123 456 789
                    </p>
                    <p style="font-size: 14px; margin: 8px 0; color: #ffffff; text-align: left;">
                        <i class="fas fa-map-marker-alt" style="margin-right: 10px;"></i> 123 ABC Street, Hanoi City
                    </p>
                </div>

                <!-- Quick Links Section -->
                <div class="col-12 col-md-4 mb-4 mb-md-0">
                    <h5 style="font-size: 18px; font-weight: 600; margin-bottom: 15px; color: #ffffff;">Quick Links</h5>
                    <ul style="list-style: none; padding: 0; text-align: left;">
                        <li style="margin-bottom: 10px;">
                            <a href="gradeListInterface" style="color: #ffffff; text-decoration: none; font-size: 14px; transition: color 0.3s;">Grades</a>
                        </li>
                        <li style="margin-bottom: 10px;">
                            <a href="packageList" style="color: #ffffff; text-decoration: none; font-size: 14px; transition: color 0.3s;">Courses</a>
                        </li>
                        <li style="margin-bottom: 10px;">
                            <a href="#" style="color: #ffffff; text-decoration: none; font-size: 14px; transition: color 0.3s;">About Us</a>
                        </li>
                        <li style="margin-bottom: 10px;">
                            <a href="#" style="color: #ffffff; text-decoration: none; font-size: 14px; transition: color 0.3s;">Support</a>
                        </li>
                    </ul>
                </div>
            </div>

            <!-- Copyright -->
            <hr style="border-color: #4b5563; margin: 30px 0;">
            <div class="text-center">
                <p style="font-size: 14px; color: #ffffff;">© 2025 Cyborg Learning Platform. All rights reserved.</p>
            </div>
        </div>
    </footer>
    <!-- ***** Footer End ***** -->

    <!-- Scripts -->
    <script src="vendor/jquery/jquery.min.js"></script>
    <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
    <script src="assets/js/isotope.min.js"></script>
    <script src="assets/js/owl-carousel.js"></script>
    <script src="assets/js/tabs.js"></script>
    <script src="assets/js/popup.js"></script>
    <script src="assets/js/custom.js"></script>
    <script src="https://unpkg.com/swiper@7/swiper-bundle.min.js"></script>
    <script>
        var swiper = new Swiper('.swiper-container', {
            slidesPerView: 3,
            spaceBetween: 30,
            pagination: { el: '.swiper-pagination', clickable: true },
            navigation: { nextEl: '.swiper-button-next', prevEl: '.swiper-button-prev' },
            breakpoints: {
                320: { slidesPerView: 1, spaceBetween: 10 },
                768: { slidesPerView: 2, spaceBetween: 20 },
                1024: { slidesPerView: 3, spaceBetween: 30 }
            }
        });
        var offersSwiper = new Swiper('.offers-slider', {
            slidesPerView: 1,
            spaceBetween: 20,
            pagination: { el: '.swiper-pagination', clickable: true },
            navigation: { nextEl: '.swiper-button-next', prevEl: '.swiper-button-prev' },
            breakpoints: {
                768: { slidesPerView: 2, spaceBetween: 30 },
                1024: { slidesPerView: 3, spaceBetween: 40 }
            }
        });
    </script>
</body>
</html>