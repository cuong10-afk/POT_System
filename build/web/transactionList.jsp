<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Danh Sách Giao Dịch</title>
    <style>
        body {
            font-family: 'Segoe UI', Arial, sans-serif;
            background-color: #1a252f;
            color: #e0e0e0;
            margin: 0;
            padding: 0;
        }
        .container {
            max-width: 1400px;
            margin: 0 auto;
            padding: 20px;
        }
        h2 {
            text-align: center;
            color: #00bcd4;
            margin-bottom: 20px;
            font-size: 1.8rem;
            font-weight: 600;
        }
        .search-form {
            background-color: #2c3e50;
            padding: 15px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.5);
            margin-bottom: 20px;
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            justify-content: center;
            align-items: center;
        }
        .search-form label {
            font-weight: 500;
            color: #e0e0e0;
            margin-right: 5px;
        }
        .search-form input[type="date"],
        .search-form input[type="number"],
        .search-form select {
            padding: 8px;
            border: 1px solid #34495e;
            border-radius: 4px;
            background-color: #34495e;
            color: #e0e0e0;
            font-size: 0.9rem;
            width: 150px;
        }
        .search-form input:focus,
        .search-form select:focus {
            outline: none;
            border-color: #00bcd4;
        }
        .search-form button {
            padding: 8px 15px;
            background: linear-gradient(to right, #00bcd4, #008ba3);
            color: #fff;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-weight: 500;
            transition: background 0.3s ease;
        }
        .search-form button:hover {
            background: linear-gradient(to right, #008ba3, #00bcd4);
        }
        table {
            width: 100%;
            border-collapse: separate;
            border-spacing: 0;
            background-color: #2c3e50;
            border-radius: 8px;
            overflow: hidden;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.5);
        }
        th {
            background: linear-gradient(to right, #00bcd4, #008ba3);
            color: #fff;
            padding: 12px;
            text-align: left;
            font-weight: 600;
        }
        td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #34495e;
        }
        tr:last-child td {
            border-bottom: none;
        }
        tr:hover {
            background-color: #34495e;
            transition: background-color 0.3s ease;
        }
        td a {
            color: #e74c3c;
            text-decoration: none;
            font-weight: 500;
        }
        td a:hover {
            text-decoration: underline;
        }
        .status-completed {
            color: #2ecc71;
            font-weight: 500;
        }
        .status-failed {
            color: #e74c3c;
            font-weight: 500;
        }
        .pagination {
            margin-top: 20px;
            display: flex;
            justify-content: center;
            gap: 10px;
        }
        .pagination a {
            padding: 8px 12px;
            border: 1px solid #34495e;
            border-radius: 4px;
            text-decoration: none;
            color: #00bcd4;
            font-weight: 500;
            transition: background-color 0.3s ease;
        }
        .pagination a:hover {
            background-color: #34495e;
        }
        .pagination a.active {
            background-color: #00bcd4;
            color: #fff;
            border-color: #00bcd4;
        }
        .pagination a.disabled {
            color: #7f8c8d;
            cursor: not-allowed;
        }
        .success-message {
            background-color: #2ecc71;
            color: #fff;
            padding: 10px;
            border-radius: 4px;
            margin-bottom: 20px;
            text-align: center;
            font-weight: 500;
        }
        .no-results-message {
            background-color: #e74c3c;
            color: #fff;
            padding: 10px;
            border-radius: 4px;
            margin-bottom: 20px;
            text-align: center;
            font-weight: 500;
        }
    </style>
</head>
<body>
    <%@ include file="sidebar.jsp" %>
    <div style="margin-left: 250px; padding: 20px;">
        <div class="container">
            <h2>Danh Sách Giao Dịch</h2>
            <c:if test="${not empty successMessage}">
                <div class="success-message">${successMessage}</div>
            </c:if>
            <c:if test="${not empty noResultsMessage}">
                <div class="no-results-message">${noResultsMessage}</div>
            </c:if>
            <div class="search-form">
                <form action="transactionList" method="get">
                    <label>Ngày Giao Dịch:</label>
                    <input type="date" name="transactionDate" value="${transactionDate}">
                    <label>Số Tiền:</label>
                    <input type="number" name="amount" step="0.01" value="${amount}" placeholder="Nhập số tiền">
                    <label>Trạng Thái:</label>
                    <select name="status">
                        <option value="">Tất Cả</option>
                        <option value="Pending" ${status == 'Pending' ? 'selected' : ''}>Pending</option>
                        <option value="Completed" ${status == 'Completed' ? 'selected' : ''}>Completed</option>
                        <option value="Failed" ${status == 'Failed' ? 'selected' : ''}>Failed</option>
                    </select>
                    <label>ID Người Dùng:</label>
                    <input type="number" name="userId" value="${userId}" placeholder="Nhập ID người dùng">
                    
                    <button type="submit">Tìm Kiếm</button>
                </form>
            </div>
            <table>
                <tr>
                    <th>ID Giao Dịch</th>
                    <th>ID Người Dùng</th>
                    <th>ID Gói</th>
                    <th>ID Gói Học Sinh</th>
                    <th>Số Mentee</th>
                    <th>Số Tiền</th>
                    <th>Ngày Giao Dịch</th>
                    <th>Trạng Thái</th>
                    <th>Hành Động</th>
                </tr>
                <c:forEach var="transaction" items="${transactions}">
                    <tr>
                        <td>${transaction.transactionId}</td>
                        <td>${transaction.userId}</td>
                        <td>${transaction.packageId}</td>
                        <td>${transaction.studentPackageId != null ? transaction.studentPackageId : 'N/A'}</td>
                        <td>${transaction.menteeCount}</td>
                        <td>${transaction.amount}</td>
                        <td>${transaction.transactionDate}</td>
                        <td><span class="${transaction.status == 'Completed' ? 'status-completed' : transaction.status == 'Failed' ? 'status-failed' : ''}">${transaction.status}</span></td>
                        <td style="text-align: center;">
                            <a href="editTransaction?transactionId=${transaction.transactionId}">✏️ Edit</a>
                        </td>
                    </tr>
                </c:forEach>
            </table>
            <div class="pagination">
                <c:if test="${currentPage > 1}">
                    <a href="transactionList?page=${currentPage - 1}&transactionDate=${transactionDate}&amount=${amount}&status=${status}&userId=${userId}&packageId=${packageId}">« Trước</a>
                </c:if>
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <a href="transactionList?page=${i}&transactionDate=${transactionDate}&amount=${amount}&status=${status}&userId=${userId}&packageId=${packageId}" class="${currentPage == i ? 'active' : ''}">${i}</a>
                </c:forEach>
                <c:if test="${currentPage < totalPages}">
                    <a href="transactionList?page=${currentPage + 1}&transactionDate=${transactionDate}&amount=${amount}&status=${status}&userId=${userId}&packageId=${packageId}">Tiếp »</a>
                </c:if>
            </div>
        </div>
    </div>
</body>
</html>