<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Chỉnh Sửa Gói Học</title>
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
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }
        .custom-form-container {
            background: linear-gradient(to bottom, #ffffff, #f1f4f8);
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            width: 850px;
            max-width: 90%;
            transition: transform 0.3s ease;
        }
        .custom-form-container:hover {
            transform: translateY(-5px);
        }
        h2 {
            color: #2c3e50;
            font-size: 28px;
            font-weight: 700;
            margin-bottom: 20px;
            text-align: center;
            text-transform: uppercase;
            letter-spacing: 1px;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            font-weight: 500;
            color: #2c3e50;
            display: block;
            margin-bottom: 8px;
        }
        .custom-input {
            width: 100%;
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 8px;
            font-size: 14px;
            background-color: #fff;
            transition: border-color 0.3s ease, box-shadow 0.3s ease;
        }
        .custom-input:focus {
            border-color: #3498db;
            box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
            outline: none;
        }
        button {
            width: 100%;
            padding: 12px;
            background-color: #3498db;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 500;
            cursor: pointer;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        button:hover {
            background-color: #2c3e50;
            transform: scale(1.05);
        }
        .error {
            color: red;
            text-align: center;
            margin-bottom: 20px;
        }
        a {
            display: block;
            text-align: center;
            margin-top: 20px;
            color: #3498db;
            text-decoration: none;
            font-weight: 500;
        }
        a:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body class="min-h-screen flex items-center justify-center">
    <form action="${pageContext.request.contextPath}/packageListAdmin" method="post" class="custom-form-container space-y-6">
        <input type="hidden" name="action" value="edit">
        <input type="hidden" name="packageId" value="${pkg.packageId}">
        <h2><span class="text-purple-400 text-4xl">＋</span> Chỉnh Sửa Gói Học</h2>

        <c:if test="${not empty errorMessage}">
            <p class="error">${errorMessage}</p>
        </c:if>

        <div class="form-group">
            <label class="block mb-1">Tên Gói Học</label>
            <input type="text" name="packageName" value="${pkg.packageName}" class="custom-input" required />
        </div>

        <div class="form-group">
            <label class="block mb-1">Giá (VND)</label>
            <input type="number" name="price" value="${pkg.price}" step="0.01" min="0" class="custom-input" required />
        </div>

        <div class="form-group">
            <label class="block mb-1">Thời Lượng (Ngày)</label>
            <input type="number" name="duration" value="${pkg.duration}" min="1" class="custom-input" required />
        </div>

        <div class="form-group">
            <label class="block mb-1">Trạng Thái</label>
            <select name="status" class="custom-input">
                <option value="active" ${pkg.status == 'active' ? 'selected' : ''}>Hoạt Động</option>
                <option value="inactive" ${pkg.status == 'inactive' ? 'selected' : ''}>Không Hoạt Động</option>
            </select>
        </div>

        <div class="pt-2">
            <button type="submit">＋ Cập Nhật Gói Học</button>
        </div>

        <div class="text-center">
            <a href="${pageContext.request.contextPath}/packageListAdmin">← Back to List</a>
        </div>
    </form>

    <script>
        document.addEventListener("DOMContentLoaded", function () {
            const sidebar = document.getElementById("sidebar");
            if (sidebar) sidebar.classList.add("hidden");
        });
    </script>
</body>
</html>