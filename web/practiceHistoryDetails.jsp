<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chi tiết lịch sử thực hành</title>
    <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body {
            font-family: 'Roboto', sans-serif;
            background-color: #F9E4E8;
            padding: 20px;
        }
        .container {
            width: 80%;
            margin: 0 auto;
        }
        .content-container {
            margin-top: 150px;
            padding: 40px;
            background-color: #FFFFFF;
            border-radius: 20px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        h1 {
            font-size: 36px;
            color: #000000;
            text-align: center;
            margin-bottom: 30px;
        }
        .alert {
            text-align: center;
            margin-bottom: 20px;
        }
        .alert.error {
            color: red;
        }
        .question-card {
            background-color: #FDECEF;
            padding: 20px;
            border-radius: 15px;
            margin-bottom: 20px;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
        }
        .question-card h3 {
            color: #000000;
            font-size: 18px;
            margin-bottom: 10px;
        }
        .question-card p {
            color: #4A4A4A;
            margin: 5px 0;
            font-size: 14px;
        }
        .correct {
            color: green;
            font-weight: bold;
        }
        .incorrect {
            color: red;
            font-weight: bold;
        }
        .btn-pink {
            background-color: #F06292;
            color: white;
            border-radius: 20px;
            padding: 10px 20px;
            font-weight: bold;
            border: none;
            cursor: pointer;
            text-decoration: none;
            display: inline-block;
            margin-right: 10px;
        }
        .btn-pink:hover {
            background-color: #EC407A;
        }
        .report-form {
            display: none;
            background-color: #fff;
            padding: 15px;
            border-radius: 10px;
            margin-top: 10px;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
        }
        .report-form textarea {
            width: 100%;
            padding: 10px;
            border-radius: 10px;
            border: 1px solid #ccc;
            font-size: 14px;
            resize: vertical;
        }
        .btn-cancel {
            background-color: #6c757d;
            color: white;
            border-radius: 20px;
            padding: 10px 20px;
            font-weight: bold;
            border: none;
            cursor: pointer;
            margin-right: 10px;
        }
        .btn-cancel:hover {
            background-color: #5a6268;
        }
    </style>
    <script>
        function toggleReportForm(questionId) {
            const form = document.getElementById('report-form-' + questionId);
            form.style.display = form.style.display === 'none' ? 'block' : 'none';
        }
    </script>
</head>
<body>
    <%@include file="navbar.jsp" %>
    <div class="container">
        <div class="content-container">
            <h1>CHI TIẾT LỊCH SỬ THỰC HÀNH</h1>
            <button onclick="history.back()" class="btn-pink">Quay lại</button>
            <c:if test="${not empty error}">
                <div class="alert error">${error}</div>
            </c:if>
            <c:if test="${empty error}">
                <div class="question-card">
                    <h3>Thông tin phiên thực hành</h3>
                    <p>ID phiên: ${attempt.attemptId}</p>
                    <p>ID bài kiểm tra: ${attempt.testId}</p>
                    <p>Thời gian bắt đầu: ${attempt.startTime}</p>
                    <p>Thời gian kết thúc: ${attempt.endTime}</p>
                    <p>Trạng thái: ${attempt.status}</p>
                    <p>Tổng điểm: ${attempt.totalScore}</p>
                </div>
                <h3>Danh sách câu hỏi</h3>
                <c:if test="${empty results || empty questions}">
                    <div class="alert error">Không có câu hỏi nào cho phiên thực hành này.</div>
                </c:if>
                <c:forEach var="result" items="${results}" varStatus="loop">
                    <div class="question-card">
                        <h3>Câu hỏi ${loop.index + 1}</h3>
                        <p>Nội dung: ${questions[loop.index].questionContent}</p>
                        <p>Đáp án của bạn: ${result.answerText}</p>
                        <p>Đáp án đúng: ${questions[loop.index].correctAnswer}</p>
                        <p>Kết quả: <span class="${result.isCorrect ? 'correct' : 'incorrect'}">${result.isCorrect ? 'Đúng' : 'Sai'}</span></p>
                        <button onclick="toggleReportForm(${questions[loop.index].questionId})" class="btn-pink">Báo cáo</button>
                        <div id="report-form-${questions[loop.index].questionId}" class="report-form">
                            <form action="ReportQuestionServlet" method="get">
                                <input type="hidden" name="questionId" value="${questions[loop.index].questionId}">
                                <input type="hidden" name="attemptId" value="${attempt.attemptId}">
                                <div>
                                    <label for="reportContent-${questions[loop.index].questionId}">Nội dung báo cáo:</label>
                                    <textarea id="reportContent-${questions[loop.index].questionId}" name="reportContent" rows="4" required></textarea>
                                </div>
                                <button type="button" onclick="toggleReportForm(${questions[loop.index].questionId})" class="btn-cancel">Hủy</button>
                                <button type="submit" class="btn-pink">Gửi</button>
                            </form>
                        </div>
                    </div>
                </c:forEach>
            </c:if>
            
        </div>
    </div>
</body>
</html>