<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <meta http-equiv="Expires" content="0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        .sidebar {
            width: 250px;
            height: 100vh;
            position: fixed;
            border-radius: 0 20px 0 0;
            top: 0;
            left: 0; /* Luôn hiển thị sidebar */
            background: linear-gradient(to bottom, #2c3e50, #34495e);
            padding-top: 20px;
            color: white;
            font-family: 'Roboto', sans-serif;
            overflow-y: auto;
        }
        .sidebar h3 {
            text-align: center;
            margin-bottom: 20px;
            font-size: 20px;
            transition: transform 0.3s ease;
        }
        .sidebar h3:hover {
            transform: scale(1.1);
        }
        .sidebar a {
            display: flex;
            align-items: center;
            padding: 15px 20px;
            color: white;
            text-decoration: none;
            font-size: 16px;
            transition: all 0.3s ease;
            opacity: 0.9;
        }
        .sidebar a i {
            margin-right: 10px;
        }
        .sidebar a:hover {
            opacity: 1;
            background-color: #34495e;
            padding-left: 25px;
        }
        .sidebar a.active {
            background-color: #3498db;
            font-weight: bold;
            transform: scale(1.02);
        }
        .submenu {
            display: none;
            background-color: #3e5c76;
            padding-left: 30px;
        }
        .submenu a {
            padding: 10px 20px;
            font-size: 14px;
        }
        .menu-item {
            position: relative;
        }
        .submenu-list {
            padding-left: 25px;
            font-size: 90%;
            list-style: none;
        }
        .submenu-list li {
            margin-top: 5px;
        }
        .submenu-list li a {
            text-decoration: none;
            color: white;
            display: block;
        }
        .submenu-list li a:hover {
            color: #3498db;
        }
    </style>
    <script>
        document.addEventListener("DOMContentLoaded", function () {
            // Chỉ xử lý toggle cho submenu
            document.querySelectorAll(".menu-item > a.toggle-submenu").forEach(function (toggle) {
                toggle.addEventListener("click", function (e) {
                    e.preventDefault();
                    const submenu = this.nextElementSibling;
                    if (submenu) {
                        submenu.style.display = submenu.style.display === "block" ? "none" : "block";
                    }
                });
            });
        });
    </script>
</head>
<body>
        <div class="sidebar">
            <h3>Hệ Thống Học Tập Trực Tuyến</h3>
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <c:choose>
                        <c:when test="${sessionScope.role == 'Admin'}">

<!--                            <a href="gradeList" class="${pageContext.request.servletPath.endsWith('gradeList.jsp') || pageContext.request.servletPath.endsWith('addGrade.jsp') || pageContext.request.servletPath.endsWith('editGrade.jsp') ? 'active' : ''}"><i class="fas fa-book-open"></i>Quản Lý Lớp Học</a>
                            <a href="subjectList" class="${pageContext.request.servletPath.endsWith('subjectList.jsp') || pageContext.request.servletPath.endsWith('addSubject.jsp') || pageContext.request.servletPath.endsWith('editSubject.jsp') ? 'active' : ''}"><i class="fas fa-book-open"></i>Quản Lý Môn Học</a>-->
<!--                            <a href="lessonList" class="${pageContext.request.servletPath.endsWith('lessonList.jsp') ? 'active' : ''}"><i class="fas fa-book icon me-2"></i>Quản Lý Bài Học</a>
                            <a href="chapterList" class="${pageContext.request.servletPath.endsWith('chapterList.jsp') || pageContext.request.servletPath.endsWith('addChapter.jsp') || pageContext.request.servletPath.endsWith('editChapter.jsp') ? 'active' : ''}"><i class="fas fa-list"></i>Quản Lý Chương</a>-->
                            <div class="menu-item">
                              
                                <a href="${pageContext.request.contextPath}/packageListAdmin" class="${pageContext.request.servletPath.endsWith('packageListAdmin.jsp') || pageContext.request.servletPath.endsWith('addPackage.jsp') || pageContext.request.servletPath.endsWith('editPackage.jsp') ? 'active' : ''}"><i class="fas fa-box"></i>Quản Lý Gói Học Tập</a>
                                <ul class="submenu-list" style="display: none;">
                                    <li><a href="${pageContext.request.contextPath}/packageListAdmin"><i class="fas fa-list-ul"></i>Xem Danh Sách Gói</a></li>
                                    <li><a href="${pageContext.request.contextPath}/addPackage.jsp"><i class="fas fa-plus"></i>Thêm Gói Mới</a></li>
                                    <li><a href="${pageContext.request.contextPath}/packageListAdmin?action=edit"><i class="fas fa-edit"></i>Chỉnh Sửa Gói</a></li>
                                </ul>
                            </div>
                                
                            <a href="userList" class="${pageContext.request.servletPath.endsWith('userList.jsp') || pageContext.request.servletPath.endsWith('addUser.jsp') || pageContext.request.servletPath.endsWith('editUser.jsp') ? 'active' : ''}"><i class="fas fa-users-cog"></i>Quản Lý Người Dùng</a>

<!--                            <div class="menu-item">
                                <a href="#" class="toggle-submenu"><i class="fas fa-question-circle"></i> Quản Lý Câu Hỏi</a>
                                <ul class="submenu-list" style="display: none;">
                                    <li><a href="QuestionListServlet"><i class="fas fa-list-ul"></i> Xem Danh Sách Câu Hỏi</a></li>
                                    <li><a href="AddQuestionServlet"><i class="fas fa-plus"></i> Thêm Câu Hỏi Mới</a></li>
                                </ul>
                            </div>-->
                            <div class="menu-item">
                                <a href="${pageContext.request.contextPath}/incomeManagementAdm" class="${pageContext.request.servletPath.endsWith('incomeManagementAdm.jsp') ? 'active' : ''}"><i class="fas fa-chart-bar"></i>Quản lý thu nhập</a>
                            </div>
                            <div class="menu-item">
                                <a href="${pageContext.request.contextPath}/transactionList" class="${pageContext.request.servletPath.endsWith('transactionList.jsp') ? 'active' : ''}">
                                    <i class="fas fa-exchange-alt"></i> Quản Lý Giao Dịch
                                </a>
                                <ul class="submenu-list" style="display: none;">
                                    <li><a href="${pageContext.request.contextPath}/transactionList"><i class="fas fa-list-ul"></i> Xem Danh Sách Giao Dịch</a></li>
                                    <li><a href="${pageContext.request.contextPath}/editTransaction"><i class="fas fa-edit"></i> Chỉnh Sửa Giao Dịch</a></li>
                                </ul>
                            </div>
                            <a href="changePasswordAdmin.jsp" class="${pageContext.request.servletPath.endsWith('changePasswordAdmin.jsp') ? 'active' : ''}"><i class="fas fa-key"></i>Đổi Mật Khẩu</a>
                            <a href="LogoutServlet" class="${pageContext.request.servletPath.endsWith('loginAdmin.jsp') ? 'active' : ''}"><i class="fas fa-sign-out-alt"></i>Đăng Xuất</a>
                        </c:when>
                        <c:when test="${sessionScope.role == 'Content Approver'}">
                            <a href="gradeList" class="${pageContext.request.servletPath.endsWith('gradeList.jsp') || pageContext.request.servletPath.endsWith('addGrade.jsp') || pageContext.request.servletPath.endsWith('editGrade.jsp') ? 'active' : ''}"><i class="fas fa-book-open"></i>Quản Lý Lớp Học</a>
                            <a href="subjectList" class="${pageContext.request.servletPath.endsWith('subjectList.jsp') || pageContext.request.servletPath.endsWith('addSubject.jsp') || pageContext.request.servletPath.endsWith('editSubject.jsp') ? 'active' : ''}"><i class="fas fa-book-open"></i>Quản Lý Môn Học</a>
                            <a href="TestApproverServlet?action=list" class="${pageContext.request.servletPath.endsWith('testListApprover.jsp') ? 'active' : ''}"><i class="fas fa-tasks"></i>Quản Lý Bài Kiểm Tra</a>
                            <a href="lessonList" class="${pageContext.request.servletPath.endsWith('approveContent.jsp') ? 'active' : ''}"><i class="fas fa-check"></i>Phê Duyệt Nội Dung Bài Học</a>
                            <a href="changePasswordAdmin.jsp" class="${pageContext.request.servletPath.endsWith('changePasswordAdmin.jsp') ? 'active' : ''}"><i class="fas fa-key"></i>Đổi Mật Khẩu</a>
                            <a href="LogoutServlet" class="${pageContext.request.servletPath.endsWith('loginAdmin.jsp') ? 'active' : ''}"><i class="fas fa-sign-out-alt"></i>Đăng Xuất</a>
                        </c:when>
                        <c:otherwise>
                            <a href="loginAdmin.jsp" class="${pageContext.request.servletPath.endsWith('loginAdmin.jsp') ? 'active' : ''}"><i class="fas fa-sign-in-alt"></i>Đăng Nhập</a>
                        </c:otherwise>
                    </c:choose>
                </c:when>
                <c:otherwise>
                    <a href="loginAdmin.jsp" class="${pageContext.request.servletPath.endsWith('loginAdmin.jsp') ? 'active' : ''}"><i class="fas fa-sign-in-alt"></i>Đăng Nhập</a>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>
