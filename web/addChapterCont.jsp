<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <title>Add Chapter</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <style>
        body {
            background-color: #fff0f5;
            font-family: 'Poppins', sans-serif;
            color: #1e293b;
        }
        .form-container {
            background-color: #ffffff;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            max-width: 600px;
            margin: 50px auto;
        }
        .form-container h2 {
            color: #1e293b;
            font-size: 24px;
            font-weight: 600;
            margin-bottom: 20px;
            text-align: center;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            color: #1e293b;
            font-weight: 500;
            margin-bottom: 8px;
            display: block;
        }
        .form-group input {
            width: 100%;
            padding: 10px;
            border: 1px solid #d1d5db;
            border-radius: 8px;
            font-size: 14px;
            font-family: 'Poppins', sans-serif;
        }
        .submit-btn {
            background: linear-gradient(135deg, #ec6090, #e75485);
            border: none;
            color: #ffffff;
            padding: 12px 25px;
            border-radius: 20px;
            cursor: pointer;
            font-family: 'Poppins', sans-serif;
            font-weight: 500;
            font-size: 14px;
            transition: all 0.3s ease;
            width: 100%;
        }
        .submit-btn:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.05);
        }
        .back-link {
            display: inline-block;
            background: linear-gradient(135deg, #94a3b8, #6b7280);
            color: #ffffff;
            padding: 10px 20px;
            border-radius: 20px;
            text-decoration: none;
            margin-bottom: 20px;
            font-family: 'Poppins', sans-serif;
            font-weight: 500;
            font-size: 14px;
        }
        .error-message {
            color: #d43f6f;
            font-size: 14px;
            text-align: center;
            margin-bottom: 20px;
        }
        .success-message {
            color: #10b981;
            font-size: 14px;
            text-align: center;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>
    <!-- ***** Header Area Start ***** -->
    <%@include file="contentManagerNav.jsp" %>
    <!-- ***** Header Area End ***** -->

    <div class="container">
        <div class="row">
            <div class="col-lg-12">
                <div class="page-content">
                    <div class="form-container">
                        <a href="subjectListByGrade?gradeId=${gradeId}" class="back-link">Back to Subjects</a>
                        <h2>Add Chapter for ${subjectName}</h2>
                        <c:if test="${not empty error}">
                            <p class="error-message">${error}</p>
                        </c:if>
                        <c:if test="${not empty success}">
                            <p class="success-message">${success}</p>
                        </c:if>
                        <form action="addChapterCont" method="post">
                            <input type="hidden" name="subjectId" value="${subjectId}">
                            <input type="hidden" name="gradeId" value="${gradeId}">
                            <div class="form-group">
                                <label for="chapterName">Chapter Name</label>
                                <input type="text" id="chapterName" name="chapterName" required>
                            </div>
                            <button type="submit" class="submit-btn">Add Chapter</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>