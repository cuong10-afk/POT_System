<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chi Tiết Bài Kiểm Tra</title>
    <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'Roboto', sans-serif;
        }
        body {
            background: linear-gradient(to right, #f0f2f5, #e6ecf5);
            display: flex;
            min-height: 100vh;
        }
        .content {
            margin-left: 250px;
            padding: 30px;
            width: calc(100% - 250px);
            display: flex;
            flex-direction: column;
            align-items: center;
        }
        h1 {
            color: #2c3e50;
            font-weight: 700;
            margin-bottom: 25px;
            font-size: 32px;
            text-transform: uppercase;
            letter-spacing: 1.5px;
        }
        .info-panel {
            margin-top: -20px;
            background: #ffffff;
            padding: 12px;
            border-radius: 15px;
            box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
            width: 60%;
            height:150px;
            max-width: 1000px;
            margin-bottom: 25px;
            border-left: 4px solid #3498db;
        }
        .info-panel p {
            margin: 12px 0;
            font-size: 16px;
            color: #34495e;
            line-height: 1.6;
        }
        .question-list {
            list-style-type: none;
            padding: 0;
            width: 100%;
            max-width: 1000px;
            max-height: 500px;
            overflow-y: auto;
            background: #ffffff;
            border-radius: 15px;
            box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
            margin-bottom: 25px;
        }
        .question-item {
            padding: 20px;
            border-bottom: 1px solid #ecf0f1;
            transition: background-color 0.3s ease;
        }
        .question-item:last-child {
            border-bottom: none;
        }
        .question-item:hover {
            background-color: #f8fafc;
        }
        .question-item p {
            margin: 8px 0;
            color: #2c3e50;
            font-size: 15px;
        }
        .question-item p strong {
            color: #2980b9;
            font-weight: 600;
        }
        .action-buttons {
            display: flex;
            justify-content: center;
            gap: 15px;
            flex-wrap: wrap;
        }
        button {
            padding: 14px 30px;
            background-color: #3498db;
            color: white;
            border: none;
            border-radius: 10px;
            font-size: 15px;
            font-weight: 500;
            cursor: pointer;
            transition: background-color 0.3s ease, transform 0.2s ease, box-shadow 0.2s ease;
        }
        button:hover {
            background-color: #2980b9;
            transform: translateY(-3px);
            box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
        }
        .back-button {
            padding: 14px 30px;
            color: white;
            border: none;
            border-radius: 10px;
            font-size: 15px;
            font-weight: 500;
            cursor: pointer;
            transition: background-color 0.3s ease, transform 0.2s ease, box-shadow 0.2s ease;
            background-color: #2ecc71;
        }
        .back-button:hover {
            background-color: #27ae60;
            box-shadow: 0 4px 12px rgba(46, 204, 113, 0.3);
        }
        .notification {
            padding: 15px;
            margin-bottom: 20px;
            border-radius: 10px;
            width: 100%;
            max-width: 1000px;
            text-align: center;
            font-size: 16px;
            color: white;
        }
        .success {
            background-color: #2ecc71;
        }
        .error {
            background-color: #e74c3c;
        }
        @media (max-width: 768px) {
            .content {
                margin-left: 0;
                width: 100%;
                padding: 15px;
            }
            .info-panel, .question-list, .notification {
                width: 100%;
            }
            .question-list {
                max-height: 350px;
            }
            .action-buttons {
                flex-direction: column;
                align-items: center;
            }
            button {
                width: 100%;
                margin: 5px 0;
            }
        }
    </style>
</head>
<body>
    <%@include file="sidebar.jsp" %>
    <div class="content">
        <h1>Chi Tiết Bài Kiểm Tra</h1>
        <c:if test="${not empty successMessage}">
            <div class="notification success">${successMessage}</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="notification error">${error}</div>
        </c:if>
        <div class="info-panel">
            <p><strong>Tên bài kiểm tra:</strong> ${test.testName}</p>
            <p><strong>Thời gian:</strong> ${test.duration} phút</p>
            <p><strong>Trạng thái:</strong> ${test.status}</p>
        </div>
        <h3 style="color: #2c3e50; font-weight: 700; margin-bottom: 25px">Danh Sách Câu Hỏi</h3>
        <ul class="question-list">
            <c:forEach var="question" items="${questions}" varStatus="loop">
                <li class="question-item">
                    <p><strong>Câu hỏi ${loop.count}:</strong> ${question.questionContent}</p>
                    <p><strong>Đáp án chọn:</strong> ${question.answer}</p>
                    <p><strong>Đáp án đúng:</strong> ${question.correctAnswer}</p>
                </li>
            </c:forEach>
        </ul>
        <div class="action-buttons">
            <c:if test="${test.status == 'Active'}">
                <form action="TestApproverServlet" method="post" style="display: inline;">
                    <input type="hidden" name="action" value="deactivate">
                    <input type="hidden" name="testId" value="${test.testId}">
                    <button type="submit">Hủy kích hoạt</button>
                </form>
            </c:if>
            <c:if test="${test.status == 'Inactive'}">
                <form action="TestApproverServlet" method="post" style="display: inline;">
                    <input type="hidden" name="action" value="activate">
                    <input type="hidden" name="testId" value="${test.testId}">
                    <button type="submit">Kích hoạt</button>
                </form>
            </c:if>
            <a href="TestApproverServlet?action=list" class="button back-button">Quay lại</a>
        </div>
    </div>
</body>
</html>