<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Purchase Service Package</title>
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
        <style>
            body {
                font-family: 'Roboto', sans-serif;
                margin: 0;
                background-color: #F9E4E8;
                padding: 20px;
            }
            .container {
                width: 80%;
                margin: 0 auto;
            }
            .content-container {
                margin-top: 150px;
                padding: 40px;
                background-color: #FFFFFF;
                border-radius: 20px;
                box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
            }
            h1 {
                font-size: 36px;
                color: #000000;
                text-align: center;
            }
            .form-group {
                margin-bottom: 20px;
            }
            .form-group label {
                display: block;
                margin-bottom: 5px;
                font-weight: bold;
            }
            .form-group select, .form-group input {
                width: 100%;
                padding: 10px;
                border-radius: 20px;
                border: 1px solid #ccc;
                font-size: 16px;
            }
            .btn-pink {
                background-color: #F06292;
                color: white;
                border-radius: 20px;
                padding: 10px 20px;
                font-weight: bold;
                border: none;
                cursor: pointer;
            }
            .btn-pink:hover {
                background-color: #EC407A;
            }
            .alert {
                text-align: center;
                margin-bottom: 20px;
            }
            .alert.success {
                color: green;
                font-style: italic;
                font-weight: bolder;
            }
            .alert.error {
                color: red;
            }
            .package-info {
                background-color: #FDECEF;
                padding: 20px;
                border-radius: 15px;
                margin-bottom: 20px;
            }
            .package-info h3 {
                color: #000000;
                margin-top: 0;
            }
            .package-info p {
                color: #4A4A4A;
                margin: 5px 0;
            }
            .navbar {
                background-color: #fff;
                padding: 15px;
                border-radius: 10px;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
                margin-bottom: 20px;
            }
            .navbar a {
                color: #F06292;
                text-decoration: none;
                margin: 0 15px;
                font-weight: bold;
            }
            .navbar a:hover {
                color: #EC407A;
            }
        </style>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="container">
            <div class="content-container">
                <h1>PURCHASE SERVICE PACKAGE</h1>
                <c:choose>
                    <c:when test="${not empty successBuyPackage}">
                        <div class="alert successBuyPackage" style="color: green; font-style: initial;font-weight: bolder">${successBuyPackage}</div>
                    </c:when>
                    <c:otherwise>                       
                        <div class="alert error">${error}</div>
                    </c:otherwise>
                </c:choose>

                <div class="package-info">
                    <h3>${selectedPackage.packageName}</h3>
                    <p>Price: ${selectedPackage.price} $</p>
                    <p>Duration: ${selectedPackage.duration} months</p>
                    <p>Status: ${selectedPackage.status}</p>
                </div>
                <form action="purchasePackage" method="post">
                    <input type="hidden" name="packageId" value="${selectedPackage.packageId}">
                    <div class="form-group">
                        <label for="studentId">Select Student:</label>
                        <select id="studentId" name="studentId" required>
                            <c:forEach var="student" items="${students}">
                                <option value="${student.userId}" ${student.userId == selectedStudentId ? 'selected' : ''}>
                                    ${student.fullName}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="gradeId">Select Grade:</label>
                        <select id="gradeId" name="gradeId" required>
                            <c:forEach var="grade" items="${grades}">
                                <option value="${grade.gradeId}" ${grade.gradeId == selectedGradeId ? 'selected' : ''}>
                                    ${grade.gradeName}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit" class="btn-pink">PURCHASE PACKAGE</button>
                </form>
            </div>
        </div>
    </body>
</html>