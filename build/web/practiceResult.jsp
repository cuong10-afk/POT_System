<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Practice Result - ${test.testName}</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <style>
            body {
                background: linear-gradient(145deg, #ffe4e6 0%, #f7fafc 100%), url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="50" height="50" viewBox="0 0 50 50"%3E%3Ccircle cx="25" cy="25" r="2" fill="%23d1d5db" fill-opacity="0.1"/%3E%3C/svg%3E');
                color: #1a202c;
                font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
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
                backdrop-filter: blur(14px);
                border-radius: 32px;
                padding: 48px;
                box-shadow: 0 20px 64px rgba(0, 0, 0, 0.08);
                transition: transform 0.4s ease, box-shadow 0.4s ease;
                position: relative;
                border: 1px solid rgba(255, 255, 255, 0.25);
            }
            .container1:hover {
                transform: translateY(-10px);
                box-shadow: 0 28px 80px rgba(0, 0, 0, 0.12);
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
            .header1 {
                display: flex;
                justify-content: space-between;
                align-items: center;
                margin-bottom: 48px;
                flex-wrap: wrap;
                gap: 16px;
                color: #2b6cb0;
                font-weight: 700;
                font-size: 2.4rem;
                letter-spacing: -0.035em;
                text-transform: capitalize;
                position: relative;
            }
            .header1::after {
                content: '';
                width: 100px;
                height: 5px;
                background: linear-gradient(90deg, #68d391, #2b6cb0);
                margin: 14px 0;
                border-radius: 4px;
            }
            .result-item {
                background: rgba(255, 255, 255, 0.95);
                padding: 32px;
                margin-bottom: 24px;
                border-radius: 18px;
                border: 1px solid rgba(237, 242, 247, 0.6);
                box-shadow: 0 8px 20px rgba(0, 0, 0, 0.07);
                transition: all 0.3s ease;
                animation: slideIn 0.5s ease;
            }
            .result-item:hover {
                transform: translateY(-6px);
                box-shadow: 0 12px 28px rgba(0, 0, 0, 0.1);
            }
            .result-item p {
                margin: 12px 0;
                color: #4a5568;
                font-size: 1rem;
                line-height: 1.6;
                display: flex;
                align-items: center;
                gap: 8px;
            }
            .result-item p strong {
                color: #2d3748;
                font-weight: 600;
            }
            .score-highlight {
                font-size: 1.25rem;
                font-weight: 700;
                color: #2b6cb0;
                background: rgba(43, 108, 176, 0.1);
                padding: 6px 12px;
                border-radius: 10px;
                display: inline-block;
                animation: pulseScore 2s infinite;
            }
            .pass-status {
                font-size: 1.25rem;
                font-weight: 700;
                color: #2b6cb0;
                background: rgba(43, 108, 176, 0.1);
                padding: 6px 12px;
                border-radius: 10px;
                display: inline-block;
            }
            .fail-status {
                font-size: 1.25rem;
                font-weight: 700;
                color: #e53e3e;
                background: rgba(229, 62, 62, 0.1);
                padding: 6px 12px;
                border-radius: 10px;
                display: inline-block;
            }
            @keyframes pulseScore {
                0%, 100% {
                    transform: scale(1);
                }
                50% {
                    transform: scale(1.02);
                }
            }
            .btn1 {
                padding: 14px 28px;
                border: none;
                border-radius: 12px;
                color: #fff;
                font-weight: 600;
                font-size: 1rem;
                text-decoration: none;
                transition: all 0.3s ease;
                cursor: pointer;
                display: inline-flex;
                align-items: center;
                gap: 8px;
                position: relative;
                overflow: hidden;
                text-transform: capitalize;
                box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1), inset 0 -2px 4px rgba(0, 0, 0, 0.05);
            }
            .btn1:focus {
                outline: none;
                box-shadow: 0 0 0 4px rgba(43, 108, 176, 0.3);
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
            }
            .btn-primary1:hover, .btn-primary1:focus {
                background: linear-gradient(90deg, #2c5282, #434190);
                transform: translateY(-2px);
                box-shadow: 0 8px 20px rgba(43, 108, 176, 0.3);
            }
            .error-message1 {
                padding: 24px;
                border-radius: 14px;
                margin-bottom: 24px;
                font-size: 0.95rem;
                color: #744210;
                background: rgba(254, 252, 191, 0.9);
                border: 1px solid #f6e05e;
                text-align: center;
                animation: fadeIn 0.5s ease;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 10px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
            }
            .correct {
                background-color: #d4edda; /* light green */
                padding: 15px;
                margin-bottom: 15px;
                border-radius: 8px;
            }
            .incorrect {
                background-color: #f8d7da; /* light red */
                padding: 15px;
                margin-bottom: 15px;
                border-radius: 8px;
            }
            .question-result p {
                margin: 8px 0;
            }
            @keyframes fadeIn {
                from {
                    opacity: 0;
                    transform: translateY(-12px);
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
            @media (max-width: 1200px) {
                .container1 {
                    padding: 40px;
                }
                .header1 {
                    font-size: 2.2rem;
                }
            }
            @media (max-width: 992px) {
                .container1 {
                    padding: 32px;
                    width: 96%;
                }
                .header1 {
                    font-size: 2rem;
                    flex-direction: column;
                    align-items: flex-start;
                }
                .btn1 {
                    padding: 12px 24px;
                    font-size: 0.95rem;
                }
            }
            @media (max-width: 576px) {
                .container1 {
                    padding: 24px;
                    margin-top: 120px;
                }
                .header1 {
                    font-size: 1.8rem;
                }
                .btn1 {
                    font-size: 0.9rem;
                    padding: 10px 20px;
                }
                .result-item {
                    padding: 24px;
                    font-size: 0.95rem;
                }
                .error-message1 {
                    font-size: 0.9rem;
                    padding: 20px;
                }
            }
            @media (hover: none) {
                .btn1:hover::before, .result-item:hover, .btn-primary1:hover {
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
                Practice Result: ${test.testName}
            </div>
            <c:if test="${not empty error}">
                <p class="error-message1" role="alert">
                    <i class="fas fa-exclamation-circle" aria-hidden="true"></i> ${error}
                </p>
            </c:if>
            <div class="result-item" role="region">
                <p><i class="fas fa-book" aria-hidden="true"></i><strong>Subject:</strong> ${subjectName}</p>
                <p><i class="fas fa-user" aria-hidden="true"></i><strong>Student:</strong> ${user.fullName}</p>
                <p><i class="fas fa-star" aria-hidden="true"></i><strong>Score:</strong> <span class="score-highlight">${attempt.totalScore} / 10</span></p>
                <p><i class="fas fa-check-circle" aria-hidden="true"></i><strong>Pass/Fail:</strong> 
                    <span class="${passFailStatus == 'Pass' ? 'pass-status' : 'fail-status'}">${passFailStatus}</span>
                </p>
                <p><i class="fas fa-clock" aria-hidden="true"></i><strong>Start Time:</strong> ${attempt.startTime}</p>
                <p><i class="fas fa-clock" aria-hidden="true"></i><strong>End Time:</strong> ${attempt.endTime}</p>
                <p><i class="fas fa-check-circle" aria-hidden="true"></i><strong>Status:</strong> ${attempt.status}</p>
                <div style="text-align: center; margin-top: 32px;">
                    <a href="testListStd2?subjectId=${test.subjectId}&gradeId=${gradeId}" class="btn1 btn-primary1" aria-label="Back to test list">
                        <i class="fas fa-arrow-left" aria-hidden="true"></i> Back to Test List
                    </a>
                </div>
            </div>
            <c:if test="${not empty questionResults}">
                <h2 style="color: #2b6cb0; margin-top: 40px;">Question Results</h2>
                <c:forEach var="qr" items="${questionResults}">
                    <div class="question-result ${qr.isCorrect ? 'correct' : 'incorrect'}">
                        <p><strong>Question:</strong> ${qr.questionContent}</p>
                        <p><strong>Your Answer:</strong> ${qr.answerText}</p>
                        <p><strong>Correct Answer:</strong> ${qr.correctAnswer}</p>
                        <p><strong>Status:</strong> ${qr.isCorrect ? 'Correct' : 'Incorrect'}</p>
                    </div>
                </c:forEach>
            </c:if>
        </div>
        <script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.5.3/dist/umd/popper.min.js"></script>
        <script src="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>
        <script>
            // Auto-dismiss error messages
            setTimeout(function () {
                var alerts = document.querySelectorAll('.error-message1');
                alerts.forEach(function (alert) {
                    alert.style.transition = 'opacity 0.5s';
                    alert.style.opacity = '0';
                    setTimeout(function () {
                        alert.remove();
                    }, 500);
                });
            }, 3000);
        </script>
    </body>
</html>