<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Thêm Bài Học Mới</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'Roboto', sans-serif;
        }
        body {
            background: #f4f6f9;
            color: #333;
            line-height: 1.6;
            overflow-x: hidden;
        }
        .container {
            max-width: 800px;
            margin: 40px auto;
            background: #ffffff;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
            animation: fadeIn 0.5s ease-in;
        }
        h2 {
            text-align: center;
            margin-bottom: 25px;
            color: #2c3e50;
        }
        form label {
            display: block;
            margin-bottom: 8px;
            font-weight: bold;
            color: #34495e;
        }
        form input[type="text"],
        form input[type="file"],
        form input[type="url"],
        form textarea,
        form select {
            width: 100%;
            padding: 10px;
            margin-bottom: 20px;
            border: 1px solid #ccc;
            border-radius: 8px;
            font-size: 14px;
            transition: border-color 0.3s ease;
        }
        form input[type="text"]:focus,
        form input[type="file"]:focus,
        form input[type="url"]:focus,
        form textarea:focus,
        form select:focus {
            border-color: #3498db;
            outline: none;
        }
        form input[type="submit"] {
            background-color: #2ecc71;
            color: white;
            border: none;
            padding: 12px 20px;
            border-radius: 8px;
            cursor: pointer;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        form input[type="submit"]:hover {
            background-color: #27ae60;
            transform: translateY(-2px);
        }
        .back-button {
            display: inline-block;
            background-color: #3498db;
            color: white;
            text-decoration: none;
            padding: 10px 16px;
            border-radius: 8px;
            transition: background-color 0.3s ease, transform 0.2s ease;
            margin-top: 10px;
        }
        .back-button:hover {
            background-color: #2980b9;
            transform: translateY(-2px);
        }
        .error-message {
            color: #e74c3c;
            font-weight: bold;
            margin-bottom: 15px;
        }
        @keyframes fadeIn {
            from { opacity: 0; }
            to { opacity: 1; }
        }
    </style>
</head>
<body>

<%@ include file="sidebar.jsp" %>

<div class="container">
    <h2>➕ Thêm Bài Học Mới</h2>

    <c:if test="${not empty error}">
        <div class="error-message">${error}</div>
    </c:if>

    <form action="addLesson" method="post" enctype="multipart/form-data" onsubmit="return validateForm()">
        <div class="mb-3">
            <label for="lessonName" class="form-label">Tên bài học:</label>
            <input type="text" class="form-control" id="lessonName" name="lessonName" required>
        </div>

        <div class="mb-3">
            <label for="chapterId" class="form-label">Chọn chương:</label>
            <select class="form-control" id="chapterId" name="chapterId" required>
                <option value="">-- Chọn chương --</option>
                <c:forEach var="chapter" items="${chapterList}">
                    <option value="${chapter.chapterId}">${chapter.chapterName}</option>
                </c:forEach>
            </select>
        </div>

        <div class="mb-3">
            <label for="contentText" class="form-label">Nội dung:</label>
            <textarea class="form-control" id="contentText" name="contentText" rows="5"></textarea>
        </div>

        <div class="mb-3">
            <label class="form-label">Chọn cách thêm tài liệu:</label><br>
            <input type="radio" name="fileOption" value="url" checked onchange="toggleFileInput()"> Nhập URL
            <input type="radio" name="fileOption" value="upload" onchange="toggleFileInput()" class="ms-3"> Upload file
        </div>

        <div class="mb-3" id="fileUrlGroup">
            <label for="linkUrl" class="form-label">URL File:</label>
            <input type="url" class="form-control" id="linkUrl" name="linkUrl" placeholder="https://example.com">
        </div>

        <div class="mb-3 d-none" id="fileUploadGroup">
            <label for="file" class="form-label">Chọn File:</label>
            <input type="file" class="form-control" id="file" name="file">
        </div>

        <div class="mb-3">
            <label for="status" class="form-label">Trạng thái:</label>
            <select class="form-control" id="status" name="status" required>
                <option value="Active">Kích hoạt</option>
                <option value="Inactive">Không kích hoạt</option>
            </select>
        </div>

        <input type="submit" class="btn btn-success" value="Thêm bài học">
    </form>

    <a href="lessonList" class="back-button">← Quay lại danh sách</a>
</div>

<script>
    function toggleFileInput() {
        const option = document.querySelector('input[name="fileOption"]:checked').value;
        const fileUrlGroup = document.getElementById("fileUrlGroup");
        const fileUploadGroup = document.getElementById("fileUploadGroup");
        const linkUrlInput = document.getElementById("linkUrl");
        const fileInput = document.getElementById("file");

        fileUrlGroup.classList.toggle("d-none", option !== "url");
        fileUploadGroup.classList.toggle("d-none", option !== "upload");

        // Xóa giá trị của input không được chọn
        if (option === "url") {
            fileInput.value = "";
        } else {
            linkUrlInput.value = "";
        }
    }

    function validateForm() {
        const linkUrl = document.getElementById("linkUrl").value;
        const fileInput = document.getElementById("file").value;
        const option = document.querySelector('input[name="fileOption"]:checked').value;

        if (option === "url" && !linkUrl) {
            alert("Vui lòng nhập URL.");
            return false;
        }
        if (option === "upload" && !fileInput) {
            alert("Vui lòng chọn file để upload.");
            return false;
        }
        if (linkUrl && fileInput) {
            alert("Vui lòng chỉ chọn một trong hai: URL hoặc file.");
            return false;
        }
        return true;
    }
</script>

</body>
</html>