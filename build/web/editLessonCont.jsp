
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <title>Edit Lesson - Cyborg</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <style>
        body {
            background-color: #fff0f5;
            color: #0f172a;
            font-family: 'Poppins', sans-serif;
            font-weight: 400;
        }
        .page-content {
            max-width: 1100px;
            margin: 40px auto;
            padding: 30px;
            background: #e0e7ff;
            border-radius: 15px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
            transition: all 0.3s ease;
        }
        .page-content:hover {
            transform: translateY(-5px);
            background-color: #ffe4e6;
        }
        .form-container h2 {
            font-size: 44px;
            font-weight: 700;
            color: #ec6090;
            margin-bottom: 25px;
            text-align: center;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            font-size: 18px;
            font-weight: 600;
            color: #0f172a;
            margin-bottom: 8px;
            display: block;
        }
        .form-group input, .form-group textarea, .form-group select {
            width: 100%;
            padding: 12px;
            margin-bottom: 10px;
            border: 1px solid #94a3b8;
            border-radius: 25px;
            background: #f1f5f9;
            color: #0f172a;
            font-size: 16px;
            font-weight: 500;
            transition: border-color 0.3s ease, box-shadow 0.3s ease;
        }
        .form-group input:focus, .form-group textarea:focus, .form-group select:focus {
            border-color: #ec6090;
            outline: none;
            box-shadow: 0 2px 4px rgba(236, 96, 144, 0.2);
        }
        .form-group textarea {
            height: 150px;
            resize: vertical;
        }
        .submit-btn {
            background: linear-gradient(135deg, #ec6090, #e75485);
            border: none;
            color: #ffffff;
            padding: 12px 25px;
            border-radius: 25px;
            cursor: pointer;
            font-weight: 600;
            font-size: 16px;
            width: 100%;
            transition: all 0.3s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        .submit-btn:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.05);
        }
        .error-messageLes {
            color: #ff4d4f;
            font-size: 20px;
            font-weight: 500;
            text-align: center;
            margin-bottom: 20px;
        }
        .success-messageLes {
            color: #2ecc71;
            font-size: 22px;
            font-weight: 500;
            text-align: center;
            margin-bottom: 20px;
        }
        .back-link {
            display: inline-flex;
            align-items: center;
            background: linear-gradient(135deg, #94a3b8, #6b7280);
            color: #ffffff;
            padding: 10px 20px;
            border-radius: 25px;
            text-decoration: none;
            font-weight: 600;
            font-size: 16px;
            transition: all 0.3s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        .back-link:hover {
            background: linear-gradient(135deg, #6b7280, #4b5563);
            transform: scale(1.05);
        }
        .question-item {
            background: #f1f5f9;
            padding: 15px;
            border-radius: 15px;
            margin-bottom: 10px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .question-item p {
            margin: 0;
            font-size: 16px;
            font-weight: 500;
            color: #0f172a;
        }
        .remove-btn {
            background: linear-gradient(135deg, #ff4d4f, #dc3545);
            color: #ffffff;
            padding: 8px 15px;
            border-radius: 20px;
            text-decoration: none;
            font-weight: 600;
            font-size: 14px;
            transition: all 0.3s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        .remove-btn:hover {
            background: linear-gradient(135deg, #dc3545, #c82333);
            transform: scale(1.05);
        }
        .question-divider {
            border: 0;
            height: 4px;
            background: #c82333;
            margin: 15px 0;
        }
        .question-list {
            max-height: 200px;
            overflow-y: auto;
            background: #f1f5f9;
            border: 1px solid #94a3b8;
            border-radius: 15px;
            padding: 15px;
        }
        .question-list label {
            display: flex;
            align-items: center;
            padding: 10px 0;
            font-size: 16px;
            font-weight: 500;
            color: #0f172a;
            cursor: pointer;
        }
        .question-list input[type="checkbox"] {
            margin-left: auto;
            margin-right: 10px;
            width: 20px;
            height: 20px;
        }
        .search-bar {
            width: 100%;
            padding: 12px;
            border: 1px solid #94a3b8;
            border-radius: 25px;
            background: #f1f5f9;
            color: #0f172a;
            font-size: 16px;
            font-weight: 500;
            transition: border-color 0.3s ease, box-shadow 0.3s ease;
        }
        .search-bar:focus {
            border-color: #ec6090;
            outline: none;
            box-shadow: 0 2px 4px rgba(236, 96, 144, 0.2);
        }
        .create-question-btn {
            background: linear-gradient(135deg, #94a3b8, #6b7280);
            border: none;
            color: #ffffff;
            padding: 12px 25px;
            border-radius: 25px;
            cursor: pointer;
            font-weight: 600;
            font-size: 16px;
            width: 22%;
            transition: all 0.3s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
           
        }
        .create-question-btn:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.05);
        }
        .add-questions-container {
            display: flex;
            flex-direction: column;
            gap: 15px; /* Khoảng cách giữa nút và thanh search */
        }
    </style>
    <script>
        function filterQuestions() {
            const input = document.getElementById('searchQuestions').value.toLowerCase();
            const questions = document.querySelectorAll('.question-list label');
            questions.forEach(question => {
                const text = question.querySelector('span').textContent.toLowerCase();
                question.style.display = text.includes(input) ? 'flex' : 'none';
                // Show or hide the divider after this question
                const divider = question.nextElementSibling;
                if (divider && divider.tagName === 'HR') {
                    divider.style.display = text.includes(input) ? 'block' : 'none';
                }
            });
        }
    </script>
</head>
<body>
    <jsp:include page="navbar.jsp"/>
    <div class="container">
        <div class="row">
            <div class="col-lg-12">
                <div class="page-content">
                    <a href="lessonListCont?chapterId=${lesson.chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="back-link">Back to Lesson List</a>
                    <div class="form-container">
                        <h2>Edit Lesson</h2>
                        <c:if test="${not empty errorLes}">
                            <p class="error-messageLes">${errorLes}</p>
                        </c:if>
                        <c:if test="${not empty successLes}">
                            <p class="success-messageLes">${successLes}</p>
                        </c:if>
                        <form action="editLessonCont" method="post">
                            <input type="hidden" name="lessonId" value="${lesson.lessonId}">
                            <input type="hidden" name="chapterId" value="${lesson.chapterId}">
                            <input type="hidden" name="subjectId" value="${subjectId}">
                            <input type="hidden" name="gradeId" value="${gradeId}">
                            <div class="form-group">
                                <label for="lessonName">Lesson Name</label>
                                <input type="text" id="lessonName" name="lessonName" value="${lesson.lessonName}" required>
                            </div>
                            <div class="form-group">
                                <label for="contentText">Content Description</label>
                                <textarea id="contentText" name="contentText" required>${lesson.contentText}</textarea>
                            </div>
                            <div class="form-group">
                                <label for="fileUrl">YouTube Video ID (e.g., dQw4w9WgXcQ)</label>
                                <input type="text" id="fileUrl" name="fileUrl" value="${lesson.fileUrl}" required>
                            </div>
                            <div class="form-group">
                                <label for="status">Status</label>
                                <select id="status" name="status" required>
                                   
                                    <option value="Inactive" ${lesson.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Current Questions</label>
                                <c:forEach var="question" items="${selectedQuestions}" varStatus="loop">
                                    <div class="question-item">
                                        <p>${question.questionContent}</p>
                                        <a href="editLessonCont?lessonId=${lesson.lessonId}&subjectId=${subjectId}&gradeId=${gradeId}&removeQuestionId=${question.questionId}" class="remove-btn">Remove</a>
                                    </div>
                                    <c:if test="${!loop.last}">
                                        <hr class="question-divider">
                                    </c:if>
                                </c:forEach>
                                <c:if test="${empty selectedQuestions}">
                                    <p>No questions currently associated with this lesson.</p>
                                </c:if>
                            </div>
                            <div class="form-group">
                                <label>Add Questions</label>
                                <div class="add-questions-container">
<a href="createQuestionCont?lessonId=${lesson.lessonId}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="create-question-btn">Create New Question</a>                                    <input type="text" id="searchQuestions" class="search-bar" placeholder="Search questions..." oninput="filterQuestions()">
                                </div>
                                <div class="question-list">
                                    <c:forEach var="question" items="${availableQuestions}" varStatus="loop">
                                        <label>
                                            <span>${question.questionContent}</span>
                                            <input type="checkbox" name="questions" value="${question.questionId}">
                                        </label>
                                        <c:if test="${!loop.last}">
                                            <hr class="question-divider">
                                        </c:if>
                                    </c:forEach>
                                    <c:if test="${empty availableQuestions}">
                                        <p>No questions available to add.</p>
                                    </c:if>
                                </div>
                            </div>
                            <button type="submit" class="submit-btn">Update Lesson</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
