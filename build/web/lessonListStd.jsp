<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Lesson List - ${fn:escapeXml(chapterName)}</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600&display=swap" rel="stylesheet">
        <style>
            body {
                font-family: 'Poppins', sans-serif;
                background-color: #fff0f5;
                margin: 0;
                padding: 0;
            }
            .container1 {
                margin-top: 110px;
                width: 870px;
                margin-left: auto;
                margin-right: auto;
                background: white;
                padding: 20px;
                border-radius: 20px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            }
            h2 {
                color: #1e293b;
                font-weight: 600;
                margin-bottom: 15px;
            }
            .lesson-item {
                background: #f8fafc;
                padding: 15px;
                margin-bottom: 10px;
                border-radius: 10px;
                display: flex;
                justify-content: space-between;
                align-items: center;
            }
            .lesson-item a {
                color: #ffffff;
                background: linear-gradient(135deg, #f472b6, #ec4899);
                padding: 6px 14px;
                border-radius: 16px;
                text-decoration: none;
                transition: all 0.3s ease;
            }
            .lesson-item a:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
            }
            .lesson-item .status {
                color: #64748b;
                font-size: 12px;
                margin-left: 10px;
            }
            .back-link {
                display: inline-block;
                background: linear-gradient(135deg, #f472b6, #ec4899);
                color: #ffffff;
                padding: 6px 14px;
                border-radius: 16px;
                text-decoration: none;
                margin-bottom: 15px;
            }
            .back-link:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
            }
            .search-form {
                margin-top:15px;
                margin-bottom: 15px;
                display: flex;
                gap: 6px;
                align-items: center;
                flex-wrap: wrap;
            }
            .search-form input[type="text"], .search-form select {
                background-color: #f8fafc;
                border: 1px solid #e2e8f0;
                color: #1e293b;
                padding: 6px 10px;
                border-radius: 16px;
                font-size: 12px;
                flex: 1;
                min-width: 120px;
            }
            .search-form button {
                background: linear-gradient(135deg, #f472b6, #ec4899);
                border: none;
                color: #ffffff;
                padding: 6px 14px;
                border-radius: 16px;
                cursor: pointer;
                font-weight: 500;
                font-size: 12px;
                transition: all 0.3s ease;
            }
            .search-form button:hover {
                background: linear-gradient(135deg, #ec4899, #db2777);
                transform: scale(1.03);
            }
            .pagination {
                text-align: center;
                margin-top: 15px;
                display: flex;
                justify-content: center;
                gap: 6px;
            }
            .pagination a {
                color: #f472b6;
                text-decoration: none;
                font-family: 'Poppins', sans-serif;
                font-weight: 500;
                font-size: 12px;
                padding: 5px 12px;
                border-radius: 16px;
                transition: all 0.3s ease;
                border: 1px solid #f472b6;
            }
            .pagination a.active, .pagination a:hover {
                color: #ffffff;
                background: linear-gradient(135deg, #f472b6, #ec4899);
                border-color: transparent;
            }
            @media (max-width: 991px) {
                .container1 {
                    width: 90%;
                    padding: 15px;
                }
                .lesson-item {
                    flex-direction: column;
                    align-items: flex-start;
                    gap: 10px;
                }
                .lesson-item a {
                    align-self: flex-end;
                }
                .search-form {
                    flex-direction: column;
                    align-items: stretch;
                }
                .search-form input[type="text"], .search-form select {
                    margin-bottom: 6px;
                }
            }
            @media (max-width: 576px) {
                h2 {
                    font-size: 18px;
                }
                .lesson-item a, .back-link, .search-form button {
                    font-size: 11px;
                    padding: 6px 12px;
                }
                .search-form input[type="text"], .search-form select {
                    font-size: 11px;
                }
                .pagination a {
                    font-size: 11px;
                    padding: 4px 10px;
                }
            }
        </style>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <c:if test="${not empty user && (user.role == 'Content Manager' || user.role == 'Student')}">
            <div>
                <jsp:include page="sidebarCont.jsp"/>
            </div>
        </c:if>
        <div class="container1">
            <a href="chapterListStd?subjectId=${subjectId}&gradeId=${gradeId}" class="back-link">Back to Chapters</a>
            <h2>Lessons for ${fn:escapeXml(chapterName)}</h2>
            <c:if test="${not empty error}">
                <p style="color: #ef4444; font-size: 12px;">${error}</p>
            </c:if>
            <div class="search-form">
                <form action="lessonListStd" method="get">
                    <input type="hidden" name="chapterId" value="${chapterId}">
                    <input type="hidden" name="subjectId" value="${subjectId}">
                    <input type="hidden" name="gradeId" value="${gradeId}">
                    <input type="text" name="searchName" value="${fn:escapeXml(searchName)}" placeholder="Search by name">
                    <c:if test="${sessionScope.user.role == 'Content Manager'}">
                        <select name="status">
                            <option value="" ${status == '' ? 'selected' : ''}>All Status</option>
                            <option value="Active" ${status == 'Active' ? 'selected' : ''}>Active</option>
                            <option value="Inactive" ${status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                        </select>
                    </c:if>
                    <button type="submit">Search</button>
                </form>
            </div>
            <c:if test="${empty lessons}">
                <p style="color: #64748b; font-size: 14px;">No lessons found.</p>
            </c:if>
            <c:forEach var="lesson" items="${lessons}">
                <div class="lesson-item">
                    <span>${fn:escapeXml(lesson.lessonName)} 
                        <c:if test="${sessionScope.user.role == 'Content Manager'}">
                            <span class="status">(${lesson.status})</span>
                        </c:if>
                    </span>
                    <a href="lessonDetailStd?lessonId=${lesson.lessonId}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}">View Lesson</a>
                </div>
            </c:forEach>
            <c:if test="${not empty lessons}">
                <div class="pagination">
                    <c:if test="${currentPage > 1}">
                        <a href="lessonListStd?page=${currentPage - 1}&searchName=${fn:escapeXml(searchName)}&status=${status}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}">« Previous</a>
                    </c:if>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <a href="lessonListStd?page=${i}&searchName=${fn:escapeXml(searchName)}&status=${status}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                    </c:forEach>
                    <c:if test="${currentPage < totalPages}">
                        <a href="lessonListStd?page=${currentPage + 1}&searchName=${fn:escapeXml(searchName)}&status=${status}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}">Next »</a>
                    </c:if>
                </div>
            </c:if>
        </div>
    </body>
</html>