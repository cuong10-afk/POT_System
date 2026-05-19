<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Danh Sách Câu Hỏi</title>
    <style>
        body {
            font-family: 'Roboto', sans-serif;
            margin-left: 250px;
            padding: 20px;
        }
        h2 {
            color: #2c3e50;
            text-align: center;
            margin-top: 20px;
            margin-bottom: 30px;
        }
        .search-form {
            margin-bottom: 20px;
            text-align: left;
        }
        .search-form input[type="number"] {
            padding: 8px;
            width: 200px;
            border: 1px solid #ddd;
            border-radius: 4px;
        }
        .search-form button {
            padding: 8px 16px;
            background-color: #3498db;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }
        .search-form button:hover {
            background-color: #2980b9;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
            table-layout: fixed;
        }
        th, td {
            border: 1px solid #ddd;
            padding: 10px;
            text-align: center;
            word-wrap: break-word;
            word-break: break-word;
        }
        th {
            background-color: #34495e;
            color: white;
        }
        td:nth-child(2), td:nth-child(3), td:nth-child(4) {
            text-align: left;
        }
        tr:nth-child(even) {
            background-color: #f2f2f2;
        }
        .lesson-reference {
            margin: 20px 0;
            padding: 10px;
            background-color: #f9f9f9;
            border: 1px solid #ddd;
            border-radius: 4px;
        }
        .lesson-reference h4 {
            margin-bottom: 10px;
            color: #007BFF;
            font-weight: bold;
        }
        .lesson-select-wrapper {
            position: relative;
            display: inline-block;
            width: 100%;
        }
        .lesson-select {
            width: 100%;
            padding: 12px 15px;
            font-size: 16px;
            border: 2px solid #007BFF;
            border-radius: 10px;
            background-color: #f9f9f9;
            color: #333;
            appearance: none;
            -webkit-appearance: none;
            -moz-appearance: none;
            cursor: pointer;
            transition: all 0.3s ease;
        }
        .lesson-select-wrapper::after {
            content: '▼';
            position: absolute;
            right: 15px;
            top: 50%;
            transform: translateY(-50%);
            pointer-events: none;
            color: #007BFF;
            font-size: 14px;
        }
        .lesson-select:focus {
            outline: none;
            border-color: #0056b3;
            box-shadow: 0 0 5px rgba(0, 123, 255, 0.5);
        }
        .action-buttons {
            display: flex;
            justify-content: center;
            align-items: center;
            gap: 50px;
        }
        .action-buttons a {
            text-decoration: none;
            color: #fff;
            background-color: #007BFF;
            padding: 6px 12px;
            border-radius: 6px;
            font-size: 14px;
            transition: background-color 0.3s ease;
            white-space: nowrap;
        }
        .action-buttons a:hover {
            background-color: #0056b3;
        }
        .action-buttons .delete-link {
            background-color: #dc3545;
        }
        .action-buttons .delete-link:hover {
            background-color: #a71d2a;
        }
        .answer-details, .correct-answer {
            font-size: 14px;
        }
        .correct-answer {
            color: #27ae60;
            font-weight: bold;
        }
        /* CSS cho phân trang */
        .pagination {
            text-align: center;
            margin-top: 20px;
        }
        .pagination a, .pagination span {
            text-decoration: none;
            padding: 8px 12px;
            margin: 0 5px;
            border-radius: 4px;
            display: inline-block;
        }
        .pagination a {
            background-color: #3498db;
            color: white;
        }
        .pagination a:hover {
            background-color: #2980b9;
        }
        .pagination span {
            background-color: #34495e;
            color: white;
        }
    </style>
</head>
<body>
    <jsp:include page="sidebar.jsp"/>

    <h2>Danh Sách Câu Hỏi</h2>

    <form class="search-form" action="QuestionListServlet" method="get">
        <input type="number" name="lessonId" placeholder="Nhập Lesson ID" min="1" value="${selectedLessonId}">
        <button type="submit">Tìm kiếm</button>
    </form>

    <div class="lesson-reference">
        <h4>Chọn Bài Học Tham Khảo</h4>
        <div class="lesson-select-wrapper">
            <select class="lesson-select" onchange="window.location.href = 'QuestionListServlet?lessonId=' + this.value">
                <option value="" ${selectedLessonId == 0 ? 'selected' : ''}>Tất cả bài học</option>
                <c:forEach var="lesson" items="${lessons}">
                    <option value="${lesson.lessonId}" ${lesson.lessonId == selectedLessonId ? 'selected' : ''}>
                        ${lesson.lessonId} - ${lesson.lessonName}
                    </option>
                </c:forEach>
            </select>
        </div>
    </div>

    <table>
        <thead>
            <tr>
                <th style="width: 5%;">ID</th>
                <th style="width: 25%;">Nội Dung Câu Hỏi</th>
                <th style="width: 20%;">Đáp Án</th>
                <th style="width: 15%;">Đáp Án Đúng</th>
                <th style="width: 10%;">Lesson ID</th>
                <th style="width: 10%;">Trạng Thái</th>
                <th style="width: 10%;">AI Generated</th>
                <th style="width: 20%;">Hành Động</th>
            </tr>
        </thead>
        <tbody>
            <c:if test="${empty questions}">
                <tr>
                    <td colspan="8">Không tìm thấy câu hỏi.</td>
                </tr>
            </c:if>
            <c:forEach var="question" items="${questions}">
                <tr>
                    <td>${question.questionId}</td>
                    <td>${question.questionContent}</td>
                    <td class="answer-details">${question.answer}</td>
                    <td class="correct-answer">${question.correctAnswer}</td>
                    <td>${question.lessonId}</td>
                    <td>${question.status}</td>
                    <td>${question.aiGenerated}</td>
                    <td class="action-buttons">
                        <a href="EditQuestionServlet?id=${question.questionId}" class="edit-link">Chỉnh sửa</a>
                        <a href="DeleteQuestionServlet?id=${question.questionId}" class="delete-link"
                           onclick="return confirm('Bạn có chắc muốn xóa câu hỏi này?')">Xóa Câu Hỏi</a>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <div class="pagination">
        <c:if test="${totalPages > 1}">
            <c:if test="${currentPage > 1}">
                <a href="QuestionListServlet?lessonId=${selectedLessonId}&page=${currentPage - 1}">Trang trước</a>
            </c:if>

            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:choose>
                    <c:when test="${i == currentPage}">
                        <span>${i}</span>
                    </c:when>
                    <c:otherwise>
                        <a href="QuestionListServlet?lessonId=${selectedLessonId}&page=${i}">${i}</a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>

            <c:if test="${currentPage < totalPages}">
                <a href="QuestionListServlet?lessonId=${selectedLessonId}&page=${currentPage + 1}">Trang sau</a>
            </c:if>
        </c:if>
    </div>
</body>
</html>