<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Thêm chương</title>
        <style>
            <%@include file="assets/css/sidebar.css" %>
        </style>
    </head>
    <body>
        <%@include file="sidebar.jsp" %>
        <div class="content">
            <h1>Thêm chương</h1>
            <c:if test="${not empty error}"><p class="error">${error}</p></c:if>
            <form action="addChapter" method="post">
                <label>Tên chương:</label>
                <input type="text" name="chapterName" required><br>
                <label>Môn học:</label>
                <select name="subjectId" required>
                    <c:forEach var="subject" items="${subjects}">
                        <option value="${subject.subjectId}">${subject.subjectName}</option>
                    </c:forEach>
                </select><br>
                <input type="submit" value="Thêm">
            </form>
            <div style="text-align: center; margin-top: 15px;">
                <a href="chapterList" class="button">Quay lại</a>
            </div>
        </div>
        <script>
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