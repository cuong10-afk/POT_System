<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Danh Sách Người Dùng</title>
    <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Roboto', sans-serif;
            background: linear-gradient(to right, #f4f4f4, #e0e7ff);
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
            font-size: 28px;
            font-weight: 700;
            margin-bottom: 20px;
            text-align: center;
            text-transform: uppercase;
            letter-spacing: 1px;
        }
        .controls {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 10px;
            margin-bottom: 20px;
            flex-wrap: wrap;
            max-width: 1000px;
            width: 100%;
        }
        .filter-form {
            background: linear-gradient(to bottom, #ffffff, #f1f4f8);
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            width: 100%;
            transition: transform 0.3s ease;
        }
        .filter-form:hover {
            transform: translateY(-5px);
        }
        .filter-form form {
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            gap: 15px;
        }
        .filter-form label {
            font-weight: 500;
            color: #2c3e50;
            margin-right: 10px;
            line-height: 34px;
        }
        .filter-form input[type="text"], .filter-form select {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 8px;
            font-size: 14px;
            background-color: #fff;
            transition: border-color 0.3s ease, box-shadow 0.3s ease;
        }
        .filter-form input[type="text"]:focus, .filter-form select:focus {
            border-color: #3498db;
            box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
            outline: none;
        }
        .filter-form input[type="submit"] {
            padding: 10px 20px;
            background-color: #3498db;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        .filter-form input[type="submit"]:hover {
            background-color: #2c3e50;
            transform: scale(1.05);
        }
        .add-button {
            padding: 10px 20px;
            background-color: #2ecc71;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        .add-button:hover {
            background-color: #27ae60;
            transform: scale(1.05);
        }
        table {
            width: 100%;
            border-collapse: collapse;
            background: #fff;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            margin-top: 20px;
        }
        th, td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #ddd;
        }
        th {
            background-color: #2c3e50;
            color: white;
        }
        tr:hover {
            background-color: #f5f6fa;
        }
        a.button {
            padding: 8px 15px;
            background-color: #3498db;
            color: white;
            border: none;
            border-radius: 5px;
            text-decoration: none;
            display: inline-block;
            margin-right: 5px;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        a.button:hover {
            background-color: #2980b9;
            transform: translateY(-2px);
        }
        .pagination {
            margin-top: 20px;
            display: flex;
            justify-content: center;
            gap: 10px;
        }
        .pagination a {
            padding: 8px 12px;
            border: 1px solid #d1d5db;
            border-radius: 4px;
            text-decoration: none;
            color: #1f2937; /* Màu chữ xám đậm */
            font-weight: 500;
            background-color: #e5e7eb; /* Màu nền xám nhạt */
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        .pagination a:hover {
            background-color: #d1d5db; /* Xám đậm hơn khi hover */
            transform: scale(1.05);
        }
        .pagination a.active {
            background-color: #1e40af; /* Xanh dương đậm cho trang hiện tại */
            color: #ffffff; /* Chữ trắng */
            border-color: #1e40af;
        }
        .pagination span.ellipsis {
            padding: 8px 12px;
            color: #6b7280; /* Màu xám cho dấu ... */
            font-weight: 500;
        }
        @media (max-width: 768px) {
            .content {
                margin-left: 0;
                width: 100%;
                padding: 15px;
            }
            .controls {
                flex-direction: column;
                align-items: stretch;
            }
            .filter-form form {
                flex-direction: column;
                align-items: center;
            }
            .add-button {
                width: 100%;
                text-align: center;
            }
        }
        .styled-table {
            border-radius: 12px;
            overflow: hidden;
        }
        .styled-table th, .styled-table td {
            border-right: 1px solid #ddd;
        }
        .styled-table th:last-child, .styled-table td:last-child {
            border-right: none;
        }
    </style>
</head>
<body>
    <%@ include file="sidebar.jsp" %>
    <div class="content">
        <h1>Danh Sách Người Dùng</h1>
        <div class="controls">
            <div class="filter-form">
                <form action="userList" method="get">
                    <label>Tìm theo tên hoặc email: </label>
                    <input type="text" name="searchTerm" value="${searchTerm}">
                    <label>Vai trò: </label>
                    <select name="role">
                        <option value="">Tất cả</option>
                        <option value="Admin" ${role == 'Admin' ? 'selected' : ''}>Admin</option>
                        <option value="Content Manager" ${role == 'Content Manager' ? 'selected' : ''}>Content Manager</option>
                        <option value="Student" ${role == 'Student' ? 'selected' : ''}>Student</option>
                        <option value="Parent" ${role == 'Parent' ? 'selected' : ''}>Parent</option>
                        <option value="Content Approver" ${role == 'Content Approver' ? 'selected' : ''}>Content Approver</option>
                    </select>
                    <label>Trạng thái: </label>
                    <select name="status">
                        <option value="">Tất cả</option>
                        <option value="Active" ${status == 'Active' ? 'selected' : ''}>Active</option>
                        <option value="Inactive" ${status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                    </select>
                    <input type="submit" value="Lọc">
                </form>
            </div>
            <!-- <a href="addUser.jsp" class="add-button">Thêm người dùng mới</a> -->
        </div>
        <table class="styled-table">
            <tr>
                <th>ID</th>
                <th>Tên đăng nhập</th>
                <th>Email</th>
                <th>Vai trò</th>
                <th>Họ tên</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
            </tr>
            <c:forEach var="user" items="${users}">
                <tr>
                    <td>${user.userId}</td>
                    <td>${user.username}</td>
                    <td>${user.email}</td>
                    <td>${user.role}</td>
                    <td>${user.fullName}</td>
                    <td>${user.status}</td>
                    <td>
                        <a href="editUser?userId=${user.userId}" class="button">Sửa</a>
                        <c:if test="${user.status == 'Inactive'}">
                            <a href="deleteUser?userId=${user.userId}" class="button" onclick="return confirm('Bạn có chắc chắn muốn xóa người dùng này?')">Xóa</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </table>
        <div class="pagination">
            <!-- First Page -->
            <c:if test="${currentPage > 1}">
                <a href="userList?page=1&searchTerm=${searchTerm}&role=${role}&status=${status}">« Đầu</a>
            </c:if>

            <!-- Previous Page -->
            <c:if test="${currentPage > 1}">
                <a href="userList?page=${currentPage - 1}&searchTerm=${searchTerm}&role=${role}&status=${status}">« Trước</a>
            </c:if>

            <!-- Page Numbers with Dynamic Range -->
            <c:set var="startPage" value="${currentPage - 2 > 0 ? currentPage - 2 : 1}"/>
            <c:set var="endPage" value="${currentPage + 2 < totalPages ? currentPage + 2 : totalPages}"/>
            <c:if test="${startPage > 1}">
                <span class="ellipsis">...</span>
            </c:if>
            <c:forEach begin="${startPage}" end="${endPage}" var="i">
                <a href="userList?page=${i}&searchTerm=${searchTerm}&role=${role}&status=${status}" class="${currentPage == i ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${endPage < totalPages}">
                <span class="ellipsis">...</span>
            </c:if>

            <!-- Next Page -->
            <c:if test="${currentPage < totalPages}">
                <a href="userList?page=${currentPage + 1}&searchTerm=${searchTerm}&role=${role}&status=${status}">Tiếp »</a>
            </c:if>

            <!-- Last Page -->
            <c:if test="${currentPage < totalPages}">
                <a href="userList?page=${totalPages}&searchTerm=${searchTerm}&role=${role}&status=${status}">Cuối »</a>
            </c:if>
        </div>
    </div>
</body>
</html>