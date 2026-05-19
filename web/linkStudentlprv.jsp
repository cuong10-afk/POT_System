<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <title>Link Student Account</title>
        <style>
            body {
                font-family: 'Poppins', sans-serif;
                background-color: #f4f7fc;
                margin: 0;
                padding: 0;
            }
            .container1 {
                max-width: 800px;
                margin: 90px auto;
                padding: 0 15px;
            }
            .back-button {
                
                display: inline-block;
                margin-bottom: 10px;
                padding: 10px 20px;
                background: linear-gradient(135deg, #6b7280, #4b5563);
                color: white;
                border-radius: 25px;
                text-decoration: none;
                font-weight: 500;
                font-size: 14px;
                transition: all 0.3s ease;
            }
            .back-button:hover {
                background: linear-gradient(135deg, #4b5563, #374151);
                transform: scale(1.05);
            }
            .link-student-form {
                background-color: #ffffff;
                padding: 30px;
                border-radius: 15px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                margin-bottom: 30px;
            }
            .link-student-form h5 {
                color: #1e293b;
                font-size: 20px;
                font-weight: 600;
                margin-bottom: 20px;
                text-align: center;
            }
            .link-student-form p {
                color: #4a4a4a;
                font-size: 14px;
                text-align: center;
                margin-bottom: 20px;
            }
            .link-student-form .form-group {
                margin-bottom: 20px;
            }
            .link-student-form label {
                font-weight: 500;
                color: #1e293b;
                margin-bottom: 8px;
                display: block;
            }
            .link-student-form .form-control {
                border-radius: 10px;
                border: 1px solid #ec6090;
                padding: 12px;
                font-size: 14px;
                transition: all 0.3s ease;
                width: 100%;
                box-sizing: border-box;
            }
            .link-student-form .form-control:focus {
                border-color: #d5547e;
                box-shadow: 0 0 8px rgba(236, 96, 144, 0.3);
                outline: none;
            }
            .link-student-form .btn {
                background: linear-gradient(135deg, #ec6090, #e75485);
                color: white;
                border: none;
                padding: 12px 24px;
                border-radius: 25px;
                font-weight: 500;
                font-size: 14px;
                transition: all 0.3s ease;
                cursor: pointer;
                margin-right: 10px;
            }
            .link-student-form .btn:hover {
                background: linear-gradient(135deg, #e75485, #d94475);
                transform: scale(1.05);
            }
            .link-student-form .btn-cancel {
                background: linear-gradient(135deg, #6b7280, #4b5563);
            }
            .link-student-form .btn-cancel:hover {
                background: linear-gradient(135deg, #4b5563, #374151);
                transform: scale(1.05);
            }
            .link-student-form hr {
                margin: 20px 0;
                border: 0;
                border-top: 1px solid #e0e0e0;
            }
            .link-student-form .error {
                color: red;
                font-size: 12px;
                margin-top: 5px;
                display: none;
            }
            .linked-students-list {
                background-color: #ffffff;
                padding: 30px;
                border-radius: 15px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            }
            .linked-students-list h6 {
                color: #1e293b;
                font-size: 18px;
                font-weight: 600;
                margin-bottom: 15px;
            }
            .linked-student-item {
                background-color: #f8f9fa;
                padding: 15px;
                border-radius: 10px;
                margin-bottom: 15px;
                display: flex;
                justify-content: space-between;
                align-items: center;
                transition: all 0.3s ease;
            }
            .linked-student-item:hover {
                background-color: #e0e7ff;
                transform: translateY(-2px);
            }
            .linked-student-item p {
                margin: 0;
                font-size: 14px;
                color: #4a4a4a;
            }
            .linked-student-item p strong {
                color: #1e293b;
            }
            .no-linked-students {
                color: #6b7280;
                font-size: 14px;
                text-align: center;
                margin-top: 20px;
            }
            .notification-container {
                margin-bottom: 20px;
            }
            .error-message, .success-message {
                font-size: 13px;
                margin: 0;
                padding: 10px;
                border-radius: 5px;
            }
            .error-message {
                background: #ffe6e6;
                color: #d43f6f;
                border: 1px solid #d43f6f;
            }
            .success-message {
                background: #e6f4e6;
                color: #28a745;
                border: 1px solid #28a745;
            }
            .search-filter-form {
                display: flex;
                gap: 10px;
                margin-bottom: 20px;
            }
            .search-filter-form .form-control {
                flex-grow: 1;
            }
            .search-filter-form .btn {
                padding: 12px 20px;
            }
            .pagination {
                text-align: center;
                margin-top: 20px;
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
        <%@include file="navbar.jsp" %>
        <div class="container1">
            <a href="profile" class="back-button">Back to Profile</a>
            <div class="link-student-form">
                <h5>Link a Student Account</h5>
                <p>Enter the student's email to send a verification code or enter the verification code to link the account.</p>
                <div class="notification-container">
                    <!-- Messages will be inserted here via JavaScript -->
                </div>
                <form id="sendCodeForm">
                    <div class="form-group">
                        <label for="studentEmail">Student Email</label>
                        <input type="email" class="form-control" id="studentEmail" name="studentEmail" placeholder="Enter student email" required>
                        <div id="emailError" class="error">Please enter a valid email address.</div>
                    </div>
                    <button type="submit" class="btn">Send Verification Code</button>
             
                </form>
                <hr>
                <form id="verifyCodeForm">
                    <div class="form-group">
                        <label for="verificationCode">Verification Code</label>
                        <input type="text" class="form-control" id="verificationCode" name="verificationCode" placeholder="Enter 6-digit code" required>
                        <div id="codeError" class="error">Please enter a valid 6-digit code.</div>
                    </div>
                    <button type="submit" class="btn">Link Account</button>
               
                </form>
            </div>
            <div class="linked-students-list">
                <h6>Linked Students</h6>
                <form class="search-filter-form" action="ListLinkedStudentsServletlprv" method="get">
                    <input type="text" class="form-control" name="searchQuery" placeholder="Search by name or email" value="${param.searchQuery}">
                    <button type="submit" class="btn">Search</button>
                </form>
                <c:choose>
                    <c:when test="${empty linkedStudents}">
                        <p class="no-linked-students">No students linked yet.</p>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="student" items="${linkedStudents}">
                            <div class="linked-student-item">
                                <p><strong>${student.fullName}</strong> (${student.email})</p>
                                <p>Status: <span style="color: ${student.status == 'active' ? 'green' : 'red'};">${student.status}</span></p>
                            </div>
                        </c:forEach>
                        <div class="pagination">
                            <c:if test="${currentPage > 1}">
                                <a href="ListLinkedStudentsServletlprv?page=${currentPage - 1}&searchQuery=${param.searchQuery}">« Previous</a>
                            </c:if>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a href="ListLinkedStudentsServletlprv?page=${i}&searchQuery=${param.searchQuery}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                            </c:forEach>
                            <c:if test="${currentPage < totalPages}">
                                <a href="ListLinkedStudentsServletlprv?page=${currentPage + 1}&searchQuery=${param.searchQuery}">Next »</a>
                            </c:if>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
        <script>
            function displayMessage(message, type) {
                const notificationContainer = document.querySelector('.notification-container');
                const messageDiv = document.createElement('p');
                messageDiv.className = type === 'success' ? 'success-message' : 'error-message';
                messageDiv.innerText = message;
                notificationContainer.appendChild(messageDiv);
                setTimeout(() => {
                    messageDiv.remove();
                }, 5000);
            }

            document.getElementById('sendCodeForm').addEventListener('submit', function (event) {
                event.preventDefault();
                const emailInput = document.getElementById('studentEmail');
                const emailError = document.getElementById('emailError');
                const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

                if (!emailInput.value || !emailPattern.test(emailInput.value)) {
                    emailError.style.display = 'block';
                    return;
                } else {
                    emailError.style.display = 'none';
                }

                const xhr = new XMLHttpRequest();
                xhr.open('POST', 'LinkStudentServletlprv', true);
                xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
                xhr.onreadystatechange = function () {
                    if (xhr.readyState === 4 && xhr.status === 200) {
                        const response = JSON.parse(xhr.responseText);
                        displayMessage(response.message, response.type);
                    }
                };
                const data = 'action=sendCode&studentEmail=' + encodeURIComponent(emailInput.value);
                xhr.send(data);
            });

            document.getElementById('verifyCodeForm').addEventListener('submit', function (event) {
                event.preventDefault();
                const codeInput = document.getElementById('verificationCode');
                const codeError = document.getElementById('codeError');
                const codePattern = /^\d{6}$/;

                if (!codeInput.value || !codePattern.test(codeInput.value)) {
                    codeError.style.display = 'block';
                    return;
                } else {
                    codeError.style.display = 'none';
                }

                const xhr = new XMLHttpRequest();
                xhr.open('POST', 'LinkStudentServletlprv', true);
                xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
                xhr.onreadystatechange = function () {
                    if (xhr.readyState === 4 && xhr.status === 200) {
                        const response = JSON.parse(xhr.responseText);
                        displayMessage(response.message, response.type);
                        if (response.type === 'success') {
                            setTimeout(() => {
                                location.reload();
                            }, 2000);
                        }
                    }
                };
                const data = 'action=verifyCode&verificationCode=' + encodeURIComponent(codeInput.value);
                xhr.send(data);
            });
        </script>
    </body>
</html>