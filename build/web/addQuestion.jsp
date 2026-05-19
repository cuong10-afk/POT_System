<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Thêm Câu Hỏi Mới</title>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
        <style>
            body {
                font-family: 'Roboto', sans-serif;
                margin: 0;
                padding: 0;
                background: linear-gradient(135deg, #6dd5ed, #2193b0);
                min-height: 100vh;
                display: flex;
                justify-content: center;
                align-items: center;
            }
            .container {
                background: #ffffff;
                padding: 50px 60px;
                border-radius: 20px;
                box-shadow: 0 15px 35px rgba(0, 0, 0, 0.25);
                width: 550px;
                max-width: 95%;
                text-align: center;
                animation: fadeIn 0.6s ease;
            }
            @keyframes fadeIn {
                from {
                    opacity: 0;
                    transform: translateY(-30px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }
            h2 {
                color: #2c3e50;
                margin-bottom: 30px;
                font-size: 32px;
                font-weight: bold;
            }
            form {
                width: 100%;
            }
            label {
                display: block;
                margin: 18px 0 8px;
                text-align: left;
                color: #34495e;
                font-weight: bold;
                font-size: 18px;
            }
            input, textarea, select {
                width: 100%;
                padding: 14px 16px;
                margin-bottom: 18px;
                border: 1.5px solid #ccc;
                border-radius: 10px;
                font-size: 16px;
                transition: border-color 0.3s, box-shadow 0.3s;
            }
            input:focus, textarea:focus, select:focus {
                border-color: #2c82c9;
                box-shadow: 0 0 12px rgba(44, 130, 201, 0.4);
                outline: none;
            }
            select {
                cursor: pointer;
                background-color: #f9f9f9;
            }
            button {
                width: 100%;
                padding: 16px;
                background: linear-gradient(135deg, #3498db, #2980b9);
                color: white;
                border: none;
                border-radius: 10px;
                font-size: 18px;
                font-weight: bold;
                cursor: pointer;
                transition: background 0.3s ease;
            }
            button:hover {
                background: linear-gradient(135deg, #2980b9, #1c6ca7);
            }
            button i {
                margin-right: 8px;
            }
            .error {
                color: #e74c3c;
                margin-bottom: 14px;
                font-weight: bold;
                font-size: 16px;
            }
            .error-field {
                border-color: #e74c3c !important;
            }
        </style>
        <script>
            function validateForm() {
                const answer = document.getElementById('answer').value.trim();
                const correctAnswer = document.getElementById('correctAnswer').value.trim();
                const errorDiv = document.getElementById('error');
                errorDiv.innerHTML = '';

                // Validate answer length
                if (answer.length > 500) {
                    errorDiv.innerHTML = 'Tổng độ dài đáp án không được vượt quá 500 ký tự.';
                    document.getElementById('answer').classList.add('error-field');
                    return false;
                }

                // Validate answer format
                const answerRegex = /^[A-Z]\)\s*[^,\s]+(\s*,\s*[A-Z]\)\s*[^,\s]+)*$/;
                if (!answerRegex.test(answer)) {
                    errorDiv.innerHTML = 'Đáp án phải có định dạng như: A) nội dung, B) nội dung, ...';
                    document.getElementById('answer').classList.add('error-field');
                    return false;
                }

                // Ensure at least 2 answers and check individual answer length
                const answers = answer.split(',').map(a => a.trim());
                if (answers.length < 2) {
                    errorDiv.innerHTML = 'Phải có ít nhất 2 đáp án.';
                    document.getElementById('answer').classList.add('error-field');
                    return false;
                }
                for (let ans of answers) {
                    if (ans.length > 100) {
                        errorDiv.innerHTML = 'Mỗi đáp án không được vượt quá 100 ký tự.';
                        document.getElementById('answer').classList.add('error-field');
                        return false;
                    }
                }

                // Validate correctAnswer length
                if (correctAnswer.length > 100) {
                    errorDiv.innerHTML = 'Đáp án đúng không được vượt quá 100 ký tự.';
                    document.getElementById('correctAnswer').classList.add('error-field');
                    return false;
                }

                // Validate correctAnswer
                if (!answers.includes(correctAnswer)) {
                    errorDiv.innerHTML = 'Đáp án đúng phải thuộc danh sách đáp án đã nhập.';
                    document.getElementById('correctAnswer').classList.add('error-field');
                    return false;
                }

                document.getElementById('answer').classList.remove('error-field');
                document.getElementById('correctAnswer').classList.remove('error-field');
                return true;
            }
        </script>
    </head>
    <body>
        <div class="container">
            <h2><i class="fas fa-plus-circle"></i> Thêm Câu Hỏi Mới</h2>
            <div id="error" class="error">${param.error}</div>
            <form action="AddQuestionServlet" method="post" onsubmit="return validateForm()">
                <label for="questionContent">Nội Dung Câu Hỏi</label>
                <textarea id="questionContent" name="questionContent" required rows="5" placeholder="Nhập nội dung câu hỏi..."></textarea>

                <label for="lessonId">Bài Học</label>
                <select id="lessonId" name="lessonId" required>
                    <c:forEach var="lesson" items="${lessons}">
                        <option value="${lesson.lessonId}">${lesson.lessonName} (ID: ${lesson.lessonId})</option>
                    </c:forEach>
                </select>

                <label for="status">Trạng Thái</label>
                <select id="status" name="status">
                    <option value="active">ACTIVE</option>
                    <option value="inactive">INACTIVE</option>
                </select>

                <label for="isAiGenerated">AI Generated</label>
                <select id="isAiGenerated" name="isAiGenerated">
                    <option value="false">NO</option>
                    <option value="true">YES</option>
                </select>

                <label for="answer">Đáp Án (ví dụ: A) 4, B) 5, C) 6, D) 7)</label>
                <input type="text" id="answer" name="answer" required placeholder="Nhập tất cả đáp án...">

                <label for="correctAnswer">Đáp Án Đúng (ví dụ: B) 5)</label>
                <input type="text" id="correctAnswer" name="correctAnswer" required placeholder="Nhập đáp án đúng...">

                <button type="submit"><i class="fas fa-plus"></i> Thêm Câu Hỏi</button>
            </form>
        </div>
    </body>
</html>