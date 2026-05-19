<%-- 
    Document   : practiceHistory
    Created on : Jun 11, 2025, 10:45:53 AM
    Author     : bang
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Lịch sử thực hành</title>
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
        <style>
            body {
                font-family: 'Roboto', sans-serif;
                background-color: #F9E4E8;
                padding: 20px;
            }
            .container {
                width: 80%;
                margin: 0 auto;
            }
            .content-container {
                margin-top: 150px;
                padding: 40px;
                background-color: #FFFFFF;
                border-radius: 20px;
                box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
            }
            h1 {
                font-size: 36px;
                color: #000000;
                text-align: center;
                margin-bottom: 30px;
            }
            .alert {
                text-align: center;
                margin-bottom: 20px;
            }
            .alert.error {
                color: red;
            }
            .attempt-card {
                background-color: #FDECEF;
                padding: 20px;
                border-radius: 15px;
                margin-bottom: 20px;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
                display: flex;
                justify-content: space-between;
                align-items: center;
            }
            .attempt-card p {
                color: #4A4A4A;
                margin: 5px 0;
                font-size: 14px;
            }
            .btn-pink {
                background-color: #F06292;
                color: white;
                border-radius: 20px;
                padding: 10px 20px;
                font-weight: bold;
                border: none;
                cursor: pointer;
                text-decoration: none;
            }
            .btn-pink:hover {
                background-color: #EC407A;
            }
            .btn-back {
                background-color: #6c757d;
                color: white;
                border-radius: 20px;
                padding: 10px 20px;
                font-weight: bold;
                border: none;
                cursor: pointer;
                margin-right: 10px;
            }
            .btn-back:hover {
                background-color: #5a6268;
            }
        </style>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="container">
            <div class="content-container">
                <h1>LỊCH SỬ THỰC HÀNH</h1>
                <c:if test="${not empty error}">
                    <div class="alert error">${error}</div>
                </c:if>
                <c:if test="${empty attempts}">
                    <div class="alert error">Không có phiên thực hành nào được tìm thấy.</div>
                </c:if>
                <c:if test="${not empty attempts}">
                    <div class="row">
                        <c:forEach var="attempt" items="${attempts}">
                            <div class="col-12">
                                <div class="attempt-card">
                                    <div>
                                        <p><strong>ID phiên:</strong> ${attempt.attemptId}</p>
                                        <p><strong>ID bài kiểm tra:</strong> ${attempt.testId}</p>
                                        <p><strong>Thời gian bắt đầu:</strong> ${attempt.startTime}</p>
                                        <p><strong>Tổng điểm:</strong> ${attempt.totalScore}</p>
                                    </div>
                                    <a href="practiceHistoryDetails?attemptId=${attempt.attemptId}" class="btn-pink">Xem chi tiết</a>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>
                <div class="d-flex justify-content-between mt-4">
                    <button onclick="history.back()" class="btn-back">Quay lại</button>
                </div>
            </div>
        </div>
    </body>
</html>