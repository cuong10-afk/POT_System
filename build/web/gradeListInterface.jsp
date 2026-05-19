<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Grade List - Cyborg</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="assets/css/owl.css">
        <link rel="stylesheet" href="assets/css/animate.css">
        <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
        <style>
            body {
                background-color: #fff0f5;
                color: #1e293b;
                font-family: 'Poppins', sans-serif;
            }

            .container2 {
                margin-top: 110px;
                margin-left: auto;
                margin-right: auto;
                width: 1200px;
                background-color: white;
                border-radius: 20px;
                height: auto;
                padding: 30px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            }

            .page-content2 {
                padding: 20px;
            }

            .grade-item {
                background-color: #f8fafc;
                padding: 20px;
                border-radius: 15px;
                margin-bottom: 20px;
                box-shadow: 0 4px 8px rgba(0, 0, 0, 0.08);
                transition: transform 0.3s ease, box-shadow 0.3s ease;
                display: flex;
                flex-direction: column;
                justify-content: space-between;
                min-height: 160px;
            }

            .grade-item:hover {
                transform: translateY(-3px);
                box-shadow: 0 6px 14px rgba(0, 0, 0, 0.12);
                background-color: #fef2f2;
            }

            .grade-item h5 {
                color: #1e293b;
                margin: 0;
                font-size: 18px;
                font-weight: 600;
                font-family: 'Poppins', sans-serif;
            }

            .grade-item p {
                color: #64748b;
                font-size: 14px;
                margin: 8px 0 0;
                font-family: 'Poppins', sans-serif;
            }

            .grade-item .button-group {
                display: flex;
                gap: 12px;
                margin-top: 15px;
            }

            .grade-item .view-subjects {
                background: linear-gradient(135deg, #f472b6, #ec4899);
                color: #ffffff;
                text-decoration: none;
                padding: 10px 20px;
                border-radius: 20px;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 14px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
            }

            .grade-item .view-subjects:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
            }

            .grade-item .buy-now {
                background: linear-gradient(135deg, #34d399, #10b981);
                border: none;
                color: #ffffff;
                padding: 10px 20px;
                border-radius: 20px;
                cursor: pointer;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 14px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
            }

            .grade-item .buy-now:hover {
                background: linear-gradient(135deg, #10b981, #059669);
                transform: scale(1.03);
            }

            .search-form {
                margin-bottom: 25px;
                display: flex;
                align-items: center;
                gap: 10px;
            }

            .search-form input[type="text"], .search-form select {
                background-color: #f8fafc;
                border: 1px solid #e2e8f0;
                color: #1e293b;
                padding: 10px 15px;
                border-radius: 20px;
                font-family: 'Poppins', sans-serif;
                font-size: 14px;
                flex: 1;
                min-width: 150px;
            }

            .search-form button {
                background: linear-gradient(135deg, #f472b6, #ec4899);
                border: none;
                color: #ffffff;
                padding: 10px 20px;
                border-radius: 20px;
                cursor: pointer;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 14px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
            }

            .search-form button:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
            }

            .pagination {
                text-align: center;
                margin-top: 25px;
                display: flex;
                justify-content: center;
                gap: 8px;
            }

            .pagination a {
                color: #f472b6;
                text-decoration: none;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 14px;
                padding: 8px 16px;
                border-radius: 20px;
                transition: all 0.3s ease;
                border: 1px solid #f472b6;
            }

            .pagination a.active, .pagination a:hover {
                color: #ffffff;
                background: linear-gradient(135deg, #f472b6, #ec4899);
                border-color: transparent;
            }

            .modal {
                display: none;
                position: fixed;
                z-index: 1000;
                left: 0;
                top: 0;
                width: 100%;
                height: 100%;
                background-color: rgba(0, 0, 0, 0.5);
                align-items: center;
                justify-content: center;
                animation: fadeIn 0.3s ease-in-out;
            }

            @keyframes fadeIn {
                from {
                    opacity: 0;
                }
                to {
                    opacity: 1;
                }
            }

            .modal-content {
                background-color: #ffffff;
                border-radius: 20px;
                padding: 25px;
                text-align: center;
                box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
                max-width: 400px;
                margin: 0 auto;
                transform: translateY(0);
                animation: slideIn 0.3s ease-in-out;
            }

            @keyframes slideIn {
                from {
                    transform: translateY(-30px);
                    opacity: 0;
                }
                to {
                    transform: translateY(0);
                    opacity: 1;
                }
            }

            .modal-content h4 {
                color: #1e293b;
                font-size: 20px;
                font-weight: 600;
                margin-bottom: 15px;
                font-family: 'Poppins', sans-serif;
            }

            .modal-content p {
                color: #64748b;
                font-size: 14px;
                margin-bottom: 20px;
                font-family: 'Poppins', sans-serif;
                line-height: 1.5;
            }

            .modal-content .login-btn {
                background: linear-gradient(135deg, #f472b6, #ec4899);
                color: #ffffff;
                padding: 10px 25px;
                border-radius: 20px;
                text-decoration: none;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 14px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
                display: inline-block;
            }

            .modal-content .login-btn:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: translateY(-1px);
                box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
            }

            .modal-content .close-btn {
                background: linear-gradient(135deg, #94a3b8, #6b7280);
                color: #ffffff;
                padding: 10px 25px;
                border-radius: 20px;
                border: none;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 14px;
                cursor: pointer;
                transition: all 0.3s ease;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
                margin-left: 10px;
            }

            .modal-content .close-btn:hover {
                background: linear-gradient(135deg, #6b7280, #4b5563);
                transform: translateY(-1px);
                box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
            }

            @media (max-width: 991px) {
                .container2 {
                    width: 90%;
                    margin-left: auto;
                    margin-right: auto;
                    padding: 20px;
                }

                .grade-item {
                    min-height: 140px;
                }

                .search-form {
                    flex-direction: column;
                    align-items: stretch;
                }

                .search-form input[type="text"], .search-form select {
                    margin-bottom: 10px;
                }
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
        <jsp:include page="navbar.jsp"/>
        <!-- ***** Header Area End ***** -->

        <div class="container2">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content2">
                        <!-- ***** Grade List Start ***** -->
                        <div class="most-popular2">
                            <div class="row">
                                <div class="col-lg-12">
                                    <div class="heading-section">
                                        <h4><em>All</em> Grades</h4>
                                    </div>
                                    <!-- Search Form -->
                                    <div class="search-form">
                                        <form action="gradeListInterface" method="get">
                                            <input type="text" name="searchName" value="${searchName}" placeholder="Search by grade name">
                                            <c:if test="${user != null && user.role == 'Content Manager'}">
                                                <select name="status">
                                                    <option value="" ${status == '' ? 'selected' : ''}>All Statuses</option>
                                                    <option value="Active" ${status == 'Active' ? 'selected' : ''}>Active</option>
                                                    <option value="Inactive" ${status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                                </select>
                                            </c:if>
                                            <button type="submit">Search</button>
                                        </form>
                                    </div>
                                    <!-- Grade List -->
                                    <c:if test="${not empty error}">
                                        <p style="color: #ef4444;">${error}</p>
                                    </c:if>
                                    <c:if test="${empty grades}">
                                        <p>No grades found.</p>
                                    </c:if>
                                    <c:if test="${not empty grades}">
                                        <div class="row">
                                            <c:forEach var="grade" items="${grades}">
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
                                                            <c:choose>
                                                                <c:when test="${user != null && user.role == 'Student' && fn:contains(accessibleGradeIdsStr, grade.gradeId)}">
                                                                    <a href="subjectListByGrade?gradeId=${grade.gradeId}" class="view-subjects">View Subjects</a>
                                                                </c:when>
                                                                <c:when test="${user != null && user.role == 'Content Manager'}">
                                                                    <a href="subjectListByGrade?gradeId=${grade.gradeId}" class="view-subjects">View Subjects</a>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <c:if test="${user.role != 'Student'}">
                                                                    <a href="subjectListByGrade?gradeId=${grade.gradeId}" class="view-subjects">View Subjects</a>
                                                                    </c:if>
                                                                    <button class="buy-now" onclick="handleBuyNow(${grade.gradeId}, '${user != null ? user.role : 'Guest'}')">Buy Now</button>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                        <!-- Pagination -->
                                        <div class="pagination">
                                            <c:if test="${currentPage > 1}">
                                                <a href="gradeListInterface?page=${currentPage - 1}&searchName=${searchName}&status=${status}">« Previous</a>
                                            </c:if>
                                            <c:forEach begin="1" end="${totalPages}" var="i">
                                                <a href="gradeListInterface?page=${i}&searchName=${searchName}&status=${status}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                                            </c:forEach>
                                            <c:if test="${currentPage < totalPages}">
                                                <a href="gradeListInterface?page=${currentPage + 1}&searchName=${searchName}&status=${status}">Next »</a>
                                            </c:if>
                                        </div>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                        <!-- ***** Grade List End ***** -->
                    </div>
                </div>
            </div>
        </div>

        <!-- Login Modal -->
        <div id="loginModal" class="modal">
            <div class="modal-content">
                <h4>Login Required</h4>
                <p>Please log in or sign up to proceed with your purchase. Unlock access to all grades and subjects!</p>
                <div>
                    <a href="loginuserv.jsp" class="login-btn">Log In / Sign Up</a>
                    <button class="close-btn" onclick="closeModal('loginModal')">Close</button>
                </div>
            </div>
        </div>

        <!-- Student Modal -->
        <div id="studentModal" class="modal">
            <div class="modal-content">
                <h4>Action Required</h4>
                <p>Hey there! To unlock this grade, please ask your parents to purchase a learning package for you.</p>
                <div>
                    <button class="close-btn" onclick="closeModal('studentModal')">Close</button>
                </div>
            </div>
        </div>

        <!-- Scripts -->
        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
        <script src="assets/js/isotope.min.js"></script>
        <script src="assets/js/owl.js"></script>
        <script src="assets/js/tabs.js"></script>
        <script src="assets/js/popup.js"></script>
        <script src="assets/js/custom.js"></script>
        <script>
                        function handleBuyNow(gradeId, role) {
                            if (role === 'Guest') {
                                document.getElementById('loginModal').style.display = 'flex';
                            } else if (role === 'Student') {
                                document.getElementById('studentModal').style.display = 'flex';
                            } else {
                                window.location.href = 'purchasePackage?gradeId=' + gradeId + '&packageId=1';
                            }
                        }

                        function closeModal(modalId) {
                            document.getElementById(modalId).style.display = 'none';
                        }

                        window.onclick = function (event) {
                            const loginModal = document.getElementById('loginModal');
                            const studentModal = document.getElementById('studentModal');
                            if (event.target == loginModal) {
                                loginModal.style.display = 'none';
                            }
                            if (event.target == studentModal) {
                                studentModal.style.display = 'none';
                            }
                        }
        </script>
    </body>
</html>
