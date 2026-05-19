<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
        <style>
            .sidebar {
                margin-top: 110px;
                width: 350px;
                height: 87vh;
                background: #f9f9ff;
                color: #333;
                font-family: 'Poppins', sans-serif;
                position: fixed;
                top: 0;
                left: 0;
                transition: all 0.3s ease;
                overflow-y: auto;
                z-index: 1000;
                border-right: 1px solid #e0e0e0;
                border-radius: 0 10px 10px 0;
                box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
            }
            .sidebar.collapsed {
                width: 50px;
                height: auto;
                background: #f9f9ff;
                border-right: 1px solid #e0e0e0;
                box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
                overflow: hidden;
                border-radius: 0 25px 25px 0;
                margin-top: 110px;
            }
            .sidebar.collapsed .sidebar-header {
                padding: 10px;
                background: #ff6b9a;
                display: flex;
                justify-content: center;
                align-items: center;
                border-bottom: 1px solid #ffffff;
                border-radius: 0 25px 25px 0;
                width: 50px;
                height: 50px;
            }
            .sidebar.collapsed .sidebar-header h3 {
                display: none;
            }
            .sidebar.collapsed .sidebar-content {
                display: none;
            }
            .sidebar-header {
                padding: 15px;
                background: #ff6b9a;
                display: flex;
                justify-content: space-between;
                align-items: center;
                border-bottom: 1px solid #ffffff;
            }
            .sidebar-header h3 {
                margin: 0;
                font-size: 20px;
                font-weight: 600;
                color: #ffffff;
                text-transform: uppercase;
            }
            .sidebar-header .toggle-btn {
                background: none;
                border: none;
                color: #ffffff;
                font-size: 20px;
                cursor: pointer;
                transition: transform 0.3s ease, color 0.3s ease, background-color 0.3s ease;
                padding: 5px;
                border-radius: 50%;
                outline: none;
                display: flex;
                align-items: center;
                justify-content: center;
            }
            .sidebar-header .toggle-btn:hover {
                color: #f0f0f0;
                background-color: rgba(255, 255, 255, 0.2);
            }
            .sidebar-header .toggle-btn.collapsed {
                transform: rotate(180deg);
                background-color: rgba(255, 255, 255, 0.3);
            }
            .sidebar-content {
                padding: 20px;
                background-color: transparent;
            }
            .grade-title {
                font-size: 16px;
                font-weight: 500;
                color: #555;
                padding: 10px 15px;
                background: #e0eaff;
                margin-bottom: 15px;
                border-radius: 8px;
                border: 1px solid #d0d0ff;
                text-align: center;
            }
            .sidebar-item {
                margin-bottom: 10px;
                display: flex;
                align-items: center;
            }
            .sidebar-item a {
                margin-left:20px;
                display: block;
                padding: 12px 15px;
                background-color: #ffffff;
                border-radius: 8px;
                text-decoration: none;
                color: #333;
                transition: all 0.3s ease;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
                font-size: 14px;
                width: 250px;
                box-sizing: border-box;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
                border: 2px solid #c0c0c0; /* Thicker and darker border */
            }
            .sidebar-item a:hover, .sidebar-item a.active {
                background: #ff6b9a;
                color: #ffffff;
                box-shadow: 0 4px 10px rgba(255, 107, 154, 0.3);
                border: 2px solid #ff6b9a; /* Match border color on hover/active */
            }
            .buy-now {
                display: block;
                padding: 12px 15px;
                background-color: #ffffff;
                border-radius: 8px;
                text-decoration: none;
                color: #333;
                transition: all 0.3s ease;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
                font-size: 14px;
                width: 200px;
                box-sizing: border-box;
                border: 2px solid #c0c0c0; /* Thicker and darker border */
                cursor: pointer;
                text-align: left;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
            }
            .buy-now:hover {
                background: #ff6b9a;
                color: #ffffff;
                box-shadow: 0 4px 10px rgba(255, 107, 154, 0.3);
                border: 2px solid #ff6b9a; /* Match border color on hover */
            }
            .inactive {
                color: #9ca3af;
                font-style: italic;
            }
        </style>
    </head>
    <body>
        <div class="sidebar" id="sidebar">
            <div class="sidebar-header">
                <h3 id="sidebarTitle">Learning Hub</h3>
                <button class="toggle-btn" onclick="toggleSidebar()"><i class="fas fa-bars"></i></button>
            </div>
            <div class="sidebar-content">
                <div class="grade-title">Grade</div>
                <c:forEach var="subject" items="${allSubjects}">
                    <div class="sidebar-item">
                        <c:choose>
                            <c:when test="${user != null && user.role == 'Content Manager'}">
                                <a href="chapterListCont?subjectId=${subject.subjectId}&gradeId=${param.gradeId}" class="view-chapters">${subject.subjectName}</a>
                            </c:when>
                            <c:when test="${user != null && user.role == 'Student'}">
                                <a href="chapterListStd?subjectId=${subject.subjectId}&gradeId=${param.gradeId}" class="view-chapters">${subject.subjectName}</a>
                            </c:when>
                            <c:otherwise>
                                <button class="buy-now" onclick="handleBuyNow(${user == null ? 'true' : 'false'})">Buy Now</button>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>
        </div>
        <script>
            function toggleSidebar() {
                console.log("Toggle button clicked");
                const sidebar = document.getElementById('sidebar');
                const toggleBtn = document.querySelector('.toggle-btn');
                if (sidebar && toggleBtn) {
                    sidebar.classList.toggle('collapsed');
                    toggleBtn.classList.toggle('collapsed');
                } else {
                    console.error("Sidebar or toggle button not found");
                }
            }
        </script>
    </body>
</html>