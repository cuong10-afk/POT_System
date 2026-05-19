<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Danh sách bài kiểm tra</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background: #f4f6f9; color: #333; font-family: 'Roboto', sans-serif; }
        .content { margin-left: 250px; padding: 20px; min-height: 100vh; background: #ffffff; border-radius: 15px; box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1); }
        h1 { color: #2c3e50; text-align: center; margin-bottom: 20px; }
        .error { color: #e74c3c; text-align: center; margin-bottom: 15px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
        th { background-color: #2c3e50; color: white; }
        tr:hover { background-color: #f5f6fa; }
        .btn-back { background-color: #3498db; color: white; padding: 10px 20px; border: none; border-radius: 5px; text-decoration: none; }
        .btn-back:hover { background-color: #2980b9; }
        .btn-edit { background-color: #2ecc71; color: white; padding: 8px 15px; border: none; border-radius: 5px; text-decoration: none; margin-right: 5px; }
        .btn-edit:hover { background-color: #27ae60; }
        .btn-manage { background-color: #f39c12; color: white; padding: 8px 15px; border: none; border-radius: 5px; text-decoration: none; }
        .btn-manage:hover { background-color: #e67e22; }
        .controls { display: flex; justify-content: flex-end; margin-bottom: 20px; }
        .add-button { background-color: #2ecc71; color: white; padding: 10px 20px; border: none; border-radius: 5px; text-decoration: none; }
        .add-button:hover { background-color: #27ae60; }
    </style>
</head>
<body>
    <%@include file="sidebar.jsp" %>
    <div class="content">
        <h1>Danh sách bài kiểm tra</h1>
        <c:if test="${not empty error}">
            <p class="error">${error}</p>
        </c:if>

        <!-- Nút thêm bài kiểm tra mới -->
        <div class="controls">
            <a href="addTest?subjectId=${subjectId}" class="add-button">Thêm bài kiểm tra mới</a>
        </div>

        <!-- Bảng danh sách bài kiểm tra -->
        <table>
            <tr>
                <th>ID</th>
                <th>Tên bài kiểm tra</th>
                <th>ID bài học</th>
                <th>Thời gian (phút)</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
            </tr>
            <c:forEach var="test" items="${tests}">
                <tr>
                    <td>${test.testId}</td>
                    <td>${test.testName}</td>
                    <td>${test.lessonId}</td>
                    <td>${test.duration}</td>
                    <td>${test.status}</td>
                    <td>
                        <a href="editTest?testId=${test.testId}" class="btn-edit">Sửa</a>
                        <a href="manageTestQuestions?testId=${test.testId}&subjectId=${subjectId}" class="btn-manage">Quản Lý</a>
                    </td>
                </tr>
            </c:forEach>
        </table>

        <!-- Nút quay lại danh sách môn học -->
        <a href="subjectList" class="btn-back">Quay lại danh sách môn học</a>
    </div>
</body>
</html>