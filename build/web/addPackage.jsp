<%@ page language="java" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Thêm Gói Học Mới</title>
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
            .form-container {
                background: linear-gradient(to bottom, #ffffff, #f1f4f8);
                padding: 40px;
                border-radius: 12px;
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
                width: 850px;
                max-width: 90%;
                transition: transform 0.3s ease;
            }
            .form-container:hover {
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
                display: block;
                font-weight: 500;
                color: #2c3e50;
                margin-bottom: 8px;
            }
            .form-group input,
            .form-group select {
                width: 100%;
                padding: 10px;
                border: 1px solid #ccc;
                border-radius: 8px;
                font-size: 14px;
                background-color: #fff;
                transition: border-color 0.3s ease, box-shadow 0.3s ease;
            }
            .form-group input:focus,
            .form-group select:focus {
                border-color: #3498db;
                box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
                outline: none;
            }
            .submit-button {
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
            .submit-button:hover {
                background-color: #2c3e50;
                transform: scale(1.05);
            }
            .back-button {
                display: block;
                text-align: center;
                margin-top: 20px;
                color: #3498db;
                text-decoration: none;
                font-weight: 500;
            }
            .back-button:hover {
                text-decoration: underline;
            }
        </style>
    </head>
    <body>
        <div class="form-container">
            <h2>➕ Thêm Gói Học Mới</h2>
            <form action="${pageContext.request.contextPath}/packageListAdmin" method="post">
                <input type="hidden" name="action" value="add">

                <div class="form-group">
                    <label for="packageName">Tên Gói Học</label>
                    <input type="text" id="packageName" name="packageName" required>
                </div>

                <div class="form-group">
                    <label for="price">Giá (VNĐ)</label>
                    <input type="number" id="price" name="price" step="0.01" min="0" required>
                </div>

                <div class="form-group">
                    <label for="duration">Thời Lượng (Ngày)</label>
                    <input type="number" id="duration" name="duration" min="1" required>
                </div>

                <div class="form-group">
                    <label for="status">Trạng Thái</label>
                    <select id="status" name="status">
                        <option value="active">Hoạt Động</option>
                        <option value="inactive">Không Hoạt Động</option>
                    </select>
                </div>

                <button type="submit" class="submit-button">➕ Thêm Gói Học</button>
            </form>
            <a href="${pageContext.request.contextPath}/packageListAdmin" class="back-button">← Back to List</a>
        </div>
    </body>
</html>