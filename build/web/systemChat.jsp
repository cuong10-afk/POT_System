<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <style>
        .stats-chat-button {
            position: fixed;
            bottom: 30px;
            right: 30px;
            background: linear-gradient(135deg, #4caf50, #2e7d32);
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
        .stats-chat-button:hover {
            background: linear-gradient(135deg, #2e7d32, #1b5e20);
            transform: scale(1.1);
        }
        .stats-chat-frame {
            position: fixed;
            bottom: 170px;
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
        .stats-chat-frame.open {
            display: flex;
        }
        .stats-chat-header {
            background: linear-gradient(135deg, #4caf50, #2e7d32);
            color: #ffffff;
            padding: 15px;
            border-top-left-radius: 15px;
            border-top-right-radius: 15px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .stats-chat-header h3 {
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
        .stats-chat-body {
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
        .chat-message.stats-user {
            background: #4caf50;
            color: #ffffff;
            text-align: right;
        }
        .chat-message h3 {
            font-size: 18px;
            font-weight: 600;
            color: #4caf50;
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
            color: #4caf50;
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
        .stats-chat-footer {
            padding: 15px;
            border-top: 1px solid #e0e7ff;
            background: #f1f5f9;
            border-bottom-left-radius: 15px;
            border-bottom-right-radius: 15px;
            display: flex;
            align-items: center;
        }
        .stats-chat-input {
            width: 80%;
            padding: 10px;
            border: 1px solid #e0e7ff;
            border-radius: 25px;
            font-family: 'Poppins', sans-serif;
            font-size: 14px;
            outline: none;
        }
        .stats-chat-input:focus {
            border-color: #4caf50;
            box-shadow: 0 0 5px rgba(76, 175, 80, 0.3);
        }
        #statsSendButton {
            padding: 10px 15px;
            background-color: #4caf50;
            color: #ffffff;
            border: none;
            border-radius: 25px;
            cursor: pointer;
            margin-left: 10px;
        }
        #statsSendButton:hover {
            background-color: #2e7d32;
        }
    </style>
</head>
<body>
    <!-- Floating Chat Button (System Stats Chat) -->
    <div class="stats-chat-button" onclick="toggleStatsChat()">
        <i class="fas fa-chart-bar"></i>
    </div>

    <!-- Chat Frame (System Stats Chat) -->
    <div class="stats-chat-frame" id="statsChatFrame">
        <div class="stats-chat-header">
            <h3>System Chat</h3>
            <button class="chat-close" onclick="toggleStatsChat()">×</button>
        </div>
        <div class="stats-chat-body" id="statsChatBody">
            <div class="chat-message">AI: Ask me about system!</div>
        </div>
        <div class="stats-chat-footer">
            <input type="text" class="stats-chat-input" id="statsChatInput" placeholder="Ask about system stats..." onkeypress="handleStatsKeyPress(event)">
            <button id="statsSendButton">Send</button>
        </div>
    </div>

    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/dompurify@3.0.6/dist/purify.min.js"></script>
    <script>
        // Toggle System Stats Chat Frame
        function toggleStatsChat() {
            const statsChatFrame = document.getElementById('statsChatFrame');
            statsChatFrame.classList.toggle('open');
        }

        // Handle Enter key press for System Stats Chat
        function handleStatsKeyPress(event) {
            if (event.key === 'Enter') {
                sendStatsMessage();
            }
        }

        // Handle Send button click for System Stats Chat
        document.getElementById('statsSendButton').addEventListener('click', sendStatsMessage);

        // Send message and get AI response for System Stats Chat
        function sendStatsMessage() {
            var message = document.getElementById('statsChatInput').value.trim();
            if (message) {
                appendStatsMessage(message, 'stats-user');
                fetch('${pageContext.request.contextPath}/systemStatsChat', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
                    },
                    body: new URLSearchParams({
                        'message': message
                    })
                })
                .then(response => response.json())
                .then(data => {
                    if (data.error) {
                        appendStatsMessage('Error: ' + data.error, 'ai');
                    } else {
                        appendStatsMessage(data.answer, 'ai');
                    }
                })
                .catch(error => {
                    appendStatsMessage('Request failed: ' + error, 'ai');
                });
                document.getElementById('statsChatInput').value = '';
            }
        }

        // Append message to System Stats Chat body
        function appendStatsMessage(message, sender) {
            var messageText = sender === 'stats-user' ? message : 'AI: ' + DOMPurify.sanitize(message);
            var messageClass = sender === 'stats-user' ? 'stats-user' : '';
            var messageDiv = document.createElement('div');
            messageDiv.className = 'chat-message ' + messageClass;
            messageDiv.innerHTML = messageText;
            document.getElementById('statsChatBody').appendChild(messageDiv);
            document.getElementById('statsChatBody').scrollTop = document.getElementById('statsChatBody').scrollHeight;
        }
    </script>
</body>
</html>