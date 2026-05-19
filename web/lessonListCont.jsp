<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <title>Lesson List - Cyborg</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <style>
        body {
            background-color: #fff0f5;
            color: #0f172a;
            font-family: 'Poppins', sans-serif;
        }
        
        .page-content1 {
            width: 100%;
            height: 90%;
            max-width: 80%;
            margin-left: 35%;
            margin-top: 110px;
           
            padding: 30px 30px;
            background: #e0e7ff;
            border-radius: 15px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            transition: all 0.3s ease;
            overflow: hidden;
        }
        
        .page-content1:hover {
            transform: translateY(-5px);
            background-color: #ffe4e6;
        }
        
        .lesson-item {
            background: #ffffff;
            padding: 15px;
            border-radius: 12px;
            margin-bottom: 15px;
            box-shadow: 0 3px 8px rgba(0, 0, 0, 0.08);
            transition: all 0.3s ease;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            min-height: 130px;
        }
        
        .lesson-item:hover {
            transform: translateY(-3px);
            background-color: #fef2f2;
            box-shadow: 0 5px 12px rgba(0, 0, 0, 0.1);
        }
        
        .lesson-item h5 {
            color: #0f172a;
            margin: 0;
            font-size: 15px;
            font-weight: 600;
        }
        
        .lesson-item p {
            color: #64748b;
            font-size: 12px;
            margin: 5px 0 0;
        }
        
        .action-links {
            display: flex;
            gap: 8px;
            margin-top: 10px;
        }
        
        .view-link, .delete-btn {
            padding: 7px 14px;
            border-radius: 20px;
            font-weight: 500;
            font-size: 12px;
            transition: all 0.3s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            text-decoration: none;
            cursor: pointer;
        }
        
        .view-link {
            background: linear-gradient(135deg, #f472b6, #ec4899);
            color: #ffffff;
        }
        
        .view-link:hover {
            background: linear-gradient(135deg, #ec4899, #db2777);
            transform: scale(1.03);
        }
        
        .delete-btn {
            background: linear-gradient(135deg, #ff4d4f, #dc3545);
            color: #ffffff;
            border: none;
        }
        
        .delete-btn:hover {
            background: linear-gradient(135deg, #dc3545, #c82333);
            transform: scale(1.03);
        }
        
        .back-link, .add-link {
            display: inline-flex;
            align-items: center;
            background: linear-gradient(135deg, #94a3b8, #6b7280);
            color: #ffffff;
            padding: 7px 14px;
            border-radius: 20px;
            text-decoration: none;
            font-weight: 500;
            font-size: 12px;
            transition: all 0.3s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            margin-bottom: 12px;
            margin-right: 8px;
        }
        
        .back-link:hover, .add-link:hover {
            background: linear-gradient(135deg, #6b7280, #4b5563);
            transform: scale(1.03);
        }
        
        .pagination {
            text-align: center;
            margin-top: 15px;
            display: flex;
            justify-content: center;
            gap: 8px;
        }
        
        .pagination a {
            color: #f472b6;
            text-decoration: none;
            font-weight: 500;
            font-size: 12px;
            padding: 6px 12px;
            border-radius: 18px;
            transition: all 0.3s ease;
            border: 1px solid #f472b6;
        }
        
        .pagination a.active, .pagination a:hover {
            color: #ffffff;
            background: linear-gradient(135deg, #f472b6, #ec4899);
            border-color: transparent;
        }
        
        .error-message {
            color: #ff4d4f;
            font-size: 13px;
            text-align: center;
            margin-bottom: 12px;
        }
        
        .success-message {
            color: #2ecc71;
            font-size: 13px;
            text-align: center;
            margin-bottom: 12px;
        }
        
        .search-container {
            background: #ffffff;
            padding: 12px;
            border-radius: 10px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
            margin-bottom: 12px;
        }
        
        .form-group {
            margin-bottom: 10px;
        }
        
        .form-group label {
            color: #0f172a;
            font-weight: 500;
            font-size: 12px;
            margin-bottom: 4px;
            display: block;
        }
        
        .form-group input, .form-group select {
            width: 100%;
            padding: 7px;
            border: 1px solid #d1d5db;
            border-radius: 6px;
            font-size: 12px;
        }
        
        .search-btn {
            background: linear-gradient(135deg, #f472b6, #ec4899);
            border: none;
            color: #ffffff;
            padding: 7px 14px;
            border-radius: 6px;
            cursor: pointer;
            font-weight: 500;
            font-size: 12px;
            width: 100%;
            transition: all 0.2s ease;
        }
        
        .search-btn:hover {
            background: linear-gradient(135deg, #ec4899, #db2777);
            transform: scale(1.02);
        }
        
        .heading-section h2 {
            font-size: 20px;
            font-weight: 700;
            color: #f472b6;
            margin-bottom: 12px;
        }
        
        @media (max-width: 991px) {
            .page-content1 {
                max-width: 90%;
                margin-left: 5%;
                padding: 15px;
                height: auto;
            }
        }
        
        @media (max-width: 576px) {
            .lesson-item {
                min-height: 110px;
            }
            
            .lesson-item h5 {
                font-size: 13px;
            }
            
            .lesson-item p {
                font-size: 11px;
            }
            
            .view-link, .delete-btn {
                padding: 6px 12px;
                font-size: 11px;
            }
            
            .back-link, .add-link {
                padding: 6px 12px;
                font-size: 11px;
            }
            
            .pagination a {
                padding: 5px 10px;
                font-size: 11px;
            }
            
            .heading-section h2 {
                font-size: 18px;
            }
            
            .form-group input, .form-group select {
                padding: 6px;
                font-size: 11px;
            }
            
            .search-btn {
                padding: 6px 12px;
                font-size: 11px;
            }
        }
    </style>
</head>
<body>
    <jsp:include page="navbar.jsp"/>
    <div class="container1">
        <div class="row">
            <!-- Sidebar -->
            <div>
                <jsp:include page="sidebarCont.jsp"/>
            </div>
            <!-- Nội dung chính -->
            <div class="col-lg-9">
                <div class="page-content1">
                    <a href="chapterListCont?subjectId=${subjectId}&gradeId=${gradeId}" class="back-link">Back to Chapters</a>
                    <a href="addLessonCont?chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="add-link">Add New Lesson</a>
                    <div class="heading-section">
                        <h2>Lessons for ${chapterName}</h2>
                    </div>
                    <c:if test="${not empty error}">
                        <p class="error-message">${error}</p>
                    </c:if>
                    <c:if test="${not empty success}">
                        <p class="success-message">${success}</p>
                    </c:if>
                    <!-- Search Form -->
                    <div class="search-container">
                        <form action="lessonListCont" method="get">
                            <input type="hidden" name="chapterId" value="${chapterId}">
                            <input type="hidden" name="subjectId" value="${subjectId}">
                            <input type="hidden" name="gradeId" value="${gradeId}">
                            <div class="form-group">
                                <label for="searchName">Search by Lesson Name</label>
                                <input type="text" id="searchName" name="searchName" placeholder="Enter lesson name" value="${searchName}" maxlength="100">
                            </div>
                            <div class="form-group">
                                <label for="statusFilter">Filter by Status</label>
                                <select id="statusFilter" name="statusFilter">
                                    <option value="" ${statusFilter == '' ? 'selected' : ''}>All</option>
                                    <option value="Active" ${statusFilter == 'Active' ? 'selected' : ''}>Active</option>
                                    <option value="Inactive" ${statusFilter == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                </select>
                            </div>
                            <button type="submit" class="search-btn">Search</button>
                        </form>
                    </div>
                    <!-- Lesson List -->
                    <c:if test="${empty lessons}">
                        <p style="font-size: 13px;">No lessons found.</p>
                    </c:if>
                    <c:if test="${not empty lessons}">
                        <div class="row">
                            <c:forEach var="lesson" items="${lessons}">
                                <div class="col-lg-4 col-sm-6">
                                    <div class="lesson-item">
                                        <div>
                                            <h5>${lesson.lessonName}</h5>
                                            <p>Status: ${lesson.status}</p>
                                            <c:if test="${lesson.status == 'Inactive' && not empty lesson.inactiveDate}">
                                                <p>Inactive Since: <fmt:formatDate value="${lesson.inactiveDate}" pattern="dd/MM/yyyy HH:mm:ss"/></p>
                                            </c:if>
                                        </div>
                                        <div class="action-links">
                                            <a href="lessonDetailCont?lessonId=${lesson.lessonId}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="view-link">View Details</a>
                                            <c:if test="${lesson.status == 'Inactive' && lesson.inactiveDate != null}">
                                                <c:set var="currentDate" value="<%= new java.util.Date() %>"/>
                                                <c:set var="thirtyDaysAgo" value="<%= new java.util.Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000) %>"/>
                                                <c:if test="${lesson.inactiveDate.time <= thirtyDaysAgo.time}">
                                                    <form action="deleteLessonCont" method="post" style="display:inline;">
                                                        <input type="hidden" name="lessonId" value="${lesson.lessonId}">
                                                        <input type="hidden" name="chapterId" value="${chapterId}">
                                                        <input type="hidden" name="subjectId" value="${subjectId}">
                                                        <input type="hidden" name="gradeId" value="${gradeId}">
                                                        <button type="submit" class="delete-btn" onclick="return confirm('Are you sure you want to delete this lesson?')">Delete</button>
                                                    </form>
                                                </c:if>
                                            </c:if>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div class="pagination">
                            <c:if test="${currentPage > 1}">
                                <a href="lessonListCont?chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}&searchName=${searchName}&statusFilter=${statusFilter}&page=${currentPage - 1}">Previous</a>
                            </c:if>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a href="lessonListCont?chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}&searchName=${searchName}&statusFilter=${statusFilter}&page=${i}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                            </c:forEach>
                            <c:if test="${currentPage < totalPages}">
                                <a href="lessonListCont?chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}&searchName=${searchName}&statusFilter=${statusFilter}&page=${currentPage + 1}">Next</a>
                            </c:if>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
    </div>
    
    <script>
        function toggleSidebar() {
            const sidebar = document.getElementById('sidebar');
            const pageContent = document.querySelector('.page-content1');
            sidebar.classList.toggle('collapsed');
            pageContent.classList.toggle('active');
        }
    </script>
</body>
</html>