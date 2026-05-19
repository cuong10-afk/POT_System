<%@ page import="java.util.*" %>
<%@ page import="model.Question" %>
<%@ page import="dal.QuestionDAO" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>List Questions</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <style>
        body {
            font-family: 'Poppins', sans-serif;
            background-color: #ffe4e6; /* H?ng nh?t */
            color: #000000; /* Ch? ?en */
        }
        .container {
            margin-top: 30px;
            max-width: 1200px;
        }
        h2.page-title {
            font-size: 2.5rem;
            font-weight: 700;
            color: #ec6090; /* H?ng ??m */
            text-align: center;
            padding: 10px 0;
            text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
            padding-top: 100px;
            margin-bottom: 40px;
        }
        .table {
            background-color: #ffffff; /* N?n tr?ng */
            border-radius: 15px;
            box-shadow: 0 0 15px rgba(0, 0, 0, 0.5);
        }
        .table th {
            background-color: #ec6090; /* Ti?u ?? h?ng ??m */
            color: #ec6090;
            font-weight: 600;
        }
        .table td {
            vertical-align: middle;
        }
        tr:nth-child(even) {
            background-color: #e0e7ff; /* H?ng ch?n xanh nh?t */
        }
        tr:hover {
            background-color: #ffe4e6; /* Hover h?ng nh?t */
        }
        .pagination .page-link {
            color: #ec6090; /* Li?n k?t h?ng ??m */
            background-color: #ffffff; /* N?n tr?ng */
            border: 1px solid #ddd; /* Vi?n x?m nh?t */
        }
        .pagination .page-item.active .page-link {
            background-color: #ec6090; /* Active h?ng ??m */
            border-color: #ec6090;
            color: #ffffff;
        }
        .pagination .page-link:hover {
            background-color: #ec6090; /* Hover h?ng ??m */
            color: #ffffff;
        }
        .error-message {
            color: red; /* L?i ?? */
            margin-bottom: 20px;
            font-weight: 500;
            text-align: center;
        }
        .content-shift {
            margin-top: 40px;
        }
        .search-form {
            background-color: #ffffff; /* N?n tr?ng */
            padding: 15px;
            border-radius: 8px;
            box-shadow: 0 0 10px rgba(0, 0, 0, 0.5);
            margin-bottom: 20px;
        }
        .search-form .form-label {
            font-size: 0.9rem;
            margin-bottom: 5px;
        }
        .search-form .form-control,
        .search-form .form-select {
            border-radius: 8px;
            height: 35px;
            font-size: 0.9rem;
            padding: 5px 10px;
            border: 1px solid #ddd; /* Vi?n x?m nh?t */
            background-color: #ffffff; /* N?n tr?ng */
            color: #000000; /* Ch? ?en */
        }
        .search-form .form-control:focus,
        .search-form .form-select:focus {
            border-color: #ec6090; /* Focus h?ng ??m */
            box-shadow: 0 0 5px #ec6090;
        }
        .button-group {
            display: flex;
            gap: 10px;
            align-items: end;
            padding-top: 25px;
            margin-left: 20px;
        }
        .btn-search, .btn-clear {
            border-radius: 20px;
            font-size: 0.9rem;
            padding: 6px 12px;
            height: 35px;
        }
        .btn-search {
            background-color: #ec6090; /* N?t Search h?ng ??m */
            color: white;
        }
        .btn-search:hover {
            background-color: #ec6090; /* Hover h?ng ??m */
            opacity: 0.9; /* Hi?u ?ng hover nh? */
        }
        .btn-clear {
            background-color: #6c757d; /* N?t Clear x?m */
            color: white;
        }
        .btn-clear:hover {
            background-color: #5a6268; /* Hover x?m ??m */
        }
        
    </style>
</head>
<body>
<jsp:include page="navbar.jsp" />

<div class="container content-shift">
    <h2 class="page-title">Question Bank - List All Questions</h2>

    <c:if test="${not empty error}">
        <div class="error-message text-center">${fn:escapeXml(error)}</div>
    </c:if>

    <!-- Search Form -->
    <div class="search-form">
        <form action="ListQuestionsServlet" method="GET" class="row g-3">
            <div class="col-md-4">
                <label for="lessonId" class="form-label">Lesson ID</label>
                <input type="number" class="form-control" id="lessonId" name="lessonId"
                       value="${fn:escapeXml(param.lessonId)}" min="0" placeholder="Enter Lesson ID">
            </div>
            <div class="col-md-4">
                <label for="status" class="form-label">Status</label>
                <select class="form-control form-select" id="status" name="status">
                    <option value="" ${empty param.status ? 'selected' : ''}>All</option>
                    <option value="Active" ${param.status == 'Active' ? 'selected' : ''}>Active</option>
                    <option value="Inactive" ${param.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                    <option value="Deleted" ${param.status == 'Deleted' ? 'selected' : ''}>Deleted</option>
                </select>
            </div>
            <div class="col-md-4">
                <div class="button-group">
                    <button type="submit" class="btn btn-search">Search</button>
                    <a href="ListQuestionsServlet" class="btn btn-clear">Clear Search</a>
                </div>
            </div>
            <input type="hidden" name="page" value="1">
            <input type="hidden" name="pageSize" value="${param.pageSize != null ? fn:escapeXml(param.pageSize) : '10'}">
        </form>
    </div>

    <!-- Questions Table -->
    <table class="table table-hover">
        <thead>
        <tr>
            <th>ID</th>
            <th>Content</th>
            <th>Lesson ID</th>
            <th>Status</th>
            <th>AI Generated</th>
            <th>Answers</th>
            <th>Correct Answer</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="question" items="${questions}">
            <tr>
                <td>${question.questionId}</td>
                <td>${fn:escapeXml(question.questionContent)}</td>
                <td>${question.lessonId != 0 ? question.lessonId : 'N/A'}</td>
                <td>${question.status}</td>
                <td>${question.aiGenerated ? 'Yes' : 'No'}</td>
                <td>${fn:escapeXml(question.answer)}</td>
                <td>${fn:escapeXml(question.correctAnswer)}</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <!-- Pagination -->
    <nav aria-label="Page navigation" class="mt-4">
        <ul class="pagination justify-content-center">
            <c:if test="${currentPage > 1}">
                <li class="page-item">
                    <a class="page-link"
                       href="ListQuestionsServlet?page=${currentPage - 1}&pageSize=${pageSize}${not empty param.lessonId ? '&lessonId=' += fn:escapeXml(param.lessonId) : ''}${not empty param.status ? '&status=' += fn:escapeXml(param.status) : ''}">Previous</a>
                </li>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <li class="page-item ${i == currentPage ? 'active' : ''}">
                    <a class="page-link"
                       href="ListQuestionsServlet?page=${i}&pageSize=${pageSize}${not empty param.lessonId ? '&lessonId=' += fn:escapeXml(param.lessonId) : ''}${not empty param.status ? '&status=' += fn:escapeXml(param.status) : ''}">${i}</a>
                </li>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <li class="page-item">
                    <a class="page-link"
                       href="ListQuestionsServlet?page=${currentPage + 1}&pageSize=${pageSize}${not empty param.lessonId ? '&lessonId=' += fn:escapeXml(param.lessonId) : ''}${not empty param.status ? '&status=' += fn:escapeXml(param.status) : ''}">Next</a>
                </li>
            </c:if>
        </ul>
    </nav>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>