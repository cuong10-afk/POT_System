<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <title>Test AI Chat Response</title>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 20px;
            background-color: #f0f0f0;
        }
        .container {
            max-width: 600px;
            margin: 0 auto;
            background: #fff;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
        }
        .input-group {
            margin-bottom: 15px;
        }
        #messageInput {
            width: 70%;
            padding: 8px;
            margin-right: 10px;
        }
        #sendButton {
            padding: 8px 15px;
            background-color: #4CAF50;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }
        #sendButton:hover {
            background-color: #45a049;
        }
        #responseArea {
            margin-top: 15px;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            min-height: 100px;
            background-color: #f9f9f9;
            white-space: pre-wrap;
        }
        .error {
            color: red;
        }
    </style>
</head>
<body>
    <div class="container">
        <h2>Test AI Chat Response</h2>
        <div class="input-group">
            <input type="text" id="messageInput" placeholder="Enter your message...">
            <button id="sendButton">Send</button>
        </div>
        <div id="responseArea">No response yet...</div>
    </div>

    <script>
        $(document).ready(function() {
            $("#sendButton").click(function() {
                const message = $("#messageInput").val().trim();
                if (message) {
                    console.log("Sending message:", message);
                    $.ajax({
                        url: "${pageContext.request.contextPath}/aiChat",
                        type: "POST",
                        contentType: "application/x-www-form-urlencoded; charset=UTF-8",
                        data: {
                            message: message,
                            lessonId: "1" // Mặc định lessonId là 1
                        },
                        dataType: "json",
                        success: function(response) {
                            console.log("AJAX success: response=", response);
                            const responseArea = $("#responseArea");
                            if (response && response.error) {
                                responseArea.text("Error: " + (response.error || "Unknown error occurred"));
                                responseArea.addClass("error");
                            } else if (response && response.answer) {
                                responseArea.text("AI Response: " + response.answer);
                                responseArea.removeClass("error");
                            } else {
                                responseArea.text("Error: Invalid response format");
                                responseArea.addClass("error");
                            }
                        },
                        error: function(xhr, status, error) {
                            console.error("AJAX error: status=", status, "error=", error, "responseText=", xhr.responseText);
                            const responseArea = $("#responseArea");
                            responseArea.text("Request failed: " + xhr.status + " - " + (error || "Unknown error") + "\nResponse: " + xhr.responseText);
                            responseArea.addClass("error");
                        }
                    });
                    $("#messageInput").val("");
                } else {
                    alert("Please enter a message!");
                }
            });
        });
    </script>
</body>
</html>