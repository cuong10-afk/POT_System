<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <title>Create New Question - Cyborg</title>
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
            .form-container {
                max-width: 1100px;
                margin: 120px auto;
                padding: 30px;
                background: #e0e7ff;
                border-radius: 15px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
                transition: all 0.3s ease;
            }
            .form-container:hover {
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
            .submit-btn, .ai-btn {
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
            .ai-btn {
                background: linear-gradient(135deg, #6b7280, #4b5563);
                margin-top: 20px;
            }
            .submit-btn:hover, .ai-btn:hover {
                background: linear-gradient(135deg, #e75485, #d94475);
                transform: scale(1.05);
            }
            .ai-btn:hover {
                background: linear-gradient(135deg, #4b5563, #374151);
            }
            .error-message {
                color: #ff4d4f;
                font-size: 20px;
                font-weight: 500;
                text-align: center;
                margin-bottom: 20px;
            }
            .success-message {
                color: #2ecc71;
                font-size: 20px;
                font-weight: 500;
                text-align: center;
                margin-bottom: 20px;
            }
            .field-error {
                color: #ff4d4f;
                font-size: 20px;
                margin-top: 5px;
                display: none;
            }
            .invalid-field {
                border-color: #ff4d4f !important;
            }
        </style>
        <script>
            function validateForm() {
                let isValid = true;
                const questionContent = document.getElementById('questionContent').value.trim();
                const answer = document.getElementById('answer').value.trim();
                const correctAnswer = document.getElementById('correctAnswer').value.trim();

                document.querySelectorAll('.field-error').forEach(error => error.style.display = 'none');
                document.querySelectorAll('.form-group input, .form-group textarea').forEach(field => field.classList.remove('invalid-field'));

                if (!questionContent) {
                    document.getElementById('questionContentError').style.display = 'block';
                    document.getElementById('questionContent').classList.add('invalid-field');
                    isValid = false;
                }

                const answerRegex = /^[A-Z]\)\s*[^,]+,\s*[A-Z]\)\s*[^,]+(?:,\s*[A-Z]\)\s*[^,]+)*$/;
                const options = answer.split(',').map(opt => opt.trim());
                if (!answerRegex.test(answer) || options.length < 2) {
                    document.getElementById('answerError').style.display = 'block';
                    document.getElementById('answer').classList.add('invalid-field');
                    isValid = false;
                }

                const correctAnswerRegex = /^[A-D]\)\s*.+$/;
                if (!correctAnswerRegex.test(correctAnswer)) {
                    document.getElementById('correctAnswerError').style.display = 'block';
                    document.getElementById('correctAnswer').classList.add('invalid-field');
                    isValid = false;
                } else {
                    const isCorrectAnswerValid = options.some(opt => opt === correctAnswer);
                    if (!isCorrectAnswerValid) {
                        document.getElementById('correctAnswerError').style.display = 'block';
                        document.getElementById('correctAnswer').classList.add('invalid-field');
                        isValid = false;
                    }
                }

                return isValid;
            }

            function generateAIQuestion() {
                const level = document.getElementById('questionLevel').value;
                const lessonId = document.querySelector('input[name="lessonId"]').value;
                const isAI = document.getElementById('isAIInput').value;

                if (!lessonId || lessonId.trim() === "") {
                    alert("Lesson ID is missing. Please ensure a valid lesson is selected.");
                    return;
                }

                const xhr = new XMLHttpRequest();
                xhr.open("POST", "createQuestionCont?action=generateAI", true);
                xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
                xhr.onreadystatechange = function () {
                    if (xhr.readyState === 4) {
                        if (xhr.status === 200) {
                            console.log("Response:", xhr.responseText);
                            try {
                                const response = JSON.parse(xhr.responseText);
                                if (response.error) {
                                    alert("Error: " + response.error);
                                } else {
                                    document.getElementById('questionContent').value = response.questionContent || '';
                                    document.getElementById('answer').value = response.answer || '';
                                    document.getElementById('correctAnswer').value = response.correctAnswer || '';
                                }
                            } catch (e) {
                                alert("Error parsing JSON response: " + e.message);
                                console.error("Invalid JSON:", xhr.responseText);
                            }
                        } else {
                            alert("Request failed with status: " + xhr.status);
                        }
                    }
                };

                const params =
                        "level=" + encodeURIComponent(level) +
                        "&lessonId=" + encodeURIComponent(lessonId) +
                        "&isAI=" + encodeURIComponent(isAI);

                xhr.send(params);
            }
        </script>
    </head>
    <body>
        <jsp:include page="navbar.jsp"/>
        <div class="container">
            <div class="row">
                <div class="col-lg-12">
                    <div class="form-container">
                        <h2>Create New Question</h2>
                        <% String message = (String) request.getAttribute("message");
                           String messageType = (String) request.getAttribute("messageType");
                           if (message != null) { %>
                        <p class="<%= messageType.equals("success") ? "success-message" : "error-message" %>"><%= message %></p>
                        <% } %>
                        <form action="createQuestionCont" method="post" onsubmit="return validateForm()">
                            <input type="hidden" name="lessonId" value="${param.lessonId}">
                            <input type="hidden" name="from" value="${param.from}">
                            <input type="hidden" name="chapterId" value="${param.chapterId}">
                            <input type="hidden" name="subjectId" value="${param.subjectId}">
                            <input type="hidden" name="gradeId" value="${param.gradeId}">
                            <input type="hidden" name="isAI" id="isAIInput" value="1">

                            <div class="form-group">
                                <label for="questionLevel">Question Level</label>
                                <select id="questionLevel" name="questionLevel">
                                    <option value="Remember">Remember</option>
                                    <option value="Understand">Understand</option>
                                    <option value="Apply">Apply</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="questionContent">Question Content</label>
                                <textarea id="questionContent" name="questionContent" required></textarea>
                                <p id="questionContentError" class="field-error">Question content cannot be empty.</p>
                            </div>
                            <div class="form-group">
                                <label for="answer">Answer Options (e.g., A) answer1, B) answer2, ...)</label>
                                <input type="text" id="answer" name="answer" required>
                                <p id="answerError" class="field-error">Answer Options must have at least 2 choices, format: A) text, B) text, ...</p>
                            </div>
                            <div class="form-group">
                                <label for="correctAnswer">Correct Answer (e.g., A) answer1, B) answer2, ...)</label>
                                <input type="text" id="correctAnswer" name="correctAnswer" required>
                                <p id="correctAnswerError" class="field-error">Correct Answer must match one option with format (e.g., A) answer 1).</p>
                            </div>
                            <button type="submit" class="submit-btn">Create Question</button>
                        </form>
                        <button class="ai-btn" onclick="generateAIQuestion()">Create Question with AI</button>
                        <% 
                            String chapterIdParam = request.getParameter("chapterId");
                            String subjectIdParam = request.getParameter("subjectId");
                            String gradeIdParam = request.getParameter("gradeId");
                            String lessonIdParam = request.getParameter("lessonId");
                            if (chapterIdParam != null || subjectIdParam != null || gradeIdParam != null || lessonIdParam != null) { %>
                        <form action="editLessonCont" method="get" style="margin-top: 20px;">
                            <input type="hidden" name="chapterId" value="${param.chapterId}">
                            <input type="hidden" name="subjectId" value="${param.subjectId}">
                            <input type="hidden" name="gradeId" value="${param.gradeId}">
                            <input type="hidden" name="lessonId" value="${param.lessonId}">
                            <button type="submit" class="submit-btn" style="background: #6c757d; border-color: #6c757d;">
                                Back to Edit Lesson
                            </button>
                        </form>
                        <% } %>
                    </div>
                </div>
            </div>
        </div>
    </body>
</html>