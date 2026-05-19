<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Wallet Transaction History</title>
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
                font-family: 'Roboto', sans-serif;
            }
            body {
                background: #f4f6f9;
                color: #333;
                line-height: 1.6;
                overflow-x: hidden;
            }
            .content {
                margin-left: 250px;
                padding: 20px;
                padding-top: 10px;
                min-height: 70vh;
                background: #ffffff;
                border-radius: 15px;
                box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
                transition: margin-left 0.3s ease;
                width: 80%;
                margin: 20px auto;
            }
            h1 {
                color: #2c3e50;
                margin-bottom: 20px;
                text-align: center;
                font-size: 24px;
            }
            .error {
                color: #e74c3c;
                text-align: center;
                margin-bottom: 15px;
            }
            .wallet-info {
                background-color: #FDECEF;
                border-radius: 15px;
                padding: 20px;
                text-align: center;
                width: 100%;
                max-width: 80%;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
                transition: transform 0.2s ease;
                margin: 0 auto 20px;
            }
            .wallet-info:hover {
                transform: translateY(-5px);
            }
            .wallet-info h4 {
                color: #000000;
                margin-top: 0;
                font-size: 18px;
            }
            .wallet-info p {
                color: #4A4A4A;
                margin: 5px 0;
                font-size: 14px;
            }
            .search-form {
                margin-bottom: 20px;
                text-align: center;
                margin-left: 25px;
            }
            .search-form input, .search-form select {
                background-color: #f1f5f9;
                border: 1px solid #cbd5e1;
                color: #1e293b;
                padding: 10px;
                border-radius: 25px;
                margin-right: 10px;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
                font-family: 'Roboto', sans-serif;
                font-size: 14px;
            }
            .search-form button {
                background-color: #F06292;
                border: none;
                color: #ffffff;
                padding: 10px 20px;
                border-radius: 20px;
                cursor: pointer;
                font-weight: bold;
                transition: background-color 0.3s ease, transform 0.2s ease;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }
            .search-form button:hover {
                background-color: #EC407A;
                transform: translateY(-2px);
            }
            .transaction-list {
                margin-bottom: 40px;
                display: grid;
                grid-template-columns: repeat(4, 1fr);
                gap: 20px;
                justify-items: center;
            }
            .transaction-card {
                background-color: #FDECEF;
                border-radius: 15px;
                padding: 20px;
                width: 100%;
                max-width: 300px;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
                transition: transform 0.2s ease;
            }
            .transaction-card:hover {
                transform: translateY(-5px);
            }
            .transaction-card p {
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
                display: inline-block;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .btn-pink:hover {
                background-color: #EC407A;
                transform: translateY(-2px);
            }
            .ec-pro-pagination {
                margin-top: 1rem;
            }
            .pagination {
                justify-content: center;
            }
            .page-item.active .page-link {
                background-color: #F06292;
                border-color: #F06292;
                color: white;
            }
            .page-link {
                color: #F06292;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .page-link:hover {
                background-color: #FDECEF;
                color: #EC407A;
            }
            .page-item.disabled .page-link {
                cursor: not-allowed;
                opacity: 0.65;
            }
            @keyframes fadeIn {
                from {
                    opacity: 0;
                }
                to {
                    opacity: 1;
                }
            }
            .content {
                animation: fadeIn 0.5s ease-in;
                margin-top: 120px;
                max-height: 100px;
                height: 100%;
            }
            @media (max-width: 1200px) {
                .transaction-list {
                    grid-template-columns: repeat(2, 1fr);
                }
            }
            @media (max-width: 768px) {
                .content {
                    margin-left: 0;
                    width: 100%;
                }
                .transaction-list {
                    grid-template-columns: 1fr;
                    align-items: center;
                }
                .transaction-card {
                    width: 100%;
                    max-width: 300px;
                }
                .search-form input, .search-form select, .search-form button {
                    display: block;
                    width: 100%;
                    margin-bottom: 10px;
                }
            }
        </style>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="content">
            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>
            <div class="wallet-info">
                <h4>Wallet Information</h4>
                <p>Balance: ${wallet.balance} VND</p>
                <p>Total Transactions: ${totalTransactions}</p>
            </div>
            <div class="search-form">
                <form action="transactionHistory" method="get" id="searchForm">
                    <input type="text" name="transactionId" id="transactionId" placeholder="Transaction ID" value="${param.transactionId}">
                    <input type="date" name="startDate" id="startDate" value="${param.startDate}">                  
                    <input type="date" name="endDate" id="endDate" value="${param.endDate}">
                    <select name="status" id="status">
                        <option value="">All Statuses</option>
                        <option value="Completed" ${param.status == 'Completed' ? 'selected' : ''}>Completed</option>
                        <option value="Pending" ${param.status == 'Pending' ? 'selected' : ''}>Pending</option>
                        <option value="Canceled" ${param.status == 'Canceled' ? 'selected' : ''}>Canceled</option>
                    </select>
                    <button type="submit">Search</button>
                </form>
            </div>

            <div class="transaction-list">
                <c:forEach var="transaction" items="${transactions}">
                    <div class="transaction-card">
                        <p>Transaction ID: ${transaction.transactionId}</p>
                        <p>Amount: ${transaction.amount} VND</p>
                        <p>Date: ${transaction.createdAt}</p>
                        <p>Type: ${transaction.transactionType}</p>
                        <p>Status: ${transaction.status}</p>
<!--                        <a href="transactionDetail?transactionId=${transaction.transactionId}" class="btn-pink">View Details</a>-->
                    </div>
                </c:forEach>
            </div>

            <div class="ec-pro-pagination mt-3">
                <div>
                    <ul class="pagination justify-content-center">
                        <c:if test="${totalPages > 1}">
                            <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                <a class="page-link" href="transactionHistory?page=${currentPage - 1}" tabindex="-1">Previous</a>
                            </li>
                            <c:forEach var="i" begin="1" end="${totalPages}">
                                <li class="page-item ${i == currentPage ? 'active' : ''}">
                                    <a class="page-link" href="transactionHistory?page=${i}">${i}</a>
                                </li>
                            </c:forEach>
                            <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                <a class="page-link" href="transactionHistory?page=${currentPage + 1}">Next</a>
                            </li>
                        </c:if>
                    </ul>
                </div>
                <div style="text-align: center; margin-top: 20px;">
                    <a href="profile" class="btn-pink">Back to Profile</a>
                </div>
            </div>
        </div>
    </body>
</html>