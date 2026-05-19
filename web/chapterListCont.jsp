<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <title>Chapter List - Cyborg</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <style>
        body {
            background-color: #fff0f5;
            color: #0f172a;
            font-family: 'Poppins', sans-serif;
            font-size: 16px; /* Increased base font size */
        }
        .page-content1 {
            margin-bottom: 20px;
            width: 100%;
            max-width: 100%; /* Slightly wider */
            margin-left: 26%; /* Adjusted for balance */
            margin-top: 120px;
            padding: 30px;
            background: #e0e7ff;
            border-radius: 20px; /* Larger radius */
            box-shadow: 0 6px 18px rgba(0, 0, 0, 0.15); /* Stronger shadow */
            transition: all 0.3s ease;
        }
        .page-content1:hover {
            transform: translateY(-8px); /* Larger hover effect */
            background-color: #ffe4e6;
        }
        .chapter-item {
            background: #f1f5f9;
            padding: 15px 20px; /* Increased padding */
            border-radius: 20px; /* Larger radius */
            margin-bottom: 20px;
            box-shadow: 0 6px 18px rgba(0, 0, 0, 0.15); /* Stronger shadow */
            transition: all 0.3s ease;
            display: flex;
            align-items: center;
            justify-content: space-between;
            min-height: 80px; /* Increased height */
        }
        .chapter-item:hover {
            transform: translateY(-8px); /* Larger hover effect */
            background-color: #ffe4e6;
        }
        .chapter-info {
            flex-grow: 1;
            margin-right: 15px; /* Increased spacing */
        }
        .chapter-item h5 {
            color: #0f172a;
            margin: 0;
            font-size: 18px; /* Larger heading */
            font-weight: 600;
        }
        .chapter-item p {
            color: #ec6090;
            font-size: 14px; /* Larger text */
            margin: 4px 0 0;
        }
        .action-links {
            display: flex;
            gap: 10px; /* Increased gap */
        }
        .view-link, .edit-link {
            background: linear-gradient(135deg, #ec6090, #e75485);
            color: #ffffff;
            padding: 10px 20px; /* Larger padding */
            border-radius: 25px; /* Larger radius */
            font-weight: 500;
            font-size: 14px; /* Larger text */
            text-decoration: none;
            transition: all 0.3s ease;
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2); /* Stronger shadow */
            cursor: pointer;
        }
        .view-link:hover, .edit-link:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.1); /* Larger hover scale */
        }
        .delete-btn {
            background: linear-gradient(135deg, #ff4d4f, #dc3545);
            color: #ffffff;
            padding: 10px 20px; /* Larger padding */
            border-radius: 25px; /* Larger radius */
            font-weight: 500;
            font-size: 14px; /* Larger text */
            border: none;
            transition: all 0.3s ease;
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2); /* Stronger shadow */
            cursor: pointer;
        }
        .delete-btn:hover {
            background: linear-gradient(135deg, #dc3545, #c82333);
            transform: scale(1.1); /* Larger hover scale */
        }
        .back-link {
            display: inline-flex;
            align-items: center;
            background: linear-gradient(135deg, #94a3b8, #6b7280);
            color: #ffffff;
            padding: 12px 24px; /* Larger padding */
            border-radius: 25px; /* Larger radius */
            text-decoration: none;
            font-weight: 500;
            font-size: 16px; /* Larger text */
            transition: all 0.3s ease;
            box-shadow: 0 4px 6px rgba(0, 0, 0, 0.15); /* Stronger shadow */
            margin-bottom: 20px;
        }
        .back-link:hover {
            background: linear-gradient(135deg, #6b7280, #4b5563);
            transform: scale(1.1); /* Larger hover scale */
        }
        .pagination {
            text-align: center;
            margin-top: 30px;
            display: flex;
            justify-content: center;
            gap: 12px; /* Increased gap */
        }
        .pagination a {
            color: #ec6090;
            text-decoration: none;
            font-weight: 500;
            font-size: 16px; /* Larger text */
            padding: 10px 20px; /* Larger padding */
            border-radius: 20px; /* Larger radius */
            transition: all 0.3s ease;
            border: 2px solid #ec6090; /* Thicker border */
        }
        .pagination a.active, .pagination a:hover {
            color: #ffffff;
            background: linear-gradient(135deg, #ec6090, #e75485);
            border-color: transparent;
        }
        .error-message1 {
            color: #ff4d4f;
            font-size: 18px; /* Larger text */
            text-align: center;
            margin-bottom: 20px;
        }
        .success-message1 {
            color: #2ecc71;
            font-size: 18px; /* Larger text */
            text-align: center;
            margin-bottom: 20px;
        }
        .search-container, .form-container {
            background: #ffffff;
            padding: 20px; /* Increased padding */
            border-radius: 20px; /* Larger radius */
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15); /* Stronger shadow */
            margin-bottom: 20px;
        }
        .form-group {
            margin-bottom: 15px;
        }
        .form-group label {
            color: #0f172a;
            font-weight: 500;
            font-size: 16px; /* Larger text */
            margin-bottom: 6px;
            display: block;
        }
        .form-group input, .form-group select {
            width: 100%;
            padding: 12px; /* Larger padding */
            border: 2px solid #d1d5db; /* Thicker border */
            border-radius: 10px; /* Larger radius */
            font-size: 16px; /* Larger text */
        }
        .submit-btn, .search-btn {
            background: linear-gradient(135deg, #ec6090, #e75485);
            border: none;
            color: #ffffff;
            padding: 12px 24px; /* Larger padding */
            border-radius: 10px; /* Larger radius */
            cursor: pointer;
            font-weight: 500;
            font-size: 16px; /* Larger text */
            width: 100%;
            transition: all 0.2s ease;
        }
        .submit-btn:hover, .search-btn:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.05); /* Larger hover scale */
        }
        .heading-section h4 {
            font-size: 24px; /* Larger heading */
            font-weight: 700;
            color: #ec6090;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>
    <jsp:include page="navbar.jsp" />
    <div class="container">
        <div class="row">
            <!-- Sidebar (chỉ hiển thị cho Content Manager) -->
            <c:if test="${not empty user && user.role == 'Content Manager'}">
                <div>
                    <jsp:include page="sidebarCont.jsp"/>
                </div>
            </c:if>
            <!-- Nội dung chính -->
            <div class="${not empty user && user.role == 'Content Manager' ? 'col-lg-9' : 'col-lg-12'}">
                <div class="page-content1">
                    <a href="subjectListByGrade?gradeId=${gradeId}" class="back-link">Back to Subjects</a>
                    <div class="heading-section">
                        <h4>Chapters for ${subjectName}</h4>
                    </div>
                    <c:if test="${not empty sessionScope.error}">
                        <p class="error-message1">${sessionScope.error}</p>
                        <c:remove var="error" scope="session"/>
                    </c:if>
                    <c:if test="${not empty sessionScope.success}">
                        <p class="success-message1">${sessionScope.success}</p>
                        <c:remove var="success" scope="session"/>
                    </c:if>
                    <div class="form-container">
                        <form action="chapterListCont" method="post">
                            <input type="hidden" name="subjectId" value="${subjectId}">
                            <input type="hidden" name="gradeId" value="${gradeId}">
                            <input type="hidden" name="searchName" value="${searchName}">
                            <input type="hidden" name="statusFilter" value="${statusFilter}">
                            <div class="form-group">
                                <label for="chapterName">Chapter Name</label>
                                <input type="text" id="chapterName" name="chapterName" required>
                            </div>
                            <div class="form-group">
                                <label for="status">Status</label>
                                <select id="status" name="status" required>
                                    <option value="Active">Active</option>
                                    <option value="Inactive">Inactive</option>
                                </select>
                            </div>
                            <button type="submit" class="submit-btn">Add Chapter</button>
                        </form>
                    </div>
                    <div class="search-container">
                        <form action="chapterListCont" method="get">
                            <input type="hidden" name="subjectId" value="${subjectId}">
                            <input type="hidden" name="gradeId" value="${gradeId}">
                            <div class="form-group">
                                <label for="searchName">Search by Chapter Name</label>
                                <input type="text" id="searchName" name="searchName" placeholder="Enter chapter name" value="${searchName}">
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
                    <c:if test="${empty chapters}">
                        <p>No chapters found for this subject.</p>
                    </c:if>
                    <c:if test="${not empty chapters}">
                        <div class="row">
                            <c:forEach var="chapter" items="${chapters}">
                                <div class="col-12">
                                    <div class="chapter-item">
                                        <div class="chapter-info">
                                            <h5>${chapter.chapterName}</h5>
                                            <p>Status: ${chapter.status}
                                                <c:if test="${chapter.status == 'Inactive' && not empty chapter.inactiveDate}">
                                                    (Inactive since: <fmt:formatDate value="${chapter.inactiveDate}" pattern="dd/MM/yyyy HH:mm"/>)
                                                </c:if>
                                            </p>
                                        </div>
                                        <div class="action-links">
                                            <a href="lessonListCont?chapterId=${chapter.chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="view-link">View Lessons</a>
                                            <a href="editChapterCont?chapterId=${chapter.chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="edit-link">Edit</a>
                                            <c:if test="${chapter.status == 'Inactive'}">
                                                <form action="deleteChapterCont" method="post" style="display:inline;">
                                                    <input type="hidden" name="chapterId" value="${chapter.chapterId}">
                                                    <input type="hidden" name="subjectId" value="${subjectId}">
                                                    <input type="hidden" name="gradeId" value="${gradeId}">
                                                    <button type="submit" class="delete-btn" onclick="return confirm('Are you sure you want to permanently delete this chapter?')">Delete</button>
                                                </form>
                                            </c:if>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div class="pagination">
                            <c:if test="${currentPage > 1}">
                                <a href="chapterListCont?subjectId=${subjectId}&gradeId=${gradeId}&searchName=${searchName}&statusFilter=${statusFilter}&page=${currentPage - 1}">Previous</a>
                            </c:if>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a href="chapterListCont?subjectId=${subjectId}&gradeId=${gradeId}&searchName=${searchName}&statusFilter=${statusFilter}&page=${i}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                            </c:forEach>
                            <c:if test="${currentPage < totalPages}">
                                <a href="chapterListCont?subjectId=${subjectId}&gradeId=${gradeId}&searchName=${searchName}&statusFilter=${statusFilter}&page=${currentPage + 1}">Next</a>
                            </c:if>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
    </div>
    
    <c:if test="${not empty user && user.role == 'Content Manager'}">
        <script>
            function toggleSidebar() {
                const sidebar = document.getElementById('sidebar');
                const pageContent = document.querySelector('.page-content1');
                sidebar.classList.toggle('collapsed');
                pageContent.classList.toggle('collapsed');
            }
        </script>
    </c:if>
</body>
</html>