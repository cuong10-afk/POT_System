
<!DOCTYPE html>
<html lang="en">
    <head>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Cyborg - Awesome HTML5 Template</title>
        <!-- Bootstrap core CSS -->
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <!-- Additional CSS Files -->
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="assets/css/owl.css">
        <link rel="stylesheet" href="assets/css/animate.css">
        <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
    </head>

    <style>
        .main-nav .nav {
            display: flex;
            justify-content: flex-start;
            align-items: center;
            list-style: none;
            padding: 0;
            margin: 0;
            gap: 25px;
        }

        .main-nav .nav li {
            position: relative;
        }

        .main-nav .nav li a {
            color: #e75485;
            text-decoration: none;
            font-size: 16px;
            display: flex;
            align-items: center;
        }

        .main-nav .nav .profile-link img {
            width: 30px;
            height: 30px;
            border-radius: 50%;
            margin-left: 8px;
        }

        .main-nav .nav .active {
            font-weight: bold;
        }

        .dropdown {
            display: none;
            position: absolute;
            top: 100%;
            left: 0;
            min-width: 220px;
            z-index: 1000;
            text-align: center;
            padding: 12px;
            background-color: transparent;
            backdrop-filter: none;
            box-shadow: none;
        }

        .nav li:hover .dropdown {
            display: block;
        }

        .dropdown a {
            display: inline-block;
            margin: 6px;
            padding: 8px 20px;
            text-decoration: none;
            font-size: 14px;
            font-weight: 600;
            border-radius: 999px;
            background-color: #ff66b2;
            color: black;
            transition: all 0.3s ease;
            box-shadow: 0 3px 6px rgba(0, 0, 0, 0.1);
        }

        .dropdown a:hover {
            background-color: #e60073;
            transform: translateY(-2px);
            box-shadow: 0 5px 10px rgba(0, 0, 0, 0.2);
        }
    </style>
    <body>
        <!-- ***** Header Area Start ***** -->
        <header class="header-area header-sticky">
            <div class="container">
                <div class="row">
                    <div class="col-12">
                        <nav class="main-nav">
                            <!-- ***** Logo Start ***** -->
                            <a href="index.jsp" class="logo">
                                <img src="assets/images/logo.png" alt="">
                            </a>
                            <!-- ***** Logo End ***** -->
                            <!-- ***** Search Start ***** -->
                            <div class="search-input">
                                <form id="search" action="#">
                                    <input type="text" placeholder="Type Something" id="searchText" name="searchKeyword" onkeypress="handle" />
                                    <i class="fa fa-search"></i>
                                </form>
                            </div>
                            <!-- ***** Search End ***** -->
                            <!-- ***** Menu Start ***** -->
                            <ul class="nav">
                                <li><a href="index.jsp" class="active">Home</a></li>

                                <li><a href="gradeListInterface">Grades</a></li>
                                    <c:if test="${empty user || user.role == 'Parent'}">
                                    <li><a href="packageList">Package</a></li>
                                    <!--                                    <li><a href="learningStatistic">LearningStatistic</a></li>-->
                                </c:if>

                                <%
                                    // Check if user is logged in
                                    model.User user = (model.User) session.getAttribute("user");
                                    if (user != null) {
                                %>

                                <c:if test="${user != null}">
                                    <c:if test="${user.role == 'Content Manager'}">
                                        <li class="report-link">
                                            <a href="#">Report Question</a>
                                            <div class="dropdown">
                                                <a href="viewQuestionReportStatistics.jsp" style="color:#f6f6f6 !important;">Report statistics</a>
                                                <a href="viewListReport.jsp" style="color:#f6f6f6 !important;">View list report</a>
                                            </div>
                                        </li>
                                        <li class="question-bank-link">
                                            <a href="#">Question Bank</a>
                                            <div class="dropdown">                                           
                                                <a href="EditDeleteQuestionServlet" style="color:#f6f6f6 !important;">List Questions</a>
                                                <a href="AddQuestionCTServlet" style="color:#f6f6f6 !important;">Add New Question</a>

                                            </div>
                                        </li>
                                    </c:if>
                                </c:if>

                                <!--                                <li><a href="packageList">Package</a></li>-->
                                <li class="profile-link">
                                    <a href="profile">Profile <img src="assets/images/profile-header.jpg" alt="Profile"></a>
                                </li>
                                <%
                                    } else {
                                %>
                                <li><a href="loginuserv.jsp" 
                                       style="display: inline-block; background-color: #e75485; color: white; padding: 10px 20px; border-radius: 25px; text-decoration: none; font-weight: 500; font-family: Arial, sans-serif;">
                                        Signup / Login
                                    </a></li>
                                    <%
                                        }
                                    %>
                            </ul>   
                            <a class="menu-trigger">
                                <span>Menu</span>
                            </a>
                            <!-- ***** Menu End ***** -->
                        </nav>
                    </div>
                </div>
            </div>
        </header>
        <!-- ***** Header Area End ***** -->

        <!-- JavaScript to Handle Active Class and Navigation -->
        <script>
            // Function to set the active class based on the current page
            function setActiveNav() {
                const currentPage = window.location.pathname.split('/').pop(); // Get the current page name (e.g., index.jsp)
                const navLinks = document.querySelectorAll('.main-nav .nav a');

                navLinks.forEach(link => {
                    // Remove active class from all links
                    link.classList.remove('active');

                    // Check if the link's href matches the current page
                    const href = link.getAttribute('href');
                    if (href === currentPage || (currentPage === '' && href === 'index.jsp')) {
                        link.classList.add('active');
                    }
                });
            }

            // Function to handle click events on nav links
            function handleNavClick(event) {
                const navLinks = document.querySelectorAll('.main-nav .nav a');
                navLinks.forEach(link => link.classList.remove('active')); // Remove active class from all
                event.target.classList.add('active'); // Add active class to clicked link
            }

            // Run checks when the page loads
            document.addEventListener('DOMContentLoaded', () => {
                setActiveNav(); // Set active navigation
            });

            // Add click event listeners to nav links
            const navLinks = document.querySelectorAll('.main-nav .nav a');
            navLinks.forEach(link => {
                link.addEventListener('click', handleNavClick);
            });
        </script>
    </body>
</html>