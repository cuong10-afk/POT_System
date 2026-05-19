<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Transaction Details</title>
    <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body {
            background: #f4f6f9;
            color: #333;
            font-family: 'Roboto', sans-serif;
        }
        .content {
            margin: 20px auto;
            margin-top: 150px;
            padding: 20px;
            min-height: 55vh;
            background: #ffffff;
            border-radius: 15px;
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
            width: 80%;
            max-width: 80%;
        }
        h1 {
            color: #2c3e50;
            margin-bottom: 20px;
            text-align: center;
            font-size: 24px;
        }
        .transaction-detail {
            background-color: #FDECEF;
            border-radius: 15px;
            padding: 20px;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
        }
        .transaction-detail p {
            color: #4A4A4A;
            margin: 10px 0;
            font-size: 16px;
        }
        .btn-pink {
            background-color: #F06292;
            color: white;
            margin-top: 20px;
            border-radius: 20px;
            padding: 10px 20px;
            font-weight: bold;
            border: none;
            text-decoration: none;
            display: inline-block;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        .btn-pink:hover {
            background-color: #EC407A;
            transform: translateY(-2px);
        }
        .error {
            color: #e74c3c;
            text-align: center;
            margin-bottom: 15px;
        }
        @media (max-width: 768px) {
            .content {
                width: 95%;
            }
            .transaction-detail {
                padding: 15px;
            }
        }
    </style>
</head>
<body>
    <%@include file="navbar.jsp" %>
    <div class="content">
        <h1>Transaction Details</h1>
        <c:choose>
            <c:when test="${transaction != null}">
                <div class="transaction-detail">
                    <p><strong>Transaction ID:</strong> ${transaction.transactionId}</p>
                    <p><strong><a href="packageList" style="background: greenyellow; border-radius: 10px; padding: 3px 3px;">Package:</a></strong> ${transaction['package'].packageName}</p>
                    <p><strong>Amount:</strong> ${transaction.amount}$</p>
                    <p><strong>Date:</strong> <fmt:formatDate value="${transaction.transactionDate}" pattern="dd/MM/yyyy HH:mm:ss" /></p>
                    <p><strong>Status:</strong> ${transaction.status}</p>
                    <p><strong>Mentee Count:</strong> ${transaction.menteeCount}</p>
                    <c:if test="${transaction.studentPackageId != 0}">
                        <p><strong>Student Package ID:</strong> ${transaction.studentPackageId}</p>
                    </c:if>
                </div>
            </c:when>
            <c:otherwise>
                <p class="error">Transaction not found.</p>
            </c:otherwise>
        </c:choose>
        <div style="text-align: center; margin-top: 20px;">
            <a href="transactionHistory" class="btn-pink">Back to History</a>
        </div>
    </div>
</body>
</html>