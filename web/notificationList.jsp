<%-- 
    Document   : notificationList.jsp
    Created on : Jun 25, 2025, 8:30:13 AM
    Author     : bang
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Danh sách thông báo</title>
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
        .notification-card {
            background-color: #FDECEF;
            padding: 20px;
            border-radius: 15px;
            margin-bottom: 20px;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .notification-card.unread {
            background-color: #FFF3F5;
            font-weight: bold;
        }
        .notification-card p {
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
        .btn-mark-read {
            background-color: #4CAF50;
            color: white;
            border-radius: 20px;
            padding: 8px 15px;
            font-size: 12px;
            border: none;
            cursor: pointer;
        }
        .btn-mark-read:hover {
            background-color: #45A049;
        }
    </style>
</head>
<body>
    <%@include file="navbar.jsp" %>
    <div class="container">
        <div class="content-container">
            <h1>DANH SÁCH THÔNG BÁO</h1>
            <c:if test="${not empty error}">
                <div class="alert error">${error}</div>
            </c:if>
            <c:if test="${empty notifications}">
                <div class="alert">Không có thông báo nào.</div>
            </c:if>
            <c:if test="${not empty notifications}">
                <c:forEach var="notification" items="${notifications}">
                    <div class="notification-card ${notification.status == 'Unread' ? 'unread' : ''}">
                        <div>
                            <p><strong>Thông báo ID:</strong> ${notification.notificationId}</p>
                            <p><strong>Nội dung:</strong> ${notification.message}</p>
                            <p><strong>Ngày tạo:</strong> <fmt:formatDate value="${notification.createdDate}" pattern="dd/MM/yyyy HH:mm:ss"/></p>
                            <p><strong>Trạng thái:</strong> ${notification.status}</p>
                        </div>
                        <div>
                            <a href="viewReportedQuestion?reportId=${notification.reportId}" class="btn-pink">Xem chi tiết</a>
                            <c:if test="${notification.status == 'Unread'}">
                                <form action="markNotificationRead" method="post" style="display:inline;">
                                    <input type="hidden" name="reportId" value="${notification.reportId}"/>
                                    <button type="submit" class="btn-mark-read">Đánh dấu đã đọc</button>
                                </form>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
            </c:if>
        </div>
    </div>
</body>
</html>