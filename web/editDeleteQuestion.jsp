<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Edit/Delete Questions</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css">
        <style>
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
                margin-bottom: 40px;
            }
            .search-container {
                background-color: #ffffff;
                padding: 20px;
                border-radius: 12px;
                box-shadow: 0 0 10px rgba(0,0,0,0.3);
                margin-bottom: 20px;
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
            .btn-add, .btn-update, .btn-delete, .btn-back, .btn-search {
                background-color: #ec6090;
                color: white;
                border-radius: 25px;
                padding: 10px 20px;
            }
            .btn-add:hover, .btn-update:hover, .btn-delete:hover, .btn-back:hover, .btn-search:hover {
                background-color: #ec6090;
                opacity: 0.9;
            }
            .error-message {
                color: red;
                margin-bottom: 20px;
                font-weight: 500;
                text-align: center;
            }
            .success-message {
                color: red;
                margin-bottom: 20px;
                font-weight: 500;
                text-align: center;
            }
            table {
                width: 100%;
                border-collapse: collapse;
                background-color: #ffffff;
                border-radius: 12px;
                overflow: hidden;
            }
            th, td {
                padding: 12px;
                text-align: left;
                border-bottom: 1px solid #ddd;
            }
            th {
                background-color: #ec6090;
                color: white;
            }
            tr:nth-child(even) {
                background-color: #e0e7ff;
            }
            tr:hover {
                background-color: #ffe4e6;
            }
            .pagination {
                margin: 20px 0;
                display: flex;
                justify-content: center;
                gap: 10px;
            }

            .page-link {
                padding: 8px 12px;
                text-decoration: none;
                color: #ec6090 !important;
                border: 1px solid #ec6090 !important;
                border-radius: 5px;
                background-color: #fff !important;
                transition: background-color 0.3s, color 0.3s;
            }

            .page-link:hover {
                background-color: #ffe4ec !important;
                color: #ec6090 !important;
            }

            .page-link.active {
                background-color: #ec6090 !important;
                color: white !important;
                border-color: #ec6090 !important;
            }

            .page-link:disabled,
            .page-link[disabled] {
                color: #ccc !important;
                cursor: not-allowed;
                background-color: #f5f5f5 !important;
                border-color: #ddd !important;
            }

            .pagination a {
                margin: 0 5px;
                text-decoration: none;
                padding: 8px 12px;
                border: 1px solid #ddd;
                color: #ec6090;
                border-radius: 5px;
            }
            .pagination a.active {
                background-color: #ec6090;
                border-color: #ec6090;
                color: white;
            }
            .pagination a:hover {
                background-color: #ec6090;
                color: white;
            }
            .cuong {
                padding-top: 100px;
            }
            .detail {
                margin-left: 50px;
                padding-bottom: 20px;
            }
        </style>
    </head>
    <body>
        <jsp:include page="navbar.jsp" />

        <div class="container">
            <div class="cuong">
                <h2 class="page-title">Question Bank - Manage Questions</h2>

                <!-- Search form (only shown when not in edit mode) -->
                <c:if test="${empty question}">
                    <div class="search-container">
                        <h3>Search Questions</h3>
                        <form action="${pageContext.request.contextPath}/EditDeleteQuestionServlet" method="get">
                            <div class="row mb-3">
                                <div class="col-md-4">
                                    <label for="lessonIdSearch" class="form-label">Lesson ID</label>
                                    <input type="number" class="form-control" id="lessonIdSearch" name="lessonId" value="${fn:escapeXml(param.lessonId)}" placeholder="Enter Lesson ID">
                                </div>
                                <div class="col-md-4">
                                    <label for="statusSearch" class="form-label">Status</label>
                                    <select class="form-select" id="statusSearch" name="status">
                                        <option value="">All Statuses</option>
                                        <option value="active" ${param.status == 'active' ? 'selected' : ''}>Active</option>
                                        <option value="inactive" ${param.status == 'inactive' ? 'selected' : ''}>Inactive</option>
                                        <option value="Deleted" ${param.status == 'Deleted' ? 'selected' : ''}>Deleted</option>
                                    </select>
                                </div>
                                <div class="col-md-4 d-flex align-items-end">
                                    <button type="submit" class="btn btn-search w-100">Search</button>
                                </div>
                            </div>
                        </form>
                    </div>
                </c:if>

                <!-- Display success or error messages -->
                <c:if test="${not empty message}">
                    <div class="success-message">${fn:escapeXml(message)}</div>
                </c:if>
                <c:if test="${not empty error}">
                    <div class="error-message">${fn:escapeXml(error)}</div>
                </c:if>

                <!-- Edit question form -->
                <c:if test="${not empty question}">
                    <div class="form-container">
                        <h3>Edit Question</h3>
                        <form id="editQuestionForm" action="${pageContext.request.contextPath}/EditDeleteQuestionServlet" method="post">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="questionId" value="${fn:escapeXml(question.questionId)}">
                            <input type="hidden" name="page" value="${fn:escapeXml(currentPage)}">
                            <input type="hidden" name="lessonId" value="${fn:escapeXml(param.lessonId)}">
                            <input type="hidden" name="status" value="${fn:escapeXml(param.status)}">

                            <div class="mb-3">
                                <label for="questionContent" class="form-label">Question Content</label>
                                <textarea class="form-control question-content" id="questionContent" name="questionContent" required>${fn:escapeXml(question.questionContent)}</textarea>
                            </div>
                            <div class="mb-3">
                                <label for="lessonIdInput" class="form-label">Lesson ID (Must exist in Lesson table)</label>
                                <input type="number" class="form-control" id="lessonIdInput" name="lessonIdInput" min="0" value="${fn:escapeXml(question.lessonId != 0 ? question.lessonId : '')}" required>
                            </div>
                            <div class="mb-3">
                                <label for="status" class="form-label">Status</label>
                                <select class="form-select" id="status" name="statusInput" required>
                                    <option value="active" ${question.status == 'active' ? 'selected' : ''}>Active</option>
                                    <option value="inactive" ${question.status == 'inactive' ? 'selected' : ''}>Inactive</option>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label for="aiGenerated" class="form-label">AI Generated</label>
                                <select class="form-select" id="aiGenerated" name="aiGenerated" required>
                                    <option value="false" ${question.aiGenerated == false ? 'selected' : ''}>No</option>
                                    <option value="true" ${question.aiGenerated == true ? 'selected' : ''}>Yes</option>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label for="answer" class="form-label">Answers</label>
                                <textarea class="form-control answer-textarea" id="answer" name="answer" required data-bs-toggle="tooltip" title="Enter answers in the format: A: Text B: Text, one per line">${fn:escapeXml(question.answer)}</textarea>
                            </div>
                            <div class="mb-3">
                                <label for="correctAnswer" class="form-label">Correct Answer (e.g., A or A,B,C)</label>
                                <input type="text" class="form-control" id="correctAnswer" name="correctAnswer" value="${fn:escapeXml(question.correctAnswer)}" required data-bs-toggle="tooltip" title="Enter correct answers as A or A,B,C corresponding to answer labels">
                            </div>
                            <div class="mb-3">
                                <label for="level" class="form-label">Level</label>
                                <select class="form-select" id="level" name="level" required>
                                    <option value="apply" ${question.level == 'apply' ? 'selected' : ''}>Apply</option>
                                    <option value="remember" ${question.level == 'remember' ? 'selected' : ''}>Remember</option>
                                    <option value="understand" ${question.level == 'understand' ? 'selected' : ''}>Understand</option>
                                </select>
                            </div>
                            <div class="text-center">
                                <button type="submit" class="btn btn-update">Update Question</button>
                                <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="btn btn-back">Back</a>
                            </div>
                        </form>
                    </div>
                </c:if>

                <!-- Question list with pagination -->
                <c:if test="${empty question}">
                    <div class="detail">
                        <h3>Question List</h3>
                    </div>
                    <table>
                        <tr>
                            <th>ID</th>
                            <th>Content</th>
                            <th>Lesson ID</th>
                            <th>Status</th>
                            <th>AI Generated</th>
                            <th>Answers</th>
                            <th>Correct Answer</th>
                            <th>Level</th>
                            <th>Actions</th>
                        </tr>
                        <c:forEach var="q" items="${questions}">
                            <tr>
                                <td>${fn:escapeXml(q.questionId)}</td>
                                <td>${fn:escapeXml(q.questionContent)}</td>
                                <td>${fn:escapeXml(q.lessonId != 0 ? q.lessonId : '')}</td>
                                <td>${fn:escapeXml(q.status)}</td>
                                <td>${q.aiGenerated ? 'Yes' : 'No'}</td>
                                <td>${fn:escapeXml(q.answer)}</td>
                                <td>${fn:escapeXml(q.correctAnswer)}</td>
                                <td>${fn:escapeXml(q.level)}</td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?action=edit&questionId=${q.questionId}&page=${currentPage}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="btn btn-update btn-sm">Edit</a>
                                    <a href="javascript:void(0);" class="btn btn-delete btn-sm" onclick="confirmDelete('${fn:escapeXml(q.questionId)}', '${currentPage}', '${fn:escapeXml(param.lessonId)}', '${fn:escapeXml(param.status)}');">Delete</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </table>

                    <!-- Pagination -->
                     <!-- Pagination -->
                    <div class="pagination">
                        <!-- Hiện nút Previous nếu currentPage > 1 -->
                        <c:if test="${currentPage > 1}">
                            <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage - 1}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">Previous</a>
                        </c:if>

                        <!-- Giao diện khi ở trang đầu tiên -->
                        <c:if test="${currentPage == 1}">
                            <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=1&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link active">1</a>

                            <c:if test="${totalPages >= 2}">
                                <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=2&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">2</a>
                            </c:if>

                            <c:if test="${totalPages > 2}">
                                <span class="page-link">...</span>
                                <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage + 1}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">Next</a>
                                <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${totalPages}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">Last Page</a>
                            </c:if>
                        </c:if>

                        <!-- Giao diện khi ở giữa -->
                        <c:if test="${currentPage > 1 && currentPage < totalPages}">
                            <c:if test="${currentPage > 2}">
                                <span class="page-link">...</span>
                            </c:if>

                            <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link active">${currentPage}</a>

                            <c:if test="${currentPage + 1 <= totalPages}">
                                <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage + 1}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">${currentPage + 1}</a>
                            </c:if>

                            <c:if test="${currentPage + 1 < totalPages}">
                                <span class="page-link">...</span>
                                <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage + 1}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">Next</a>
                                <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${totalPages}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">Last Page</a>
                            </c:if>
                        </c:if>

                        <!-- Giao diện khi ở trang cuối -->
                        <c:if test="${currentPage == totalPages && totalPages > 1}">
                            <c:if test="${currentPage - 1 > 1}">
                                <span class="page-link">...</span>
                            </c:if>

                            <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage - 1}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link">${currentPage - 1}</a>

                            <a href="${pageContext.request.contextPath}/EditDeleteQuestionServlet?page=${currentPage}&lessonId=${fn:escapeXml(param.lessonId)}&status=${fn:escapeXml(param.status)}" class="page-link active">${currentPage}</a>
                        </c:if>
                    </div>
                </c:if>
            </div>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
        <script>
                                        // Initialize tooltips
                                        var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
                                        var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
                                            return new bootstrap.Tooltip(tooltipTriggerEl);
                                        });

                                        // Confirm delete with SweetAlert2
                                        function confirmDelete(questionId, currentPage, lessonId, status) {
                                            Swal.fire({
                                                title: 'Are you sure?',
                                                text: 'Do you want to delete this question?',
                                                icon: 'warning',
                                                showCancelButton: true,
                                                confirmButtonColor: '#ec6090',
                                                cancelButtonColor: '#ddd',
                                                confirmButtonText: 'Yes, delete it!',
                                                cancelButtonText: 'No, cancel'
                                            }).then((result) => {
                                                if (result.isConfirmed) {
                                                    // Construct URL safely
                                                    const url = new URL('${pageContext.request.contextPath}/EditDeleteQuestionServlet', window.location.origin);
                                                    const params = new URLSearchParams({
                                                        action: 'delete',
                                                        questionId: questionId,
                                                        page: currentPage,
                                                        lessonId: lessonId || '', // Handle null or undefined
                                                        status: status || ''
                                                    });
                                                    window.location.href = url + '?' + params.toString();
                                                }
                                            });
                                        }

                                        // Form validation
                                        document.getElementById('editQuestionForm')?.addEventListener('submit', function (e) {
        e.preventDefault();
        const questionContent = document.getElementById('questionContent').value.trim();
        const lessonId = document.getElementById('lessonIdInput').value.trim();
        const status = document.getElementById('status').value.trim();
        const aiGenerated = document.getElementById('aiGenerated').value.trim();
        const answer = document.getElementById('answer').value.trim();
        const correctAnswer = document.getElementById('correctAnswer').value.trim();
        const level = document.getElementById('level').value.trim();

        if (!questionContent || !status || !aiGenerated || !answer || !correctAnswer || !level) {
            Swal.fire({
                title: 'Error!',
                text: 'All fields are required.',
                icon: 'error',
                confirmButtonColor: '#ec6090'
            });
            return;
        }
        if (lessonId && lessonId < 0) {
            Swal.fire({
                title: 'Error!',
                text: 'Lesson ID must be a non-negative number.',
                icon: 'error',
                confirmButtonColor: '#ec6090'
            });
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

        // Check each option length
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

        // Check for duplicate answer options
        const uniqueOptions = new Set();
        const optionPattern = /^([A-Z])\)\s*(.*?)$/;
        for (let option of options) {
            const match = option.match(optionPattern);
            if (match) {
                const content = match[2].trim().toLowerCase();
                if (uniqueOptions.has(content)) {
                    Swal.fire({
                        title: 'Error!',
                        text: 'Answer options must be unique.',
                        icon: 'error',
                        confirmButtonColor: '#ec6090'
                    });
                    return;
                }
                uniqueOptions.add(content);
            }
        }

        // Validate correct answers
        const validLabels = new Set();
        for (let option of options) {
            const match = option.match(optionPattern);
            if (match) {
                validLabels.add(match[1]);
            }
        }
        const correctAnswers = correctAnswer.split(',').map(a => a.trim());
        if (correctAnswers.length === 0 || correctAnswers[0] === "") {
            Swal.fire({
                title: 'Error!',
                text: 'At least one correct answer must be provided.',
                icon: 'error',
                confirmButtonColor: '#ec6090'
            });
            return;
        }
        for (const a of correctAnswers) {
            if (!validLabels.has(a)) {
                Swal.fire({
                    title: 'Error!',
                    text: 'Correct answer must match labels and be A or A,B,C',
                    icon: 'error',
                    confirmButtonColor: '#ec6090'
                });
                return;
            }
        }

        this.submit();
    });
        </script>
    </body>
</html>