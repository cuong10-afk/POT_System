<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <title>Thống kê học tập</title>
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <link rel="stylesheet" href="assets/css/owl.css">
    <link rel="stylesheet" href="assets/css/animate.css">
    <link rel="stylesheet" href="https://unpkg.com/swiper@7/swiper-bundle.min.css"/>
    <style>
    body {
        font-family: 'Poppins', sans-serif;
        background: #1a1a1a;
        color: #fff;
        padding-top: 80px;
    }
    h1 {
        color: #ec6090;
        font-weight: 600;
        margin-bottom: 20px;
        text-align: center;
    }
    h3 {
        color: #ec6090;
        font-weight: 600;
        margin-bottom: 20px;
    }
    .main-profile {
        background-color: #2a2a2a;
        padding: 30px;
        border-radius: 15px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
    }
    table {
        width: 100%;
        border-collapse: collapse;
        background: #2a2a2a;
        border-radius: 10px;
        overflow: hidden;
        margin-top: 20px;
    }
    table th, table td {
        padding: 12px;
        text-align: center;
        border-bottom: 1px solid #3a3a3a;
    }
    table th {
        background: linear-gradient(135deg, #ec6090, #e75485);
        color: #fff;
        font-weight: 600;
    }
    table td {
        color: #ccc;
    }
    select {
        padding: 8px;
        border-radius: 5px;
        background: #3a3a3a;
        color: #fff;
        border: 1px solid #ec6090;
        margin-top: 10px;
    }
    .chart-container {
        background: #2a2a2a;
        padding: 20px;
        border-radius: 15px;
        margin-top: 40px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
    }
    .main-button a {
        background: linear-gradient(135deg, #ec6090, #e75485);
        color: #fff;
        padding: 10px 20px;
        border-radius: 25px;
        text-decoration: none;
        font-weight: 500;
    }
    .main-button a:hover {
        background: linear-gradient(135deg, #e75485, #d94475);
    }
    header {
        position: fixed;
        top: 0;
        width: 100%;
        z-index: 1000;
        background: #1a1a1a;
        box-shadow: 0 2px 5px rgba(0, 0, 0, 0.3);
        transition: background 0.3s ease;
    }
    header.background-header {
        background: rgba(26, 26, 26, 0.9);
    }
    .pagination {
        margin-top: 20px;
        display: flex; /* Sử dụng flexbox để căn giữa */
        justify-content: center; /* Căn giữa các nút */
        align-items: center; /* Căn giữa theo chiều dọc */
        gap: 8px; /* Khoảng cách giữa các nút */
    }
    .pagination a {
        color: #ec6090;
        padding: 8px 16px;
        text-decoration: none;
        border: 1px solid #ec6090;
        border-radius: 5px;
        transition: background 0.3s ease;
    }
    .pagination a.active {
        background: linear-gradient(135deg, #ec6090, #e75485);
        color: #fff;
    }
    .pagination a:hover:not(.active) {
        background: #3a3a3a;
    }
    .pagination a.prev, .pagination a.next {
        font-weight: bold;
        padding: 8px 12px; /* Giảm nhẹ padding để nút "Trước"/"Sau" gọn hơn */
    }
</style>
</head>
<body>
    <div id="js-preloader" class="js-preloader">
        <div class="preloader-inner">
            <span class="dot"></span>
            <div class="dots"><span></span><span></span><span></span></div>
        </div>
    </div>

    <%@include file="navbar.jsp" %>

    <div class="container">
        <div class="row">
            <div class="col-lg-12">
                <div class="page-content">
                    <div class="main-profile">
                        <h1>Thống kê học tập</h1>

                        <c:choose>
                            <c:when test="${role == 'Student'}">
                                <h3>Thống kê của bạn:</h3>
                                <table>
                                    <tr>
                                        <th>Lần thi</th>
                                        <th>Tên bài thi</th>
                                        <th>Bài học</th>
                                        <th>Thời gian làm bài</th>
                                        <th>Điểm tổng</th>
                                    </tr>
                                    <c:forEach var="attempt" items="${stats}">
                                        <tr>
                                            <td>${attempt.attemptId}</td>
                                            <td>${attempt.test.testName}</td>
                                            <td>
                                                <c:forEach var="result" items="${attempt.testQuestionResults}">
                                                    ${result.question.lesson.lessonName}<br />
                                                </c:forEach>
                                            </td>
                                            <td><fmt:formatDate value="${attempt.startTime}" pattern="dd/MM/yyyy HH:mm:ss" /> - <fmt:formatDate value="${attempt.endTime}" pattern="dd/MM/yyyy HH:mm:ss" /></td>
                                            <td>${attempt.totalScore}</td>
                                        </tr>
                                    </c:forEach>
                                </table>

                                <!-- Phân trang -->
                                <div class="pagination">
                                    <c:if test="${currentPage > 1}">
                                        <a href="learningStatistic?page=${currentPage - 1}&chartMode=${chartMode != null ? chartMode : 'all'}" class="prev">« Trước</a>
                                    </c:if>
                                    <c:forEach begin="${startPage}" end="${endPage}" var="i">
                                        <a href="learningStatistic?page=${i}&chartMode=${chartMode != null ? chartMode : 'all'}"
                                           class="${i == currentPage ? 'active' : ''}">${i}</a>
                                    </c:forEach>
                                    <c:if test="${currentPage < totalPages}">
                                        <a href="learningStatistic?page=${currentPage + 1}&chartMode=${chartMode != null ? chartMode : 'all'}" class="next">Sau »</a>
                                    </c:if>
                                </div>

                                <!-- Tùy chọn biểu đồ -->
                                <div style="margin-top: 20px;">
                                    <select id="chartMode" onchange="window.location.href = 'learningStatistic?page=${currentPage}&chartMode=' + this.value">
                                        <option value="all" ${chartMode == 'all' || empty chartMode ? 'selected' : ''}>Xem tổng thể</option>
                                        <option value="page" ${chartMode == 'page' ? 'selected' : ''}>Xem theo trang</option>
                                    </select>
                                </div>

                                <div class="chart-container">
                                    <canvas id="scoreChart"></canvas>
                                </div>
                            </c:when>

                            <c:when test="${role == 'Parent'}">
                                <h3>Thống kê của con bạn:</h3>
                                <c:if test="${not empty linkedStudents}">
                                    <form>
                                        <select name="studentId" onchange="window.location.href = 'learningStatistic?studentId=' + this.value + '&page=1&chartMode=${chartMode != null ? chartMode : 'all'}'">
                                            <option value="0">Chọn học sinh</option>
                                            <c:forEach var="student" items="${linkedStudents}">
                                                <option value="${student.userId}" ${studentId == student.userId ? 'selected' : ''}>
                                                    ${student.fullName}
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </form>

                                    <c:if test="${not empty studentId and studentId != '0'}">
                                        <table>
                                            <tr>
                                                <th>Lần thi</th>
                                                <th>Tên bài thi</th>
                                                <th>Bài học</th>
                                                <th>Thời gian làm bài</th>
                                                <th>Điểm tổng</th>
                                            </tr>
                                            <c:forEach var="attempt" items="${stats}">
                                                <tr>
                                                    <td>${attempt.attemptId}</td>
                                                    <td>${attempt.test.testName}</td>
                                                    <td>
                                                        <c:forEach var="result" items="${attempt.testQuestionResults}">
                                                            ${result.question.lesson.lessonName}<br />
                                                        </c:forEach>
                                                    </td>
                                                    <td><fmt:formatDate value="${attempt.startTime}" pattern="dd/MM/yyyy HH:mm:ss" /> - <fmt:formatDate value="${attempt.endTime}" pattern="dd/MM/yyyy HH:mm:ss" /></td>
                                                    <td>${attempt.totalScore}</td>
                                                </tr>
                                            </c:forEach>
                                        </table>

                                        <!-- Phân trang -->
                                        <div class="pagination">
                                            <c:if test="${currentPage > 1}">
                                                <a href="learningStatistic?page=${currentPage - 1}&studentId=${studentId}&chartMode=${chartMode != null ? chartMode : 'all'}" class="prev">« Trước</a>
                                            </c:if>
                                            <c:forEach begin="${startPage}" end="${endPage}" var="i">
                                                <a href="learningStatistic?page=${i}&studentId=${studentId}&chartMode=${chartMode != null ? chartMode : 'all'}"
                                                   class="${i == currentPage ? 'active' : ''}">${i}</a>
                                            </c:forEach>
                                            <c:if test="${currentPage < totalPages}">
                                                <a href="learningStatistic?page=${currentPage + 1}&studentId=${studentId}&chartMode=${chartMode != null ? chartMode : 'all'}" class="next">Sau »</a>
                                            </c:if>
                                        </div>

                                        <!-- Tùy chọn biểu đồ -->
                                        <div style="margin-top: 20px;">
                                            <select id="chartMode" onchange="window.location.href = 'learningStatistic?page=${currentPage}&studentId=${studentId}&chartMode=' + this.value">
                                                <option value="all" ${chartMode == 'all' || empty chartMode ? 'selected' : ''}>Xem tổng thể</option>
                                                <option value="page" ${chartMode == 'page' ? 'selected' : ''}>Xem theo trang</option>
                                            </select>
                                        </div>

                                        <div class="chart-container">
                                            <canvas id="scoreChart"></canvas>
                                        </div>
                                    </c:if>
                                </c:if>

                                <c:if test="${empty linkedStudents}">
                                    <p>Không có học sinh nào được liên kết.</p>
                                </c:if>
                            </c:when>

                            <c:otherwise>
                                <p>Bạn không có quyền truy cập.</p>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>

        <footer>
            <div class="container">
                <div class="row">
                    <div class="col-lg-12">
                        <p>Copyright © 2036 <a href="#">Cyborg Gaming</a> Company. All rights reserved.
                            <br>Design: <a href="https://api.x.ai" target="_blank" title="free APIs">xAI</a></p>
                    </div>
                </div>
            </div>
        </footer>

        <!-- Scripts -->
        <script src="vendor/jquery/jquery.min.js"></script>
        <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
        <script src="assets/js/isotope.min.js"></script>
        <script src="assets/js/owl-carousel.js"></script>
        <script src="assets/js/tabs.js"></script>
        <script src="assets/js/popup.js"></script>
        <script src="assets/js/custom.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/chartjs-plugin-datalabels"></script>

        <script>
            const labels = [];
            const scores = [];

            <c:choose>
                <c:when test="${chartMode == 'page' || empty chartMode}">
                    <c:forEach var="attempt" items="${stats}">
                        <c:set var="startDate">
                            <fmt:formatDate value="${attempt.startTime}" pattern="dd/MM/yyyy" />
                        </c:set>
                        <c:set var="label" value="${attempt.test.testName} - Attempt ${attempt.attemptId} (${startDate})" />
                        labels.push("${label}");
                        scores.push(${attempt.totalScore});
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach var="attempt" items="${allStats}">
                        <c:set var="startDate">
                            <fmt:formatDate value="${attempt.startTime}" pattern="dd/MM/yyyy" />
                        </c:set>
                        <c:set var="label" value="${attempt.test.testName} - Attempt ${attempt.attemptId} (${startDate})" />
                        labels.push("${label}");
                        scores.push(${attempt.totalScore});
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            const ctx = document.getElementById('scoreChart').getContext('2d');
            new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: labels,
                    datasets: [{
                        label: 'Điểm tổng',
                        data: scores,
                        backgroundColor: 'rgba(236, 96, 144, 0.6)',
                        borderColor: 'rgba(236, 96, 144, 1)',
                        borderWidth: 1,
                        borderRadius: 6
                    }]
                },
                options: {
                    responsive: true,
                    plugins: {
                        title: {
                            display: true,
                            text: 'Biểu đồ điểm các bài thi',
                            font: { size: 18, family: 'Poppins' },
                            color: '#fff'
                        },
                        legend: { display: false },
                        datalabels: {
                            anchor: 'end',
                            align: 'top',
                            formatter: (value) => value + ' điểm',
                            font: { weight: 'bold', family: 'Poppins' },
                            color: '#fff'
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: { display: true, text: 'Điểm', color: '#fff', font: { family: 'Poppins' } },
                            ticks: { color: '#ccc' },
                            grid: { color: '#3a3a3a' }
                        },
                        x: {
                            title: { display: true, text: 'Tên bài thi', color: '#fff', font: { family: 'Poppins' } },
                            ticks: { color: '#ccc', maxRotation: 45, minRotation: 45 },
                            grid: { color: '#3a3a3a' }
                        }
                    }
                },
                plugins: [ChartDataLabels]
            });

            window.addEventListener('scroll', function () {
                var scroll = window.scrollY;
                var header = document.querySelector('header');
                var mainProfile = document.querySelector('.main-profile');

                if (mainProfile && scroll >= mainProfile.offsetTop - header.offsetHeight) {
                    header.classList.add('background-header');
                } else {
                    header.classList.remove('background-header');
                }
            });
        </script>
    </body>
</html>