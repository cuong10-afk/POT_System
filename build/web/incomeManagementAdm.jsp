<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản Lý Thu Nhập</title>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Roboto', sans-serif;
            background: linear-gradient(to right, #f4f4f4, #e0e7ff);
            display: flex;
            min-height: 100vh;
        }
        .sidebar {
            width: 250px;
            height: 100vh;
            position: fixed;
            top: 0;
            left: 0;
            background: linear-gradient(to bottom, #2c3e50, #34495e);
            padding-top: 20px;
            color: white;
            overflow-y: auto;
            z-index: 1000;
            /* Loại bỏ transition để ngăn thay đổi trạng thái */
        }
        .sidebar h3 {
            text-align: center;
            margin-bottom: 20px;
            font-size: 20px;
            transition: transform 0.3s ease;
        }
        .sidebar h3:hover {
            transform: scale(1.1);
        }
        .sidebar a {
            display: flex;
            align-items: center;
            padding: 15px 20px;
            color: white;
            text-decoration: none;
            font-size: 16px;
            transition: all 0.3s ease;
            opacity: 0.9;
        }
        .sidebar a i {
            margin-right: 10px;
        }
        .sidebar a:hover {
            opacity: 1;
            background-color: #34495e;
            padding-left: 25px;
        }
        .sidebar a.active {
            background-color: #3498db;
            font-weight: bold;
            transform: scale(1.02);
        }
        .submenu {
            display: none;
            padding-left: 20px;
        }
        .submenu a {
            padding: 10px 20px;
            font-size: 14px;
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
        .content h3 {
            color: #3498db;
        }
        h3 {
            font-size: 20px;
            font-weight: 500;
            margin-bottom: 30px;
            text-align: center;
        }
        .filter-container {
            background: linear-gradient(to bottom, #ffffff, #f1f4f8);
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            max-width: 700px;
            width: 100%;
            margin: 20px 0;
            transition: transform 0.3s ease;
        }
        .filter-container:hover {
            transform: translateY(-5px);
        }
        .filter-container form {
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            gap: 15px;
        }
        .filter-container label {
            font-weight: 500;
            color: #2c3e50;
            margin-right: 10px;
            line-height: 34px;
        }
        .filter-container select,
        .filter-container input[type="number"] {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 8px;
            font-size: 14px;
            background-color: #fff;
            transition: border-color 0.3s ease, box-shadow 0.3s ease;
        }
        .filter-container select:focus,
        .filter-container input[type="number"]:focus {
            border-color: #3498db;
            box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
            outline: none;
        }
        .filter-container button {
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
        .filter-container button:hover {
            background-color: #2c3e50;
            transform: scale(1.05);
        }
        .chart-container {
            max-width: 900px;
            width: 100%;
            background: #fff;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            margin-top: 20px;
            transition: transform 0.3s ease;
        }
        .chart-container:hover {
            transform: translateY(-5px);
        }
        @media (max-width: 768px) {
            .content {
                margin-left: 0;
                width: 100%;
                padding: 15px;
            }
            .filter-container form {
                flex-direction: column;
                align-items: center;
            }
            .filter-container select,
            .filter-container input[type="number"],
            .filter-container button {
                width: 100%;
                max-width: 300px;
            }
            .chart-container {
                padding: 15px;
            }
        }
    </style>
</head>
<body>
    <!-- Include sidebar -->
    <jsp:include page="sidebar.jsp" />
    
    <!-- Nội dung chính -->
    <div class="content">
        <h1>Quản Lý Thu Nhập</h1>
        
        <!-- Tổng doanh thu -->
        <h3>Tổng doanh thu từ trước đến nay: ${totalIncome != null? totalIncome : 0} VNĐ</h3>
        
        <!-- Bộ lọc -->
        <div class="filter-container">
            <form method="get" action="${pageContext.request.contextPath}/incomeManagementAdm">
                <label for="filterType">Loại bộ lọc:</label>
                <select name="filterType" id="filterType" onchange="this.form.submit()">
                    <option value="year" ${empty param.filterType || param.filterType == 'year'? 'selected' : ''}>Theo năm</option>
                    <option value="month" ${param.filterType == 'month'? 'selected' : ''}>Theo tháng</option>
                    <option value="week" ${param.filterType == 'week'? 'selected' : ''}>Theo tuần</option>
                </select>
                
                <label for="year">Năm:</label>
                <select name="year" id="year" onchange="this.form.submit()">
                    <c:forEach var="y" begin="2020" end="2025">
                        <option value="${y}" ${y == param.year? 'selected' : ''}>${y}</option>
                    </c:forEach>
                </select>
                
                <c:if test="${param.filterType == 'month'}">
                    <label for="month">Tháng:</label>
                    <select name="month" id="month" onchange="this.form.submit()">
                        <c:forEach var="m" begin="1" end="12">
                            <option value="${m}" ${m == param.month? 'selected' : ''}>${m}</option>
                        </c:forEach>
                    </select>
                </c:if>
                
                <c:if test="${param.filterType == 'week'}">
                    <label for="week">Tuần:</label>
                    <select name="week" id="week" onchange="this.form.submit()">
                        <c:forEach var="w" begin="1" end="52">
                            <option value="${w}" ${w == param.week? 'selected' : ''}>${w}</option>
                        </c:forEach>
                    </select>
                </c:if>
                
                <button type="submit">Lọc</button>
            </form>
        </div>
        
        <!-- Biểu đồ -->
        <div class="chart-container">
            <canvas id="incomeChart" width="400" height="200"></canvas>
        </div>
        
        <script>
            // Chart.js for income chart
            const ctx = document.getElementById('incomeChart').getContext('2d');
            const incomeChart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: [<c:forEach items="${labels}" var="label">'${label}',</c:forEach>],
                    datasets: [{
                        label: '${filterType == "year"? "Doanh thu theo tháng (VNĐ)" : (filterType == "month"? "Doanh thu theo tuần (VNĐ)" : "Doanh thu theo ngày (VNĐ)")}',
                        data: [<c:forEach items="${data}" var="value">${value},</c:forEach>],
                        backgroundColor: 'rgba(52, 152, 219, 0.2)',
                        borderColor: 'rgba(52, 152, 219, 1)',
                        borderWidth: 1
                    }]
                },
                options: {
                    scales: {
                        y: {
                            beginAtZero: true,
                            grid: { color: '#e0e0e0' },
                            title: { display: true, text: 'Doanh thu (VNĐ)', font: { size: 14, family: 'Roboto' } }
                        },
                        x: {
                            grid: { display: false },
                            title: { display: true, text: '${filterType == "year"? "Tháng" : (filterType == "month"? "Tuần" : "Ngày")}', font: { size: 14, family: 'Roboto' } }
                        }
                    },
                    plugins: {
                        legend: { labels: { font: { family: 'Roboto' } } },
                        tooltip: {
                            callbacks: {
                                label: function(tooltipItem) {
                                    return tooltipItem.label + ': ' + tooltipItem.raw.toLocaleString() + ' VNĐ';
                                }
                            }
                        }
                    }
                }
            });

            // Chỉ xử lý toggle cho submenu, không ảnh hưởng đến sidebar
            document.addEventListener("DOMContentLoaded", function () {
                // Đảm bảo sidebar luôn hiển thị
                const sidebar = document.querySelector(".sidebar");
                if (sidebar) {
                    sidebar.style.left = "0"; // Cố định sidebar ở trạng thái hiển thị
                }

                // Xử lý toggle submenu
                document.querySelectorAll(".toggle-submenu").forEach(function (toggle) {
                    toggle.addEventListener("click", function (e) {
                        e.preventDefault();
                        const submenu = this.nextElementSibling;
                        if (submenu) {
                            submenu.style.display = submenu.style.display === "block" ? "none" : "block";
                        }
                    });
                });
            });
        </script>
    </div>
</body>
</html>