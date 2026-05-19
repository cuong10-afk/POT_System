<%-- 
    Document   : viewReportedQuestion
    Created on : Jun 14, 2025, 11:20:08 AM
    Author     : bang
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chi tiết câu hỏi được báo cáo</title>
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
        .report-card, .question-card {
            background-color: #FDECEF;
            padding: 20px;
            border-radius: 15px;
            margin-bottom: 20px;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
        }
        .report-card p, .question-card p {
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
    </style>
</head>
<body>
    <%@include file="navbar.jsp" %>
    <div class="container">
        <div class="content-container">
            <h1>CHI TIẾT CÂU HỎI ĐƯỢC BÁO CÁO</h1>
            <c:if test="${not empty error}">
                <div class="alert error">${error}</div>
            </c:if>
            <c:if test="${empty error}">
                <div class="report-card">
                    <h3>Thông tin báo cáo</h3>
                    <p>ID báo cáo: ${report.reportId}</p>
                    <p>Người báo cáo (ID): ${report.userId}</p>
                    <p>Nội dung báo cáo: ${report.reportContent}</p>
                    <p>Ngày báo cáo: ${report.reportDate}</p>
                    <p>Trạng thái: ${report.status}</p>
                </div>
                <div class="question-card">
                    <h3>Thông tin câu hỏi</h3>
                    <p>ID câu hỏi: ${question.questionId}</p>
                    <p>Nội dung câu hỏi: ${question.questionContent}</p>
                    <p>Đáp án: ${question.answer}</p>
                    <p>Đáp án đúng: ${question.correctAnswer}</p>
                </div>
            </c:if>
            <a href="notificationList" class="btn-pink">Quay lại danh sách thông báo</a>
        </div>
    </div>
</body>
</html>