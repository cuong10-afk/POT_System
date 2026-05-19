<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <title>Linked Students List</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="assets/css/owl.css">
        <link rel="stylesheet" href="assets/css/animate.css">
        <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
        <style>
            body {
                font-family: 'Poppins', sans-serif;
                background-color: #f4f6f9;
            }
            .container {
                margin-top: 0px;
            }
            .heading-section {
                text-align: center;
                margin-bottom: 30px;
            }
            .heading-section h4 {
                color: #1e293b;
                font-size: 24px;
                font-weight: 600;
            }
            .search-form {
                margin-bottom: 20px;
                display: flex;
                justify-content: center;
                gap: 10px;
                flex-wrap: wrap;
            }
            .search-form input[type="text"] {
                padding: 8px 16px;
                border-radius: 20px;
                border: 1px solid #ec6090;
                font-size: 14px;
                width: 300px;
            }
            .search-form select {
                padding: 8px 16px;
                border-radius: 20px;
                border: 1px solid #ec6090;
                font-size: 14px;
            }
            .search-form button {
                background: linear-gradient(135deg, #ec6090, #e75485);
                color: #ffffff;
                padding: 8px 16px;
                border-radius: 20px;
                border: none;
                font-size: 14px;
                cursor: pointer;
            }
            .search-form button:hover {
                background: linear-gradient(135deg, #e75485, #d94475);
            }
            .student-item {
                background-color: #e0e7ff;
                padding: 25px;
                border-radius: 15px;
                margin-bottom: 30px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                transition: all 0.3s ease;
                display: flex;
                flex-direction: column;
                justify-content: space-between;
                min-height: 200px;
            }
            .student-item:hover {
                transform: translateY(-5px);
                background-color: #ffe4e6;
            }
            .student-item h5 {
                color: #1e293b;
                margin: 0;
                font-size: 18px;
                font-weight: 600;
            }
            .student-item p {
                color: #ec6090;
                font-size: 14px;
                margin: 8px 0 0;
            }
            .student-item img {
                max-height: 100px;
                height: 100%;
                border-radius: 10px;
                margin-top: 10px;
            }
            .pagination {
                text-align: center;
                margin-top: 30px;
                display: flex;
                justify-content: center;
                gap: 10px;
            }
            .pagination a {
                color: #ec6090;
                text-decoration: none;
                font-weight: 500;
                font-size: 14px;
                padding: 8px 16px;
                border-radius: 20px;
                transition: all 0.3s ease;
                border: 1px solid #ec6090;
            }
            .pagination a.active, .pagination a:hover {
                color: #ffffff;
                background: linear-gradient(135deg, #ec6090, #e75485);
                border-color: transparent;
            }
            .main-button {
                text-align: center;
                margin-top: 20px;
            }
            .main-button a {
                background: linear-gradient(135deg, #ec6090, #e75485);
                color: #ffffff;
                text-decoration: none;
                padding: 10px 20px;
                border-radius: 25px;
                font-weight: 500;
                font-size: 14px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
            }
            .main-button a:hover {
                background: linear-gradient(135deg, #e75485, #d94475);
                transform: scale(1.05);
            }
            .no-students {
                text-align: center;
                color: #ec6090;
                font-size: 16px;
                margin-top: 20px;
            }
            .alert {
                text-align: center;
                color: #ec6090;
                font-size: 16px;
                margin-bottom: 20px;
            }
            .alert.success {
                color: green;
                font-style: italic;
                font-weight: bolder;
            }
        </style>
    </head>
    <body>
        <div id="js-preloader" class="js-preloader">
            <div class="preloader-inner">
                <span class="dot"></span>
                <div class="dots"><span></span><span></span><span></span></div>
            </div>
        </div>

        <%@include file="navbar.jsp" %>

        <div class="container">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content">
                        <div class="heading-section">
                            <h4><em>Your</em> Linked Students</h4>
                        </div>
                        <c:if test="${not empty mess}">
                            <div class="alert ${mess.contains('invalid') ? '' : 'success'}">${mess}</div>
                        </c:if>
                        <div class="search-form">
                            <form action="linkedStudents" method="get" onsubmit="return validateSearchForm()">
                                <input type="text" name="searchQuery" id="searchQuery" value="${searchQuery}" placeholder="Search by email or name">
                                <select name="sortByStatus" id="sortByStatus">
                                    <option value="asc" ${sortByStatus == 'asc' ? 'selected' : ''}>Status: Active First</option>
                                    <option value="desc" ${sortByStatus == 'desc' ? 'selected' : ''}>Status: Inactive First</option>
                                </select>
                                <button type="submit">Search</button>
                            </form>
                        </div>
                        <c:if test="${empty linkedStudents}">
                            <p class="no-students">No linked students found.</p>
                        </c:if>
                        <c:if test="${not empty linkedStudents}">
                            <div class="row">
                                <c:forEach var="student" items="${linkedStudents}">
                                    <div class="col-lg-3 col-sm-6">
                                        <div class="student-item">
                                            <div class="down-content">
                                                <h5>${student.fullName}</h5>
                                                <p>Email: ${student.email}</p>
                                                <p>Status: ${student.status}</p>
                                                <c:if test="${not empty student.image}">
                                                    <img src="${student.image}" alt="Student Image">
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                            <div class="pagination">
                                <c:if test="${currentStudentPage > 1}">
                                    <a href="linkedStudents?studentPage=${currentStudentPage - 1}&searchQuery=${searchQuery}&sortByStatus=${sortByStatus}">« Previous</a>
                                </c:if>
                                <c:forEach begin="1" end="${totalStudentPages}" var="i">
                                    <a href="linkedStudents?studentPage=${i}&searchQuery=${searchQuery}&sortByStatus=${sortByStatus}" class="${i == currentStudentPage ? 'active' : ''}">${i}</a>
                                </c:forEach>
                                <c:if test="${currentStudentPage < totalStudentPages}">
                                    <a href="linkedStudents?studentPage=${currentStudentPage + 1}&searchQuery=${searchQuery}&sortByStatus=${sortByStatus}">Next »</a>
                                </c:if>
                            </div>
                        </c:if>
                        <div class="main-button">
                            <a href="profile">Back to Profile</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        

        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
        <script src="assets/js/isotope.min.js"></script>
        <script src="assets/js/owl-carousel.js"></script>
        <script src="assets/js/tabs.js"></script>
        <script src="assets/js/popup.js"></script>
        <script src="assets/js/custom.js"></script>
        <script>
            function validateSearchForm() {
                const searchQuery = document.getElementById('searchQuery').value.trim();
                const regex = /^[a-zA-Z0-9@._\-\s]*$/;
                if (searchQuery.length > 100) {
                    alert('Search query is too long (max 100 characters).');
                    return false;
                }
                if (!regex.test(searchQuery)) {
                    alert('Search query contains invalid characters.');
                    return false;
                }
                return true;
            }
        </script>
    </body>
</html>