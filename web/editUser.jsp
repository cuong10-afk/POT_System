<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sửa Thông Tin Người Dùng</title>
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
        .container {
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
        .form-container {
            background: linear-gradient(to bottom, #ffffff, #f1f4f8);
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            width: 100%;
            max-width: 850px;
            transition: transform 0.3s ease;
        }
        .form-container:hover {
            transform: translateY(-5px);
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
        .form-group input[readonly] {
            background-color: #e9ecef;
            cursor: not-allowed;
        }
        .form-group small {
            color: #e74c3c;
            font-size: 12px;
        }
        .hidden {
            display: none;
        }
        button, a.btn {
            padding: 10px 20px;
            background-color: #3498db;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
            text-decoration: none;
            display: inline-block;
            margin-right: 10px;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }
        button:hover, a.btn:hover {
            background-color: #2c3e50;
            transform: scale(1.05);
        }
        @media (max-width: 768px) {
            .container {
                margin-left: 0;
                width: 100%;
                padding: 15px;
            }
        }
    </style>
    <script src="assets/js/validation.js"></script>
    <script>
        function toggleFields() {
            var role = document.getElementById("role").value;
            var studentFields = document.getElementById("studentFields");
            var managerFields = document.getElementById("managerFields");
            var parentFields = document.getElementById("parentFields");
            var approverFields = document.getElementById("approverFields");
            if (role === "Student") {
                studentFields.classList.remove("hidden");
                managerFields.classList.add("hidden");
                parentFields.classList.add("hidden");
                approverFields.classList.add("hidden");
            } else if (role === "Content Manager") {
                studentFields.classList.add("hidden");
                managerFields.classList.remove("hidden");
                parentFields.classList.add("hidden");
                approverFields.classList.add("hidden");
            } else if (role === "Parent") {
                studentFields.classList.add("hidden");
                managerFields.classList.add("hidden");
                parentFields.classList.remove("hidden");
                approverFields.classList.add("hidden");
            } else if (role === "Content Approver") {
                studentFields.classList.add("hidden");
                managerFields.classList.add("hidden");
                parentFields.classList.add("hidden");
                approverFields.classList.remove("hidden");
            } else {
                studentFields.classList.add("hidden");
                managerFields.classList.add("hidden");
                parentFields.classList.add("hidden");
                approverFields.classList.add("hidden");
            }
        }
    </script>
</head>
<body>
    <div class="container">
        <h1>Sửa Thông Tin Người Dùng</h1>
        <%@include file="sidebar.jsp" %>
        <div class="form-container">
            <form action="editUser" method="post" onsubmit="return validateForm()">
                <input type="hidden" name="userId" value="${user.userId}">
                <div class="form-group">
                    <label for="username">Tên đăng nhập:</label>
                    <input type="text" class="form-control" id="username" name="username" value="${user.username}" readonly>
                </div>
                <div class="form-group">
                    <label for="email">Email:</label>
                    <input type="email" class="form-control" id="email" name="email" value="${user.email}" readonly>
                </div>
                <div class="form-group">
                    <label for="role">Vai trò:</label>
                    <select class="form-control" id="role" name="role" onchange="toggleFields()" required>
                        <option value="Admin" ${user.role == 'Admin' ? 'selected' : ''}>Admin</option>
                        <option value="Content Manager" ${user.role == 'Content Manager' ? 'selected' : ''}>Content Manager</option>
                        <option value="Student" ${user.role == 'Student' ? 'selected' : ''}>Student</option>
                        <option value="Parent" ${user.role == 'Parent' ? 'selected' : ''}>Parent</option>
                        <option value="Content Approver" ${user.role == 'Content Approver' ? 'selected' : ''}>Content Approver</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="fullName">Họ tên:</label>
                    <input type="text" class="form-control" id="fullName" name="fullName" value="${user.fullName}" required>
                </div>
                <div class="form-group">
                    <label for="dob">Ngày sinh:</label>
                    <input type="date" class="form-control" id="dob" name="dob" value="${user.dob}">
                </div>
                <div class="form-group">
                    <label for="phone">Số điện thoại:</label>
                    <input type="text" class="form-control" id="phone" name="phone" value="${user.phone}">
                </div>
                <div class="form-group">
                    <label for="status">Trạng thái:</label>
                    <select class="form-control" id="status" name="status" required>
                        <option value="Active" ${user.status == 'active' ? 'selected' : ''}>Active</option>
                        <option value="Inactive" ${user.status == 'inactive' ? 'selected' : ''}>Inactive</option>
                    </select>
                </div>
                <div id="studentFields" class="${user.role != 'Student' ? 'hidden' : ''}">
                    <div class="form-group">
                        <label for="gradeId">Lớp:</label>
                        <input type="number" class="form-control" id="gradeId" name="gradeId" value="${user.gradeId}">
                    </div>
                    <div class="form-group">
                        <label for="parentId">ID phụ huynh:</label>
                        <input type="number" class="form-control" id="parentId" name="parentId" value="${user.parentId}">
                    </div>
                </div>
                <div id="managerFields" class="${user.role != 'Content Manager' ? 'hidden' : ''}">
                    <div class="form-group">
                        <label for="specialization">Chuyên môn:</label>
                        <input type="text" class="form-control" id="specialization" name="specialization" value="${user.specialization}">
                    </div>
                    <div class="form-group">
                        <label for="workTime">Thời gian làm việc:</label>
                        <input type="text" class="form-control" id="workTime" name="workTime" value="${user.workTime}">
                    </div>
                </div>
                <div id="approverFields" class="${user.role != 'Content Approver' ? 'hidden' : ''}">
                    <div class="form-group">
                        <label for="specialization">Chuyên môn:</label>
                        <input type="text" class="form-control" id="specialization" name="specialization" value="${user.specialization}">
                    </div>
                    <div class="form-group">
                        <label for="workTime">Thời gian làm việc:</label>
                        <input type="text" class="form-control" id="workTime" name="workTime" value="${user.workTime}">
                    </div>
                </div>
                <div id="parentFields" class="${user.role != 'Parent' ? 'hidden' : ''}">
                    <div class="form-group">
                        <label for="balance">Số dư ví($):</label>
                        <input type="number" class="form-control" id="balance" name="balance" 
                               value="${balance}" step="0.01" min="0" readonly>
                        <c:if test="${user.role == 'Parent' && wallet == null}">
                            <small class="text-danger">Ví chưa được tạo cho phụ huynh này.</small>
                        </c:if>
                    </div>
                </div>
                <div>
                    <button type="submit" class="btn">Cập nhật người dùng</button>
                    <a href="userList" class="btn">Quay lại</a>
                </div>
            </form>
        </div>
        <script>
            toggleFields(); // Khởi tạo trạng thái hiển thị các trường dựa trên vai trò hiện tại
        </script>
    </div>
</body>
</html>