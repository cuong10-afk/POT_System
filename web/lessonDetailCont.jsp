<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <title>Lesson Details - Cyborg</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/fontawesome.css">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <style>
        body {
            background-color: #fff0f5;
            color: #1e293b;
            font-family: 'Poppins', sans-serif;
            margin: 0;
            padding-left: 400px;
            transition: padding-left 0.3s ease;
        }
        body.sidebar-collapsed {
            padding-left: 60px;
        }
        .page-content {
            width: 100%;
            max-width: 79%;
            margin-left: 18%;
            padding: 30px;
            background: #e0e7ff;
            border-radius: 15px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            transition: all 0.3s ease;
        }
        .page-content:hover {
            transform: translateY(-5px);
            background-color: #ffe4e6;
        }
        .content-section, .question-section {
            background: #f1f5f9;
            padding: 20px;
            border-radius: 15px;
            margin-bottom: 20px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
        }
        .content-section h2, .question-section h3 {
            font-size: 24px;
            font-weight: 700;
            color: #ec6090;
            margin-bottom: 15px;
            font-family: 'Poppins', sans-serif;
        }
        .content-section p {
            font-size: 16px;
            color: #475569;
            line-height: 1.6;
            font-family: 'Poppins', sans-serif;
        }
        .video-container {
            position: relative;
            padding-bottom: 56.25%;
            height: 0;
            overflow: hidden;
            max-width: 100%;
            background: #000;
            border-radius: 15px;
            margin-bottom: 20px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
        }
        .video-container iframe {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
        }
        .question-item {
            background: #e0e7ff;
            padding: 15px;
            border-radius: 15px;
            margin-bottom: 10px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
        }
        .question-item p {
            font-size: 15px;
            color: #1e293b;
            margin: 5px 0;
            font-family: 'Poppins', sans-serif;
        }
        .question-item p strong {
            color: #ec6090;
        }
        .edit-link, .back-link, .create-question-link {
            display: inline-flex;
            align-items: center;
            padding: 10px 20px;
            border-radius: 25px;
            text-decoration: none;
            font-family: 'Poppins', sans-serif;
            font-weight: 500;
            font-size: 14px;
            transition: all 0.3s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        .edit-link {
            background: linear-gradient(135deg, #ec6090, #e75485);
            color: #ffffff;
        }
        .edit-link:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.05);
        }
        .back-link {
            background: linear-gradient(135deg, #94a3b8, #6b7280);
            color: #ffffff;
            margin-bottom: 20px;
        }
        .back-link:hover {
            background: linear-gradient(135deg, #6b7280, #4b5563);
            transform: scale(1.05);
        }
        .create-question-link {
            background: linear-gradient(135deg, #4caf50, #2e7d32);
            color: #ffffff;
            margin-top: 10px;
        }
        .create-question-link:hover {
            background: linear-gradient(135deg, #2e7d32, #1b5e20);
            transform: scale(1.05);
        }
        .error-message {
            color: #ff4d4f;
            font-size: 16px;
            text-align: center;
            margin-bottom: 20px;
            font-family: 'Poppins', sans-serif;
        }
        .chat-button {
            position: fixed;
            bottom: 30px;
            right: 30px;
            background: linear-gradient(135deg, #ec6090, #e75485);
            color: #ffffff;
            width: 60px;
            height: 60px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            cursor: pointer;
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
            transition: all 0.3s ease;
            z-index: 1000;
        }
        .chat-button:hover {
            background: linear-gradient(135deg, #e75485, #d94475);
            transform: scale(1.1);
        }
        .chat-frame {
            position: fixed;
            bottom: 100px;
            right: 30px;
            width: 350px;
            height: 500px;
            background: #f1f5f9;
            border-radius: 15px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
            display: none;
            flex-direction: column;
            z-index: 1000;
            font-family: 'Poppins', sans-serif;
        }
        .chat-frame.open {
            display: flex;
        }
        .chat-header {
            background: linear-gradient(135deg, #ec6090, #e75485);
            color: #ffffff;
            padding: 15px;
            border-top-left-radius: 15px;
            border-top-right-radius: 15px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .chat-header h3 {
            margin: 0;
            font-size: 18px;
            font-weight: 600;
        }
        .chat-close {
            background: none;
            border: none;
            color: #ffffff;
            font-size: 20px;
            cursor: pointer;
        }
        .chat-body {
            flex: 1;
            padding: 15px;
            overflow-y: auto;
            background: #e0e7ff;
        }
        .chat-message {
            background: #ffffff;
            padding: 10px;
            border-radius: 10px;
            margin-bottom: 10px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        .chat-message.user {
            background: #ec6090;
            color: #ffffff;
            text-align: right;
        }
        .chat-message h3 {
            font-size: 18px;
            font-weight: 600;
            color: #ec6090;
            margin: 10px 0;
        }
        .chat-message ul {
            list-style-type: disc;
            padding-left: 20px;
            margin: 10px 0;
        }
        .chat-message li {
            font-size: 14px;
            color: #1e293b;
            margin-bottom: 5px;
        }
        .chat-message strong {
            color: #ec6090;
        }
        .chat-message pre {
            background: #f4f4f4;
            padding: 10px;
            border-radius: 5px;
        }
        .chat-message code {
            font-family: 'Courier New', monospace;
            color: #1e293b;
        }
        .chat-footer {
            padding: 15px;
            border-top: 1px solid #e0e7ff;
            background: #f1f5f9;
            border-bottom-left-radius: 15px;
            border-bottom-right-radius: 15px;
            display: flex;
            align-items: center;
        }
        .chat-input {
            width: 80%;
            padding: 10px;
            border: 1px solid #e0e7ff;
            border-radius: 25px;
            font-family: 'Poppins', sans-serif;
            font-size: 14px;
            outline: none;
        }
        .chat-input:focus {
            border-color: #ec6090;
            box-shadow: 0 0 5px rgba(236, 96, 144, 0.3);
        }
        #sendButton {
            padding: 10px 15px;
            background-color: #ec6090;
            color: #ffffff;
            border: none;
            border-radius: 25px;
            cursor: pointer;
            margin-left: 10px;
        }
        #sendButton:hover {
            background-color: #e75485;
        }
    </style>
</head>
<body>
    <jsp:include page="navbar.jsp"/>
    <jsp:include page="sidebarCont.jsp"/>

    <div class="container">
        <div class="row">
            <div class="col-lg-12">
                <div class="page-content">
                    <a href="lessonListCont?chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="back-link">Back to Lesson List</a>
                    <c:if test="${not empty error}">
                        <p class="error-message">${error}</p>
                    </c:if>
                    <div class="content-section">
                        <h2>Lesson: ${lesson.lessonName}</h2>
                        <div class="video-container">
                            <iframe src="https://www.youtube.com/embed/${lesson.fileUrl}" frameborder="0" allowfullscreen></iframe>
                        </div>
                        <p><strong>Description:</strong> ${lesson.contentText}</p>
                        <a href="editLessonCont?lessonId=${lesson.lessonId}&subjectId=${subjectId}&gradeId=${gradeId}" class="edit-link">Edit Lesson</a>
                        <a href="createQuestionCont?lessonId=${lesson.lessonId}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="create-question-link">Create New Question</a>
                    </div>
                    <div class="question-section">
                        <h3>Quiz Questions</h3>
                        <c:if test="${empty questions}">
                            <p>No questions available for this lesson.</p>
                        </c:if>
                        <c:forEach var="question" items="${questions}">
                            <div class="question-item">
                                <p><strong>Question:</strong> ${question.questionContent}</p>
                                <p><strong>Options:</strong> ${question.answer}</p>
                                <p><strong>Correct Answer:</strong> ${question.correctAnswer}</p>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Floating Chat Button -->
    <div class="chat-button" onclick="toggleChat()">
        <i class="fa fa-comment"></i>
    </div>

    <!-- Chat Frame -->
    <div class="chat-frame" id="chatFrame">
        <div class="chat-header">
            <h3>Chat with AI</h3>
            <button class="chat-close" onclick="toggleChat()">×</button>
        </div>
        <div class="chat-body" id="chatBody">
            <div class="chat-message">AI: Hello! How can I assist you with this lesson?</div>
        </div>
        <div class="chat-footer">
            <input type="text" class="chat-input" id="chatInput" placeholder="Type your message..." onkeypress="handleKeyPress(event)">
            <button id="sendButton">Send</button>
        </div>
    </div>

    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/dompurify@3.0.6/dist/purify.min.js"></script>
    <script>
        // Sync body class with sidebar state
        function toggleSidebar() {
            console.log("Toggle button clicked");
            const sidebar = document.getElementById('sidebar');
            const toggleBtn = document.querySelector('.toggle-btn');
            const body = document.body;
            if (sidebar && toggleBtn) {
                sidebar.classList.toggle('collapsed');
                toggleBtn.classList.toggle('collapsed');
                body.classList.toggle('sidebar-collapsed');
            } else {
                console.error("Sidebar or toggle button not found");
            }
        }

        // Toggle Chat Frame
        function toggleChat() {
            const chatFrame = document.getElementById('chatFrame');
            chatFrame.classList.toggle('open');
        }

        $(document).ready(function() {
            var lessonId = "${lesson.lessonId}";

            // Handle Enter key press
            function handleKeyPress(event) {
                if (event.key === 'Enter') {
                    sendMessage();
                }
            }

            // Handle Send button click
            $("#sendButton").click(function() {
                sendMessage();
            });

            // Send message and get AI response
            function sendMessage() {
                var message = $("#chatInput").val().trim();
                if (message) {
                    appendMessage(message, 'user');
                    $.ajax({
                        url: "${pageContext.request.contextPath}/aiChat",
                        type: "POST",
                        contentType: "application/x-www-form-urlencoded; charset=UTF-8",
                        data: {
                            message: message,
                            lessonId: lessonId
                        },
                        dataType: "json",
                        success: function(response) {
                            if (response.error) {
                                appendMessage("Error: " + response.error, 'ai');
                            } else {
                                appendMessage(response.answer, 'ai');
                            }
                        },
                        error: function(xhr, status, error) {
                            appendMessage("Request failed: " + error, 'ai');
                        }
                    });
                    $("#chatInput").val("");
                }
            }

            // Append message to chat body
            function appendMessage(message, sender) {
                var messageText = sender === 'user' ? message : 'AI: ' + DOMPurify.sanitize(message);
                var messageClass = sender === 'user' ? 'user' : '';
                var messageDiv = $('<div class="chat-message ' + messageClass + '"></div>').html(messageText);
                $("#chatBody").append(messageDiv);
                $("#chatBody").scrollTop($("#chatBody")[0].scrollHeight);
            }
        });
    </script>
</body>
</html>
