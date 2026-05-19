<%-- 
    Document   : addTest
    Created on : May 28, 2025, 7:57:55 PM
    Author     : bang
--%>

<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Add New Test</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background: #f4f6f9; color: #333; font-family: 'Roboto', sans-serif; }
        .content { margin-left: 250px; padding: 20px; min-height: 100vh; background: #ffffff; border-radius: 15px; box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1); }
        h1 { color: #2c3e50; text-align: center; margin-bottom: 20px; }
        .error { color: #e74c3c; text-align: center; margin-bottom: 15px; }
        .form-group { margin-bottom: 15px; }
        .form-group label { font-weight: bold; color: #34495e; }
        .form-group input, .form-group select { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 5px; }
        .form-group input:focus, .form-group select:focus { border-color: #3498db; outline: none; }
        .btn-submit { background-color: #2ecc71; color: white; padding: 10px 20px; border: none; border-radius: 5px; cursor: pointer; }
        .btn-submit:hover { background-color: #27ae60; }
        .btn-cancel { background-color: #e74c3c; color: white; padding: 10px 20px; border: none; border-radius: 5px; text-decoration: none; }
        .btn-cancel:hover { background-color: #c0392b; }
    </style>
</head>
<body>
    <%@include file="sidebar.jsp" %>
    <div class="content">
        <h1>Add New Test</h1>
        <c:if test="${not empty error}">
            <p class="error">${error}</p>
        </c:if>
        <form action="addTest" method="post">
            <div class="form-group">
                <label for="subjectId">Subject:</label>
                <select name="subjectId" id="subjectId" required>
                    <option value="">Select a subject</option>
                    <c:forEach var="subject" items="${subjects}">
                        <option value="${subject.subjectId}">${subject.subjectName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="testName">Test Name:</label>
                <input type="text" name="testName" id="testName" required>
            </div>
            <div class="form-group">
                <label for="lessonId">Lesson ID:</label>
                <input type="number" name="lessonId" id="lessonId" required>
            </div>
            <div class="form-group">
                <label for="duration">Duration (minutes):</label>
                <input type="number" name="duration" id="duration" required>
            </div>
            <div class="form-group">
                <label for="status">Status:</label>
                <select name="status" id="status" required>
                    <option value="active">Active</option>
                    <option value="inactive">Inactive</option>
                </select>
            </div>
            <button type="submit" class="btn-submit">Add Test</button>
            <a href="testList" class="btn-cancel">Cancel</a>
        </form>
    </div>
</body>
</html>