<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Nạp tiền vào ví</title>
</head>
<body>
    <h1>Nạp tiền vào ví</h1>
    
    <c:if test="${not empty error}">
        <p style="color: red">${error}</p>
    </c:if>
    <c:if test="${not empty message}">
        <p style="color: green">${message}</p>
    </c:if>
    
    <p>Số dư hiện tại: ${wallet.balance} VND</p>
    <p>Vui lòng chuyển khoản theo thông tin sau:</p>
    <img src="${qrCodePath}" alt="QR Code" width="200" height="200">
    <p>Nội dung chuyển khoản: ${transferContent}</p>
    
    <form action="WalletTopUpServlet" method="post">
        <label for="amount">Số tiền muốn nạp (VND):</label>
        <input type="number" id="amount" name="amount" min="1" required>
        <br><br>
        <button type="submit" name="action" value="confirm">Confirm Payment</button>
        <button type="submit" name="action" value="cancel">Cancel</button>
        <button type="submit" name="action" value="back">Back</button>
    </form>
</body>
</html>