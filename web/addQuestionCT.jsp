<%@ page import="model.User" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Add New Question</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css">
        <style>
            /* CSS c?a b?n gi? nguyên, không c?n thay ??i */
            body {
                font-family: 'Poppins', sans-serif;
                background-color: #ffe4e6;
                color: #000000;
            }
            h2.page-title {
                font-size: 2.5rem;
                font-weight: 700;
                color: #ec6090;
                text-align: center;
                padding: 10px 0;
                text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
                margin-bottom: 40px;
            }
            .form-container {
                background-color: #ffffff;
                padding: 30px;
                border-radius: 12px;
                box-shadow: 0 0 15px rgba(0,0,0,0.5);
            }
            .form-label {
                color: #000000;
            }
            .form-control, .form-select, textarea {
                border-radius: 10px;
                font-size: 0.95rem;
                background-color: #ffffff;
                color: #000000;
                border: 1px solid #ddd;
            }
            .form-control::placeholder {
                color: #aaa;
            }
            .form-control:focus {
                border-color: #ec6090;
                box-shadow: 0 0 5px #ec6090;
            }
            .question-content {
                min-height: 100px;
            }
            .answer-textarea {
                min-height: 150px;
            }
            .btn-add {
                background-color: #ec6090;
                color: white;
                border-radius: 25px;
                padding: 10px 20px;
            }
            .btn-add:hover {
                background-color: #ec6090;
                opacity: 0.9;
            }
            .btn-back {
                background-color: #6c757d;
                color: white;
                border-radius: 25px;
                padding: 10px 20px;
                margin-right: 10px;
            }
            .btn-back:hover {
                background-color: #5c636a;
                opacity: 0.9;
            }
            .error-message {
                color: red;
                margin-bottom: 20px;
                font-weight: 500;
                text-align: center;
            }
            .cuong {
                padding-top: 100px;
            }
        </style>
    </head>
    <body>
        <jsp:include page="navbar.jsp" />

        <div class="container">
            <div class="cuong">
                <h2 class="page-title">Question Bank - Add New Question</h2>

                <c:if test="${not empty error}">
                    <div class="error-message">${fn:escapeXml(error)}</div>
                </c:if>

                <div class="form-container">
                    <form id="addQuestionForm" action="AddQuestionCTServlet" method="POST">
                        <div class="mb-3">
                            <label for="questionContent" class="form-label">Question Content</label>
                            <textarea class="form-control question-content" id="questionContent" name="questionContent" required>${fn:escapeXml(param.questionContent)}</textarea>
                        </div>
                        <div class="mb-3">
                            <label for="lessonId" class="form-label">Lesson ID (Must exist in Lesson table)</label>
                            <input type="number" class="form-control" id="lessonId" name="lessonId" min="1" value="${fn:escapeXml(param.lessonId)}" required>
                        </div>
                        <div class="mb-3">
                            <label for="status" class="form-label">Status</label>
                            <select class="form-select" id="status" name="status" required>
                                <option value="Active" ${param.status == 'Active' ? 'selected' : ''}>Active</option>
                                <option value="Inactive" ${param.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                <option value="Deleted" ${param.status == 'Deleted' ? 'selected' : ''}>Deleted</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label for="aiGenerated" class="form-label">AI Generated</label>
                            <select class="form-select" id="aiGenerated" name="aiGenerated" required>
                                <option value="false" ${param.aiGenerated == 'false' ? 'selected' : ''}>No</option>
                                <option value="true" ${param.aiGenerated == 'true' ? 'selected' : ''}>Yes</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label for="answer" class="form-label">Answers options must be at least 2 and formatted as 'A) option, B) option'</label>
                            <textarea class="form-control answer-textarea" id="answer" name="answer" required data-bs-toggle="tooltip" title="Enter answers in the format: A) Text, B) Text. At least two answers.">${fn:escapeXml(param.answer)}</textarea>
                        </div>
                        <div class="mb-3">
                            <label for="correctAnswer" class="form-label">Correct Answer (e.g., A) Option 1, C) Option 3)</label>
                            <input type="text" class="form-control" id="correctAnswer" name="correctAnswer" value="${fn:escapeXml(param.correctAnswer)}" required data-bs-toggle="tooltip" title="Enter full correct answer(s) like 'A) Option 1', separated by commas if multiple.">
                            </div>
                        <div class="mb-3">
                            <label for="level" class="form-label">Level</label>
                            <select class="form-select" id="level" name="level" required>
                                <option value="apply" ${param.level == 'apply' ? 'selected' : ''}>Apply</option>
                                <option value="remember" ${param.level == 'remember' ? 'selected' : ''}>Remember</option>
                                <option value="understand" ${param.level == 'understand' ? 'selected' : ''}>Understand</option>
                            </select>
                        </div>
                        <div class="text-center">
                            <a href="EditDeleteQuestionServlet" class="btn btn-back">Back</a>
                            <button type="submit" class="btn btn-add">Add Question</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
        <script>
            // Tooltip
            var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
            var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
                return new bootstrap.Tooltip(tooltipTriggerEl);
            });

            // Validation
            document.getElementById('addQuestionForm').addEventListener('submit', function (e) {
                e.preventDefault();
                const questionContent = document.getElementById('questionContent').value.trim();
                const lessonId = document.getElementById('lessonId').value.trim();
                const status = document.getElementById('status').value.trim();
                const aiGenerated = document.getElementById('aiGenerated').value.trim();
                const answer = document.getElementById('answer').value.trim();
                const correctAnswer = document.getElementById('correctAnswer').value.trim();
                const level = document.getElementById('level').value.trim();

                if (!questionContent || !lessonId || !status || !aiGenerated || !answer || !correctAnswer || !level) {
                    Swal.fire({title: 'Error!', text: 'All fields are required.', icon: 'error', confirmButtonColor: '#ec6090'});
                    return;
                }
                if (lessonId < 1) {
                    Swal.fire({title: 'Error!', text: 'Lesson ID must be a positive number.', icon: 'error', confirmButtonColor: '#ec6090'});
                    return;
                }
                if (questionContent.length > 500) {
                    Swal.fire({title: 'Error!', text: 'Question content must not exceed 500 characters.', icon: 'error', confirmButtonColor: '#ec6090'});
                    return;
                }

                // Validate answer format
                const answerPattern = /^([A-Z])\)\s*[^\s].*?(?:,\s*[A-Z]\)\s*[^\s].*?)+$/;
                const options = answer.split(/\s*(?=[A-Z]\))/);
                if (!answerPattern.test(answer) || options.length < 2) {
                    Swal.fire({
                        title: 'Error!',
                        text: 'Answer options must be at least 2 and formatted as "A) option, B) option", etc.',
                        icon: 'error',
                        confirmButtonColor: '#ec6090'
                    });
                    return;
                }

                for (let option of options) {
                    if (option.length > 500) {
                        Swal.fire({
                            title: 'Error!',
                            text: 'Each answer option must not exceed 500 characters.',
                            icon: 'error',
                            confirmButtonColor: '#ec6090'
                        });
                        return;
                    }
                }
                
                // START: THAY ??I LOGIC VALIDATION CHO CORRECT ANSWER
                
                // L?y t?t c? các l?a ch?n ?ã cung c?p
                const providedOptions = new Set(options.map(opt => opt.trim()));

                // Tách các câu tr? l?i ?úng ?ã nh?p
                const submittedCorrectAnswers = correctAnswer.split(/\s*,\s*(?=[A-Z]\))/).map(a => a.trim());

                if (submittedCorrectAnswers.length === 0 || submittedCorrectAnswers[0] === "") {
                    Swal.fire({
                        title: 'Error!',
                        text: 'At least one correct answer must be provided.',
                        icon: 'error',
                        confirmButtonColor: '#ec6090'
                    });
                    return;
                }

                // Ki?m tra t?ng câu tr? l?i ?úng ?ã nh?p
                for (const correctAns of submittedCorrectAnswers) {
                    // 1. Ki?m tra ??nh d?ng (ph?i là "A) text")
                    if (!/^[A-Z]\)\s*.+/.test(correctAns)) {
                        Swal.fire({
                            title: 'Error!',
                            text: `Invalid format for correct answer: "${correctAns}". Must be in the format "A) Option".`,
                            icon: 'error',
                            confirmButtonColor: '#ec6090'
                        });
                        return;
                    }

                    // 2. Ki?m tra xem câu tr? l?i có kh?p v?i m?t trong các l?a ch?n ?ã cho không
                    if (!providedOptions.has(correctAns)) {
                        Swal.fire({
                            title: 'Error!',
                            text: `The correct answer "${correctAns}" does not match any of the provided answer options.`,
                            icon: 'error',
                            confirmButtonColor: '#ec6090'
                        });
                        return;
                    }
                }
                // END: THAY ??I LOGIC VALIDATION
                
                // Submit form n?u t?t c? validation thành công
                this.submit();
            });
        </script>
    </body>
</html>