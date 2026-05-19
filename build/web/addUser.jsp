<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
    <head>
        <title>Thêm người dùng mới</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
        <style>
            body {
                background: #f4f6f9;
                padding: 20px;
            }
            .form-container {
                background: #fff;
                padding: 20px;
                border-radius: 10px;
                box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
            }
            .form-group {
                margin-bottom: 15px;
            }
            .hidden {
                display: none;
            }
            .container{
                margin-left: 275px;
            }
        </style>
        <script>
            function toggleFields() {
                var role = document.getElementById("role").value;
                var studentFields = document.getElementById("studentFields");
                var mentorFields = document.getElementById("mentorFields");
                if (role === "Student") {
                    studentFields.classList.remove("hidden");
                    mentorFields.classList.add("hidden");
                } else if (role === "Mentor") {
                    studentFields.classList.add("hidden");
                    mentorFields.classList.remove("hidden");
                } else {
                    studentFields.classList.add("hidden");
                    mentorFields.classList.add("hidden");
                }
            }
        </script>
    </head>
    <body>
        <div class="container">
            <h1>Thêm người dùng mới</h1>
                        <%@include file="sidebar.jsp" %>
            <div class="form-container">
                <% if (request.getAttribute("error") != null) { %>
                <div style="color: red;">
                    <%= request.getAttribute("error") %>
                </div>
                <% } %>
                <form action="addUser" method="post">
                    <div class="form-group">
                        <label for="username">Tên đăng nhập:</label>
                        <input type="text" class="form-control" id="username" name="username" required>
                    </div>
                    <div class="form-group">
                        <label for="password">Mật khẩu:</label>
                        <input type="password" class="form-control" id="password" name="password" required>
                    </div>
                    <div class="form-group">
                        <label for="email">Email:</label>
                        <input type="email" class="form-control" id="email" name="email" required>
                    </div>
                    <div class="form-group">
                        <label for="role">Vai trò:</label>
                        <select class="form-control" id="role" name="role" onchange="toggleFields()" required>
                            <option value="">Chọn vai trò</option>
                            <option value="Admin">Admin</option>
                            <option value="Mentor">Mentor</option>
                            <option value="Student">Student</option>
                            <option value="Parent">Parent</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="fullName">Họ tên:</label>
                        <input type="text" class="form-control" id="fullName" name="fullName" required>
                    </div>
                    <div class="form-group">
                        <label for="dob">Ngày sinh:</label>
                        <input type="date" class="form-control" id="dob" name="dob">
                    </div>
                    <div class="form-group">
                        <label for="phone">Số điện thoại:</label>
                        <input type="text" class="form-control" id="phone" name="phone">
                    </div>
                    <div class="form-group">
                        <label for="status">Trạng thái:</label>
                        <select class="form-control" id="status" name="status" required>
                            <option value="Active">Active</option>
                            <option value="Inactive">Inactive</option>
                        </select>
                    </div>
                    <div id="studentFields" class="hidden">
                        <div class="form-group">
                            <label for="gradeId">Lớp:</label>
                            <input type="number" class="form-control" id="gradeId" name="gradeId">
                        </div>
                        <div class="form-group">
                            <label for="parentId">ID phụ huynh:</label>
                            <input type="number" class="form-control" id="parentId" name="parentId">
                        </div>
                    </div>
                    <div id="mentorFields" class="hidden">
                        <div class="form-group">
                            <label for="specialization">Chuyên môn:</label>
                            <input type="text" class="form-control" id="specialization" name="specialization">
                        </div>
                        <div class="form-group">
                            <label for="workTime">Thời gian làm việc:</label>
                            <input type="text" class="form-control" id="workTime" name="workTime">
                        </div>
                    </div>

                    <div>
                        <button style="background-color: #22c55e; border: none; padding: 7px 5px" type="submit" class="btn btn-primary">Thêm người dùng</button>
                        <a href="userList" class="btn btn-primary">Quay lại</a>
                    </div>
                </form>
            </div>
        </div>
    </body>
</html>