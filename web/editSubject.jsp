<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Sửa môn học</title>
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
                font-family: 'Roboto', sans-serif;
            }
            body {
                background: linear-gradient(to right, #f4f4f4, #e0e7ff);
                display: flex;
                min-height: 100vh;
            }
            .content {
                margin-left: 250px;
                padding: 30px;
                width: calc(100% - 250px);
                display: flex;
                flex-direction: column;
                align-items: center;
            }
            h1 {
                color: #2c3e50;
                font-size: 28px;
                font-weight: 700;
                margin-bottom: 20px;
                text-align: center;
                text-transform: uppercase;
                letter-spacing: 1px;
            }
            .error {
                color: #e74c3c;
                text-align: center;
                margin-bottom: 15px;
            }
            .form-container {
                background: linear-gradient(to bottom, #ffffff, #f1f4f8);
                padding: 25px;
                border-radius: 12px;
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
                width: 100%;
                max-width: 600px;
                margin: 0 auto;
            }
            .form-container label {
                font-weight: 500;
                color: #2c3e50;
                display: block;
                margin-bottom: 5px;
            }
            .form-container input[type="text"], .form-container select {
                width: 100%;
                padding: 10px;
                border: 1px solid #ccc;
                border-radius: 8px;
                font-size: 14px;
                background-color: #fff;
                transition: border-color 0.3s ease, box-shadow 0.3s ease;
                margin-bottom: 15px;
            }
            .form-container input[type="text"]:focus, .form-container select:focus {
                border-color: #3498db;
                box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
                outline: none;
            }
            .form-container select {
                appearance: none;
                background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' fill='%233498db' viewBox='0 0 16 16'%3E%3Cpath d='M7.247 11.14 2.451 5.658C1.885 5.013 2.345 4 3.204 4h9.592a1 1 0 0 1 .753 1.659l-4.796 5.48a1 1 0 0 1-1.506 0z'/%3E%3C/svg%3E");
                background-repeat: no-repeat;
                background-position: right 10px center;
                padding-right: 30px;
            }
            .form-container input[type="submit"] {
                padding: 10px 20px;
                background-color: #3498db;
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 500;
                cursor: pointer;
                transition: background-color 0.3s ease, transform 0.2s ease;
                margin-right: 10px;
            }
            .form-container input[type="submit"]:hover {
                background-color: #2980b9;
                transform: scale(1.05);
            }
            .form-container input[type="reset"] {
                padding: 10px 20px;
                background-color: #95a5a6;
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 500;
                cursor: pointer;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .form-container input[type="reset"]:hover {
                background-color: #7f8c8d;
                transform: scale(1.05);
            }
            .button {
                padding: 10px 20px;
                background-color: #3498db;
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 500;
                cursor: pointer;
                transition: background-color 0.3s ease, transform 0.2s ease;
                text-decoration: none;
            }
            .button:hover {
                background-color: #2980b9;
                transform: scale(1.05);
            }
            @media (max-width: 768px) {
                .content {
                    margin-left: 0;
                    width: 100%;
                    padding: 15px;
                }
                .form-container {
                    width: 100%;
                }
            }
        </style>
    </head>
    <body>
        <%@include file="sidebar.jsp" %>
        <div class="content">
            <h1>Sửa môn học</h1>
            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>
            <div class="form-container">
                <form action="editSubject" method="post" id="editSubjectForm">
                    <input type="hidden" name="subjectId" value="${subject.subjectId}">
                    <label>Tên môn học:</label>
                    <input type="text" name="subjectName" value="${subject.subjectName}" required>
                    <label>Lớp:</label>
                    <select name="gradeId" required>
                        <c:forEach var="grade" items="${grades}">
                            <option value="${grade.gradeId}" ${grade.gradeId == subject.gradeId ? 'selected' : ''}>${grade.gradeName}</option>
                        </c:forEach>
                    </select>
                    <label>Ảnh:</label>
                    <input type="text" name="image" value="${subject.image}">
                    <label>Trạng thái:</label>
                    <select name="status" required>
                        <option value="Active" ${subject.status == 'Active' ? 'selected' : ''}>Active</option>
                        <option value="Inactive" ${subject.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                    </select>
                    <input type="submit" value="Lưu">
                    <input type="reset" value="Reset" onclick="resetForm()">
                </form>
            </div>
            <div style="text-align: center; margin-top: 15px;">
                <a href="subjectList" class="button">Quay lại</a>
            </div>
        </div>
        <script>
            const originalData = {
                subjectName: "${subject.subjectName}",
                gradeId: "${subject.gradeId}",
                status: "${subject.status}",
                image: "${subject.image}"
            };

            function resetForm() {
                const form = document.getElementById("editSubjectForm");
                form.elements["subjectName"].value = originalData.subjectName;
                form.elements["gradeId"].value = originalData.gradeId;
                form.elements["status"].value = originalData.status;
                form.elements["image"].value = originalData.image;
            }

            document.addEventListener("DOMContentLoaded", function () {
                const sidebar = document.querySelector(".sidebar");
                sidebar.classList.add("active");

                const menuItems = document.querySelectorAll(".menu-item");
                menuItems.forEach(item => {
                    item.addEventListener("click", function (e) {
                        const submenu = this.querySelector(".submenu");
                        if (submenu) {
                            e.preventDefault();
                            submenu.style.display = submenu.style.display === "block" ? "none" : "block";
                        }
                    });
                });
            });
        </script>
    </body>
</html>