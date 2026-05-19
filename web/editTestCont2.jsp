<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Edit Test - Cyborg</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <style>
            body {
                background: linear-gradient(145deg, #e2e8f0 0%, #f7fafc 100%);
                color: #1a202c;
                font-family: 'Inter', sans-serif;
                margin: 0;
                padding: 0;
                line-height: 1.7;
                min-height: 100vh;
                display: flex;
                flex-direction: column;
                overflow-x: hidden;
                -webkit-font-smoothing: antialiased;
                -moz-osx-font-smoothing: grayscale;
            }
            .container1 {
                margin-top: 140px;
                margin-bottom: 60px;
                width: 94%;
                max-width: 1440px;
                margin-left: auto;
                margin-right: auto;
                background: #ffffff;
                border-radius: 28px;
                padding: 60px;
                box-shadow: 0 14px 50px rgba(0, 0, 0, 0.05);
                transition: transform 0.4s ease, box-shadow 0.4s ease;
                position: relative;
                overflow: hidden;
            }
            .container1::before {
                content: '';
                position: absolute;
                top: 0;
                left: 0;
                width: 100%;
                height: 6px;
                background: linear-gradient(90deg, #2b6cb0, #68d391, #ed64a6);
                border-radius: 28px 28px 0 0;
            }
            .container1:hover {
                transform: translateY(-10px);
                box-shadow: 0 20px 60px rgba(0, 0, 0, 0.08);
            }
            .header1 {
                margin-bottom: 50px;
                color: #2b6cb0;
                font-weight: 800;
                font-size: 2.2rem;
                text-align: center;
                letter-spacing: -0.03em;
                text-transform: capitalize;
                position: relative;
            }
            .header1::after {
                content: '';
                display: block;
                width: 80px;
                height: 4px;
                background: linear-gradient(90deg, #68d391, #2b6cb0);
                margin: 12px auto;
                border-radius: 3px;
            }
            .btn1 {
                padding: 14px 30px;
                border: none;
                border-radius: 14px;
                color: #ffffff;
                font-weight: 600;
                font-size: 1rem;
                text-decoration: none;
                transition: all 0.3s ease;
                cursor: pointer;
                display: inline-flex;
                align-items: center;
                gap: 12px;
                position: relative;
                overflow: hidden;
                text-transform: capitalize;
            }
            .btn1:focus {
                outline: none;
                box-shadow: 0 0 0 4px rgba(43, 108, 176, 0.2);
            }
            .btn1::before {
                content: '';
                position: absolute;
                top: 0;
                left: -100%;
                width: 100%;
                height: 100%;
                background: rgba(255, 255, 255, 0.25);
                transition: left 0.4s ease;
            }
            .btn1:hover::before {
                left: 100%;
            }
            .btn-primary1 {
                background: linear-gradient(90deg, #2b6cb0, #4c51bf);
                box-shadow: 0 4px 16px rgba(43, 108, 176, 0.25);
            }
            .btn-primary1:hover, .btn-primary1:focus {
                background: linear-gradient(90deg, #2c5282, #434190);
                box-shadow: 0 8px 20px rgba(43, 108, 176, 0.35);
                transform: translateY(-4px);
            }
            .btn-secondary1 {
                background: linear-gradient(90deg, #718096, #a0aec0);
            }
            .btn-secondary1:hover, .btn-secondary1:focus {
                background: linear-gradient(90deg, #5a6978, #718096);
                transform: translateY(-4px);
            }
            .btn-danger1 {
                background: linear-gradient(90deg, #e53e3e, #f56565);
            }
            .btn-danger1:hover, .btn-danger1:focus {
                background: linear-gradient(90deg, #c53030, #e53e3e);
                transform: translateY(-4px);
            }
            .btn1:disabled {
                background: #e2e8f0;
                color: #a0aec0;
                cursor: not-allowed;
                box-shadow: none;
            }
            .form-group1 {
                margin-bottom: 35px;
            }
            .form-group1 label {
                font-weight: 600;
                color: #2d3748;
                font-size: 1.05rem;
                margin-bottom: 12px;
                display: block;
                transition: color 0.3s ease;
            }
            .form-group1 label:hover {
                color: #2b6cb0;
            }
            .form-control1 {
                width: 100%;
                padding: 16px;
                border: 1px solid #e2e8f0;
                border-radius: 12px;
                font-size: 1rem;
                transition: all 0.3s ease;
                background: #f9fafb;
                box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.02);
            }
            .form-control1:focus {
                outline: none;
                border-color: #2b6cb0;
                box-shadow: 0 0 0 4px rgba(43, 108, 176, 0.15);
                background: #ffffff;
            }
            .form-control1::placeholder {
                color: #a0aec0;
                font-weight: 400;
            }
            .question-list1 {
                max-height: 500px;
                overflow-y: auto;
                border: 1px solid #edf2f7;
                padding: 25px;
                border-radius: 18px;
                background: #f9fafb;
                scrollbar-width: thin;
                scrollbar-color: #a0aec0 #edf2f7;
            }
            .question-list1::-webkit-scrollbar {
                width: 12px;
            }
            .question-list1::-webkit-scrollbar-track {
                background: #edf2f7;
                border-radius: 14px;
            }
            .question-list1::-webkit-scrollbar-thumb {
                background: #a0aec0;
                border-radius: 14px;
                transition: background 0.3s ease;
            }
            .question-list1::-webkit-scrollbar-thumb:hover {
                background: #718096;
            }
            .question-item1 {
                padding: 25px;
                margin-bottom: 20px;
                background: #ffffff;
                border-radius: 14px;
                box-shadow: 0 5px 12px rgba(0, 0, 0, 0.05);
                font-size: 0.95rem;
                transition: all 0.3s ease;
                position: relative;
                overflow: hidden;
                animation: slideIn 0.3s ease;
            }
            .question-item1:hover {
                transform: translateY(-6px);
                box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
                background: #f7fafc;
            }
            .question-item1 p {
                margin: 12px 0;
                color: #4a5568;
                font-size: 0.95rem;
                line-height: 1.5;
            }
            .question-item1 input[type="checkbox"] {
                transform: scale(1.4);
                margin-top: 12px;
                cursor: pointer;
                accent-color: #2b6cb0;
            }
            .search-bar1 {
                display: flex;
                gap: 20px;
                margin-bottom: 30px;
                flex-wrap: wrap;
                align-items: center;
            }
            .search-bar1 input, .search-bar1 select {
                padding: 16px;
                border: 1px solid #e2e8f0;
                border-radius: 12px;
                font-size: 1rem;
                background: #f9fafb;
                transition: all 0.3s ease;
                flex: 1;
                min-width: 160px;
            }
            .search-bar1 input:focus, .search-bar1 select:focus {
                outline: none;
                border-color: #2b6cb0;
                box-shadow: 0 0 0 4px rgba(43, 108, 176, 0.15);
                background: #ffffff;
            }
            .search-bar1 input::placeholder {
                color: #a0aec0;
            }
            .alert1 {
                padding: 25px;
                border-radius: 14px;
                margin-bottom: 30px;
                font-size: 1rem;
                display: flex;
                align-items: center;
                gap: 15px;
                animation: fadeIn 0.5s ease;
            }
            .alert-success1 {
                background: #e6fffa;
                color: #1c4532;
                border: 1px solid #b7ebde;
            }
            .alert-danger1 {
                background: #fefcbf;
                color: #744210;
                border: 1px solid #f6e05e;
            }
            @keyframes fadeIn {
                from {
                    opacity: 0;
                    transform: translateY(-15px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }
            @keyframes slideIn {
                from {
                    opacity: 0;
                    transform: translateX(-20px);
                }
                to {
                    opacity: 1;
                    transform: translateX(0);
                }
            }
            .row1 {
                display: flex;
                flex-wrap: wrap;
                gap: 50px;
                margin-bottom: 50px;
            }
            .col-left1, .col-right1 {
                flex: 1;
                min-width: 450px;
            }
            @media (max-width: 1200px) {
                .col-left1, .col-right1 {
                    min-width: 400px;
                }
                .container1 {
                    padding: 40px;
                }
                .header1 {
                    font-size: 2rem;
                }
            }
            @media (max-width: 992px) {
                .col-left1, .col-right1 {
                    flex: 0 0 100%;
                }
                .container1 {
                    padding: 35px;
                    width: 96%;
                }
                .header1 {
                    font-size: 1.8rem;
                }
                .btn1 {
                    padding: 12px 24px;
                    font-size: 0.95rem;
                }
            }
            @media (max-width: 576px) {
                .container1 {
                    padding: 25px;
                    margin-top: 110px;
                }
                .header1 {
                    font-size: 1.6rem;
                }
                .form-control1, .search-bar1 input, .search-bar1 select {
                    font-size: 0.9rem;
                    padding: 14px;
                }
                .question-item1 {
                    padding: 20px;
                    font-size: 0.9rem;
                }
                .btn1 {
                    padding: 10px 20px;
                    font-size: 0.9rem;
                }
                .search-bar1 {
                    gap: 12px;
                }
                .col-left1, .col-right1 {
                    min-width: 100%;
                }
            }
            @media (hover: none) {
                .btn1:hover::before, .question-item1:hover, .btn-primary1:hover, .btn-secondary1:hover, .btn-danger1:hover {
                    transform: none;
                    box-shadow: none;
                }
            }
        </style>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="container1" role="main">
            <h2 class="header1">Edit Test: ${requestScope.test.testName}</h2>

            <c:if test="${not empty requestScope.success}">
                <div class="alert1 alert-success1" role="alert">
                    <i class="fas fa-check-circle" aria-hidden="true"></i> ${requestScope.success}
                </div>
            </c:if>
            <c:if test="${not empty requestScope.error}">
                <div class="alert1 alert-danger1" role="alert">
                    <i class="fas fa-exclamation-circle" aria-hidden="true"></i> ${requestScope.error}
                </div>
            </c:if>

            <c:if test="${not empty param.testId && not empty param.subjectId && not empty param.gradeId}">
                <form action="${pageContext.request.contextPath}/editTestCont2" method="post" aria-label="Edit Test Form">
                    <input type="hidden" name="testId" value="${param.testId}">
                    <input type="hidden" name="subjectId" value="${param.subjectId}">
                    <input type="hidden" name="gradeId" value="${param.gradeId}">

                    <div class="row1">
                        <div class="col-left1">
                            <div class="form-group1">
                                <label>Test Name:</label>
                                <input 
                                    type="text" 
                                    class="form-control1" 
                                    id="testName" 
                                    name="testName" 
                                    required 
                                    placeholder="Enter test name" 
                                    aria-required="true"
                                    value="${requestScope.test.testName}">
                            </div>

                            <div class="form-group1">
                                <label for="duration">Duration (minutes):</label>
                                <input type="number" class="form-control1" id="duration" name="duration" min="1" value="${requestScope.test.duration}" required placeholder="Enter duration" aria-required="true" oninput="this.value = this.value.replace(/[^0-9]/g, '');">
                            </div>
                            <div class="form-group1">
                                <label for="selectedQuestions">Selected Questions:</label>
                                <div class="question-list1" id="selectedQuestions" role="list" aria-label="Selected Questions">
                                    <c:forEach var="question" items="${requestScope.selectedQuestions}">
                                        <div class="question-item1" data-question-id="${question.questionId}" role="listitem">
                                            <input type="hidden" name="questionIds" value="${question.questionId}">
                                            <p><strong>Question:</strong> ${question.questionContent}</p>
                                            <p><strong>Answer:</strong> ${question.answer}</p>
                                            <p><strong>Correct Answer:</strong> ${question.correctAnswer}</p>
                                            <button type="button" class="btn1 btn-danger1" onclick="removeQuestion(${question.questionId})" aria-label="Remove question ${question.questionId}">
                                                <i class="fas fa-trash" aria-hidden="true"></i> Remove
                                            </button>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                        <div class="col-right1">
                            <div class="form-group1">
                                <label for="availableQuestions">Available Questions:</label>
                                <div class="search-bar1" role="search">
                                    <input type="text" id="searchTerm" placeholder="Search questions..." class="form-control1" aria-label="Search questions">
                                    <select id="chapterFilter" class="form-control1" aria-label="Filter by chapter">
                                        <option value="">All Chapters</option>
                                        <c:forEach var="chapter" items="${requestScope.chapters}">
                                            <option value="${chapter.chapterId}">${chapter.chapterName}</option>
                                        </c:forEach>
                                    </select>
                                    <select id="levelFilter" class="form-control1" aria-label="Filter by level">
                                        <option value="">All Levels</option>
                                        <option value="Remember">Remember</option>
                                        <option value="Understand">Understand</option>
                                        <option value="Apply">Apply</option>
                                    </select>
                                    <button type="button" class="btn1 btn-primary1" onclick="searchQuestions()" aria-label="Search questions">
                                        <i class="fas fa-search" aria-hidden="true"></i> Search
                                    </button>
                                </div>
                                <div class="question-list1" id="availableQuestions" role="list" aria-label="Available Questions">
                                    <c:forEach var="question" items="${requestScope.availableQuestions}">
                                        <div class="question-item1" data-question-id="${question.questionId}" role="listitem">
                                            <p><strong>Question:</strong> ${question.questionContent}</p>
                                            <p><strong>Answer:</strong> ${question.answer}</p>
                                            <p><strong>Correct Answer:</strong> ${question.correctAnswer}</p>
                                            <input type="checkbox" name="availableQuestionIds" value="${question.questionId}" aria-label="Select question ${question.questionId}">
                                        </div>
                                    </c:forEach>
                                </div>
                                <button type="button" class="btn1 btn-primary1" onclick="addSelectedQuestions()" aria-label="Add selected questions">
                                    <i class="fas fa-plus" aria-hidden="true"></i> Add Selected Questions
                                </button>
                            </div>
                        </div>
                    </div>

                    <div style="text-align: center; margin-top: 40px;">
                        <button type="submit" class="btn1 btn-primary1" aria-label="Save test">
                            <i class="fas fa-save" aria-hidden="true"></i> Save Test
                        </button>
                        <a href="${pageContext.request.contextPath}/testListCont2?subjectId=${param.subjectId}&gradeId=${param.gradeId}" class="btn1 btn-secondary1" aria-label="Back to tests">
                            <i class="fas fa-arrow-left" aria-hidden="true"></i> Back to Tests
                        </a>
                    </div>
                </form>

                <script>
                    function searchQuestions() {
                        var searchButton = document.querySelector('.btn1.btn-primary1[onclick="searchQuestions()"]');
                        searchButton.disabled = true;
                        searchButton.innerHTML = '<i class="fas fa-spinner fa-spin" aria-hidden="true"></i> Searching...';

                        var searchTerm = document.getElementById('searchTerm').value;
                        var chapterId = document.getElementById('chapterFilter').value;
                        var level = document.getElementById('levelFilter').value;
                        var subjectId = '${param.subjectId}';
                        var xhr = new XMLHttpRequest();
                        xhr.open('GET', '${pageContext.request.contextPath}/searchQuestions?searchTerm=' +
                                encodeURIComponent(searchTerm) + '&subjectId=' + subjectId +
                                '&chapterId=' + chapterId + '&level=' + encodeURIComponent(level), true);
                        xhr.onload = function () {
                            if (xhr.status === 200) {
                                var questions = JSON.parse(xhr.responseText);
                                var html = '';
                                questions.forEach(function (q) {
                                    var isSelected = document.querySelector('#selectedQuestions .question-item1[data-question-id="' + q.questionId + '"]');
                                    if (!isSelected) {
                                        html += '<div class="question-item1" data-question-id="' + q.questionId + '" role="listitem">' +
                                                '<p><strong>Question:</strong> ' + q.questionContent + '</p>' +
                                                '<p><strong>Answer:</strong> ' + q.answer + '</p>' +
                                                '<p><strong>Correct Answer:</strong> ' + q.correctAnswer + '</p>' +
                                                '<input type="checkbox" name="availableQuestionIds" value="' + q.questionId + '" aria-label="Select question ' + q.questionId + '">' +
                                                '</div>';
                                    }
                                });
                                document.getElementById('availableQuestions').innerHTML = html;
                            }
                            searchButton.disabled = false;
                            searchButton.innerHTML = '<i class="fas fa-search" aria-hidden="true"></i> Search';
                        };
                        xhr.onerror = function () {
                            searchButton.disabled = false;
                            searchButton.innerHTML = '<i class="fas fa-search" aria-hidden="true"></i> Search';
                        };
                        xhr.send();
                    }

                    function addSelectedQuestions() {
                        var checkboxes = document.querySelectorAll('#availableQuestions input[name="availableQuestionIds"]:checked');
                        var selectedQuestions = document.getElementById('selectedQuestions');
                        checkboxes.forEach(function (checkbox) {
                            var questionDiv = checkbox.parentElement;
                            var questionId = checkbox.value;
                            var newHtml = questionDiv.outerHTML.replace(
                                    '<input type="checkbox" name="availableQuestionIds" value="' + questionId + '" aria-label="Select question ' + questionId + '">',
                                    '<input type="hidden" name="questionIds" value="' + questionId + '">' +
                                    '<button type="button" class="btn1 btn-danger1" onclick="removeQuestion(' + questionId + ')" aria-label="Remove question ' + questionId + '"><i class="fas fa-trash" aria-hidden="true"></i> Remove</button>'
                                    );
                            selectedQuestions.innerHTML += newHtml;
                            checkbox.checked = false;
                        });
                    }

                    function removeQuestion(questionId) {
                        var questionItems = document.querySelectorAll('#selectedQuestions .question-item1');
                        questionItems.forEach(function (item) {
                            if (item.getAttribute('data-question-id') === questionId.toString()) {
                                item.remove();
                            }
                        });
                        searchQuestions();
                    }

                    setTimeout(function () {
                        var alerts = document.querySelectorAll('.alert1');
                        alerts.forEach(function (alert) {
                            alert.style.transition = 'opacity 0.5s';
                            alert.style.opacity = '0';
                            setTimeout(function () {
                                alert.remove();
                            }, 500);
                        });
                    }, 3000);
                </script>
            </c:if>

            <c:if test="${empty param.testId || empty param.subjectId || empty param.gradeId}">
                <p style="color: #e53e3e; text-align: center; font-weight: 600; font-size: 1.2rem; padding: 25px; background: #fefcbf; border-radius: 14px;" role="alert">
                    <i class="fas fa-exclamation-triangle" aria-hidden="true"></i> Missing test, subject, or grade information.
                </p>
            </c:if>

        </div>
    </body>
</html>