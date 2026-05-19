<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Wallet Transaction List</title>
        <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
        <style>
            body {
                font-family: 'Roboto', sans-serif;
                background: linear-gradient(to right, #f4f4f4, #e0e7ff);
            }
            .status-pending {
                color: #f59e0b;
                font-weight: 500;
            }
            .status-completed {
                color: #10b981;
                font-weight: 500;
            }
            .status-canceled {
                color: #ef4444;
                font-weight: 500;
            }
            .action-button {
                padding: 6px 12px;
                margin-right: 5px;
                border-radius: 4px;
            }
            .approve-button {
                background-color: #10b981;
                color: white;
            }
            .approve-button:hover {
                background-color: #059669;
            }
            .cancel-button {
                background-color: #ef4444;
                color: white;
            }
            .cancel-button:hover {
                background-color: #dc2626;
            }
            .debug-info {
                background: linear-gradient(to bottom, #ffffff, #f1f4f8);
                padding: 10px;
                border: 1px solid #d1d5db;
                border-radius: 4px;
            }
            .no-results-message {
                color: #e74c3c;
                font-weight: 500;
            }
            .clear-button {
                background-color: #6b7280;
                color: white;
            }
            .clear-button:hover {
                background-color: #4b5563;
            }
            .error-message {
                color: #e74c3c;
                font-size: 0.75rem;
                margin-top: 2px;
            }
            #container1 {
                margin-top: 2%;
                margin-left: 17%;
                width: 80%;
                padding: 4px;
            }
            h2 {
                color: #2c3e50;
            }
            .bg-gray-100 {
                background: linear-gradient(to right, #f4f4f4, #e0e7ff);
            }
            .bg-white {
                background: linear-gradient(to bottom, #ffffff, #f1f4f8);
            }
            .bg-gray-200 {
                background-color: #2c3e50;
                color: white;
            }
            .text-gray-700 {
                color: #2c3e50;
            }
            .text-gray-500 {
                color: #6b7280;
            }
            .border-gray-300 {
                border-color: #ccc;
            }
            .bg-indigo-600 {
                background-color: #3498db;
            }
            .hover\:bg-indigo-700:hover {
                background-color: #2c3e50;
            }
            .bg-gray-500 {
                background-color: #6b7280;
            }
            .hover\:bg-gray-600:hover {
                background-color: #4b5563;
            }
            .hover\:bg-gray-300:hover {
                background-color: #e0e7ff;
            }
            .focus\:ring-indigo-500:focus {
                box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
            }
            .focus\:border-indigo-500:focus {
                border-color: #3498db;
            }
            .text-white {
                color: white;
            }
            [class*="bg-indigo-600"][class*="text-white"] {
                background-color: #3498db;
                color: white;
            }
            [class*="bg-indigo-600"][class*="text-white"].active {
                background-color: #3498db;
                color: white;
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
            /* CSS cho phân trang */
            .pagination-container {
                display: flex;
                justify-content: center;
                gap: 0.5rem;
                margin-top: 1rem;
            }
            .pagination-button {
                padding: 0.5rem 1rem;
                border-radius: 0.375rem;
                font-size: 0.875rem;
                font-weight: 500;
                background-color: #e5e7eb; /* Xám nhạt cho nút không hoạt động */
                color: #1f2937; /* Màu chữ tối */
                text-decoration: none;
                transition: background-color 0.2s ease;
            }
            .pagination-button:hover {
                background-color: #d1d5db; /* Xám đậm hơn khi hover */
            }
            .pagination-button.active {
                background-color: #1e40af; /* Xanh dương đậm cho trang hiện tại */
                color: #ffffff; /* Chữ trắng */
            }
            .pagination-ellipsis {
                padding: 0.5rem 1rem;
                color: #6b7280; /* Xám cho dấu ... */
            }
        </style>
        <script>
            function validateSearchForm() {
                const transactionId = document.getElementById('transactionId').value;
                const startDate = document.getElementById('startDate').value;
                const endDate = document.getElementById('endDate').value;
                const transactionIdError = document.getElementById('transactionIdError');
                const startDateError = document.getElementById('startDateError');
                const endDateError = document.getElementById('endDateError');

                // Reset error messages
                transactionIdError.innerHTML = '';
                startDateError.innerHTML = '';
                endDateError.innerHTML = '';

                let hasErrors = false;

                // Validate transactionId
                if (transactionId && (isNaN(transactionId) || parseInt(transactionId) < 0)) {
                    transactionIdError.innerHTML = '<p class="error-message">Transaction ID must be a non-negative number.</p>';
                    hasErrors = true;
                }

                // Validate startDate
                if (startDate && isNaN(Date.parse(startDate))) {
                    startDateError.innerHTML = '<p class="error-message">Start Date must be a valid date.</p>';
                    hasErrors = true;
                }

                // Validate endDate
                if (endDate && isNaN(Date.parse(endDate))) {
                    endDateError.innerHTML = '<p class="error-message">End Date must be a valid date.</p>';
                    hasErrors = true;
                }

                // Validate endDate >= startDate
                if (startDate && endDate && new Date(startDate) > new Date(endDate)) {
                    endDateError.innerHTML = '<p class="error-message">End Date must be on or after Start Date.</p>';
                    hasErrors = true;
                }

                return !hasErrors;
            }
        </script>
    </head>
    <body class="bg-gray-100 font-sans">
        <%@ include file="sidebar.jsp" %>
        <div class="container1 mx-auto p-6" id="container1">
            <h2 class="text-2xl font-bold mb-6 text-center">Wallet Transaction List</h2>

            <!-- Debug Information -->
            <div class="debug-info mb-6">          
                <c:if test="${not empty noResultsMessage}">
                    <p class="no-results-message" style="text-align: center">${noResultsMessage}</p>
                </c:if>
            </div>

            <!-- Search Form -->
            <form action="transactionList" method="get" class="mb-6 bg-white p-4 rounded-lg shadow-md" onsubmit="return validateSearchForm()">
                <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div>
                        <label class="block text-sm font-medium text-gray-700">Transaction ID</label>
                        <input type="number" id="transactionId" name="transactionId" value="${transactionId}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                        <div id="transactionIdError" class="error-message"></div>
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-gray-700">Start Date</label>
                        <input type="date" id="startDate" name="startDate" value="${startDate}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                        <div id="startDateError" class="error-message"></div>
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-gray-700">End Date</label>
                        <input type="date" id="endDate" name="endDate" value="${endDate}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                        <div id="endDateError" class="error-message"></div>
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-gray-700">Status</label>
                        <select name="status" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                            <option value="">All</option>
                            <option value="Pending" ${status == 'Pending' ? 'selected' : ''}>Pending</option>
                            <option value="Completed" ${status == 'Completed' ? 'selected' : ''}>Completed</option>
                            <option value="Canceled" ${status == 'Canceled' ? 'selected' : ''}>Canceled</option>
                        </select>
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-gray-700">Transaction Type</label>
                        <select name="transactionType" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                            <option value="">All</option>
                            <option value="TopUp" ${transactionType == 'TopUp' ? 'selected' : ''}>TopUp</option>
                            <option value="Purchase" ${transactionType == 'Purchase' ? 'selected' : ''}>Purchase</option>
                        </select>
                    </div>
                    <div class="flex items-end space-x-2">
                        <button type="submit" class="w-1/2 bg-indigo-600 text-white py-2 px-4 rounded-md hover:bg-indigo-700">Search</button>
                        <a href="transactionList" class="w-1/2 bg-gray-500 text-white py-2 px-4 rounded-md hover:bg-gray-600 text-center">Clear</a>
                    </div>
                </div>
            </form>

            <!-- Transaction Table -->
            <c:choose>
                <c:when test="${empty transactions}">
                    <p class="text-center text-gray-500">No transactions available.</p>
                </c:when>
                <c:otherwise>
                    <div class="overflow-x-auto">
                        <table class="min-w-full bg-white rounded-lg shadow-md styled-table">
                            <thead>
                                <tr class="bg-gray-200">
                                    <th class="py-3 px-4 text-left">Transaction ID</th>
                                    <th class="py-3 px-4 text-left">Wallet ID</th>
                                    <th class="py-3 px-4 text-left">Amount</th>
                                    <th class="py-3 px-4 text-left">Transaction Type</th>
                                    <th class="py-3 px-4 text-left">Transaction Date</th>
                                    <th class="py-3 px-4 text-left">Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="transaction" items="${transactions}">
                                    <tr>
                                        <td class="py-3 px-4">${transaction.transactionId}</td>
                                        <td class="py-3 px-4">${transaction.walletId}</td>
                                        <td class="py-3 px-4"><fmt:formatNumber value="${transaction.amount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                        <td class="py-3 px-4">${transaction.transactionType}</td>
                                        <td class="py-3 px-4"><fmt:formatDate value="${transaction.createdAt}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                                        <td class="py-3 px-4">
                                            <span class="${transaction.status == 'Pending' ? 'status-pending' : transaction.status == 'Completed' ? 'status-completed' : 'status-canceled'}">
                                                ${transaction.status}
                                            </span>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <!-- Pagination -->
                    <c:if test="${totalPages > 1}">
                        <div class="pagination-container">
                            <!-- First Page -->
                            <c:if test="${currentPage > 1}">
                                <a href="transactionList?page=1&transactionId=${transactionId}&startDate=${startDate}&endDate=${endDate}&status=${status}&transactionType=${transactionType}" 
                                   class="pagination-button">First</a>
                            </c:if>

                            <!-- Previous Page -->
                            <c:if test="${currentPage > 1}">
                                <a href="transactionList?page=${currentPage - 1}&transactionId=${transactionId}&startDate=${startDate}&endDate=${endDate}&status=${status}&transactionType=${transactionType}" 
                                   class="pagination-button">Previous</a>
                            </c:if>

                            <!-- Page Numbers with Dynamic Range -->
                            <c:set var="startPage" value="${currentPage - 2 > 0 ? currentPage - 2 : 1}"/>
                            <c:set var="endPage" value="${currentPage + 2 < totalPages ? currentPage + 2 : totalPages}"/>
                            <c:if test="${startPage > 1}">
                                <span class="pagination-ellipsis">...</span>
                            </c:if>
                            <c:forEach begin="${startPage}" end="${endPage}" var="i">
                                <a href="transactionList?page=${i}&transactionId=${transactionId}&startDate=${startDate}&endDate=${endDate}&status=${status}&transactionType=${transactionType}" 
                                   class="pagination-button ${currentPage == i ? 'active' : ''}">${i}</a>
                            </c:forEach>
                            <c:if test="${endPage < totalPages}">
                                <span class="pagination-ellipsis">...</span>
                            </c:if>

                            <!-- Next Page -->
                            <c:if test="${currentPage < totalPages}">
                                <a href="transactionList?page=${currentPage + 1}&transactionId=${transactionId}&startDate=${startDate}&endDate=${endDate}&status=${status}&transactionType=${transactionType}" 
                                   class="pagination-button">Next</a>
                            </c:if>

                            <!-- Last Page -->
                            <c:if test="${currentPage < totalPages}">
                                <a href="transactionList?page=${totalPages}&transactionId=${transactionId}&startDate=${startDate}&endDate=${endDate}&status=${status}&transactionType=${transactionType}" 
                                   class="pagination-button">Last</a>
                            </c:if>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>