<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Cyborg - Awesome HTML5 Template</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="assets/css/owl.css">
        <link rel="stylesheet" href="assets/css/animate.css">
        <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
        <style>
            .wallet-balance {
                font-size: 24px;
                color: #4A4A4A;
                text-align: center;
                margin-bottom: 20px;
            }
            .load-more {
                position: absolute;
                right: 20px;
                top: 20px;
            }
            .load-more a {
                margin-left: 10px;
                padding: 8px 16px;
                background-color: #ec6090;
                color: white;
                border-radius: 5px;
                text-decoration: none;
            }
            .load-more a:hover {
                background-color: #d5547e;
            }
            .grade-item, .student-item {
                margin-top:25px;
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
            .grade-item:hover, .student-item:hover {
                transform: translateY(-5px);
                background-color: #ffe4e6;
            }
            .grade-item h5, .student-item h5 {
                color: #1e293b;
                margin: 0;
                font-size: 18px;
                font-weight: 600;
            }
            .grade-item p, .student-item p {
                color: #ec6090;
                font-size: 14px;
                margin: 8px 0 0;
            }
            .grade-item .button-group {
                display: flex;
                gap: 10px;
                margin-top: 15px;
            }
            .grade-item .view-subjects {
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
            .grade-item .view-subjects:hover {
                background: linear-gradient(135deg, #e75485, #d94475);
                transform: scale(1.05);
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
        <%@ include file="systemChat.jsp" %>
        <div class="container">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content">
                        <div class="row">
                            <div class="alert" style="color: green; text-align: center; font-style: italic; font-weight: bolder">${mess}</div>
                            <div class="col-lg-12">
                                <div class="main-profile">
                                    <div class="row">
                                        <div class="col-lg-4">
                                            <img src="${user.image != null ? user.image : 'assets/images/profile.jpg'}" alt="Profile Picture" style="border-radius: 23px;">
                                        </div>
                                        <div class="col-lg-4 align-self-center">
                                            <div class="main-info header-text">
                                                <span>${status}</span>
                                                <h4>${fullName}</h4>
                                                <p>Email: ${email}</p>
                                                <p>Role: ${role}</p>
                                                <p>Phone: ${user.phone}</p>
                                                <p>DoB: ${user.dob}</p>
                                                <div class="main-border-button">
                                                    <a href="editProfile.jsp">Edit Profile</a>
                                                </div>
                                                <div class="main-border-button">
                                                    <a href="LogoutServletUser">Logout</a>
                                                    <a href="changePassword.jsp">Change Password</a>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="col-lg-4 align-self-center">
                                            <ul>
                                                <c:choose>
                                                    <c:when test="${role == 'Student'}">
                                                        <li>Classes <span>${gradesCount != null ? gradesCount : 0}</span></li>
                                                        <li>Subjects <span>${subjectsCount != null ? subjectsCount : 0}</span></li>
                                                    </c:when>
                                                    <c:when test="${role == 'Mentor'}">
                                                        <li>Mentees <span>${mentees != null ? mentees.size() : 0}</span></li>
                                                    </c:when>
                                                    <c:when test="${role == 'Parent'}">
                                                        <li><a href="ListLinkedStudentsServletlprv" style="background: #ec6090; border-radius: 10px; padding: 3px 8px; font-weight: bolder; color: white;">Linked Students</a> <span>${linkedStudents != null ? linkedStudents.size() : 0}</span></li>
                                                        <li><a href="transactionHistory" style="background: #ec6090; border-radius: 10px; padding: 3px 8px; font-weight: bolder; color: white;">Wallet Balance</a> <span>${wallet.balance != null ? wallet.balance : 0}$</span></li>
                                                        <li><a href="payment.jsp?balance=${wallet.balance}" style="background: #ec6090; border-radius: 10px; padding: 3px 8px; font-weight: bolder; color: white;">Top Up</a></li>
                                                    </c:when>
                                                    <c:when test="${role == 'Content Manager'}">
<!--                                                        <li><a href="notificationList" style="background: #ec6090; border-radius: 10px; padding: 3px 8px; font-weight: bolder; color: white;">Notifications</a> <span>${notificationsCount != null ? notificationsCount : 0}</span></li>-->
                                                    </c:when>
                                                    <c:otherwise>
                                                        <li>Connections <span>0</span></li>
                                                    </c:otherwise>
                                                </c:choose>
                                                <li>--------- <span>---</span></li>
                                                <li>--------- <span>---</span></li>
                                                <li>--------- <span>---</span></li>
                                            </ul>
                                        </div>
                                    </div>
                                    <div class="row">
                                        <div class="col-lg-12">
                                            <div class="clips">
                                                <div class="row">
                                                    <div class="col-lg-12">
                                                        <div class="heading-section">
                                                            <h4><em>Your</em>
                                                                <c:choose>
                                                                    <c:when test="${role == 'Student'}">Registered Classes</c:when>
                                                                    <c:when test="${role == 'Mentor'}">Assigned Mentees</c:when>
                                                                    <c:when test="${role == 'Parent'}">Linked Students</c:when>
                                                                    <c:otherwise>Connections</c:otherwise>
                                                                </c:choose>
                                                            </h4>
                                                        </div>
                                                        <c:if test="${role == 'Student'}">
                                                            <c:if test="${not empty error}">
                                                                <p style="color: red;">${error}</p>
                                                            </c:if>
                                                            <c:if test="${empty grades}">
                                                                <p>No classes found.</p>
                                                            </c:if>
                                                            <c:if test="${not empty grades}">
                                                                <h2>Registered Classes</h2>
                                                                <div class="row">
                                                                    <c:forEach var="grade" items="${grades}" end="3">
                                                                        <div class="col-lg-4 col-sm-6">
                                                                            <div class="grade-item">
                                                                                <div>
                                                                                    <h5>${grade.gradeName}</h5>
                                                                                    <p>Status: ${grade.status}</p>
                                                                                    <c:if test="${not empty deleteWarnings[grade.gradeId]}">
                                                                                        <p style="color: #f59e0b;">${deleteWarnings[grade.gradeId]}</p>
                                                                                    </c:if>
                                                                                </div>
                                                                                <div class="button-group">
                                                                                    <a href="subjectListByGrade?gradeId=${grade.gradeId}" class="view-subjects">View Subjects</a>
                                                                                </div>
                                                                            </div>
                                                                        </div>
                                                                    </c:forEach>
                                                                </div>
                                                                <div class="pagination">
                                                                    <c:if test="${currentPage > 1}">
                                                                        <a href="profile?page=${currentPage - 1}">« Previous</a>
                                                                    </c:if>
                                                                    <c:forEach begin="1" end="${totalPages}" var="i">
                                                                        <a href="profile?page=${i}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                                                                    </c:forEach>
                                                                    <c:if test="${currentPage < totalPages}">
                                                                        <a href="profile?page=${currentPage + 1}">Next »</a>
                                                                    </c:if>
                                                                </div>
                                                            </c:if>
                                                            
                                                        </c:if>
                                                        <c:if test="${role == 'Parent'}">
                                                            <c:if test="${empty linkedStudents}">
                                                                <p>No linked students found.</p>
                                                            </c:if>
                                                            <c:if test="${not empty linkedStudents}">
                                                                <div class="row">
                                                                    <c:forEach var="student" items="${linkedStudents}" end="3">
                                                                        <div class="col-lg-3 col-sm-6">
                                                                            <div class="student-item">
                                                                                <div class="down-content">
                                                                                    <h5>${student.fullName}</h5>
                                                                                    <p>Email: ${student.email}</p>
                                                                                    <p>Status: ${student.status}</p>
                                                                                    <c:if test="${not empty student.image}">
                                                                                        <img src="${student.image}" alt="Student Image" style="max-height: 100px; height: 100%;">
                                                                                    </c:if>
                                                                                </div>
                                                                            </div>
                                                                        </div>
                                                                    </c:forEach>
                                                                </div>
                                                                <div class="pagination">
                                                                    <c:if test="${currentStudentPage > 1}">
                                                                        <a href="profile?studentPage=${currentStudentPage - 1}">« Previous</a>
                                                                    </c:if>
                                                                    <c:forEach begin="1" end="${totalStudentPages}" var="i">
                                                                        <a href="profile?studentPage=${i}" class="${i == currentStudentPage ? 'active' : ''}">${i}</a>
                                                                    </c:forEach>
                                                                    <c:if test="${currentStudentPage < totalStudentPages}">
                                                                        <a href="profile?studentPage=${currentStudentPage + 1}">Next »</a>
                                                                    </c:if>
                                                                </div>
                                                            </c:if>
                                                        </c:if>
                                                        <div class="col-lg-12">
                                                            <div class="main-button">
                                                                <c:choose>
                                                                    <c:when test="${role == 'Student'}"><a href="gradeListInterface">Load More</a></c:when>
                                                                    <c:otherwise><a href="#">Load More</a></c:otherwise>
                                                                </c:choose>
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
    </body>
</html>