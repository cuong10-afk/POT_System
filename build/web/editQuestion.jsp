<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Chỉnh Sửa Câu Hỏi</title>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
        <style>
            body {
                font-family: 'Roboto', sans-serif;
                margin: 0;
                padding: 0;
                background: linear-gradient(135deg, #b3ffe2, #b2ebf2);
                min-height: 100vh;
                display: flex;
                justify-content: center;
                align-items: center;
            }
            .container {
                background: white;
                padding: 40px 50px;
                border-radius: 15px;
                box-shadow: 0 12px 30px rgba(0, 0, 0, 0.2);
                width: 600px;
                max-width: 90%;
                text-align: center;
                animation: fadeIn 0.5s ease;
            }
            @keyframes fadeIn {
                from {
                    opacity: 0;
                    transform: translateY(-20px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }
            h2 {
                color: #00695c;
                margin-bottom: 25px;
                font-size: 28px;
                font-weight: bold;
            }
            form {
                width: 100%;
            }
            label {
                display: block;
                margin: 16px 0 8px;
                text-align: left;
                color: #00796b;
                font-weight: bold;
                font-size: 16px;
            }
            input, textarea, select {
                width: 100%;
                padding: 12px 14px;
                margin-bottom: 18px;
                border: 1px solid #ccc;
                border-radius: 8px;
                font-size: 16px;
                transition: border-color 0.3s;
                color: #37474f;
                background: #f9f9f9;
            }
            input:focus, textarea:focus, select:focus {
                border-color: #26a69a;
                outline: none;
                box-shadow: 0 0 8px rgba(38, 166, 154, 0.4);
                background: #fff;
            }
            button {
                width: 100%;
                padding: 14px;
                background: #26a69a;
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 18px;
                font-weight: bold;
                cursor: pointer;
                transition: background 0.3s ease;
            }
            button:hover {
                background: #00897b;
            }
            .error {
                color: #d32f2f;
                margin-bottom: 12px;
                font-weight: bold;
                font-size: 14px;
            }
            select {
                cursor: pointer;
            }
            select option {
                font-size: 16px;
                color: #37474f;
            }
            .error-field {
                border-color: #d32f2f !important;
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
            <h2>Chỉnh Sửa Câu Hỏi</h2>

            <div id="error" class="error">${error}</div>

            <c:if test="${not empty error}">
                <div class="error">${error}</div>
            </c:if>

            <c:if test="${empty error}">
                <form action="EditQuestionServlet" method="post" onsubmit="return validateForm()">
                    <input type="hidden" name="questionId" value="${question.questionId}">

                    <label for="questionContent">Nội Dung Câu Hỏi</label>
                    <textarea id="questionContent" name="questionContent" required rows="5" placeholder="Nhập nội dung câu hỏi...">${question.questionContent}</textarea>

                    <label for="lessonId">Bài Học</label>
                    <select id="lessonId" name="lessonId" required>
                        <c:forEach var="lesson" items="${lessons}">
                            <option value="${lesson.lessonId}" ${lesson.lessonId == question.lessonId ? 'selected' : ''}>
                                ${lesson.lessonName} (ID: ${lesson.lessonId})
                            </option>
                        </c:forEach>
                    </select>

                    <label for="status">Trạng Thái</label>
                    <select id="status" name="status">
                        <option value="active" ${question.status == 'active' ? 'selected' : ''}>ACTIVE</option>
                        <option value="inactive" ${question.status == 'inactive' ? 'selected' : ''}>INACTIVE</option>
                    </select>

                    <label for="isAiGenerated">AI Generated</label>
                    <select id="isAiGenerated" name="isAiGenerated">
                        <option value="false" ${!question.aiGenerated ? 'selected' : ''}>NO</option>
                        <option value="true" ${question.aiGenerated ? 'selected' : ''}>YES</option>
                    </select>

                    <label for="answer">Đáp Án (ví dụ: A) 4, B) 5, C) 6, D) 7)</label>
                    <input type="text" id="answer" name="answer" value="${question.answer}" required placeholder="Nhập tất cả đáp án...">

                    <label for="correctAnswer">Đáp Án Đúng (ví dụ: B) 5)</label>
                    <input type="text" id="correctAnswer" name="correctAnswer" value="${question.correctAnswer}" required placeholder="Nhập đáp án đúng...">

                    <button type="submit"><i class="fas fa-save"></i> Cập Nhật Câu Hỏi</button>
                </form>
            </c:if>
        </div>
    </body>
</html>