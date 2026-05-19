<%@ page language="java" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="sidebar.jsp" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản Lý Gói Học</title>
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
            margin-left: 17%;
            margin-top: 2%;
            padding: 10px;
            width: 80%;
            display: flex;
            flex-direction: column;
            align-items: center;
        }
        h2 {
            color: #2c3e50;
            font-size: 28px;
            font-weight: 700;
            margin-bottom: 20px;
            text-align: center;
            text-transform: uppercase;
            letter-spacing: 1px;
        }
        .search-form {
            background: linear-gradient(to bottom, #ffffff, #f1f4f8);
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            max-width: 1100px;
            width: 100%;
            margin: 20px 0;
            transition: transform 0.3s ease;
        }
        .search-form:hover {
            transform: translateY(-5px);
        }
        .search-form form {
            display: flex;
            flex-wrap: nowrap;
            align-items: center;
            gap: 15px;
        }
        .search-form label {
            font-weight: 500;
            color: #2c3e50;
            margin-right: 10px;
            line-height: 34px;
        }
        .search-form input, .search-form select {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 8px;
            font-size: 14px;
            background-color: #fff;
            transition: border-color 0.3s ease, box-shadow 0.3s ease;
            min-width: 120px;
        }
        .search-form input:focus, .search-form select:focus {
            border-color: #3498db;
            box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
            outline: none;
        }
        .search-form button {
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
        .search-form button:hover {
            background-color: #2c3e50;
            transform: scale(1.05);
        }
        .validation-error {
            color: #e74c3c;
            font-size: 12px;
            display: none;
            margin-top: 5px;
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
        .status-active {
            color: #2ecc71;
            font-weight: 500;
        }
        .status-inactive {
            color: #e74c3c;
            font-weight: 500;
        }
        .button {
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
        .button:hover {
            background-color: #2980b9;
            transform: translateY(-2px);
        }
        .button-add {
            background-color: #2ecc71;
        }
        .button-add:hover {
            background-color: #27ae60;
        }
        .button-center {
            text-align: center;
            margin-top: 20px;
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
            color: #1f2937;
            font-weight: 500;
            background-color: #e5e7eb;
            transition: background-color 0.3s ease, transform 0.2s ease;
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
        .alert-danger {
            background-color: #e74c3c;
            color: white;
            padding: 10px;
            border-radius: 4px;
            margin-bottom: 20px;
            text-align: center;
            font-weight: 500;
        }
        @media (max-width: 768px) {
            .content {
                margin-left: 0;
                width: 100%;
                padding: 15px;
            }
            .search-form form {
                flex-direction: column;
                align-items: center;
            }
            .search-form input, .search-form select, .search-form button {
                width: 100%;
                max-width: 300px;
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
    <script>
        function validateSearchForm() {
            const id = document.getElementById("searchId").value;
            const price = document.getElementById("searchPrice").value;
            const errorId = document.getElementById("idError");
            const errorPrice = document.getElementById("priceError");
            errorId.style.display = "none";
            errorPrice.style.display = "none";

            if (id && (isNaN(id) || id < 0)) {
                errorId.style.display = "block";
                return false;
            }
            if (price && (isNaN(price) || price < 0)) {
                errorPrice.style.display = "block";
                return false;
            }
            return true;
        }
    </script>
</head>
<body>
    <div class="content">
        <h2>Quản Lý Gói Học</h2>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger">${errorMessage}</div>
        </c:if>
        <div class="search-form">
            <form action="${pageContext.request.contextPath}/packageListAdmin" method="get" onsubmit="return validateSearchForm()">
                <label for="searchId">Tìm theo ID:</label>
                <input type="number" id="searchId" name="searchId" value="${searchId != null ? searchId : ''}" placeholder="Tìm theo ID" min="0">
                <span id="idError" class="validation-error">ID phải là số không âm.</span>
                <label for="searchPrice">Tìm theo giá:</label>
                <input type="number" id="searchPrice" name="searchPrice" value="${searchPrice != null ? searchPrice : ''}" placeholder="Tìm theo giá" min="0" step="0.01">
                <span id="priceError" class="validation-error">Giá phải là số không âm.</span>
                <label for="searchStatus">Trạng thái:</label>
                <select id="searchStatus" name="searchStatus">
                    <option value="">Tất cả trạng thái</option>
                    <option value="active" ${searchStatus == 'active' ? 'selected' : ''}>Active</option>
                    <option value="inactive" ${searchStatus == 'inactive' ? 'selected' : ''}>Inactive</option>
                </select>
                <button type="submit">Tìm kiếm</button>
            </form>
                        <div class="button-center">
            <a href="${pageContext.request.contextPath}/addPackage.jsp" class="button button-add">➕ Thêm gói học mới</a>
        </div>
        </div>
                
        <c:choose>
            <c:when test="${empty packages}">
                <p class="text-center" style="color: #e74c3c; font-weight: 500;">Không tìm thấy gói học.</p>
            </c:when>
            <c:otherwise>
                <table class="styled-table">
                    <tr>
                        <th>ID</th>
                        <th>Tên gói học</th>
                        <th>Giá</th>
                        <th>Thời hạn (Ngày)</th>
                        <th>Trạng thái</th>
                        <th>Hành động</th>
                    </tr>
                    <c:forEach var="pkg" items="${packages}">
                        <tr>
                            <td>${pkg.packageId}</td>
                            <td>${pkg.packageName}</td>
                            <td>${pkg.price}</td>
                            <td>${pkg.duration}</td>
                            <td class="${pkg.status == 'active' ? 'status-active' : 'status-inactive'}">${pkg.status}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/packageListAdmin?action=edit&id=${pkg.packageId}" class="button">✏️ Sửa</a>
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
                    <a href="${pageContext.request.contextPath}/packageListAdmin?page=1&searchId=${searchId != null ? searchId : ''}&searchPrice=${searchPrice != null ? searchPrice : ''}&searchStatus=${searchStatus != null ? searchStatus : ''}">« Đầu</a>
                </c:if>

                <!-- Previous Page -->
                <c:if test="${currentPage > 1}">
                    <a href="${pageContext.request.contextPath}/packageListAdmin?page=${currentPage - 1}&searchId=${searchId != null ? searchId : ''}&searchPrice=${searchPrice != null ? searchPrice : ''}&searchStatus=${searchStatus != null ? searchStatus : ''}">« Trước</a>
                </c:if>

                <!-- Page Numbers with Dynamic Range -->
                <c:set var="startPage" value="${currentPage - 2 > 0 ? currentPage - 2 : 1}"/>
                <c:set var="endPage" value="${currentPage + 2 < totalPages ? currentPage + 2 : totalPages}"/>
                <c:if test="${startPage > 1}">
                    <span class="ellipsis">...</span>
                </c:if>
                <c:forEach begin="${startPage}" end="${endPage}" var="i">
                    <a href="${pageContext.request.contextPath}/packageListAdmin?page=${i}&searchId=${searchId != null ? searchId : ''}&searchPrice=${searchPrice != null ? searchPrice : ''}&searchStatus=${searchStatus != null ? searchStatus : ''}" class="${currentPage == i ? 'active' : ''}">${i}</a>
                </c:forEach>
                <c:if test="${endPage < totalPages}">
                    <span class="ellipsis">...</span>
                </c:if>

                <!-- Next Page -->
                <c:if test="${currentPage < totalPages}">
                    <a href="${pageContext.request.contextPath}/packageListAdmin?page=${currentPage + 1}&searchId=${searchId != null ? searchId : ''}&searchPrice=${searchPrice != null ? searchPrice : ''}&searchStatus=${searchStatus != null ? searchStatus : ''}">Tiếp »</a>
                </c:if>

                <!-- Last Page -->
                <c:if test="${currentPage < totalPages}">
                    <a href="${pageContext.request.contextPath}/packageListAdmin?page=${totalPages}&searchId=${searchId != null ? searchId : ''}&searchPrice=${searchPrice != null ? searchPrice : ''}&searchStatus=${searchStatus != null ? searchStatus : ''}">Cuối »</a>
                </c:if>
            </div>
        </c:if>

    </div>
</body>
</html>