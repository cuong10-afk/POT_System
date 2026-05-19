<%-- 
    Document   : manageTestQuestions
    Created on : May 28, 2025, 8:00:45 PM
    Author     : bang
--%>

<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Manage Test Questions</title>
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
        .form-group { margin-bottom: 15px; }
        .form-group label { font-weight: bold; color: #34495e; }
        .form-group select { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 5px; }
        .btn-submit { background-color: #2ecc71; color: white; padding: 10px 20px; border: none; border-radius: 5px; cursor: pointer; }
        .btn-submit:hover { background-color: #27ae60; }
        .btn-delete { background-color: #e74c3c; color: white; padding: 8px 15px; border: none; border-radius: 5px; text-decoration: none; }
        .btn-delete:hover { background-color: #c0392b; }
        .btn-back { background-color: #3498db; color: white; padding: 10px 20px; border: none; border-radius: 5px; text-decoration: none; }
        .btn-back:hover { background-color: #2980b9; }
    </style>
</head>
<body>
    <%@include file="sidebar.jsp" %>
    <div class="content">
        <h1>Manage Questions for Test ID: ${testId}</h1>
        <c:if test="${not empty error}">
            <p class="error">${error}</p>
        </c:if>
        <div class="form-group">
            <form action="manageTestQuestions" method="post">
                <input type="hidden" name="testId" value="${testId}">
                <input type="hidden" name="action" value="add">
                <label for="questionId">Add Question:</label>
                <select name="questionId" id="questionId" required>
                    <option value="">Select a question</option>
                    <c:forEach var="question" items="${availableQuestions}">
                        <option value="${question.questionId}">${question.questionContent}</option>
                    </c:forEach>
                </select>
                <button type="submit" class="btn-submit">Add Question</button>
            </form>
        </div>
        <table>
            <tr>
                <th>Question ID</th>
                <th>Question Content</th>
                <th>Action</th>
            </tr>
            <c:forEach var="testQuestion" items="${testQuestions}">
                <tr>
                    <td>${testQuestion.questionId}</td>
                    <td>
                        <c:forEach var="question" items="${availableQuestions}">
                            <c:if test="${question.questionId == testQuestion.questionId}">
                                ${question.questionContent}
                            </c:if>
                        </c:forEach>
                    </td>
                    <td>
                        <form action="manageTestQuestions" method="post" style="display:inline;">
                            <input type="hidden" name="testId" value="${testId}">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="testQuestionId" value="${testQuestion.testQuestionId}">
                            <button type="submit" class="btn-delete" onclick="return confirm('Are you sure you want to delete this question from the test?')">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
        <a href="testList?subjectId=${subjectId}" class="btn-back">Back to Test List</a>
    </div>
</body>
</html>