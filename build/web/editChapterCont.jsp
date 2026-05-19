<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <title>Edit Chapter</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <style>
            body {
                background-color: #fff0f5;
                color: #0f172a;
                font-family: 'Poppins', sans-serif;
                font-size: 16px;
                margin: 0;
                padding: 0;
            }
            .container1 {
                max-width: 50%;
                margin-left: 30%;
                margin-top:4%;
      
                padding: 30px;
            }
            .page-content1 {
                background: #e0e7ff;
                border-radius: 20px;
                box-shadow: 0 6px 18px rgba(0, 0, 0, 0.15);
                padding: 30px;
                transition: all 0.3s ease;
            }
            .page-content1:hover {
                transform: translateY(-8px);
                background-color: #ffe4e6;
            }
            .form-container {
                background: #ffffff;
                padding: 20px;
                border-radius: 20px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
                margin-bottom: 20px;
            }
            .heading-section h4 {
                font-size: 24px;
                font-weight: 700;
                color: #ec6090;
                margin-bottom: 20px;
                text-align: center;
            }
            .form-group {
                margin-bottom: 15px;
            }
            .form-group label {
                color: #0f172a;
                font-weight: 500;
                font-size: 16px;
                margin-bottom: 6px;
                display: block;
            }
            .form-group input, .form-group select {
                width: 100%;
                padding: 12px;
                border: 2px solid #d1d5db;
                border-radius: 10px;
                font-size: 16px;
                font-family: 'Poppins', sans-serif;
            }
            .submit-btn {
                background: linear-gradient(135deg, #ec6090, #e75485);
                border: none;
                color: #ffffff;
                padding: 12px 24px;
                border-radius: 10px;
                cursor: pointer;
                font-weight: 500;
                font-size: 16px;
                width: 100%;
                transition: all 0.2s ease;
            }
            .submit-btn:hover {
                background: linear-gradient(135deg, #e75485, #d94475);
                transform: scale(1.05);
            }
            .back-link {
                display: inline-flex;
                align-items: center;
                background: linear-gradient(135deg, #94a3b8, #6b7280);
                color: #ffffff;
                padding: 12px 24px;
                border-radius: 25px;
                text-decoration: none;
                font-weight: 500;
                font-size: 16px;
                transition: all 0.3s ease;
                box-shadow: 0 4px 6px rgba(0, 0, 0, 0.15);
            }
            .back-link:hover {
                background: linear-gradient(135deg, #6b7280, #4b5563);
                transform: scale(1.1);
            }
            .error-message {
                color: #ff4d4f;
                font-size: 18px;
                text-align: center;
                margin-bottom: 20px;
            }
            .navbar {
                z-index: 1000;
            }
        </style>
    </head>
    <body>
        <!-- Navbar -->
        <jsp:include page="navbar.jsp"/>

        <div class="container1">
            <div class="row">
               
                <!-- Nội dung chính -->
                <div class="${not empty user && user.role == 'Content Manager' ? 'col-lg-9' : 'col-lg-12'}">
                    <div class="page-content1">
                        <div class="heading-section">
                            <h4>Edit Chapter</h4>
                        </div>
                        <c:if test="${not empty error}">
                            <p class="error-message">${error}</p>
                        </c:if>
                        <div class="form-container">
                            <form action="editChapterCont" method="post">
                                <input type="hidden" name="chapterId" value="${chapter.chapterId}">
                                <input type="hidden" name="subjectId" value="${subjectId}">
                                <input type="hidden" name="gradeId" value="${gradeId}">
                                <div class="form-group">
                                    <label for="chapterName">Chapter Name</label>
                                    <input type="text" id="chapterName" name="chapterName" value="${chapter.chapterName}" required>
                                </div>
                                <div class="form-group">
                                    <label for="status">Status</label>
                                    <select id="status" name="status" required>
                                        <option value="Active" ${chapter.status == 'Active' ? 'selected' : ''}>Active</option>
                                        <option value="Inactive" ${chapter.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                    </select>
                                </div>
                                <button type="submit" class="submit-btn">Update Chapter</button>
                            </form>
                        </div>
                        <a href="chapterListCont?subjectId=${subjectId}&gradeId=${gradeId}" class="back-link">Back to Chapters</a>
                    </div>
                </div>
            </div>
        </div>

        <!-- Script cho Sidebar (nếu có Content Manager role) -->
        <c:if test="${not empty user && user.role == 'Content Manager'}">
            <script>
                function toggleSidebar() {
                    const sidebar = document.getElementById('sidebar');
                    const pageContent = document.querySelector('.page-content');
                    sidebar.classList.toggle('collapsed');
                    pageContent.classList.toggle('collapsed');
                }
            </script>
        </c:if>
    </body>
</html>