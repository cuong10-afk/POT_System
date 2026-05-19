<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Subject List - Cyborg</title>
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
                margin: 0;
                padding: 0;
            }

            .container2 {
                margin-top: 110px;
                margin-left: auto;
                margin-right: auto;
                width: 800px;
                background-color: white;
                border-radius: 20px;
                height: auto;
                padding: 20px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                overflow-y: auto;
            }

            .page-content2 {
                padding: 15px;
            }

            .subject-item {
                background-color: #f8fafc;
                padding: 12px;
                border-radius: 12px;
                margin-bottom: 12px;
                box-shadow: 0 3px 6px rgba(0, 0, 0, 0.08);
                transition: transform 0.3s ease, box-shadow 0.3s ease;
                display: flex;
                flex-direction: column;
                align-items: center;
                gap: 8px;
                min-height: 160px;
                text-align: center;
            }

            .subject-item:hover {
                transform: translateY(-2px);
                box-shadow: 0 5px 10px rgba(0, 0, 0, 0.1);
                background-color: #fef2f2;
            }

            .subject-item .content {
                display: flex;
                flex-direction: column;
                gap: 6px;
            }

            .subject-item h5 {
                color: #1e293b;
                margin: 0;
                font-size: 14px;
                font-weight: 600;
                font-family: 'Poppins', sans-serif;
            }

            .subject-item p {
                color: #64748b;
                font-size: 12px;
                margin: 0;
                font-family: 'Poppins', sans-serif;
                font-weight: 400;
            }

            .subject-item .image-container {
                width: 50px;
                height: 50px;
                display: flex;
                justify-content: center;
                align-items: center;
                margin: 6px 0;
                overflow: hidden;
                border-radius: 8px;
                background-color: #f8fafc;
                border: 1px solid #e2e8f0;
            }

            .subject-item img {
                width: 50px;
                height: 50px;
                object-fit: cover;
                border-radius: 8px;
                transition: transform 0.3s ease;
            }

            .subject-item img:hover {
                transform: scale(1.05);
            }

            .subject-item .placeholder-image {
                width: 50px;
                height: 50px;
                background-color: #f1f5f9;
                border-radius: 8px;
                display: flex;
                align-items: center;
                justify-content: center;
                color: #6b7280;
                font-size: 11px;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                border: 1px solid #e2e8f0;
            }

            .subject-item .button-group {
                display: flex;
                gap: 8px;
                margin-top: 8px;
            }

            .subject-item .buy-now, .subject-item .view-chapters, .subject-item .add-chapter,.view-tests {
                border: none;
                color: #ffffff;
                padding: 6px 14px;
                border-radius: 16px;
                cursor: pointer;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 12px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }

            .subject-item .view-tests {
                background: linear-gradient(135deg, #60a5fa, #3b82f6);
            }

            .subject-item .view-tests:hover {
                background: linear-gradient(135deg, #3b82f6, #2563eb);
                transform: scale(1.03);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            .subject-item .buy-now {
                background: linear-gradient(135deg, #34d399, #10b981);
            }

            .subject-item .buy-now:hover {
                background: linear-gradient(135deg, #10b981, #059669);
                transform: scale(1.03);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            .subject-item .view-chapters {
                background: linear-gradient(135deg, #f472b6, #ec4899);
            }

            .subject-item .view-chapters:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            .subject-item .add-chapter {
                background: linear-gradient(135deg, #3b82f6, #2563eb);
            }

            .subject-item .add-chapter:hover {
                background: linear-gradient(135deg, #2563eb, #1d4ed8);
                transform: scale(1.03);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            .search-form {
                margin-bottom: 15px;
                display: flex;
                gap: 6px;
                align-items: center;
                flex-wrap: wrap;
            }

            .search-form input[type="text"], .search-form select {
                background-color: #f8fafc;
                border: 1px solid #e2e8f0;
                color: #1e293b;
                padding: 6px 10px;
                border-radius: 16px;
                font-family: 'Poppins', sans-serif;
                font-size: 12px;
                flex: 1;
                min-width: 120px;
            }

            .search-form button {
                background: linear-gradient(135deg, #f472b6, #ec4899);
                border: none;
                color: #ffffff;
                padding: 6px 14px;
                border-radius: 16px;
                cursor: pointer;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 12px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }

            .search-form button:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            .back-link {
                display: inline-block;
                background: linear-gradient(135deg, #f472b6, #ec4899);
                color: #ffffff;
                padding: 6px 14px;
                border-radius: 16px;
                text-decoration: none;
                margin-bottom: 15px;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 12px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }

            .back-link:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            .pagination {
                text-align: center;
                margin-top: 15px;
                display: flex;
                justify-content: center;
                gap: 6px;
            }

            .pagination a {
                color: #f472b6;
                text-decoration: none;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 12px;
                padding: 5px 12px;
                border-radius: 16px;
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
                border-radius: 16px;
                padding: 15px;
                text-align: center;
                box-shadow: 0 5px 12px rgba(0, 0, 0, 0.2);
                max-width: 350px;
                margin: 0 auto;
                transform: translateY(0);
                animation: slideIn 0.3s ease-in-out;
            }

            @keyframes slideIn {
                from {
                    transform: translateY(-20px);
                    opacity: 0;
                }
                to {
                    transform: translateY(0);
                    opacity: 1;
                }
            }

            .modal-content h4 {
                color: #1e293b;
                font-size: 16px;
                font-weight: 600;
                margin-bottom: 10px;
                font-family: 'Poppins', sans-serif;
            }

            .modal-content p {
                color: #64748b;
                font-size: 12px;
                margin-bottom: 12px;
                font-family: 'Poppins', sans-serif;
                line-height: 1.4;
            }

            .modal-content .login-btn {
                background: linear-gradient(135deg, #f472b6, #ec4899);
                color: #ffffff;
                padding: 6px 16px;
                border-radius: 16px;
                text-decoration: none;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 12px;
                transition: all 0.3s ease;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
                display: inline-block;
            }

            .modal-content .login-btn:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: translateY(-1px);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            .modal-content .close-btn {
                background: linear-gradient(135deg, #94a3b8, #6b7280);
                color: #ffffff;
                padding: 6px 16px;
                border-radius: 16px;
                border: none;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 12px;
                cursor: pointer;
                transition: all 0.3s ease;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
                margin-left: 6px;
            }

            .modal-content .close-btn:hover {
                background: linear-gradient(135deg, #6b7280, #4b5563);
                transform: translateY(-1px);
                box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            }

            @media (max-width: 991px) {
                .container2 {
                    width: 90%;
                    margin-left: auto;
                    margin-right: auto;
                    padding: 15px;
                    height: auto;
                }

                .subject-item {
                    min-height: 140px;
                }

                .search-form {
                    flex-direction: column;
                    align-items: stretch;
                }

                .search-form input[type="text"], .search-form select {
                    margin-bottom: 6px;
                }
            }

            @media (max-width: 576px) {
                .subject-item .image-container {
                    width: 40px;
                    height: 40px;
                }

                .subject-item img, .subject-item .placeholder-image {
                    width: 40px;
                    height: 40px;
                }

                .subject-item h5 {
                    font-size: 13px;
                }

                .subject-item p {
                    font-size: 11px;
                }

                .modal-content {
                    max-width: 85%;
                    padding: 12px;
                }

                .modal-content h4 {
                    font-size: 14px;
                }

                .modal-content p {
                    font-size: 11px;
                }
            }

            .most-popular2 {
                margin-top: 0;
            }

            .heading-section h4 {
                font-size: 18px;
                margin-bottom: 10px;
            }

            .heading-section h4 em {
                font-style: italic;
                color: #f472b6;
            }
        </style>
    </head>
    <body>
        <!-- Preloader Start -->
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
        <!-- Preloader End -->

        <%@include file="navbar.jsp" %>
        <c:if test="${not empty user && (user.role == 'Content Manager' || user.role == 'Student')}">
            <jsp:include page="sidebarSubjectCont.jsp"/>
        </c:if>

        <div class="container2">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content2">
                        <!-- Subject List Start -->
                        <div class="most-popular2">
                            <div class="row">
                                <div class="col-lg-12">
                                    <a href="gradeListInterface" class="back-link">Back to Grades</a>
                                    <div class="heading-section">
                                        <h4><em>Subjects for</em> ${gradeName}</h4>
                                    </div>
                                    <!-- Search Form -->
                                    <div class="search-form">
                                        <form action="subjectListByGrade" method="get">
                                            <input type="hidden" name="gradeId" value="${param.gradeId}">
                                            <input type="text" name="searchName" value="${searchName}" placeholder="Search by name">
                                            <c:if test="${sessionScope.user.role == 'Content Manager'}">
                                                <select name="status">
                                                    <option value="" ${status == '' ? 'selected' : ''}>All Status</option>
                                                    <option value="Active" ${status == 'Active' ? 'selected' : ''}>Active</option>
                                                    <option value="Inactive" ${status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                                </select>
                                            </c:if>
                                            <button type="submit">Search</button>
                                        </form>
                                    </div>
                                    <c:if test="${not empty error}">
                                        <p style="color: #ef4444; font-size: 12px;">${error}</p>
                                    </c:if>
                                    <c:if test="${empty subjects}">
                                        <p style="font-size: 12px;">No subjects found for this grade.</p>
                                    </c:if>
                                    <c:if test="${not empty subjects}">
                                        <div class="row">
                                            <c:forEach var="subject" items="${subjects}">
                                                <div class="col-lg-4 col-sm-6">
                                                    <div class="subject-item">
                                                        <div class="image-container">
                                                            <c:choose>
                                                                <c:when test="${not empty subject.image}">
                                                                    <img src="${subject.image}" alt="${subject.subjectName}">
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <div class="placeholder-image">No Image</div>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                        <div class="content">
                                                            <h5>${subject.subjectName}</h5>
                                                            <c:if test="${sessionScope.user.role == 'Content Manager'}">
                                                                <p>Status: ${subject.status}</p>
                                                            </c:if>
                                                        </div>
                                                        <div class="button-group">
                                                            <c:choose>
                                                                <c:when test="${user != null && user.role == 'Content Manager'}">
                                                                    <a href="chapterListCont?subjectId=${subject.subjectId}&gradeId=${param.gradeId}" class="view-chapters">View Chapters</a>
                                                                    <a href="testListCont2?subjectId=${subject.subjectId}&gradeId=${param.gradeId}" class="view-tests">View Tests</a>
                                                                </c:when>

                                                                <c:when test="${user != null && user.role == 'Student'}">
                                                                    <a href="chapterListStd?subjectId=${subject.subjectId}&gradeId=${param.gradeId}" class="view-chapters">View Chapters</a>
<!--                                                                    <a href="testListStd2?subjectId=${subject.subjectId}&gradeId=${param.gradeId}&accessibleSubjectIdsStr=${accessibleSubjectIdsStr}" class="view-tests">View Tests</a>-->
                                                                    <c:if test="${subjectLessonCountMap[subject.subjectId] > 0}">
                                                                        <c:if test="${canViewTestsMap[subject.subjectId]}">
                                                                            <a href="testListStd2?subjectId=${subject.subjectId}&gradeId=${param.gradeId}&accessibleSubjectIdsStr=${accessibleSubjectIdsStr}" class="view-tests">View Tests</a>
                                                                        </c:if>
                                                                    </c:if>
                                                                </c:when>

                                                                <c:otherwise>
                                                                    <button class="buy-now" onclick="handleBuyNow(${user == null || user.role == 'Parent' ? 'true' : 'false'})">Buy Now</button>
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
                                                <a href="subjectListByGrade?page=${currentPage - 1}&searchName=${searchName}&status=${status}&gradeId=${param.gradeId}">« Previous</a>
                                            </c:if>
                                            <c:forEach begin="1" end="${totalPages}" var="i">
                                                <a href="subjectListByGrade?page=${i}&searchName=${searchName}&status=${status}&gradeId=${param.gradeId}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                                            </c:forEach>
                                            <c:if test="${currentPage < totalPages}">
                                                <a href="subjectListByGrade?page=${currentPage + 1}&searchName=${searchName}&status=${status}&gradeId=${param.gradeId}">Next »</a>
                                            </c:if>
                                        </div>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                        <!-- Subject List End -->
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
                    <button class="close-btn" onclick="closeModal()">Close</button>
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
                        function handleBuyNow(isNotLoggedIn) {
                            if (isNotLoggedIn) {
                                document.getElementById('loginModal').style.display = 'flex';
                            } else {
                                alert("Proceeding with purchase...");
                            }
                        }

                        function closeModal() {
                            document.getElementById('loginModal').style.display = 'none';
                        }

                        window.onclick = function (event) {
                            const modal = document.getElementById('loginModal');
                            if (event.target == modal) {
                                modal.style.display = 'none';
                            }
                        }
        </script>
    </body>
</html>