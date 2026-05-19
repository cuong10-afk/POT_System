<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("reports") == null) {
        response.sendRedirect(request.getContextPath() + "/searchReports");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <title>View List Report - Cyborg</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <style>
            .report-table {
                width: 100%;
                border-collapse: collapse;
                margin: 20px 0;
            }
            .report-table th, .report-table td {
                border: 1px solid #ddd;
                padding: 10px;
                text-align: left;
            }
            .report-table th {
                background-color: #ec6090;
                color: white;
            }
            .report-table tr:nth-child(even) {
                background-color: #e0e7ff;
            }
            .report-table tr:hover {
                background-color: #ffe4e6;
            }
            .search-form {
                margin: 20px 0;
                display: flex;
                gap: 10px;
                flex-wrap: wrap;
            }
            .search-form input, .search-form select, .search-form button {
                padding: 10px;
                border-radius: 5px;
                border: 1px solid #ddd;
            }
            .search-form button {
                background-color: #ec6090;
                color: white;
                border: none;
                cursor: pointer;
            }
            .no-data, .error-message {
                color: red;
                text-align: center;
                margin: 20px 0;
            }
            .pagination {
                margin: 20px 0;
                display: flex;
                justify-content: center;
                gap: 10px;
            }

            .page-link {
                padding: 8px 12px;
                text-decoration: none;
                color: #ec6090 !important;
                border: 1px solid #ec6090 !important;
                border-radius: 5px;
                background-color: #fff !important;
                transition: background-color 0.3s, color 0.3s;
            }

            .page-link:hover {
                background-color: #ffe4ec !important;
                color: #ec6090 !important;
            }

            .page-link.active {
                background-color: #ec6090 !important;
                color: white !important;
                border-color: #ec6090 !important;
            }

            .page-link:disabled,
            .page-link[disabled] {
                color: #ccc !important;
                cursor: not-allowed;
                background-color: #f5f5f5 !important;
                border-color: #ddd !important;
            }

            .pagination a {
                padding: 8px 12px;
                text-decoration: none;
                color: #ec6090;
                border: 1px solid #ddd;
                border-radius: 5px;
            }
            .pagination a.active {
                background-color: #ec6090;
                color: white;
            }
            .pagination a.disabled {
                color: #ccc;
                cursor: not-allowed;
            }
        </style>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="container">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content">
                        <div class="heading-section">
                            <h4><em>Question Report</em> List</h4>
                        </div>
                        <form class="search-form" method="GET" action="${pageContext.request.contextPath}/searchReports">
                            <input type="number" name="userId" placeholder="Enter User ID" value="${param.userId}">
                            <input type="date" name="reportDate" value="${param.reportDate}">
                            <select name="status">
                                <option value="">All Status</option>
                                <option value="Pending" ${param.status == 'Pending' ? 'selected' : ''}>Pending</option>
                                <option value="Reviewed" ${param.status == 'Reviewed' ? 'selected' : ''}>Reviewed</option>
                                <option value="Resolved" ${param.status == 'Resolved' ? 'selected' : ''}>Resolved</option>
                            </select>
                            <button type="submit">Search</button>
                        </form>
                        <c:if test="${not empty error}">
                            <p class="error-message">${error}</p>
                        </c:if>
                        <c:if test="${empty reports}">
                            <p class="no-data">No data found matching your criteria.</p>
                        </c:if>
                        <c:if test="${not empty reports}">
                            <table class="report-table">
                                <thead>
                                    <tr>
                                        <th>Report ID</th>
                                        <th>Question ID</th>
                                        <th>User ID</th>
                                        <th>Report Content</th>
                                        <th>Report Date</th>
                                        <th>Status</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="report" items="${reports}">
                                        <tr>
                                            <td>${report.reportId}</td>
                                            <td>${report.questionId}</td>
                                            <td>${report.userId}</td>
                                            <td>${report.reportContent}</td>
                                            <td>${report.reportDate}</td>
                                            <td>${report.status}</td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/reviewReport?reportId=${report.reportId}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}&page=${currentPage}" class="main-button">Review</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                            <div class="pagination">

                                <!-- Hiện nút Previous nếu currentPage > 1 -->
                                <c:if test="${currentPage > 1}">
                                    <a href="${pageContext.request.contextPath}/searchReports?page=${currentPage - 1}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">Previous</a>
                                </c:if>

                                <!-- Giao diện khi ở trang 1 -->
                                <c:if test="${currentPage == 1}">
                                    <a href="${pageContext.request.contextPath}/searchReports?page=1&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link active">1</a>

                                    <c:if test="${totalPages >= 2}">
                                        <a href="${pageContext.request.contextPath}/searchReports?page=2&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">2</a>
                                    </c:if>

                                    <c:if test="${totalPages > 2}">
                                        <span class="page-link">...</span>
                                        <a href="${pageContext.request.contextPath}/searchReports?page=${currentPage + 1}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">Next</a>
                                        <a href="${pageContext.request.contextPath}/searchReports?page=${totalPages}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">Last Page</a>
                                    </c:if>
                                </c:if>

                                <!-- Giao diện khi ở giữa (currentPage > 1 and currentPage < totalPages) -->
                                <c:if test="${currentPage > 1 && currentPage < totalPages}">
                                    <c:if test="${currentPage > 2}">
                                        <span class="page-link">...</span>
                                    </c:if>

                                    <a href="${pageContext.request.contextPath}/searchReports?page=${currentPage}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link active">${currentPage}</a>

                                    <c:if test="${currentPage + 1 <= totalPages}">
                                        <a href="${pageContext.request.contextPath}/searchReports?page=${currentPage + 1}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">${currentPage + 1}</a>
                                    </c:if>

                                    <c:if test="${currentPage + 1 < totalPages}">
                                        <span class="page-link">...</span>
                                        <a href="${pageContext.request.contextPath}/searchReports?page=${currentPage + 1}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">Next</a>
                                        <a href="${pageContext.request.contextPath}/searchReports?page=${totalPages}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">Last Page</a>
                                    </c:if>
                                </c:if>

                                <!-- Giao diện khi ở trang cuối -->
                                <c:if test="${currentPage == totalPages && totalPages > 1}">
                                    <c:if test="${currentPage - 1 > 1}">
                                        <span class="page-link">...</span>
                                    </c:if>

                                    <a href="${pageContext.request.contextPath}/searchReports?page=${currentPage - 1}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link">${currentPage - 1}</a>

                                    <a href="${pageContext.request.contextPath}/searchReports?page=${currentPage}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="page-link active">${currentPage}</a>
                                </c:if>

                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
        <footer>
            <div class="container">
                <p>Copyright © 2023 Cyborg Gaming Company. All rights reserved.</p>
            </div>
        </footer>
        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
    </body>
</html>