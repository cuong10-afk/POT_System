<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
    <head>
        <title>Danh sách môn học</title>
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
                font-family: 'Roboto', sans-serif;
            }
            body {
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
            .error {
                color: #e74c3c;
                text-align: center;
                margin-bottom: 15px;
                width: 100%;
                max-width: 1000px;
                background: #f8d7da;
                padding: 10px;
                border-radius: 8px;
            }
            .controls {
                display: flex;
                justify-content: center;
                align-items: center;
                gap: 10px;
                margin-bottom: 20px;
                flex-wrap: wrap;
                max-width: 1100px;
                width: 100%;
            }
            .filter-form {
                background: linear-gradient(to bottom, #ffffff, #f1f4f8);
                padding: 25px;
                border-radius: 12px;
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
                width: 100%;
                transition: transform 0.3s ease;
                display: flex;
                align-items: center;
                gap: 15px;
                flex-wrap: wrap;
            }
            .filter-form:hover {
                transform: translateY(-5px);
            }
            .filter-form form {
                display: flex;
                flex-wrap: wrap;
                align-items: center;
                gap: 15px;
                flex-grow: 1;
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
                text-decoration: none;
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
                border-right: 1px solid #ddd;
            }
            th:last-child, td:last-child {
                border-right: none;
            }
            th {
                background-color: #2c3e50;
                color: white;
            }
            tr:hover {
                background-color: #f5f6fa;
            }
            .warning {
                color: #e67e22;
                font-weight: bold;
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
            a.button.edit {
                background-color: #3498db;
            }
            a.button.delete {
                background-color: #e74c3c;
            }
            a.button:hover {
                background-color: #2980b9;
                transform: translateY(-2px);
            }
            a.button.edit:hover {
                background-color: #27ae60;
            }
            a.button.delete:hover {
                background-color: #c0392b;
            }
            .pagination {
                margin-top: 20px;
                display: flex;
                justify-content: center;
                gap: 10px;
                flex-wrap: wrap;
            }
            .pagination a {
                padding: 8px 12px;
                border: 1px solid #d1d5db;
                border-radius: 4px;
                text-decoration: none;
                color: #1f2937;
                font-weight: 500;
                background-color: #e5e7eb;
                transition: background-color 0.3s ease, transform 0.2s ease;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                min-width: 40px;
            }
            .pagination a:hover {
                background-color: #d1d5db;
                transform: scale(1.05);
            }
            .pagination a.active {
                background-color: #1e40af;
                color: #ffffff;
                border-color: #1e40af;
            }
            .pagination span.ellipsis {
                padding: 8px 12px;
                color: #6b7280;
                font-weight: 500;
            }
            @media (max-width: 768px) {
                .content {
                    margin-left: 0;
                    width: 100%;
                    padding: 15px;
                }
                .filter-form {
                    flex-direction: column;
                    align-items: stretch;
                }
                .filter-form form {
                    width: 100%;
                    text-align: center;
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
        </style>
    </head>
    <body>
        <%@include file="sidebar.jsp" %>
        <div class="content">
            <h1>Danh sách môn học</h1>
            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>

            <div class="controls">
                <div class="filter-form">
                    <form action="subjectList" method="get">
                        <label>Tìm theo tên:</label>
                        <input type="text" name="searchName" value="${searchName != null ? searchName : ''}">
                        <label>Id Lớp:</label>
                        <input type="text" name="gradeId" value="${gradeId != null ? gradeId : ''}">
                        <label>Trạng thái:</label>
                        <select name="status">
                            <option value="">Tất cả</option>
                            <option value="Active" ${status == 'Active' ? 'selected' : ''}>Active</option>
                            <option value="Inactive" ${status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                        </select>
                        <input type="submit" value="Lọc">
                        <a href="addSubject" class="add-button">Thêm môn học mới</a>
                    </form>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty subjects}">
                    <p class="text-center" style="color: #e74c3c; font-weight: 500;">Không tìm thấy môn học.</p>
                </c:when>
                <c:otherwise>
                    <table class="styled-table">
                        <tr>
                            <th>ID</th>
                            <th>Tên môn học</th>
                            <th>Id Lớp</th>
                            <th>Trạng thái</th>
                            <th>Ngày Inactive</th>
                            <th>Thông báo</th>
                            <th>Hành động</th>
                        </tr>
                        <c:forEach var="subject" items="${subjects}">
                            <tr>
                                <td>${subject.subjectId}</td>
                                <td>${subject.subjectName}</td>
                                <td>${subject.gradeId}</td>
                                <td>${subject.status}</td>
                                <td>${subject.inactiveDate}</td>
                                <td>
                                    <c:if test="${not empty deleteWarnings[subject.subjectId]}">
                                        <span class="warning">${deleteWarnings[subject.subjectId]}</span>
                                    </c:if>
                                </td>
                                <td>
                                    <a href="editSubject?subjectId=${subject.subjectId}" class="button edit">Sửa</a>
                                    <c:if test="${subject.status == 'Inactive' && empty subject.deletedDate}">
                                        <a href="deleteSubject?subjectId=${subject.subjectId}" class="button delete" onclick="return confirm('Bạn có chắc chắn muốn xóa môn học này?')">Xóa</a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </c:otherwise>
            </c:choose>

            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <!-- First Page -->
                    <c:if test="${currentPage > 1}">
                        <a href="subjectList?page=1&searchName=${searchName != null ? searchName : ''}&gradeId=${gradeId != null ? gradeId : ''}&status=${status != null ? status : ''}">« Đầu</a>
                    </c:if>

                    <!-- Previous Page -->
                    <c:if test="${currentPage > 1}">
                        <a href="subjectList?page=${currentPage - 1}&searchName=${searchName != null ? searchName : ''}&gradeId=${gradeId != null ? gradeId : ''}&status=${status != null ? status : ''}">« Trước</a>
                    </c:if>

                    <!-- Page Numbers with Dynamic Range -->
                    <c:set var="startPage" value="${currentPage - 2 > 0 ? currentPage - 2 : 1}"/>
                    <c:set var="endPage" value="${currentPage + 2 < totalPages ? currentPage + 2 : totalPages}"/>
                    <c:if test="${startPage > 1}">
                        <span class="ellipsis">...</span>
                    </c:if>
                    <c:forEach var="i" begin="${startPage}" end="${endPage}">
                        <a href="subjectList?page=${i}&searchName=${searchName != null ? searchName : ''}&gradeId=${gradeId != null ? gradeId : ''}&status=${status != null ? status : ''}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                    </c:forEach>
                    <c:if test="${endPage < totalPages}">
                        <span class="ellipsis">...</span>
                    </c:if>

                    <!-- Next Page -->
                    <c:if test="${currentPage < totalPages}">
                        <a href="subjectList?page=${currentPage + 1}&searchName=${searchName != null ? searchName : ''}&gradeId=${gradeId != null ? gradeId : ''}&status=${status != null ? status : ''}">Tiếp »</a>
                    </c:if>

                    <!-- Last Page -->
                    <c:if test="${currentPage < totalPages}">
                        <a href="subjectList?page=${totalPages}&searchName=${searchName != null ? searchName : ''}&gradeId=${gradeId != null ? gradeId : ''}&status=${status != null ? status : ''}">Cuối »</a>
                    </c:if>
                </div>
            </c:if>
        </div>
    </body>
</html>