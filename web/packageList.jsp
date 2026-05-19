<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Service Package List</title>
        <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap" rel="stylesheet">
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
            .sidebar {
                width: 250px;
                height: 100vh;
                position: fixed;
                top: 0;
                left: 0;
                background: linear-gradient(to bottom, #2c3e50, #34495e);
                padding-top: 20px;
                color: white;
                transition: all 0.3s ease;
                border-top-right-radius: 25px;
                overflow-y: auto;
            }
            .sidebar.active {
                left: 0;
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
                background-color: #3e5c76;
                padding-left: 30px;
            }
            .submenu a {
                padding: 10px 20px;
                font-size: 14px;
            }
            .menu-item {
                position: relative;
            }
            .menu-item:hover .submenu {
                display: block;
            }
            .content {
                margin-left: 250px;
                padding: 20px;
                min-height: 100vh;
                background: #ffffff;
                border-radius: 15px;
                box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
                transition: margin-left 0.3s ease;
                width: 80%;
                margin: 20px auto;
            }
            h1 {
                color: #2c3e50;
                margin-bottom: 20px;
                text-align: center;
                font-size: 24px;
            }
            .error {
                color: #e74c3c;
                text-align: center;
                margin-bottom: 15px;
            }
            .package-list {
                margin-bottom: 40px;
                display: grid;
                grid-template-columns: repeat(4, 1fr);
                gap: 20px;
                justify-items: center;
            }
            .package-card {
                background-color: #FDECEF;
                border-radius: 15px;
                padding: 20px;
                width: 100%;
                max-width: 290px;
                box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
                transition: transform 0.2s ease;
            }
            .package-card:hover {
                transform: translateY(-5px);
            }
            .package-card h3 {
                color: #000000;
                margin-top: 0;
                font-size: 18px;
            }
            .package-card p {
                color: #4A4A4A;
                margin: 5px 0;
                font-size: 14px;
            }
            .btn-pink {
                background-color: #F06292;
                color: white;
                border-radius: 20px;
                padding: 10px 20px;
                font-weight: bold;
                border: none;
                cursor: pointer;
                text-decoration: none;
                display: inline-block;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .btn-pink:hover {
                background-color: #EC407A;
                transform: translateY(-2px);
            }
            .ec-pro-pagination {
                margin-top: 1rem;
            }
            .pagination {
                justify-content: center;
            }
            .page-item.active .page-link {
                background-color: #F06292;
                border-color: #F06292;
                color: white;
            }
            .page-link {
                color: #F06292;
                transition: background-color 0.3s ease, transform 0.2s ease;
            }
            .page-link:hover {
                background-color: #FDECEF;
                color: #EC407A;
            }
            .page-item.disabled .page-link {
                cursor: not-allowed;
                opacity: 0.65;
            }
            @keyframes fadeIn {
                from {
                    opacity: 0;
                }
                to {
                    opacity: 1;
                }
            }
            .content {
                animation: fadeIn 0.5s ease-in;
                margin-top: 120px;
                max-height: 100px;
                height: 100%;
            }
            @media (max-width: 1200px) {
                .package-list {
                    grid-template-columns: repeat(2, 1fr);
                }
            }
            .content h1 {
                margin-bottom: 20px;
                margin-top: 20px;
            }
            @media (max-width: 768px) {
                .content {
                    margin-left: 0;
                    width: 100%;
                }
                .package-list {
                    grid-template-columns: 1fr;
                    align-items: center;
                }
                .package-card {
                    width: 100%;
                    max-width: 300px;
                }
            }
        </style>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="content">
            <h1>SERVICE PACKAGE LIST</h1>
            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>
            <div class="package-list">
                <c:forEach var="selectedPackage" items="${packages}">
                    <div class="package-card">
                        <h3>${selectedPackage.packageName}</h3>
                        <p>Price: ${selectedPackage.price} $</p>
                        <p>Duration: ${selectedPackage.duration} months</p>
                        <p>Status: ${selectedPackage.status}</p>
                        <a href="purchasePackage?packageId=${selectedPackage.packageId}" class="btn-pink">Select Package</a>
                    </div>
                </c:forEach>
            </div>
            <div class="ec-pro-pagination mt-3">
                <ul class="pagination justify-content-center">
                    <c:if test="${totalPages > 1}">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link" href="packageList?page=${currentPage - 1}" tabindex="-1">Previous</a>
                        </li>
                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="packageList?page=${i}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link" href="packageList?page=${currentPage + 1}">Next</a>
                        </li>
                    </c:if>
                </ul>
            </div>
        </div>
        <script>
            document.addEventListener("DOMContentLoaded", function () {
                const sidebar = document.querySelector(".sidebar");
                sidebar.classList.add("active");

                const menuItems = document.querySelectorAll(".menu-item");
                menuItems.forEach(item => {
                    item.addEventListener("click", function (e) {
                        const submenu = this.querySelector(".submenu");
                        if (submenu) {
                            e.preventDefault();
                            submenu.style.display = submenu.style.display === "block" ? "none" : "block";
                        }
                    });
                });
            });
        </script>
    </body>
</html>