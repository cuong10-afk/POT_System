<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Sửa chương</title>
        <style>
            <%@include file="assets/css/sidebar.css" %>
            select[name="status"] {
                appearance: none;
                background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' fill='%233498db' viewBox='0 0 16 16'%3E%3Cpath d='M7.247 11.14 2.451 5.658C1.885 5.013 2.345 4 3.204 4h9.592a1 1 0 0 1 .753 1.659l-4.796 5.48a1 1 0 0 1-1.506 0z'/%3E%3C/svg%3E");
                background-repeat: no-repeat;
                background-position: right 10px center;
                padding-right: 30px;
            }
            input[type="reset"] {
                background-color: #e74c3c;
                color: white;
                padding: 8px 15px;
                border: none;
                border-radius: 5px;
                cursor: pointer;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            input[type="reset"]:hover {
                background-color: #c0392b;
                transform: translateY(-2px);
            }
        </style>
    </head>
    <body>
        <%@include file="sidebar.jsp" %>
        <div class="content">
            <h1>Sửa chương</h1>
            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>
            <form action="editChapter" method="post" id="editChapterForm">
                <input type="hidden" name="chapterId" value="${chapter.chapterId}">
                <label>Tên chương:</label>
                <input type="text" name="chapterName" value="${chapter.chapterName}" required><br>
                <label>Môn học:</label>
                <select name="subjectId" required>
                    <c:forEach var="subject" items="${subjects}">
                        <option value="${subject.subjectId}" ${subject.subjectId == chapter.subjectId ? 'selected' : ''}>${subject.subjectName}</option>
                    </c:forEach>
                </select><br>
                <label>Trạng thái:</label>
                <select name="status" required>
                    <option value="Active" ${chapter.status == 'Active' ? 'selected' : ''}>Active</option>
                    <option value="Inactive" ${chapter.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                </select><br>
                <input type="submit" value="Lưu">
                <input type="reset" value="Reset" onclick="resetForm()">
            </form>
            <div style="text-align: center; margin-top: 15px;">
                <a href="chapterList" class="button">Quay lại</a>
            </div>
        </div>
        <script>
            const originalData = {
                chapterName: "${chapter.chapterName}",
                subjectId: "${chapter.subjectId}",
                status: "${chapter.status}"
            };

            function resetForm() {
                const form = document.getElementById("editChapterForm");
                form.elements["chapterName"].value = originalData.chapterName;
                form.elements["subjectId"].value = originalData.subjectId;
                form.elements["status"].value = originalData.status;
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