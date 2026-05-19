<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Chỉnh Sửa Giao Dịch</title>
        <style>
            form {
                width: 50%;
                margin: 20px auto;
                padding: 20px;
                border: 1px solid #ddd;
                border-radius: 10px;
                background-color: #fff;
                box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
            }
            label {
                display: block;
                margin: 10px 0 5px;
                font-weight: bold;
            }
            input, select {
                width: 100%;
                padding: 8px;
                margin-bottom: 10px;
                border: 1px solid #ddd;
                border-radius: 5px;
            }
            input[readonly] {
                background-color: #f4f4f4;
                cursor: not-allowed;
            }
            input[type="submit"], .back-button {
                width: auto;
                padding: 10px 20px;
                margin-right: 10px;
                border: none;
                border-radius: 5px;
                cursor: pointer;
            }
            input[type="submit"] {
                background-color: #3498db;
                color: #fff;
            }
            input[type="submit"]:hover {
                background-color: #2980b9;
            }
            .back-button {
                background-color: #e74c3c;
                color: #fff;
                text-decoration: none;
                display: inline-block;
            }
            .back-button:hover {
                background-color: #c0392b;
            }
        </style>

        <style>
            body {
                background-color: #004e5f;
                font-family: 'Segoe UI', sans-serif;
                color: #fff;
            }

            form {
                width: 50%;
                margin: 50px auto;
                padding: 30px;
                border-radius: 15px;
                background-color: #111827;
                box-shadow: 0 0 20px rgba(0, 0, 0, 0.3);
            }

            h2 {
                text-align: center;
                color: #00bcd4;
                margin-bottom: 25px;
            }

            label {
                display: block;
                margin: 12px 0 6px;
                font-weight: 600;
            }

            input, select {
                width: 100%;
                padding: 10px 12px;
                border: 1px solid #374151;
                border-radius: 8px;
                background-color: #1f2937;
                color: #fff;
                transition: border-color 0.3s ease;
            }

            input:focus, select:focus {
                border-color: #7e57c2;
                outline: none;
            }

            input[readonly] {
                background-color: #374151;
            }

            button {
                display: block;
                width: 100%;
                padding: 12px;
                margin-top: 20px;
                border: none;
                border-radius: 10px;
                background: linear-gradient(to right, #00bcd4, #7e57c2);
                color: white;
                font-weight: bold;
                cursor: pointer;
                transition: transform 0.2s ease;
            }

            button:hover {
                transform: scale(1.02);
            }

            a {
                display: block;
                margin-top: 20px;
                text-align: center;
                color: #00bcd4;
                text-decoration: none;
                font-size: 0.9em;
            }

            a:hover {
                text-decoration: underline;
            }
        </style>

    </head>
    <body>
        <%@ include file="sidebar.jsp" %>
        <div style="margin-left: 250px; padding: 20px;">
            <h2>Chỉnh Sửa Giao Dịch</h2>
            <form action="editTransaction" method="post">
                <input type="hidden" name="transactionId" value="${transaction.transactionId}">
                <label>ID Người Dùng:</label>
                <input type="number" name="userId" value="${transaction.userId}" readonly>
                <label>ID Gói:</label>
                <input type="number" name="packageId" value="${transaction.packageId}" readonly>
                <label>ID Gói Học Sinh:</label>
                <input type="number" name="studentPackageId" value="${transaction.studentPackageId != null ? transaction.studentPackageId : ''}" readonly>
                <label>Số Mentee:</label>
                <input type="number" name="menteeCount" value="${transaction.menteeCount}" readonly>
                <label>Số Tiền:</label>
                <input type="number" step="0.01" name="amount" value="${transaction.amount}" readonly>
                <label>Ngày Giao Dịch:</label>
                <input type="date" name="transactionDate" value="${transaction.transactionDate}" readonly>
                <label>Trạng Thái:</label>
                <select name="status" required>
                    <option value="Pending" ${transaction.status == 'Pending' ? 'selected' : ''}>Pending</option>
                    <option value="Completed" ${transaction.status == 'Completed' ? 'selected' : ''}>Completed</option>
                    <option value="Failed" ${transaction.status == 'Failed' ? 'selected' : ''}>Failed</option>
                </select>
                <input type="submit" value="Cập Nhật">
                <a href="transactionList" class="back-button">Quay Lại Danh Sách</a>
            </form>
        </div>
    </body>
</html>