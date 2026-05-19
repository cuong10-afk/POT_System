<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <title>Review Report - Cyborg</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <style>
            .report-details {
                background-color: #e0e7ff;
                padding: 20px;
                border-radius: 10px;
                margin: 20px 0;
            }
            .report-details p {
                margin: 10px 0;
            }
            .update-form, .edit-form, .delete-form, .update-question-status-form {
                margin-top: 20px;
            }
            .update-form select, .update-form button, .edit-form textarea, .edit-form button, .delete-form button, .update-question-status-form select, .update-question-status-form button {
                padding: 10px;
                margin-right: 10px;
                border-radius: 5px;
            }
            .edit-form textarea {
                width: 100%;
                min-height: 100px;
            }
            .update-form button, .edit-form button, .delete-form button, .update-question-status-form button {
                background-color: #ec6090;
                color: white;
                border: none;
                cursor: pointer;
            }
            .delete-form button {
                background-color: #dc3545;
            }
            .success-message {
                color: green;
                margin: 10px 0;
            }
            .error-message {
                color: red;
                margin: 10px 0;
            }
            .back-button {
                padding: 10px 20px;
                background-color: #6c757d;
                color: white;
                border: none;
                border-radius: 5px;
                text-decoration: none;
                display: inline-block;
                margin: 20px 0;
                cursor: pointer;
            }
            .back-button-container {
                text-align: center;
                margin-top: 20px;
            }
            .form-label {
                font-weight: bold;
                margin-top: 10px;
            }
            .form-note {
                font-size: 0.9em;
                color: #555;
                margin-bottom: 10px;
            }
        </style>
        <script>
            function validateAnswerOptions() {
                const answerInput = document.getElementById('answer').value.trim();
                const correctAnswerInput = document.getElementById('correctAnswer').value.trim();
                // Sửa biểu thức chính quy để chấp nhận ít nhất 2 tùy chọn
                const answerPattern = /^([A-Z])\)\s*[^\s].*?(?:,\s*[A-Z]\)\s*[^\s].*?)+$/;
                const options = answerInput.split(/\s*(?=[A-Z]\))/); // Sửa để tách dựa trên A), B), v.v.

                // Kiểm tra định dạng và ít nhất 2 tùy chọn
                if (!answerPattern.test(answerInput) || options.length < 2) {
                    alert("Answer options must be at least 2 and formatted as 'A) option, B) option', etc.");
                    return false;
                }

                // Kiểm tra độ dài từng tùy chọn
                for (let option of options) {
                    if (option.length > 500) {
                        alert("Each answer option must not exceed 500 characters.");
                        return false;
                    }
                }

                // Trích xuất nhãn tùy chọn
                const validOptions = new Set();
                const optionPattern = /^([A-Z])\)/; // Sửa để khớp với A), B), v.v.
                for (let option of options) {
                    const match = option.match(optionPattern);
                    if (match) {
                        validOptions.add(match[1]);
                    }
                }

                // Kiểm tra câu trả lời đúng
                const correctAnswers = correctAnswerInput.split(/\s*,\s*/);
                if (correctAnswers.length === 0 || correctAnswers[0] === "") {
                    alert("At least one correct answer must be provided.");
                    return false;
                }
                for (let correct of correctAnswers) {
                    if (!validOptions.has(correct.trim())) {
                        alert("Correct answer(s) must be one or more of the provided option labels (e.g., 'A', 'B').");
                        return false;
                    }
                }

                return true;
            }


        </script>
        <script>
            function validateAnswerOptions() {
                const answerInput = document.getElementById('answer').value.trim();
                const correctAnswerInput = document.getElementById('correctAnswer').value.trim();
                const answerPattern = /^([A-Z])\)\s*[^\s].*?(?:,\s*[A-Z]\)\s*[^\s].*?)+$/;
                const options = answerInput.split(/\s*(?=[A-Z]\))/);

                // Kiểm tra định dạng và ít nhất 2 tùy chọn
                if (!answerPattern.test(answerInput) || options.length < 2) {
                    alert("Answer options must be at least 2 and formatted as 'A) option, B) option', etc.");
                    return false;
                }

                // Kiểm tra độ dài từng tùy chọn
                for (let option of options) {
                    if (option.length > 500) {
                        alert("Each answer option must not exceed 500 characters.");
                        return false;
                    }
                }

                // Kiểm tra tính duy nhất của các tùy chọn
                const uniqueOptions = new Set();
                const optionPattern = /^([A-Z])\)\s*(.*?)$/;
                for (let option of options) {
                    const match = option.match(optionPattern);
                    if (match) {
                        const content = match[2].trim().toLowerCase();
                        if (uniqueOptions.has(content)) {
                            alert("Answer options must be unique.");
                            return false;
                        }
                        uniqueOptions.add(content);
                    }
                }

                // Kiểm tra câu trả lời đúng
                const validOptions = new Set();
                for (let option of options) {
                    const match = option.match(optionPattern);
                    if (match) {
                        validOptions.add(match[1]);
                    }
                }

                const correctAnswers = correctAnswerInput.split(/\s*,\s*/);
                if (correctAnswers.length === 0 || correctAnswers[0] === "") {
                    alert("At least one correct answer must be provided.");
                    return false;
                }
                for (let correct of correctAnswers) {
                    if (!validOptions.has(correct.trim())) {
                        alert("Correct answer(s) must be one or more of the provided option labels (e.g., 'A', 'B').");
                        return false;
                    }
                }

                return true;
            }
        </script>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="container">
            <div class="row">
                <div class="col-lg-12">
                    <div class="page-content">
                        <div class="heading-section">
                            <h4><em>Review</em> Question Report</h4>
                        </div>
                        <c:if test="${not empty error}">
                            <p class="error-message">${error}</p>
                        </c:if>
                        <c:if test="${not empty message}">
                            <p class="success-message">${message}</p>
                        </c:if>
                        <c:if test="${not empty report}">
                            <div class="report-details">
                                <p><strong>Report ID:</strong> ${report.reportId}</p>
                                <p><strong>Question ID:</strong> ${report.questionId}</p>
                                <p><strong>User ID:</strong> ${report.userId}</p>
                                <p><strong>Report Content:</strong> ${report.reportContent}</p>
                                <p><strong>Question Content:</strong> ${questionContent}</p>
                                <p><strong>Answer:</strong> ${answer}</p>
                                <p><strong>Correct Answer:</strong> ${correctAnswer}</p>
                                <p><strong>Report Date:</strong> ${report.reportDate}</p>
                                <p><strong>Status:</strong> ${report.status}</p>
                                <p><strong>Question Status:</strong> ${questionStatus}</p>
                            </div>
                            <!-- Update Report Status Form -->
                            <form class="update-form" action="${pageContext.request.contextPath}/reviewReport" method="POST">
                                <input type="hidden" name="reportId" value="${report.reportId}">
                                <input type="hidden" name="action" value="updateStatus">
                                <label for="status" class="form-label">Update Report Status:</label>
                                <select name="status" id="status" required>
                                    <option value="Pending" ${report.status == 'Pending' ? 'selected' : ''}>Pending</option>
                                    <option value="Reviewed" ${report.status == 'Reviewed' ? 'selected' : ''}>Reviewed</option>
                                    <option value="Resolved" ${report.status == 'Resolved' ? 'selected' : ''}>Resolved</option>
                                </select>
                                <button type="submit">Update Report Status</button>
                            </form>
                            <!-- Update Question Status Form -->
                            <form class="update-question-status-form" action="${pageContext.request.contextPath}/reviewReport" method="POST">
                                <input type="hidden" name="reportId" value="${report.reportId}">
                                <input type="hidden" name="questionId" value="${report.questionId}">
                                <input type="hidden" name="action" value="updateQuestionStatus">
                                <label智能化

                                    <label for="questionStatus" class="form-label">Update Question Status:</label>
                                    <select name="questionStatus" id="questionStatus" required>
                                        <option value="Active" ${questionStatus == 'Active' ? 'selected' : ''}>Active</option>
                                        <option value="Inactive" ${questionStatus == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                        <option value="Deleted" ${questionStatus == 'Deleted' ? 'selected' : ''}>Deleted</option>
                                    </select>
                                    <button type="submit">Update Question Status</button>
                            </form>
                            <!-- Edit Question Form -->
                            <form class="edit-form" action="${pageContext.request.contextPath}/reviewReport" method="POST" onsubmit="return validateAnswerOptions()">
                                <input type="hidden" name="reportId" value="${report.reportId}">
                                <input type="hidden" name="questionId" value="${report.questionId}">
                                <input type="hidden" name="action" value="editQuestion">
                                <label for="questionContent" class="form-label">Edit Question Content:</label>
                                <p class="form-note">Maximum 500 characters.</p>
                                <textarea name="questionContent" id="questionContent" maxlength="500" required><c:out value="${questionContent}"/></textarea>
                                <p class="form-note">Format as 'A) option, B) option', etc. At least 2 options, each up to 500 characters.</p>
                                <textarea name="answer" id="answer" required><c:out value="${answer}s"/></textarea>
                                <label for="correctAnswer" class="form-label">Edit Correct Answer:</label>
                                <p class="form-note">Enter option labels (e.g., 'A', 'B' or 'A,B') that exist in the answer options.</p>
                                <textarea name="correctAnswer" id="correctAnswer" required><c:out value="${correctAnswer}"/></textarea>
                                <button type="submit">Save Question</button>
                            </form>
                            <!-- Delete Question Form -->
                            <form class="delete-form" action="${pageContext.request.contextPath}/reviewReport" method="POST" onsubmit="return confirm('Are you sure you want to delete this question?');">
                                <input type="hidden" name="reportId" value="${report.reportId}">
                                <input type="hidden" name="questionId" value="${report.questionId}">
                                <input type="hidden" name="action" value="deleteQuestion">
                                <button type="submit">Delete Question</button>
                            </form>
                            <!-- Back Button -->
                            <div class="back-button-container">
                                <a href="${pageContext.request.contextPath}/searchReports?page=${param.page}&userId=${param.userId}&reportDate=${param.reportDate}&status=${param.status}" class="back-button">Back to Report List</a>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
        <footer>
            <div class="container">
                <p>Copyright © 2023 Cyborg Gaming Company. All rights reserved.</p>
            </div>
        </footer>
        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
    </body>
</html>