<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Xem & Sửa Bài Học</title>
        <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
        <style>
            :root {
                --primary-color: #007bff;
                --success-color: #28a745;
                --danger-color: #dc3545;
                --warning-color: #ffc107;
                --secondary-color: #6c757d;
                --border-radius: 8px;
            }

            body {
                 background: linear-gradient(to right, #f4f4f4, #e0e7ff);
                font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            }

            .container {
                max-width: 1200px;
                margin-top: 30px;
                margin-left: 18%;
            }

            h2 {
                color: #343a40;
                font-weight: 600;
                margin-bottom: 20px;
            }

            #editModeStatus {
                color: #6c757d;
                font-style: italic;
                margin-bottom: 20px;
            }

            .message, .error {
                padding: 15px;
                border-radius: var(--border-radius);
                margin-bottom: 20px;
            }

            .message {
                background-color: #d4edda;
                color: #155724;
            }

            .error {
                background-color: #f8d7da;
                color: #721c24;
            }

            .card {
                border-radius: var(--border-radius);
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
                margin-bottom: 20px;
            }

            .card-header {
                background-color: #e9ecef;
                font-weight: 500;
                font-size: 1.25rem;
            }

            .form-group {
                margin-bottom: 1.5rem;
            }

            .form-control[readonly] {
                background-color: #e9ecef;
                cursor: not-allowed;
            }

            .video-container {
                position: relative;
                padding-bottom: 56.25%; /* Tỷ lệ 16:9 */
                height: 0;
                overflow: hidden;
                margin-bottom: 20px;
            }

            .video-container iframe {
                position: absolute;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
            }

            .content-text {
                resize: vertical;
                min-height: 150px;
            }

            .btn-action {
                margin-right: 10px;
                padding: 8px 16px;
                transition: all 0.3s ease;
                border-radius: var(--border-radius);
            }

            .btn-action i {
                margin-right: 5px;
            }

            .btn-action:hover {
                transform: translateY(-1px);
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
            }

            .btn-primary {
                background-color: var(--primary-color);
                border-color: var(--primary-color);
            }

            .btn-success {
                background-color: var(--success-color);
                border-color: var(--success-color);
            }

            .btn-danger {
                background-color: var(--danger-color);
                border-color: var(--danger-color);
            }

            .btn-warning {
                background-color: var(--warning-color);
                border-color: var(--warning-color);
            }

            .btn-secondary {
                background-color: var(--secondary-color);
                border-color: var(--secondary-color);
            }
            #button_group{
                margin-bottom: 15px;
            }
            @media (max-width: 576px) {
                .btn-action {
                    display: block;
                    width: 100%;
                    margin-bottom: 10px;
                }
            }
        </style>
    </head>
    <body>
        <%@include file="sidebar.jsp" %>
        <div class="container">
            <h2><i class="fas fa-book-open"></i> Xem & Sửa Bài Học: ${fn:escapeXml(lesson.lessonName)}</h2>
            <p id="editModeStatus"><i class="fas fa-info-circle"></i> Chế độ: Xem</p>

            <c:if test="${not empty message}">
                <div class="message">${fn:escapeXml(message)}</div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="error">${fn:escapeXml(error)}</div>
            </c:if>

            <c:if test="${not empty lesson}">
                <form id="lessonForm" action="${pageContext.request.contextPath}/lessonEdit" method="post">
                    <input type="hidden" name="lessonId" value="${lesson.lessonId}">
                    <!-- Nút -->
                    <div class="action-buttons mt-4" id="button_group">
                        <button type="button" id="editButton" class="btn btn-warning btn-action"><i class="fas fa-edit"></i> Sửa</button>
                        <button type="submit" id="saveButton" name="action" value="update" class="btn btn-primary btn-action" style="display: none;"><i class="fas fa-save"></i> Lưu thay đổi</button>
                        <button type="button" id="cancelButton" class="btn btn-secondary btn-action" style="display: none;"><i class="fas fa-times"></i> Hủy</button>
                        <c:if test="${lesson.status == 'Inactive'}">
                            <button type="submit" name="action" value="activate" class="btn btn-success btn-action" onclick="return confirm('Bạn có chắc muốn kích hoạt bài học này?');"><i class="fas fa-check"></i> Kích hoạt</button>
                        </c:if>
                        <c:if test="${lesson.status == 'Active'}">
                            <button type="submit" name="action" value="deactivate" class="btn btn-danger btn-action" onclick="return confirm('Bạn có chắc muốn hủy kích hoạt bài học này?');"><i class="fas fa-ban"></i> Hủy kích hoạt</button>
                        </c:if>
                        <a href="${pageContext.request.contextPath}/lessonList" class="btn btn-secondary btn-action"><i class="fas fa-arrow-left"></i> Quay lại danh sách</a>
                    </div>
                    <!-- Thông tin bài học -->
                    <div class="card">
                        <div class="card-header"><i class="fas fa-info-circle"></i> Thông tin bài học</div>
                        <div class="card-body">
                            <div class="form-group">
                                <label><strong>ID:</strong></label>
                                <input type="text" class="form-control" value="${lesson.lessonId}" disabled>
                            </div>
                            <div class="form-group">
                                <label><strong>Tên bài học:</strong></label>
                                <input type="text" name="lessonName" class="form-control" value="${fn:escapeXml(lesson.lessonName)}" readonly required>
                            </div>
                            <div class="form-group">
                                <label><strong>ID Chương:</strong></label>
                                <input type="number" name="chapterId" class="form-control" value="${lesson.chapterId}" readonly required>
                            </div>
                            <div class="form-group">
                                <label><strong>Trạng thái:</strong></label>
                                <select name="status" class="form-control" disabled>
                                    <option value="Active" ${lesson.status == 'Active' ? 'selected' : ''}>Kích hoạt</option>
                                    <option value="Inactive" ${lesson.status == 'Inactive' ? 'selected' : ''}>Hủy kích hoạt</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label><strong>Ngày hủy kích hoạt:</strong></label>
                                <input type="datetime-local" name="inactiveDate" class="form-control" 
                                       value="<fmt:formatDate value="${lesson.inactiveDate}" pattern="yyyy-MM-dd'T'HH:mm"/>" readonly>
                            </div>
                        </div>
                    </div>

                    <!-- Nội dung video -->
                    <div class="card">
                        <div class="card-header"><i class="fas fa-video"></i> Nội dung video</div>
                        <div class="card-body">
                            <c:choose>
                                <c:when test="${not empty lesson.fileUrl}">
                                    <div class="video-container">
                                        <iframe src="https://www.youtube.com/embed/${fn:escapeXml(lesson.fileUrl)}" frameborder="0" allowfullscreen loading="lazy"></iframe>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <p class="text-muted">Không có video.</p>
                                </c:otherwise>
                            </c:choose>
                            <div class="form-group">
                                <label><strong>URL Video (YouTube ID):</strong></label>
                                <input type="text" name="fileUrl" class="form-control" value="${fn:escapeXml(lesson.fileUrl)}" readonly placeholder="Nhập ID video YouTube">
                            </div>
                        </div>
                    </div>

                    <!-- Nội dung bài học -->
                    <div class="card">
                        <div class="card-header"><i class="fas fa-file-alt"></i> Nội dung bài học</div>
                        <div class="card-body">
                            <textarea name="contentText" class="form-control content-text" rows="10" readonly>${fn:escapeXml(lesson.contentText)}</textarea>
                        </div>
                    </div>


                </form>
            </c:if>
        </div>

        <script>
            const editButton = document.getElementById('editButton');
            const saveButton = document.getElementById('saveButton');
            const cancelButton = document.getElementById('cancelButton');
            const editModeStatus = document.getElementById('editModeStatus');
            const lessonForm = document.getElementById('lessonForm');
            const activateButton = document.querySelector('button[name="action"][value="activate"]');
            const deactivateButton = document.querySelector('button[name="action"][value="deactivate"]');

            // Lưu trạng thái ban đầu của form
            const originalFormData = new FormData(lessonForm);

            editButton.addEventListener('click', function () {
                lessonForm.querySelectorAll('input:not([disabled]), textarea, select').forEach(field => {
                    field.removeAttribute('readonly');
                    field.removeAttribute('disabled');
                });
                editButton.style.display = 'none';
                saveButton.style.display = 'inline-block';
                cancelButton.style.display = 'inline-block';
                if (activateButton)
                    activateButton.style.display = 'none';
                if (deactivateButton)
                    deactivateButton.style.display = 'none';
                editModeStatus.innerHTML = '<i class="fas fa-edit"></i> Chế độ: Chỉnh sửa';
            });

            cancelButton.addEventListener('click', function () {
                lessonForm.querySelectorAll('input:not([disabled]), textarea, select').forEach(field => {
                    field.setAttribute('readonly', 'readonly');
                    if (field.tagName === 'SELECT')
                        field.setAttribute('disabled', 'disabled');
                });
                lessonForm.reset();
                originalFormData.forEach((value, key) => {
                    const field = lessonForm.querySelector(`[name="${key}"]`);
                    if (field)
                        field.value = value;
                });
                editButton.style.display = 'inline-block';
                saveButton.style.display = 'none';
                cancelButton.style.display = 'none';
                if (activateButton)
                    activateButton.style.display = 'inline-block';
                if (deactivateButton)
                    deactivateButton.style.display = 'inline-block';
                editModeStatus.innerHTML = '<i class="fas fa-info-circle"></i> Chế độ: Đang xem';
            });

            lessonForm.addEventListener('submit', function (e) {
                if (saveButton.style.display !== 'none') {
                    if (!confirm('Bạn có chắc muốn lưu các thay đổi này?')) {
                        e.preventDefault();
                    }
                }
            });
        </script>
    </body>
</html>