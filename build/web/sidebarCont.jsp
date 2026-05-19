<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
        <style>
            .sidebar1 {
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

            .sidebar1.collapsed {
                width: 50px;
                height: auto;
                background: #f9f9ff;
                border-right: 1px solid #e0e0e0;
                box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
                overflow: hidden;
                 border-radius: 0px 25px 25px 0px; 
            }

            .sidebar1.collapsed .sidebar-header1 {
                padding: 10px;
                background: #ff6b9a;
                display: flex;
                justify-content: center;
                align-items: center;
                border-bottom: 1px solid #ffffff;
                border-radius: 0px 25px 25px 0px; 
            }

            .sidebar1.collapsed .sidebar-header1 h3 {
                display: none;
            }

            .sidebar1.collapsed .sidebar-content1 {
                display: none;
            }

            .sidebar-header1 {
                padding: 15px;
                background: #ff6b9a;
                display: flex;
                justify-content: space-between;
                align-items: center;
                border-bottom: 1px solid #ffffff;
            }

            .sidebar-header1 h3 {
                margin: 0;
                font-size: 20px;
                font-weight: 600;
                color: #ffffff;
                text-transform: uppercase;
            }

            .toggle-btn1 {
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

            .toggle-btn1:hover {
                color: #f0f0f0;
                background-color: rgba(255, 255, 255, 0.2);
            }

            .sidebar-content1 {
                padding: 20px;
            }

            .grade-title1 {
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

            .sidebar-item1 {
                margin-bottom: 10px;
                display: flex;
                align-items: center;
            }

            .subject-item1 a, .chapter-item1 a, .lesson-item1 a {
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

            .subject-item1 a:hover, .chapter-item1 a:hover, .lesson-item1 a:hover,
            .subject-item1 a.active, .chapter-item1 a.active, .lesson-item1 a.active {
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

            .subject-item1 {
                margin-left: 0;
            }

            .chapter-item1 {
                margin-left: 20px;
            }

            .lesson-item1 {
                margin-left: 60px;
            }

            .nested1 {
                margin-top: 5px;
                display: none;
            }

            .nested1.show {
                display: block;
            }

            .toggle-icon1 {
                background: none;
                border: none;
                color: #555;
                font-size: 12px;
                cursor: pointer;
                margin-right: 8px;
                padding: 5px;
            }

            .toggle-icon1::before {
                content: '\f054';
                font-family: 'FontAwesome';
            }

            .toggle-icon1.active::before {
                content: '\f078';
            }        
        </style>
    </head>
    <body>
        <div class="sidebar1" id="sidebar">
            <div class="sidebar-header1">
                <h3>Learning Hub</h3>
                <button class="toggle-btn1" onclick="toggleSidebar()"><i class="fas fa-bars"></i></button>
            </div>
            <div class="sidebar-content1">
                <div class="grade-title1">Grade: ${gradeName}</div>
                <c:forEach var="subject" items="${subjects}">
                    <div class="sidebar-item1 subject-item1">
                        <button class="toggle-icon1 ${subjectId == subject.subjectId ? 'active' : ''}" 
                                onclick="toggleNested(this, 'subject-${subject.subjectId}')"></button>
                        <c:choose>
                            <c:when test="${user != null && user.role == 'Content Manager'}">
                                <a href="chapterListCont?subjectId=${subject.subjectId}&gradeId=${param.gradeId}" 
                                   class="${subjectId == subject.subjectId ? 'active' : ''}">
                                    ${subject.subjectName}
                                </a>
                            </c:when>
                            <c:when test="${user != null && user.role == 'Student'}">
                                <a href="chapterListStd?subjectId=${subject.subjectId}&gradeId=${param.gradeId}" 
                                   class="${subjectId == subject.subjectId ? 'active' : ''}">
                                    ${subject.subjectName}
                                </a>
                            </c:when>
                            <c:otherwise>
                                <button class="buy-now" onclick="handleBuyNow(${user == null ? 'true' : 'false'})">Buy Now</button>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="nested1 ${subjectId == subject.subjectId ? 'show' : ''}" id="subject-${subject.subjectId}">
                        <c:forEach var="chapter" items="${chapterMap[subject.subjectId]}">
                            <div class="sidebar-item1 chapter-item1">
                                <button class="toggle-icon1 ${chapterId == chapter.chapterId ? 'active' : ''}" 
                                        onclick="toggleNested(this, 'chapter-${chapter.chapterId}')"></button>
                                <c:choose>
                                    <c:when test="${user != null && user.role == 'Content Manager'}">
                                        <a href="lessonListCont?chapterId=${chapter.chapterId}&subjectId=${subject.subjectId}&gradeId=${gradeId}" 
                                           class="${chapterId == chapter.chapterId ? 'active' : ''}">
                                            ${chapter.chapterName}
                                        </a>
                                    </c:when>
                                    <c:when test="${user != null && user.role == 'Student'}">
                                        <a href="lessonListStd?chapterId=${chapter.chapterId}&subjectId=${subject.subjectId}&gradeId=${gradeId}" 
                                           class="${chapterId == chapter.chapterId ? 'active' : ''}">
                                            ${chapter.chapterName}
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <button class="buy-now" onclick="handleBuyNow(${user == null ? 'true' : 'false'})">Buy Now</button>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="nested1 ${chapterId == chapter.chapterId ? 'show' : ''}" id="chapter-${chapter.chapterId}">
                                <c:forEach var="lesson" items="${lessonMap[chapter.chapterId]}">
                                    <div class="sidebar-item1 lesson-item1">
                                        <c:choose>
                                            <c:when test="${user != null && user.role == 'Content Manager'}">
                                                <a href="lessonDetailCont?lessonId=${lesson.lessonId}&chapterId=${chapter.chapterId}&subjectId=${subject.subjectId}&gradeId=${gradeId}" 
                                                   class="${lessonId == lesson.lessonId ? 'active' : ''}">
                                                    ${lesson.lessonName}
                                                </a>
                                            </c:when>
                                            <c:when test="${user != null && user.role == 'Student'}">
                                                <a href="lessonDetailStd?lessonId=${lesson.lessonId}&chapterId=${chapter.chapterId}&subjectId=${subject.subjectId}&gradeId=${gradeId}" 
                                                   class="${lessonId == lesson.lessonId ? 'active' : ''}">
                                                    ${lesson.lessonName}
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <button class="buy-now" onclick="handleBuyNow(${user == null ? 'true' : 'false'})">Buy Now</button>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:forEach>
                    </div>
                </c:forEach>
            </div>
        </div>
        <script>
            function toggleSidebar() {
                const sidebar = document.getElementById('sidebar');
                const toggleBtn = document.querySelector('.toggle-btn1');
                if (sidebar && toggleBtn) {
                    sidebar.classList.toggle('collapsed');
                    toggleBtn.classList.toggle('collapsed');
                }
            }

            function toggleNested(element, nestedId) {
                const nested = document.getElementById(nestedId);
                const isActive = nested.classList.contains('show');
                const parentNested = element.closest('.nested1') || document.querySelector('.sidebar-content1');
                parentNested.querySelectorAll('.nested1').forEach(n => n.classList.remove('show'));
                parentNested.querySelectorAll('.toggle-icon1').forEach(t => t.classList.remove('active'));
                if (!isActive) {
                    nested.classList.add('show');
                    element.classList.add('active');
                }
            }
        </script>
    </body>
</html>