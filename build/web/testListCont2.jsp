<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
        <title>Danh sách bài kiểm tra</title>
        <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="assets/css/fontawesome.css">
        <style>
            body {
                background: linear-gradient(145deg, #e2e8f0 0%, #f7fafc 100%);
                color: #1a202c;
                font-family: 'Inter', sans-serif;
                margin: 0;
                padding: 0;
                line-height: 1.7;
                min-height: 100vh;
                display: flex;
                flex-direction: column;
                overflow-x: hidden;
                -webkit-font-smoothing: normal;
                -moz-osx-font-smoothing: grayscale;
            }
            .container1 {
                margin-top: 140px;
                margin-bottom: 60px;
                width: 94%;
                max-width: 1440px;
                margin-left: auto;
                margin-right: auto;
                height: 1400px;
                background: rgba(255, 255, 255, 0.85);
                backdrop-filter: blur(12px);
                border-radius: 12px;
                padding: 60px;
                box-shadow: 0 16px 60px rgba(0, 0, 0, 0.06);
                transition: transform 0.4s ease, box-shadow 0.4s ease;
                position: relative;
                overflow: hidden;
                border: 1px solid rgba(255, 255, 255, 0.2);
            }
            .container1::before {
                content: '';
                position: absolute;
                top: 0;
                left: 0;
                width: 100%;
                height: 6px;
                background: linear-gradient(90deg, #2b6cb0, #68d391, #ed64a6);
                border-radius: 12px 12px 0 0;
            }
            .container1:hover {
                transform: translateY(-12px);
                box-shadow: 0 24px 70px rgba(0, 0, 0, 0.1);
            }
            .header1 {
                display: flex;
                justify-content: space-between;
                align-items: center;
                margin-bottom: 60px;
                flex-wrap: wrap;
                gap: 20px;
                color: #2b6cb0;
                font-weight: 800;
                font-size: 2.4rem;
                letter-spacing: -0.04em;
                text-transform: capitalize;
                position: relative;
            }
            .header1::after {
                content: '';
                display: block;
                width: 100px;
                height: 5px;
                background: linear-gradient(90deg, #68d391, #2b6cb0);
                margin: 16px 0;
                border-radius: 4px;
            }
            .search-form1 {
                display: flex;
                align-items: center;
                gap: 20px;
                max-width: 600px;
                width: 100%;
            }
            .search-form1 input[type="text"] {
                padding: 18px;
                border: 1px solid #e2e8f0;
                border-radius: 14px;
                font-size: 1.05rem;
                background: rgba(249, 250, 251, 0.9);
                transition: all 0.3s ease;
                flex: 1;
                min-width: 180px;
                box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.02);
            }
            .search-form1 input[type="text"]:focus {
                outline: none;
                border-color: #2b6cb0;
                box-shadow: 0 0 0 5px rgba(43, 108, 176, 0.15), inset 0 2px 5px rgba(0, 0, 0, 0.02);
                background: #ffffff;
            }
            .search-form1 input[type="text"]::placeholder {
                color: #a0aec0;
                font-weight: normal;
            }
            .btn1 {
                padding: 16px 32px;
                border: none;
                border-radius: 12px;
                color: #ffffff;
                font-weight: 600;
                font-size: 1.05rem;
                text-decoration: none;
                transition: all 0.3s ease;
                cursor: pointer;
                display: inline-flex;
                align-items: center;
                gap: 12px;
                position: relative;
                overflow: hidden;
                text-transform: capitalize;
                box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
            }
            .btn1:focus {
                outline: none;
                box-shadow: 0 0 0 5px rgba(43, 108, 176, 0.25);
            }
            .btn1::before {
                content: '';
                position: absolute;
                top: 0;
                left: -100%;
                width: 100%;
                height: 100%;
                background: rgba(255, 255, 255, 0.3);
                transition: left 0.4s ease;
            }
            .btn1:hover::before {
                left: 100%;
            }
            .btn-primary1, .btn-add1-btn, .btn-search1 {
                background: linear-gradient(90deg, #2b6cb0, #4c51bf);
            }
            .btn-primary1:hover, .btn-add1-btn:hover, .btn-search1-btn:hover {
                background: linear-gradient(90deg, #2c5282, #434190);
                transform: translateY(-4px);
                box-shadow: 0 10px 24px rgba(43, 108, 176, 0.4);
            }
            .btn-secondary1 {
                background: linear-gradient(90deg, #718096, #a0aec0);
            }
            .btn-secondary1:hover {
                background: linear-gradient(90deg, #5a6978, #718096);
                transform: translateY(-4px);
                box-shadow: 0 10px 24px rgba(113, 128, 150, 0.4);
            }
            .btn-edit1 {
                background: linear-gradient(90deg, #ecc94b, #f6e05e);
            }
            .btn-edit1:hover {
                background: linear-gradient(90deg, #d69e2e, #ecc94b);
                transform: translateY(-4px);
                box-shadow: 0 10px 24px rgba(236, 201, 75, 0.4);
            }
            .btn-delete1 {
                background: linear-gradient(90deg, #e53e3e, #f56565);
            }
            .btn-delete1:hover {
                background: linear-gradient(90deg, #c53030, #e53e3e);
                transform: translateY(-4px);
                box-shadow: 0 10px 24px rgba(229, 62, 62, 0.4);
            }
            .btn1:disabled {
                background: #e2e8f0;
                color: #a0aec0;
                cursor: not-allowed;
                box-shadow: none;
            }
            .test-item1 {
                display: flex;
                justify-content: space-between;
                align-items: center;
                background: rgba(255, 255, 255, 0.95);
                padding: 30px;
                margin-bottom: 25px;
                border-radius: 18px;
                border: 1px solid rgba(237, 242, 247, 0.5);
                box-shadow: 0 6px 16px rgba(0, 0, 0, 0.06);
                transition: all 0.3s ease;
                animation: slideIn 0.4s ease;
            }
            .test-item1:hover {
                transform: translateY(-8px);
                box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
                background: #f7fafc;
            }
            .test-details1 {
                flex-grow: 1;
            }
            .test-details1 p {
                margin: 14px 0;
                color: #4a5568;
                font-size: 1rem;
                line-height: 1.6;
            }
            .test-details1 p strong {
                color: #2d3748;
                font-weight: 700;
            }
            .btn-group1 {
                display: flex;
                gap: 20px;
                align-items: center;
            }
            .pagination1 {
                display: flex;
                justify-content: center;
                margin-top: 50px;
                gap: 14px;
                flex-wrap: wrap;
            }
            .pagination1 a, .pagination1 span {
                padding: 14px 20px;
                border-radius: 14px;
                text-decoration: none;
                font-size: 1rem;
                color: #2b6cb0;
                border: 1px solid rgba(226, 232, 240, 0.5);
                background: rgba(249, 250, 251, 0.9);
                transition: all 0.3s ease;
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
            }
            .pagination1 a:hover {
                background: linear-gradient(90deg, #2b6cb0, #4c51bf);
                color: #ffffff;
                border-color: transparent;
                box-shadow: 0 6px 16px rgba(43, 108, 176, 0.3);
                transform: translateY(-2px);
            }
            .pagination1 .active1 {
                background: linear-gradient(90deg, #2b6cb0, #4c51bf);
                color: #ffffff;
                border-color: transparent;
                pointer-events: none;
                box-shadow: 0 6px 16px rgba(43, 108, 176, 0.3);
            }
            .pagination1 .disabled1 {
                color: #a0aec0;
                border-color: rgba(226, 232, 240, 0.5);
                background: rgba(237, 242, 247, 0.9);
                pointer-events: none;
                box-shadow: none;
            }
            .no-tests1 {
                text-align: center;
                color: #718096;
                font-size: 1.2rem;
                font-weight: 500;
                margin: 60px 0;
                padding: 30px;
                background: rgba(249, 250, 251, 0.9);
                border-radius: 18px;
                border: 1px solid rgba(237, 242, 247, 0.5);
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
            }
            .error-message1 {
                padding: 30px;
                border-radius: 18px;
                margin-bottom: 40px;
                font-size: 1.05rem;
                color: #744210;
                background: rgba(254, 252, 191, 0.9);
                border: 1px solid #f6e05e;
                text-align: center;
                animation: fadeIn 0.5s ease;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 15px;
            }
            .success-message {
                padding: 30px;
                border-radius: 18px;
                margin-bottom: 40px;
                font-size: 1.05rem;
                color: greenyellow;
                background: rgba(254, 252, 191, 0.9);
                border: 1px solid #f6e05e;
                text-align: center;
                animation: fadeIn 0.5s ease;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 15px;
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
            @keyframes slideIn {
                from {
                    opacity: 0;
                    transform: translateX(-30px);
                }
                to {
                    opacity: 1;
                    transform: translateX(0);
                }
            }
            @media (max-width: 1200px) {
                .container1 {
                    padding: 50px;
                }
                .header1 {
                    font-size: 2.2rem;
                }
            }
            @media (max-width: 992px) {
                .container1 {
                    padding: 40px;
                    width: 96%;
                }
                .header1 {
                    font-size: 2rem;
                    flex-direction: column;
                    align-items: flex-start;
                }
                .search-form1 {
                    max-width: 100%;
                }
                .btn1 {
                    padding: 14px 28px;
                    font-size: 1rem;
                }
                .test-item1 {
                    flex-direction: column;
                    text-align: center;
                    gap: 25px;
                }
                .btn-group1 {
                    width: 100%;
                    justify-content: center;
                }
            }
            @media (max-width: 576px) {
                .container1 {
                    padding: 30px;
                    margin-top: 120px;
                }
                .header1 {
                    font-size: 1.8rem;
                }
                .search-form1 {
                    gap: 14px;
                }
                .search-form1 input[type="text"], .btn1 {
                    font-size: 0.95rem;
                    padding: 14px;
                }
                .test-item1 {
                    padding: 25px;
                    font-size: 0.95rem;
                }
                .btn-group1 {
                    flex-direction: column;
                    gap: 12px;
                }
                .pagination1 a, .pagination1 span {
                    padding: 12px 16px;
                    font-size: 0.95rem;
                }
                .no-tests1, .error-message1 {
                    font-size: 1rem;
                    padding: 25px;
                }
            }
            @media (hover: none) {
                .btn1:hover::before, .test-item1:hover, .btn-primary1:hover, .btn-add1-btn:hover, .btn-search1-btn:hover, .btn-edit1:hover, .btn-delete1:hover, .btn-secondary1:hover {
                    transform: none;
                    box-shadow: none;
                }
            }
            .ai-modal {
                display: none;
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0, 0, 0, 0.6);
                z-index: 1000;
                justify-content: center;
                align-items: center;
            }
            .ai-modal-content {
                background: #ffffff;
                padding: 30px;
                border-radius: 15px;
                max-width: 550px;
                width: 100%;
                box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
                animation: zoomIn 0.5s ease;
                position: relative;
            }
            .ai-modal-content h3 {
                color: #1a202c;
                font-size: 24px;
                margin-bottom: 20px;
                text-align: center;
            }
            .form-group {
                margin-bottom: 20px;
            }
            .form-group label {
                font-size: 16px;
                color: #4a5568;
                margin-bottom: 8px;
                display: block;
            }
            .form-group input[type="text"], .form-group input[type="number"] {
                width: 100%;
                padding: 10px;
                border: 1px solid #e2e8f0;
                border-radius: 10px;
                font-size: 14px;
                background: #f7fafc;
            }
            .quantity-control {
                display: flex;
                align-items: center;
                gap: 10px;
            }
            .quantity-control input {
                width: 60px;
                padding: 10px;
                border: 1px solid #e2e8f0;
                border-radius: 10px;
                font-size: 14px;
                text-align: center;
                background: #f7fafc;
            }
            .quantity-control button {
                background: linear-gradient(90deg, #2b6cb0, #4c51bf);
                border: none;
                color: #ffffff;
                width: 30px;
                height: 30px;
                border-radius: 50%;
                cursor: pointer;
                font-size: 16px;
                display: flex;
                align-items: center;
                justify-content: center;
                transition: all 0.3s ease;
            }
            .quantity-control button:hover {
                background: linear-gradient(90deg, #2c5282, #434190);
            }
            .error-message {
                color: #e53e3e;
                font-size: 14px;
                margin-top: 5px;
                display: none;
            }
            .generate-btn, .close-btn {
                background: linear-gradient(90deg, #2b6cb0, #4c51bf);
                border: none;
                color: #ffffff;
                padding: 10px 20px;
                border-radius: 20px;
                cursor: pointer;
                font-weight: 600;
                font-size: 14px;
                margin: 10px 5px 0;
            }
            .close-btn {
                background: linear-gradient(90deg, #718096, #a0aec0);
            }
            .generate-btn:hover {
                background: linear-gradient(90deg, #2c5282, #434190);
            }
            .close-btn:hover {
                background: linear-gradient(90deg, #5a6978, #718096);
            }
            .generate-btn.loading::after {
                content: '';
                display: inline-block;
                width: 16px;
                height: 16px;
                border: 2px solid #ffffff;
                border-top: 2px solid transparent;
                border-radius: 50%;
                animation: spin 0.8s linear infinite;
                margin-left: 10px;
            }
            @keyframes spin {
                to {
                    transform: rotate(360deg);
                }
            }
            @keyframes zoomIn {
                from {
                    transform: scale(0.8);
                    opacity: 0;
                }
                to {
                    transform: scale(1);
                    opacity: 1;
                }
            }
            #additionalRequirements {
                width: 100%;
                padding: 10px;
                border: 1px solid #e2e8f0;
                border-radius: 10px;
                font-size: 14px;
                background: #f8fafc;
            }
        </style>
        <script>
            function openAICreateModal() {
                console.log("Mở modal tạo bài kiểm tra bằng AI");
                document.getElementById('aiCreateModal').style.display = 'flex';
                document.getElementById('errorMessage').style.display = 'none';
                document.getElementById('testName').value = '';
                document.getElementById('duration').value = '';
                document.getElementById('rememberQuestions').value = 0;
                document.getElementById('understandQuestions').value = 0;
                document.getElementById('applyQuestions').value = 0;
                document.getElementById('additionalRequirements').value = '';
            }

            function closeAICreateModal() {
                console.log("Đóng modal tạo bài kiểm tra");
                document.getElementById('aiCreateModal').style.display = 'none';
                document.getElementById('generateBtn').classList.remove('loading');
            }

            function changeQuantity(inputId, delta) {
                const input = document.getElementById(inputId);
                let value = parseInt(input.value) + delta;
                if (value < 0)
                    value = 0;
                if (value > 50)
                    value = 50; // Updated max limit to 50
                input.value = value;
                console.log(`Cập nhật số lượng câu hỏi ${inputId}: ${value}`);
            }

            function generateAITest() {
                const testName = document.getElementById('testName').value.trim();
                const duration = document.getElementById('duration').value.trim();
                const rememberQuestions = parseInt(document.getElementById('rememberQuestions').value);
                const understandQuestions = parseInt(document.getElementById('understandQuestions').value);
                const applyQuestions = parseInt(document.getElementById('applyQuestions').value);
                const additionalRequirements = document.getElementById('additionalRequirements').value.trim();
                const error = document.getElementById('errorMessage');
                const generateBtn = document.getElementById('generateBtn');

                console.log("Dữ liệu gửi đi:", {
                    testName, duration, rememberQuestions, understandQuestions, applyQuestions, additionalRequirements
                });

                // Kiểm tra dữ liệu đầu vào
                if (!testName) {
                    error.textContent = "Vui lòng nhập tên bài kiểm tra.";
                    error.style.display = 'block';
                    return;
                }
                if (!duration || isNaN(duration) || duration <= 0) {
                    error.textContent = "Vui lòng nhập thời gian hợp lệ (số dương).";
                    error.style.display = 'block';
                    return;
                }
                if (rememberQuestions + understandQuestions + applyQuestions === 0) {
                    error.textContent = "Vui lòng chọn ít nhất một câu hỏi.";
                    error.style.display = 'block';
                    return;
                }

                error.style.display = 'none';
                generateBtn.classList.add('loading');
                generateBtn.disabled = true;

                const subjectId = "${param.subjectId}";

                const xhr = new XMLHttpRequest();
                xhr.open("POST", "${pageContext.request.contextPath}/AIGenerateTestServlet", true);
                xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");

                xhr.onreadystatechange = function () {
                    console.log("Trạng thái XHR:", xhr.readyState, xhr.status);
                    if (xhr.readyState === 4) {
                        generateBtn.classList.remove('loading');
                        generateBtn.disabled = false;
                        if (xhr.status === 200) {
                            console.log("Tạo bài kiểm tra thành công, reload trang");
                            closeAICreateModal();
                            location.reload();
                        } else {
                            let errorMsg;
                            try {
                                const response = JSON.parse(xhr.responseText);
                                errorMsg = response.message || "Lỗi không xác định khi tạo bài kiểm tra.";
                            } catch (e) {
                                errorMsg = xhr.responseText || "Lỗi không xác định khi tạo bài kiểm tra.";
                            }
                            console.error("Lỗi từ server:", errorMsg);
                            error.textContent = errorMsg;
                            error.style.display = 'block';
                        }
                    }
                };

                const params = "testName=" + encodeURIComponent(testName) +
                        "&duration=" + encodeURIComponent(duration) +
                        "&rememberCount=" + encodeURIComponent(rememberQuestions) +
                        "&understandCount=" + encodeURIComponent(understandQuestions) +
                        "&applyCount=" + encodeURIComponent(applyQuestions) +
                        "&subjectId=" + encodeURIComponent(subjectId) +
                        "&additionalRequirements=" + encodeURIComponent(additionalRequirements);

                console.log("Tham số gửi đi:", params);
                try {
                    xhr.send(params);
                } catch (e) {
                    console.error("Lỗi khi gửi yêu cầu:", e);
                    error.textContent = "Lỗi kết nối khi gửi yêu cầu.";
                    error.style.display = 'block';
                    generateBtn.classList.remove('loading');
                    generateBtn.disabled = false;
                }
            }
        </script>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="container1" role="main">
            <c:if test="${not empty message}">
                <p class="error-message1" role="alert">
                    ${message}
                </p>
            </c:if>
            <div class="header1">
                Test for the subject: ${subjectName}
                <div style="display: flex; gap: 20px; align-items: center;">
                    <form class="search-form1" method="get" action="${pageContext.request.contextPath}/testListCont2" aria-label="Search for a test">
                        <input type="hidden" name="subjectId" value="${param.subjectId}">
                        <input type="hidden" name="gradeId" value="${param.gradeId}">
                        <input type="text" name="search" placeholder="Search by test name..." value="${param.search}" aria-label="Search for a test">
                        <button type="submit" class="btn1 btn-search1" aria-label="Search">
                            <i class="fas fa-search" aria-hidden="true"></i> Search
                        </button>
                    </form>
                    <a href="addTestCont2?subjectId=${param.subjectId}&gradeId=${param.gradeId}" class="btn1 btn-add1-btn" aria-label="Add new test">
                        <i class="fas fa-plus" aria-hidden="true"></i> Add Test
                    </a>
                    <button class="btn1 btn-primary1" onclick="openAICreateModal()" aria-label="Create test with AI">
                        <i class="fas fa-magic" aria-hidden="true"></i> Create with AI
                    </button>
                </div>
            </div>
            <c:if test="${not empty error}">
                <p class="error-message1" role="alert">
                    <i class="fas fa-exclamation-circle" aria-hidden="true"></i> ${error}
                </p>
            </c:if>
            <c:if test="${not empty tests}">
                <c:forEach var="test" items="${tests}">
                    <div class="test-item1" role="listitem">
                        <div class="test-details1">
                            <p><strong>Test Name:</strong> <c:out value="${test.testName}"/></p>
                            <p><strong>Duration:</strong> <c:out value="${test.duration}"/> minutes</p>
                            <p><strong>Status:</strong> <c:out value="${test.status}"/></p>
                        </div>
                        <div class="btn-group1">
                            <a href="${pageContext.request.contextPath}/editTestCont2?testId=${test.testId}&subjectId=${param.subjectId}&gradeId=${param.gradeId}" class="btn1 btn-edit1" aria-label="Edit test ${test.testName}">
                                <i class="fas fa-edit" aria-hidden="true"></i> Edit
                            </a>
                        </div>
                    </div>
                </c:forEach>
                <div class="pagination1" role="navigation" aria-label="Pagination">
                    <c:if test="${currentPage > 1}">
                        <a href="${pageContext.request.contextPath}/testListCont2?subjectId=${param.subjectId}&gradeId=${param.gradeId}&search=${param.search}&page=${currentPage - 1}" aria-label="Previous page">« Previous</a>
                    </c:if>
                    <c:if test="${currentPage <= 1}">
                        <span class="disabled1" aria-disabled="true">« Previous</span>
                    </c:if>
                    <c:forEach var="i" begin="1" end="${totalPages}">
                        <c:choose>
                            <c:when test="${i == currentPage}">
                                <span class="active1" aria-current="page">${i}</span>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/testListCont2?subjectId=${param.subjectId}&gradeId=${param.gradeId}&search=${param.search}&page=${i}" aria-label="Page ${i}">${i}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                    <c:if test="${currentPage < totalPages}">
                        <a href="${pageContext.request.contextPath}/testListCont2?subjectId=${param.subjectId}&gradeId=${param.gradeId}&search=${param.search}&page=${currentPage + 1}" aria-label="Next page">Next »</a>
                    </c:if>
                    <c:if test="${currentPage >= totalPages}">
                        <span class="disabled1" aria-disabled="true">Next »</span>
                    </c:if>
                </div>
            </c:if>
            <c:if test="${empty tests}">
                <p class="no-tests1" role="alert">No tests found for this subject.</p>
            </c:if>
            <div style="text-align: center; margin-top: 50px;">
                <a href="subjectListByGrade?gradeId=${param.gradeId}" class="btn1 btn-secondary1" aria-label="Back to subject list">
                    <i class="fas fa-arrow-left" aria-hidden="true"></i> Back to Subjects
                </a>
            </div>

            <!-- AI Test Creation Modal -->
            <div class="ai-modal" id="aiCreateModal">
                <div class="ai-modal-content">
                    <h3>Create New Test with AI</h3>
                    <div class="form-group">
                        <label for="testName">Test Name</label>
                        <input type="text" id="testName" name="testName" placeholder="Enter test name" required>
                    </div>
                    <div class="form-group">
                        <label for="duration">Duration (minutes)</label>
                        <input type="number" id="duration" name="duration" min="1" required>
                    </div>
                    <div class="form-group">
                        <label for="rememberQuestions">Number of Remembering Questions</label>
                        <div class="quantity-control">
                            <button type="button" onclick="changeQuantity('rememberQuestions', -1)">-</button>
                            <input type="number" id="rememberQuestions" name="rememberQuestions" min="0" max="50" value="0" readonly>
                            <button type="button" onclick="changeQuantity('rememberQuestions', 1)">+</button>
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="understandQuestions">Number of Understanding Questions</label>
                        <div class="quantity-control">
                            <button type="button" onclick="changeQuantity('understandQuestions', -1)">-</button>
                            <input type="number" id="understandQuestions" name="understandQuestions" min="0" max="50" value="0" readonly>
                            <button type="button" onclick="changeQuantity('understandQuestions', 1)">+</button>
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="applyQuestions">Number of Applying Questions</label>
                        <div class="quantity-control">
                            <button type="button" onclick="changeQuantity('applyQuestions', -1)">-</button>
                            <input type="number" id="applyQuestions" name="applyQuestions" min="0" max="50" value="0" readonly>
                            <button type="button" onclick="changeQuantity('applyQuestions', 1)">+</button>
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="additionalRequirements">Additional Requirements (optional)</label>
                        <textarea id="additionalRequirements" name="additionalRequirements" rows="4" maxlength="500" placeholder="Example: Focus on specific topics, include charts, etc."></textarea>
                    </div>
                    <p id="errorMessage" class="error-message"></p>
                    <button id="generateBtn" class="generate-btn" onclick="generateAITest()">Generate</button>
                    <button class="close-btn" onclick="closeAICreateModal()">Close</button>
                </div>
            </div>
        </div>

        <script>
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