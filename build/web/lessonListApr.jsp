<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Danh sách bài học</title>
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
        <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
                font-family: 'Roboto', sans-serif;
            }
            body {
                background: linear-gradient(to right, #f4f4f4, #e0e7ff);
                display: flex;
                min-height: 100vh;
            }
            .content {
                margin-left: 250px;
                padding: 30px;
                width: calc(100% - 250px);
                display: flex;
                flex-direction: column;
                align-items: center;
            }
            h1 {
                color: #2c3e50;
                font-size: 28px;
                font-weight: 700;
                margin-bottom: 20px;
                text-align: center;
                text-transform: uppercase;
                letter-spacing: 1px;
            }
            .error {
                color: #e74c3c;
                text-align: center;
                margin-bottom: 15px;
                width: 100%;
                max-width: 1000px;
                background: #f8d7da;
                padding: 10px;
                border-radius: 8px;
            }
            .controls {
                display: flex;
                justify-content: center;
                align-items: center;
                gap: 10px;
                margin-bottom: 20px;
                flex-wrap: wrap;
                max-width: 1000px;
                width: 100%;
            }
            .filter-form {
                background: linear-gradient(to bottom, #ffffff, #f1f4f8);
                padding: 25px;
                border-radius: 12px;
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
                width: 100%;
                transition: transform 0.3s ease;
                display: flex;
                align-items: center;
                gap: 15px;
                flex-wrap: wrap;
            }
            .filter-form:hover {
                transform: translateY(-5px);
            }
            .filter-form form {
                margin-left: 10%;
                display: flex;
                flex-wrap: wrap;
                align-items: center;
                gap: 15px;
                flex-grow: 1;
            }
            .filter-form label {
                font-weight: 500;
                color: #2c3e50;
                margin-right: 10px;
                line-height: 34px;
            }
            .filter-form input[type="text"], .filter-form select {
                padding: 10px;
                border: 1px solid #ccc;
                border-radius: 8px;
                font-size: 14px;
                background-color: #fff;
                transition: border-color 0.3s ease, box-shadow 0.3s ease;
            }
            .filter-form input[type="text"]:focus, .filter-form select:focus {
                border-color: #3498db;
                box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
                outline: none;
            }
            .filter-form input[type="submit"] {
                padding: 10px 20px;
                background-color: #3498db;
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 500;
                cursor: pointer;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .filter-form input[type="submit"]:hover {
                background-color: #2c3e50;
                transform: scale(1.05);
            }
            .filter-form .btn-reset {
                padding: 10px 20px;
                background-color: #6c757d;
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 500;
                cursor: pointer;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .filter-form .btn-reset:hover {
                background-color: #5a6268;
                transform: scale(1.05);
            }
            table {
                width: 100%;
                border-collapse: collapse;
                background: #fff;
                border-radius: 12px;
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
                margin-top: 20px;
            }
            th, td {
                padding: 12px;
                text-align: left;
                border-bottom: 1px solid #ddd;
                border-right: 1px solid #ddd;
            }
            th:last-child, td:last-child {
                border-right: none;
            }
            th {
                background-color: #2c3e50;
                color: white;
            }
            tr:hover {
                background-color: #f5f6fa;
            }
            .badge {
                font-size: 0.9rem;
                padding: 0.5em 0.8em;
                border-radius: 5px;
            }
            .badge-success {
                background-color: #2ecc71;
                color: white;
            }
            .badge-danger {
                background-color: #e74c3c;
                color: white;
            }
            a.button {
                padding: 8px 15px;
                background-color: #3498db;
                color: white;
                border: none;
                border-radius: 5px;
                text-decoration: none;
                display: inline-block;
                margin-right: 5px;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            a.button:hover {
                background-color: #2980b9;
                transform: translateY(-2px);
            }
            .pagination {
                margin-top: 20px;
                display: flex;
                justify-content: center;
                align-items: center;
                gap: 10px;
                flex-wrap: wrap;
            }
            .pagination a {
                padding: 8px 12px;
                border: 1px solid #d1d5db;
                border-radius: 4px;
                text-decoration: none;
                color: #1f2937;
                font-weight: 500;
                background-color: #e5e7eb;
                transition: background-color 0.3s ease, transform 0.2s ease;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                min-width: 40px;
            }
            .pagination a:hover {
                background-color: #d1d5db;
                transform: scale(1.05);
            }
            .pagination a.active {
                background-color: #1e40af;
                color: #ffffff;
                border-color: #1e40af;
            }
            .pagination span.ellipsis {
                padding: 8px 12px;
                color: #6b7280;
                font-weight: 500;
            }
            .loading {
                display: none;
                color: #6c757d;
                font-style: italic;
                margin-top: 10px;
                text-align: center;
                font-size: 1.1rem;
            }
            @media (max-width: 768px) {
                .content {
                    margin-left: 0;
                    width: 100%;
                    padding: 15px;
                }
                .filter-form {
                    flex-direction: column;
                    align-items: stretch;
                }
                .filter-form form, .filter-form .btn-reset {
                    width: 100%;
                    text-align: center;
                }
                table th:nth-child(3), table td:nth-child(3) {
                    display: none;
                }
            }
            .styled-table {
                border-radius: 12px;
                overflow: hidden;
            }
        </style>
    </head>
    <body>
        <%@include file="sidebar.jsp" %>
        <div class="content">
            <h1 class="text-center"><i class="fas fa-list"></i> Danh sách bài học</h1>

            <div class="controls">
                <div class="filter-form">
                    <form id="searchForm" action="lessonList" method="get">
                        <label for="gradeId">Lớp:</label>
                        <select name="gradeId" id="gradeId" class="form-control" aria-label="Chọn lớp">
                            <option value="">Tất cả lớp</option>
                            <c:forEach var="grade" items="${gradeList}">
                                <option value="${grade.gradeId}" ${param.gradeId == grade.gradeId ? 'selected' : ''}>${grade.gradeName}</option>
                            </c:forEach>
                        </select>
                        <label for="subjectId">Môn học:</label>
                        <select name="subjectId" id="subjectId" class="form-control" aria-label="Chọn môn học">
                            <option value="">Tất cả môn</option>
                        </select>
                        <label for="chapterId">Chương:</label>
                        <select name="chapterId" id="chapterId" class="form-control" aria-label="Chọn chương">
                            <option value="">Tất cả chương</option>
                        </select>
                        <label for="searchName">Tên bài học:</label>
                        <input type="text" name="searchName" id="searchName" class="form-control" value="${param.searchName != null ? param.searchName : ''}" placeholder="Nhập tên bài học" aria-label="Tên bài học">
                        <label for="status">Trạng thái:</label>
                        <select name="status" id="status" class="form-control" aria-label="Chọn trạng thái">
                            <option value="">Tất cả</option>
                            <option value="Active" ${param.status == 'Active' ? 'selected' : ''}>Hoạt động</option>
                            <option value="Inactive" ${param.status == 'Inactive' ? 'selected' : ''}>Không hoạt động</option>
                        </select>
                        <input type="submit" value="Tìm kiếm">
                        <button type="button" id="resetButton" class="btn-reset"><i class="fas fa-undo"></i> Đặt lại</button>
                    </form>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="error">${error}</div>
            </c:if>
            <div id="ajaxError" class="error" style="display: none;">
                <span></span>
            </div>
            <div id="loading" class="loading"><i class="fas fa-spinner fa-spin"></i> Đang tải...</div>

            <c:choose>
                <c:when test="${empty lessons}">
                    <p class="text-center" style="color: #e74c3c; font-weight: 500;">Không tìm thấy bài học.</p>
                </c:when>
                <c:otherwise>
                    <table class="styled-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Tên bài học</th>
                                <th>Chương</th>
                                <th>Trạng thái</th>
                                <th>Hành động</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="lesson" items="${lessons}">
                                <tr>
                                    <td>${lesson.lessonId}</td>
                                    <td>${lesson.lessonName}</td>
                                    <td>${lesson.chapterId}</td>
                                    <td>
                                        <span class="badge ${lesson.status == 'Active' ? 'badge-success' : 'badge-danger'}">
                                            ${lesson.status == 'Active' ? 'Hoạt động' : 'Không hoạt động'}
                                        </span>
                                    </td>
                                    <td>
                                        <a href="lessonEdit?id=${lesson.lessonId}" class="button"><i class="fas fa-eye"></i> Xem</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>

            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <!-- First Page -->
                    <c:if test="${currentPage > 1}">
                        <a href="lessonList?page=1&searchName=${param.searchName != null ? param.searchName : ''}&gradeId=${param.gradeId != null ? param.gradeId : ''}&subjectId=${param.subjectId != null ? param.subjectId : ''}&chapterId=${param.chapterId != null ? param.chapterId : ''}&status=${param.status != null ? param.status : ''}">« Đầu</a>
                    </c:if>

                    <!-- Previous Page -->
                    <c:if test="${currentPage > 1}">
                        <a href="lessonList?page=${currentPage - 1}&searchName=${param.searchName != null ? param.searchName : ''}&gradeId=${param.gradeId != null ? param.gradeId : ''}&subjectId=${param.subjectId != null ? param.subjectId : ''}&chapterId=${param.chapterId != null ? param.chapterId : ''}&status=${param.status != null ? param.status : ''}">« Trước</a>
                    </c:if>

                    <!-- Page Numbers with Dynamic Range -->
                    <c:set var="startPage" value="${currentPage - 2 > 0 ? currentPage - 2 : 1}"/>
                    <c:set var="endPage" value="${currentPage + 2 < totalPages ? currentPage + 2 : totalPages}"/>
                    <c:if test="${startPage > 1}">
                        <span class="ellipsis">...</span>
                    </c:if>
                    <c:forEach begin="${startPage}" end="${endPage}" var="i">
                        <a href="lessonList?page=${i}&searchName=${param.searchName != null ? param.searchName : ''}&gradeId=${param.gradeId != null ? param.gradeId : ''}&subjectId=${param.subjectId != null ? param.subjectId : ''}&chapterId=${param.chapterId != null ? param.chapterId : ''}&status=${param.status != null ? param.status : ''}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                    </c:forEach>
                    <c:if test="${endPage < totalPages}">
                        <span class="ellipsis">...</span>
                    </c:if>

                    <!-- Next Page -->
                    <c:if test="${currentPage < totalPages}">
                        <a href="lessonList?page=${currentPage + 1}&searchName=${param.searchName != null ? param.searchName : ''}&gradeId=${param.gradeId != null ? param.gradeId : ''}&subjectId=${param.subjectId != null ? param.subjectId : ''}&chapterId=${param.chapterId != null ? param.chapterId : ''}&status=${param.status != null ? param.status : ''}">Tiếp »</a>
                    </c:if>

                    <!-- Last Page -->
                    <c:if test="${currentPage < totalPages}">
                        <a href="lessonList?page=${totalPages}&searchName=${param.searchName != null ? param.searchName : ''}&gradeId=${param.gradeId != null ? param.gradeId : ''}&subjectId=${param.subjectId != null ? param.subjectId : ''}&chapterId=${param.chapterId != null ? param.chapterId : ''}&status=${param.status != null ? param.status : ''}">Cuối »</a>
                    </c:if>
                </div>
            </c:if>
        </div>

        <script>
            $(document).ready(function () {
                var initialGradeId = "${param.gradeId}";
                var initialSubjectId = "${param.subjectId}";
                var initialChapterId = "${param.chapterId}";
                var $loading = $('#loading');
                var $ajaxError = $('#ajaxError');
                var $searchButton = $('input[type="submit"]');
                var debounceTimeout;

                function showError(message) {
                    $ajaxError.find('span').text(message);
                    $ajaxError.show();
                }

                function hideError() {
                    $ajaxError.hide();
                }

                function loadSubjects(gradeId, selectedSubjectId) {
                    $loading.show();
                    $searchButton.prop('disabled', true);
                    hideError();
                    $.ajax({
                        url: 'getSubjectsByGrade',
                        type: 'GET',
                        data: {gradeId: gradeId},
                        cache: true,
                        success: function (data) {
                            $('#subjectId').html(data);
                            if (selectedSubjectId) {
                                $('#subjectId').val(selectedSubjectId);
                            }
                        },
                        error: function (xhr, status, error) {
                            showError('Lỗi khi tải môn học: ' + error);
                        },
                        complete: function () {
                            $loading.hide();
                            $searchButton.prop('disabled', false);
                        }
                    });
                }

                function loadChapters(subjectId, selectedChapterId) {
                    $loading.show();
                    $searchButton.prop('disabled', true);
                    hideError();
                    $.ajax({
                        url: 'getChaptersBySubject',
                        type: 'GET',
                        data: {subjectId: subjectId},
                        cache: true,
                        success: function (data) {
                            $('#chapterId').html(data);
                            if (selectedChapterId) {
                                $('#chapterId').val(selectedChapterId);
                            }
                        },
                        error: function (xhr, status, error) {
                            showError('Lỗi khi tải chương: ' + error);
                        },
                        complete: function () {
                            $loading.hide();
                            $searchButton.prop('disabled', false);
                        }
                    });
                }

                $('#gradeId').change(function () {
                    var gradeId = $(this).val();
                    $('#subjectId').html('<option value="">Tất cả môn</option>');
                    $('#chapterId').html('<option value="">Tất cả chương</option>');
                    if (gradeId) {
                        loadSubjects(gradeId, null);
                    }
                });

                $('#subjectId').change(function () {
                    var subjectId = $(this).val();
                    $('#chapterId').html('<option value="">Tất cả chương</option>');
                    if (subjectId) {
                        loadChapters(subjectId, null);
                    }
                });

                $('#searchName').on('input', function () {
                    clearTimeout(debounceTimeout);
                    debounceTimeout = setTimeout(function () {
                        $('#searchForm').submit();
                    }, 500);
                });

                $('#resetButton').click(function () {
                    $('#searchForm')[0].reset();
                    $('#subjectId').html('<option value="">Tất cả môn</option>');
                    $('#chapterId').html('<option value="">Tất cả chương</option>');
                    $('#searchForm').submit();
                });

                if (initialGradeId) {
                    loadSubjects(initialGradeId, initialSubjectId);
                    if (initialSubjectId) {
                        loadChapters(initialSubjectId, initialChapterId);
                    }
                }

                $('#searchForm').submit(function (event) {
                    var gradeId = $('#gradeId').val();
                    var subjectId = $('#subjectId').val();
                    var chapterId = $('#chapterId').val();
                    var searchName = $('#searchName').val().trim();
                    var status = $('#status').val();

                    if (!gradeId && !subjectId && !chapterId && !searchName && !status) {
                        event.preventDefault();
                        showError('Vui lòng chọn ít nhất một tiêu chí tìm kiếm.');
                    }
                });
            });
        </script>
    </body>
</html>