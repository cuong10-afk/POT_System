<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <title>Take Test - ${test.testName}</title>
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <style>
        body {
            background: linear-gradient(145deg, #ffe4e6 0%, #f7fafc 100%);
            color: #1a202c;
            font-family: 'Inter', sans-serif;
            margin: 0;
            padding: 0;
            line-height: 1.7;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            overflow-x: hidden;
        }
        .container1 {
            margin-top: 140px;
            margin-bottom: 60px;
            width: 94%;
            max-width: 1440px;
            margin-left: auto;
            margin-right: auto;
            background: rgba(255, 255, 255, 0.85);
            backdrop-filter: blur(12px);
            border-radius: 32px;
            padding: 60px;
            box-shadow: 0 16px 60px rgba(0, 0, 0, 0.06);
            transition: transform 0.4s ease, box-shadow 0.4s ease;
            position: relative;
            overflow: hidden;
            border: 1px solid rgba(255, 255, 255, 0.2);
        }
        .container1::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 6px;
            background: linear-gradient(90deg, #2b6cb0, #68d391, #ed64a6);
            border-radius: 32px 32px 0 0;
        }
        .container1:hover {
            transform: translateY(-12px);
            box-shadow: 0 24px 70px rgba(0, 0, 0, 0.1);
        }
        .header1 {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
            flex-wrap: wrap;
            gap: 20px;
            color: #2b6cb0;
            font-weight: 800;
            font-size: 2.4rem;
            letter-spacing: -0.04em;
            text-transform: capitalize;
            position: relative;
        }
        .header1::after {
            content: '';
            display: block;
            width: 100px;
            height: 5px;
            background: linear-gradient(90deg, #68d391, #2b6cb0);
            margin: 16px 0;
            border-radius: 4px;
        }
        .sticky-header {
            position: sticky;
            top: 20px;
            z-index: 10;
            background: rgba(255, 255, 255, 0.9);
            padding: 20px;
            border-radius: 16px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
            margin-bottom: 24px;
        }
        .sticky-header p {
            font-size: 1.3rem;
            font-weight: 600;
            color: #2d3748;
            margin: 8px 0;
            padding: 8px 12px;
            background: rgba(43, 108, 176, 0.05);
            border-radius: 8px;
        }
        .timer {
            margin-left:20px;
            font-size: 1.25rem;
            font-weight: 600;
            color: #dc3545;
            display: flex;
            align-items: center;
            gap: 8px;
            animation: pulseTimer 2s infinite;
        }
        @keyframes pulseTimer {
            0%, 100% { transform: scale(1); }
            50% { transform: scale(1.02); }
        }
        .progress-container {
            margin-bottom: 24px;
            position: relative;
            display: flex;
            flex-direction: column;
            align-items: center;
        }
        .progress-text {
            font-size: 0.95rem;
            color: #4a5568;
            font-weight: 500;
            margin-bottom: 12px;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .progress-bar {
            width: 100%;
            height: 18px;
            background: #e2e8f0;
            border-radius: 9px;
            overflow: hidden;
            position: relative;
            box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.05);
            border: 1px solid rgba(43, 108, 176, 0.2);
        }
        .progress-fill {
            height: 100%;
            background: linear-gradient(90deg, #2b6cb0 0%, #68d391 50%, #38a169 100%);
            border-radius: 9px;
            transition: width 0.5s ease;
            position: relative;
        }
        .progress-indicator {
            position: absolute;
            top: -30px;
            right: 0;
            transform: translateX(50%);
            background: #2b6cb0;
            color: #fff;
            padding: 4px 8px;
            border-radius: 50%;
            font-size: 0.9rem;
            font-weight: 600;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
        }
        .progress-text .answered-count {
            background: #2b6cb0;
            color: #fff;
            padding: 4px 8px;
            border-radius: 12px;
            font-weight: 600;
        }
        .question-indicators {
            margin-bottom: 24px;
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            justify-content: center;
        }
        .question-indicators a {
            width: 36px;
            height: 36px;
            line-height: 36px;
            text-align: center;
            border-radius: 50%;
            text-decoration: none;
            background: #e9ecef;
            color: #495057;
            font-size: 0.95rem;
            font-weight: 500;
            transition: all 0.3s ease;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
        }
        .question-indicators a.answered {
            background: #68d391;
            color: #fff;
        }
        .question-indicators a:hover {
            background: #2b6cb0;
            color: #fff;
            transform: translateY(-2px);
            box-shadow: 0 6px 12px rgba(43, 108, 176, 0.2);
        }
        .question {
            background: rgba(255, 255, 255, 0.95);
            padding: 30px;
            margin-bottom: 24px;
            border-radius: 18px;
            border: 1px solid rgba(237, 242, 247, 0.5);
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.06);
            transition: all 0.3s ease;
            animation: slideIn 0.4s ease;
        }
        .question:hover {
            transform: translateY(-8px);
            box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
            background: #f7fafc;
        }
        .question h5 {
            font-size: 1.5rem;
            font-weight: 700;
            color: #2d3748;
            margin-bottom: 24px;
            padding: 12px 16px;
            background: rgba(43, 108, 176, 0.05);
            border-radius: 12px;
            display: inline-block;
        }
        .form-check {
            margin: 20px 0;
            display: flex;
            align-items: center;
            gap: 16px;
            padding: 12px;
            border-radius: 8px;
            transition: background 0.2s ease;
            animation: fadeInOption 0.3s ease forwards;
        }
        .form-check:hover {
            background: rgba(43, 108, 176, 0.05);
        }
        .form-check-input {
            appearance: none;
            width: 24px;
            height: 24px;
            border: 2px solid #2b6cb0;
            border-radius: 50%;
            background: #fff;
            cursor: pointer;
            transition: all 0.3s ease;
        }
        .form-check-input:checked {
            background: #2b6cb0;
            border-color: #2b6cb0;
            background-image: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="%23fff"%3E%3Cpath fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"/%3E%3C/svg%3E');
            background-size: 16px;
            background-position: center;
            background-repeat: no-repeat;
        }
        .form-check-label {
            font-size: 1.1rem;
            color: #4a5568;
            cursor: pointer;
            transition: color 0.2s ease;
        }
        .form-check:hover .form-check-label {
            color: #2b6cb0;
        }
        .btn-group1 {
            display: flex;
            gap: 20px;
            align-items: center;
            justify-content: center;
            margin-top: 32px;
            flex-wrap: wrap;
        }
        .btn1 {
            padding: 16px 32px;
            border: none;
            border-radius: 16px;
            color: #ffffff;
            font-weight: 600;
            font-size: 1.05rem;
            text-decoration: none;
            transition: all 0.3s ease;
            cursor: pointer;
            display: inline-flex;
            align-items: center;
            gap: 12px;
            position: relative;
            overflow: hidden;
            text-transform: capitalize;
            box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
        }
        .btn1:focus {
            outline: none;
            box-shadow: 0 0 0 5px rgba(43, 108, 176, 0.25);
        }
        .btn1::before {
            content: '';
            position: absolute;
            top: 0;
            left: -100%;
            width: 100%;
            height: 100%;
            background: rgba(255, 255, 255, 0.3);
            transition: left 0.4s ease;
        }
        .btn1:hover::before {
            left: 100%;
        }
        .btn1:disabled {
            background: #d1d5db;
            cursor: not-allowed;
            box-shadow: none;
        }
        .btn-primary1 {
            background: linear-gradient(90deg, #2b6cb0, #4c51bf);
        }
        .btn-primary1:hover, .btn-primary1:focus {
            background: linear-gradient(90deg, #2c5282, #434190);
            transform: translateY(-4px);
            box-shadow: 0 10px 24px rgba(43, 108, 176, 0.4);
        }
        .btn-success1 {
            background: linear-gradient(90deg, #28a745, #68d391);
        }
        .btn-success1:hover, .btn-success1:focus {
            background: linear-gradient(90deg, #218838, #38a169);
            transform: translateY(-4px);
            box-shadow: 0 10px 24px rgba(40, 167, 69, 0.3);
        }
        .btn-secondary1 {
            background: linear-gradient(90deg, #718096, #a0aec0);
        }
        .btn-secondary1:hover, .btn-secondary1:focus {
            background: linear-gradient(90deg, #5a6978, #718096);
            transform: translateY(-4px);
            box-shadow: 0 10px 24px rgba(113, 128, 150, 0.4);
        }
        .error-message1 {
            padding: 30px;
            border-radius: 18px;
            margin-bottom: 40px;
            font-size: 1.05rem;
            color: #744210;
            background: rgba(254, 252, 191, 0.9);
            border: 1px solid #f6e05e;
            text-align: center;
            animation: fadeIn 0.5s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 15px;
        }
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(-20px); }
            to { opacity: 1; transform: translateY(0); }
        }
        @keyframes slideIn {
            from { opacity: 0; transform: translateX(-30px); }
            to { opacity: 1; transform: translateX(0); }
        }
        @keyframes fadeInOption {
            from { opacity: 0; transform: translateY(10px); }
            to { opacity: 1; transform: translateY(0); }
        }
        @media (max-width: 1200px) {
            .container1 { padding: 50px; }
            .header1 { font-size: 2.2rem; }
            .question h5 { font-size: 1.4rem; }
            .sticky-header p { font-size: 1.2rem; }
        }
        @media (max-width: 992px) {
            .container1 { padding: 40px; width: 96%; }
            .header1 { font-size: 2rem; flex-direction: column; align-items: flex-start; }
            .btn1 { padding: 14px 28px; font-size: 1rem; }
            .btn-group1 { flex-direction: column; gap: 12px; }
            .question { padding: 25px; }
            .sticky-header p { font-size: 1.15rem; }
        }
        @media (max-width: 576px) {
            .container1 { padding: 30px; margin-top: 120px; }
            .header1 { font-size: 1.8rem; }
            .btn1 { font-size: 0.95rem; padding: 14px; }
            .question { padding: 20px; font-size: 0.95rem; }
            .question h5 { font-size: 1.25rem; }
            .form-check-label { font-size: 0.95rem; }
            .form-check-input { width: 20px; height: 20px; }
            .progress-bar { height: 14px; }
            .sticky-header p { font-size: 1rem; }
        }
        @media (hover: none) {
            .btn1:hover::before, .question:hover, .btn-primary1:hover, .btn-success1:hover, .btn-secondary1:hover {
                transform: none;
                box-shadow: none;
            }
        }
    </style>
</head>
<body>
    <%@include file="navbar.jsp" %>
    <div class="container1" role="main">
        <div class="header1">
            Take Test: ${test.testName}
        </div>
        <c:if test="${not empty error}">
            <p class="error-message1" role="alert">
                <i class="fas fa-exclamation-circle" aria-hidden="true"></i> ${error}
            </p>
        </c:if>
        <div class="card" role="region">
            <div class="card-body">
                <div class="sticky-header">
                    <p><strong>Subject:</strong> ${subjectName}</p>
                    <p><strong>Student:</strong> ${user.fullName}</p>
                    <div class="timer"><i class="fas fa-clock" aria-hidden="true"></i> Time Remaining: <span id="time"></span></div>
                    <div class="progress-container">
                        <p class="progress-text">
                            Answered: <span class="answered-count">${answeredCount}</span> / ${questions.size()}
                        </p>
                        <div class="progress-bar">
                            <div class="progress-fill" style="width: ${((answeredCount * 100) / questions.size())}%;">
                                <span class="progress-indicator">Answered ${answeredCount}/${questions.size()}</span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="question-indicators">
                    <c:forEach var="i" begin="0" end="${questions.size() - 1}">
                        <a href="?testId=${test.testId}&subjectId=${subjectId}&gradeId=${gradeId}&current=${i}"
                           class="${answered[i] ? 'answered' : ''}" aria-label="Question ${i + 1}">${i + 1}</a>
                    </c:forEach>
                </div>
                <form method="post" id="testForm" aria-label="Test form">
                    <input type="hidden" name="testId" value="${test.testId}">
                    <input type="hidden" name="subjectId" value="${subjectId}">
                    <input type="hidden" name="gradeId" value="${gradeId}">
                    <input type="hidden" name="current" value="${currentIndex}">
                    <input type="hidden" name="attemptId" value="${attempt.attemptId}">
                    <div class="question">
                        <h5><strong>Question ${currentIndex + 1}:</strong> ${currentQuestion.questionContent}</h5>
                        <c:forEach var="option" items="${options}" varStatus="loop">
                            <div class="form-check" style="--i:${loop.index}">
                                <input class="form-check-input" type="radio" name="answer"
                                       value="${option}"
                                       ${selectedAnswer == option ? 'checked' : ''}
                                       id="option_${option.substring(0,1)}" aria-label="Option ${option.substring(0,1)}">
                                <label class="form-check-label" for="option_${option.substring(0,1)}">${option}</label>
                            </div>
                        </c:forEach>
                    </div>
                    <div class="btn-group1">
                        <button type="submit" name="action" value="previous"
                                class="btn1 btn-secondary1" ${currentIndex == 0 ? 'disabled' : ''} aria-label="Previous question">
                            <i class="fas fa-arrow-left" aria-hidden="true"></i> Previous
                        </button>
                        <button type="submit" name="action" value="next"
                                class="btn1 btn-primary1" ${currentIndex == questions.size() - 1 ? 'disabled' : ''} aria-label="Next question">
                            <i class="fas fa-arrow-right" aria-hidden="true"></i> Next
                        </button>
                        <button type="submit" name="action" value="submit"
                                class="btn1 btn-success1" aria-label="Submit test">
                            <i class="fas fa-check" aria-hidden="true"></i> Submit
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
    <script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.5.3/dist/umd/popper.min.js"></script>
    <script src="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>
    <script>
        var remainingSeconds = ${remainingSeconds};
        function updateTimer() {
            remainingSeconds--;
            if (remainingSeconds <= 0) {
                clearInterval(timer);
                document.getElementById("testForm").submit();
            } else {
                var minutes = Math.floor(remainingSeconds / 60);
                var seconds = remainingSeconds % 60;
                document.getElementById("time").innerText = minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
            }
        }
        var timer = setInterval(updateTimer, 1000);
        updateTimer();

        setTimeout(function() {
            var alerts = document.querySelectorAll('.error-message1');
            alerts.forEach(function(alert) {
                alert.style.transition = 'opacity 0.5s';
                alert.style.opacity = '0';
                setTimeout(function() { alert.remove(); }, 500);
            });
        }, 3000);
    </script>
</body>
</html>