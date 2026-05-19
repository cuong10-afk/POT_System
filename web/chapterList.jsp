<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
    <head>
        <title>Danh sách chương</title>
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
            .sidebar {
                width: 250px;
                height: 100vh;
                position: fixed;
                top: 0;
                left: 0;
                background: linear-gradient(to bottom, #2c3e50, #34495e);
                padding-top: 20px;
                color: white;
                transition: all 0.3s ease;
                border-top-right-radius: 25px;
                overflow-y: auto;
            }
            .sidebar.active {
                left: 0;
            }
            .sidebar h3 {
                text-align: center;
                margin-bottom: 20px;
                font-size: 20px;
                transition: transform 0.3s ease;
            }
            .sidebar h3:hover {
                transform: scale(1.1);
            }
            .sidebar a {
                display: flex;
                align-items: center;
                padding: 15px 20px;
                color: white;
                text-decoration: none;
                font-size: 16px;
                transition: all 0.3s ease;
                opacity: 0.9;
            }
            .sidebar a i {
                margin-right: 10px;
            }
            .sidebar a:hover {
                opacity: 1;
                background-color: #34495e;
                padding-left: 25px;
            }
            .sidebar a.active {
                background-color: #3498db;
                font-weight: bold;
                transform: scale(1.02);
            }
            .submenu {
                display: none;
                background-color: #3e5c76;
                padding-left: 30px;
            }
            .submenu a {
                padding: 10px 20px;
                font-size: 14px;
            }
            .menu-item {
                position: relative;
            }
            .menu-item:hover .submenu {
                display: block;
            }
            .content {
                margin-left: 250px;
                padding: 20px;
                min-height: 100vh;
                background: #ffffff;
                border-radius: 15px;
                box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
                transition: margin-left 0.3s ease;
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
            .controls {
                display: flex;
                justify-content: space-between;
                align-items: center;
                gap: 10px;
                margin-bottom: 20px;
                flex-wrap: wrap;
            }
            .filter-form {
                display: flex;
                gap: 10px;
                flex-grow: 1;
                background: #ecf0f1;
                padding: 10px;
                border-radius: 10px;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
            }
            .filter-form label {
                margin-right: 5px;
                font-weight: bold;
                color: #34495e;
            }
            .filter-form input[type="text"], .filter-form select {
                padding: 8px;
                border: 1px solid #ddd;
                border-radius: 5px;
                font-size: 14px;
                transition: border-color 0.3s ease;
            }
            .filter-form input[type="text"]:focus, .filter-form select:focus {
                border-color: #3498db;
                outline: none;
            }
            .filter-form input[type="submit"] {
                background-color: #3498db;
                color: white;
                padding: 8px 15px;
                border: none;
                border-radius: 5px;
                cursor: pointer;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .filter-form input[type="submit"]:hover {
                background-color: #2980b9;
                transform: translateY(-2px);
            }
            .add-button {
                background-color: #2ecc71;
                color: white;
                padding: 10px 20px;
                border: none;
                border-radius: 5px;
                text-decoration: none;
                display: inline-block;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .add-button:hover {
                background-color: #27ae60;
                transform: translateY(-2px);
            }
            table {
                width: 100%;
                border-collapse: collapse;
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
            td {
                background-color: #fff;
            }
            tr:hover {
                background-color: #f5f6fa;
            }
            .warning {
                color: #e67e22;
                font-weight: bold;
            }
            a.button {
                background-color: #3498db;
                color: white;
                padding: 8px 15px;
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
            .ec-pro-pagination {
                margin-top: 1rem;
            }
            .pagination {
                justify-content: center;
            }
            .page-item.active .page-link {
                background-color: #007bff;
                border-color: #007bff;
                color: white;
            }
            .page-link {
                color: #007bff;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .page-link:hover {
                background-color: #e9ecef;
                color: #0056b3;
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
            }
            @media (max-width: 768px) {
                .controls {
                    flex-direction: column;
                    align-items: stretch;
                }
                .filter-form {
                    flex-direction: column;
                    gap: 5px;
                }
                .add-button {
                    width: 100%;
                    text-align: center;
                }
            }
        </style>
    </head>
    <body>
        <%@include file="sidebar.jsp" %>
        <div class="content">
            <h1>Danh sách chương</h1>
            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>

            <div class="controls">
                <div class="filter-form">
                    <form action="chapterList" method="get">
                        <label>Tìm theo tên: </label>
                        <input type="text" name="searchName" value="${searchName}">
                        <label>Môn học: </label>
                        <select name="subjectId">
                            <option value="">Tất cả</option>
                            <c:forEach var="subject" items="${subjects}">
                                <option value="${subject.subjectId}" ${subject.subjectId == subjectId ? 'selected' : ''}>${subject.subjectName}</option>
                            </c:forEach>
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
                <a href="addChapter" class="add-button">Thêm chương mới</a>
            </div>

            <table>
                <tr>
                    <th>ID</th>
                    <th>Tên chương</th>
                    <th>Môn học</th>
                    <th>Trạng thái</th>
                    <th>Ngày Inactive</th>
                    <th>Thông báo</th>
                    <th>Hành động</th>
                </tr>
                <c:forEach var="chapter" items="${chapters}">
                    <tr>
                        <td>${chapter.chapterId}</td>
                        <td>${chapter.chapterName}</td>
                        <td>${chapter.subjectId}</td>
                        <td>${chapter.status}</td>
                        <td>${chapter.inactiveDate}</td>
                        <td>
                            <c:if test="${not empty deleteWarnings[chapter.chapterId]}">
                                <span class="warning">${deleteWarnings[chapter.chapterId]}</span>
                            </c:if>
                        </td>
                        <td>
                            <a href="editChapter?chapterId=${chapter.chapterId}" class="button" style="background-color: #2ecc71;">Sửa</a>
                            <c:if test="${chapter.status == 'Inactive' && empty chapter.deletedDate}">
                                <a href="deleteChapter?chapterId=${chapter.chapterId}" 
                                   class="button" style="background-color: #e74c3c;" 
                                   onclick="return confirm('Bạn có chắc chắn muốn xóa chương này?')">Xóa</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </table>

            <div class="ec-pro-pagination mt-3">
                <ul class="pagination justify-content-center">
                    <c:if test="${totalPages > 1}">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link" href="chapterList?page=${currentPage - 1}&searchName=${searchName}&subjectId=${subjectId}&status=${status}" tabindex="-1">Previous</a>
                        </li>
                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="chapterList?page=${i}&searchName=${searchName}&subjectId=${subjectId}&status=${status}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link" href="chapterList?page=${currentPage + 1}&searchName=${searchName}&subjectId=${subjectId}&status=${status}">Next</a>
                        </li>
                    </c:if>
                </ul>
            </div>
        </div>

        <script>
            document.addEventListener("DOMContentLoaded", function () {
                const sidebar = document.querySelector(".sidebar");
                sidebar.classList.add("active");

                const menuItems = document.querySelectorAll(".menu-item");
                menuItems.forEach(item => {
                    item.addEventListener("click", function (e) {
                        const submenu = this.querySelector(".submenu");
                        if (submenu) {
                            e.preventDefault();
                            submenu.style.display = submenu.style.display === "block" ? "none" : "block";
                        }
                    });
                });
            });
        </script>
    </body>
</html>