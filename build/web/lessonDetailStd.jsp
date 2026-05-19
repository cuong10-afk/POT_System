<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Lesson Quest - ${fn:escapeXml(lesson.lessonName)} - ${fn:escapeXml(chapterName)}</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700;800;900&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
        <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/dompurify@3.0.6/dist/purify.min.js"></script>
        <script>
            var contextPath = "${pageContext.request.contextPath}";
        </script>
        <style>
            body {
                font-family: 'Poppins', sans-serif;
                background: linear-gradient(180deg, #fff0f5, #f3e8ff);
                margin: 0;
                padding: 0;
                overflow-x: hidden;
            }
            .container1 {
                margin-top: 120px;
                width: 1430px;
                margin-bottom: 20px;
                margin-left: auto;
                margin-right: auto;
                background: #ffffff;
                padding: 35px;
                border-radius: 25px;
                box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
                position: relative;
            }
            h2 {
                color: #ffffff;
                font-size: 34px;
                font-weight: 900;
                margin-bottom: 30px;
                background: linear-gradient(135deg, #f97316, #a855f7);
                padding: 15px;
                border-radius: 15px;
                text-align: center;
                box-shadow: 0 6px 15px rgba(168, 85, 247, 0.3);
                animation: pulse 2s ease-in-out infinite;
                cursor: pointer;
            }
            h2:hover { transform: scale(1.02); }
            @keyframes pulse {
                0% { box-shadow: 0 6px 15px rgba(168, 85, 247, 0.3); }
                50% { box-shadow: 0 8px 20px rgba(168, 85, 247, 0.5); }
                100% { box-shadow: 0 6px 15px rgba(168, 85, 247, 0.3); }
            }
            .video-container {
                margin: 50px 0;
                position: relative;
                padding-bottom: 56.25%;
                height: 0;
                border: 4px solid #a855f7;
                border-radius: 15px;
                overflow: hidden;
                box-shadow: 0 6px 15px rgba(0, 0, 0, 0.1);
            }
            .video-container iframe {
                position: absolute;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                border-radius: 11px;
            }
            .content {
                margin: 50px 0;
                background: #fef3f7;
                padding: 40px;
                border-radius: 12px;
                border: 3px solid transparent;
                background-clip: padding-box;
                border-image: linear-gradient(135deg, #f97316, #a855f7) 1;
                animation: slideIn 1.2s ease;
            }
            .content h3 {
                color: #1e293b;
                font-size: 28px;
                font-weight: 700;
                margin-bottom: 10px;
                display: flex;
                align-items: center;
                cursor: pointer;
                transition: color 0.3s ease;
            }
            .content h3:hover { color: #a855f7; }
            .content h3 i.fa-book-open { margin-right: 12px; color: #a855f7; }
            .content h3 .toggle-icon { margin-left: 8px; color: #f97316; transition: transform 0.3s ease; }
            .content h3.collapsed .toggle-icon { transform: rotate(-180deg); }
            .content h3 .toggle-text { margin-left: 8px; font-size: 16px; color: #a855f7; font-weight: 500; }
            .content .content-body {
                max-height: 1000px;
                overflow: hidden;
                transition: max-height 0.5s ease-in-out, opacity 0.5s ease-in-out;
                opacity: 1;
            }
            .content .content-body.collapsed { max-height: 0; opacity: 0; padding-top: 0; padding-bottom: 0; }
            .content p { color: #1e293b; font-size: 18px; line-height: 2; margin: 0; white-space: pre-wrap; }
            @keyframes slideIn {
                from { opacity: 0; transform: translateY(30px); }
                to { opacity: 1; transform: translateY(0); }
            }
            .quiz-section { margin: 50px 0; }
            .quiz-section h3 {
                color: #1e293b;
                font-size: 28px;
                font-weight: 700;
                margin-bottom: 25px;
                text-align: center;
                animation: bounceIn 1s ease;
                display: flex;
                align-items: center;
                justify-content: center;
            }
            .quiz-section h3 i { margin-right: 12px; color: #f97316; }
            .quiz-section h4 { color: #1e293b; font-size: 22px; font-weight: 600; margin: 30px 0 15px; }
            @keyframes bounceIn {
                0% { transform: scale(0.7); opacity: 0; }
                50% { transform: scale(1.3); opacity: 1; }
                100% { transform: scale(1); }
            }
            .progress-bar {
                width: 100%;
                height: 10px;
                background: #e2e8f0;
                border-radius: 5px;
                margin-bottom: 25px;
                overflow: hidden;
            }
            .progress-fill {
                height: 100%;
                background: linear-gradient(135deg, #f97316, #a855f7);
                width: 0;
                transition: width 0.6s ease;
                animation: progressGlow 2s ease-in-out infinite;
            }
            @keyframes progressGlow {
                0% { box-shadow: 0 0 5px rgba(249, 115, 22, 0.5); }
                50% { box-shadow: 0 0 10px rgba(168, 85, 247, 0.7); }
                100% { box-shadow: 0 0 5px rgba(249, 115, 22, 0.5); }
            }
            .question {
                background: #ffffff;
                padding: 30px;
                margin-bottom: 25px;
                border-radius: 15px;
                box-shadow: 0 5px 12px rgba(0, 0, 0, 0.05);
                position: relative;
            }
            .question p {
                margin: 0 0 15px;
                color: #1e293b;
                font-size: 17px;
                display: flex;
                align-items: center;
            }
            .question p i { margin-right: 10px; color: #f97316; }
            .question-number { font-weight: 700; color: #a855f7; }
            .answer-option {
                display: block;
                margin: 12px 0;
                padding: 15px;
                background: #f8fafc;
                border: 2px solid #e2e8f0;
                border-radius: 10px;
                color: #1e293b;
                cursor: pointer;
                font-size: 16px;
                transition: all 0.3s ease;
                position: relative;
            }
            .answer-option:hover { transform: scale(1.03); background: #fef3f7; border-color: #a855f7; }
            .answer-option.selected { animation: popUp 0.3s ease; }
            @keyframes popUp {
                0% { transform: scale(1); }
                50% { transform: scale(1.05); }
                100% { transform: scale(1); }
            }
            .feedback {
                margin-top: 15px;
                font-size: 15px;
                font-weight: 600;
                padding: 15px;
                border-radius: 10px;
                animation: confetti 0.6s ease;
            }
            .feedback.correct { background: #d1fae5; color: #065f46; }
            .feedback.incorrect { background: #fee2e2; color: #991b1b; animation: shake 0.5s ease; }
            @keyframes confetti {
                0% { transform: translateY(-15px); opacity: 0; }
                100% { transform: translateY(0); opacity: 1; }
            }
            @keyframes shake {
                0%, 100% { transform: translateX(0); }
                25% { transform: translateX(-5px); }
                75% { transform: translateX(5px); }
            }
            .submit-btn {
                background: linear-gradient(135deg, #f97316, #a855f7);
                border: none;
                color: #ffffff;
                padding: 15px 30px;
                border-radius: 30px;
                cursor: pointer;
                font-weight: 700;
                font-size: 15px;
                transition: all 0.3s ease;
                margin-top: 25px;
                display: block;
                margin-left: auto;
                margin-right: auto;
            }
            .submit-btn:hover {
                background: linear-gradient(135deg, #a855f7, #7e22ce);
                transform: scale(1.1);
                box-shadow: 0 6px 15px rgba(168, 85, 247, 0.5);
            }
            .back-link {
                display: inline-block;
                background: linear-gradient(135deg, #f97316, #a855f7);
                color: #ffffff;
                padding: 12px 25px;
                border-radius: 30px;
                text-decoration: none;
                margin-bottom: 30px;
                font-weight: 600;
                font-size: 14px;
                transition: all 0.3s ease;
            }
            .back-link:hover {
                background: linear-gradient(135deg, #a855f7, #7e22ce);
                transform: scale(1.1);
                box-shadow: 0 6px 15px rgba(168, 85, 247, 0.5);
            }
            .welcome-modal {
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0, 0, 0, 0.6);
                display: flex;
                justify-content: center;
                align-items: center;
                z-index: 1000;
                animation: fadeInModal 0.5s ease;
            }
            .welcome-content {
                background: #ffffff;
                padding: 30px;
                border-radius: 20px;
                text-align: center;
                max-width: 500px;
                box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
                animation: zoomIn 0.5s ease;
            }
            .welcome-content h3 { color: #1e293b; font-size: 24px; margin-bottom: 15px; }
            .welcome-content p { color: #64748b; font-size: 16px; margin-bottom: 20px; }
            .welcome-content button {
                background: linear-gradient(135deg, #f97316, #a855f7);
                border: none;
                color: #ffffff;
                padding: 10px 20px;
                border-radius: 20px;
                cursor: pointer;
                font-weight: 600;
                font-size: 14px;
            }
            .welcome-content button:hover { background: linear-gradient(135deg, #a855f7, #7e22ce); }
            @keyframes fadeInModal {
                from { opacity: 0; }
                to { opacity: 1; }
            }
            @keyframes zoomIn {
                from { transform: scale(0.8); opacity: 0; }
                to { transform: scale(1); opacity: 1; }
            }
            .level-up {
                display: none;
                position: fixed;
                top: 50%;
                left: 50%;
                transform: translate(-50%, -50%);
                background: #d1fae5;
                padding: 20px;
                border-radius: 15px;
                box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
                text-align: center;
                z-index: 1000;
                animation: levelUp 1s ease;
            }
            .level-up.show { display: block; }
            @keyframes levelUp {
                0% { transform: translate(-50%, -50%) scale(0.5); opacity: 0; }
                50% { transform: translate(-50%, -50%) scale(1.2); opacity: 1; }
                100% { transform: translate(-50%, -50%) scale(1); opacity: 1; }
            }
            .chat-button {
                position: fixed;
                bottom: 30px;
                right: 30px;
                background: linear-gradient(135deg, #f97316, #a855f7);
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
                background: linear-gradient(135deg, #a855f7, #7e22ce);
                transform: scale(1.1);
            }
            .chat-frame {
                position: fixed;
                bottom: 100px;
                right: 30px;
                width: 350px;
                height: 500px;
                background: #fef3f7;
                border-radius: 15px;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
                display: none;
                flex-direction: column;
                z-index: 1000;
                font-family: 'Poppins', sans-serif;
            }
            .chat-frame.open { display: flex; }
            .chat-header {
                background: linear-gradient(135deg, #f97316, #a855f7);
                color: #ffffff;
                padding: 15px;
                border-top-left-radius: 15px;
                border-top-right-radius: 15px;
                display: flex;
                justify-content: space-between;
                align-items: center;
            }
            .chat-header h3 { margin: 0; font-size: 18px; font-weight: 600; }
            .chat-close { background: none; border: none; color: #ffffff; font-size: 20px; cursor: pointer; }
            .chat-body { flex: 1; padding: 15px; overflow-y: auto; background: #fff0f5; }
            .chat-message {
                background: #ffffff;
                padding: 10px;
                border-radius: 10px;
                margin-bottom: 10px;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }
            .chat-message.user { background: #a855f7; color: #ffffff; text-align: right; }
            .chat-message h3 { font-size: 18px; font-weight: 600; color: #f97316; margin: 10px 0; }
            .chat-message ul { list-style-type: disc; padding-left: 20px; margin: 10px 0; }
            .chat-message li { font-size: 14px; color: #1e293b; margin-bottom: 5px; }
            .chat-message strong { color: #f97316; }
            .chat-message pre { background: #f4f4f4; padding: 10px; border-radius: 5px; }
            .chat-message code { font-family: 'Courier New', monospace; color: #1e293b; }
            .chat-footer {
                padding: 15px;
                border-top: 1px solid #fef3f7;
                background: #fef3f7;
                border-bottom-left-radius: 15px;
                border-bottom-right-radius: 15px;
                display: flex;
                align-items: center;
            }
            .chat-input {
                width: 80%;
                padding: 10px;
                border: 1px solid #fef3f7;
                border-radius: 25px;
                font-family: 'Poppins', sans-serif;
                font-size: 14px;
                outline: none;
            }
            .chat-input:focus { border-color: #a855f7; box-shadow: 0 0 5px rgba(168, 85, 247, 0.3); }
            #sendButton {
                padding: 10px 15px;
                background-color: #a855f7;
                color: #ffffff;
                border: none;
                border-radius: 25px;
                cursor: pointer;
                margin-left: 10px;
            }
            .chat-footer button:hover { background-color: #7e22ce; }
            .navigation { margin-top: 30px; text-align: center; }
            .nav-button {
                display: inline-block;
                background: linear-gradient(135deg, #f97316, #a855f7);
                color: #ffffff;
                padding: 12px 25px;
                border-radius: 30px;
                text-decoration: none;
                margin: 0 10px;
                font-weight: 600;
                font-size: 14px;
                transition: all 0.3s ease;
            }
            .nav-button:hover {
                background: linear-gradient(135deg, #a855f7, #7e22ce);
                transform: scale(1.1);
                box-shadow: 0 6px 15px rgba(168, 85, 247, 0.5);
            }
            .ai-generate-btn {
                background: linear-gradient(135deg, #10b981, #059669);
                border: none;
                color: #ffffff;
                padding: 12px 25px;
                border-radius: 30px;
                cursor: pointer;
                font-weight: 600;
                font-size: 14px;
                margin-top: 20px;
                transition: all 0.3s ease;
                display: block;
                margin-left: auto;
                margin-right: auto;
            }
            .ai-generate-btn:hover { background: linear-gradient(135deg, #059669, #047857); transform: scale(1.1); }
            .ai-modal {
                display: none;
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0, 0, 0, 0.6);
                z-index: 1000;
                justify-content: center;
                align-items: center;
            }
            .ai-modal-content {
                background: #ffffff;
                padding: 30px;
                border-radius: 15px;
                max-width: 450px;
                box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
                animation: zoomIn 0.5s ease;
                position: relative;
            }
            .ai-modal-content h3 { color: #1e293b; font-size: 24px; margin-bottom: 20px; text-align: center; }
            .form-group { margin-bottom: 20px; }
            .form-group label { font-size: 16px; color: #1e293b; margin-bottom: 8px; display: block; }
            .form-group select {
                width: 100%;
                padding: 10px;
                border: 1px solid #e2e8f0;
                border-radius: 10px;
                font-size: 14px;
                background: #f8fafc;
            }
            .quantity-control { display: flex; align-items: center; gap: 10px; }
            .quantity-control input {
                width: 60px;
                padding: 10px;
                border: 1px solid #e2e8f0;
                border-radius: 10px;
                font-size: 14px;
                text-align: center;
                background: #f8fafc;
            }
            .quantity-control button {
                background: linear-gradient(135deg, #f97316, #a855f7);
                border: none;
                color: #ffffff;
                width: 30px;
                height: 30px;
                border-radius: 50%;
                cursor: pointer;
                font-size: 16px;
                display: flex;
                align-items: center;
                justify-content: center;
                transition: all 0.3s ease;
            }
            .quantity-control button:hover { background: linear-gradient(135deg, #a855f7, #7e22ce); }
            .error-message { color: #ef4444; font-size: 14px; margin-top: 5px; display: none; }
            .generate-btn, .close-btn {
                background: linear-gradient(135deg, #f97316, #a855f7);
                border: none;
                color: #ffffff;
                padding: 10px 20px;
                border-radius: 20px;
                cursor: pointer;
                font-weight: 600;
                font-size: 14px;
                margin: 10px 5px 0;
            }
            .close-btn { background: linear-gradient(135deg, #6b7280, #4b5563); }
            .generate-btn:hover { background: linear-gradient(135deg, #a855f7, #7e22ce); }
            .close-btn:hover { background: linear-gradient(135deg, #4b5563, #374151); }
            .generate-btn.loading::after {
                content: '';
                display: inline-block;
                width: 16px;
                height: 16px;
                border: 2px solid #ffffff;
                border-top: 2px solid transparent;
                border-radius: 50%;
                animation: spin 0.8s linear infinite;
                margin-left: 10px;
            }
            @keyframes spin { to { transform: rotate(360deg); } }
            .delete-btn {
                background: linear-gradient(135deg, #ff4d4f, #e63946);
                border: none;
                color: #ffffff;
                padding: 8px 15px;
                border-radius: 20px;
                cursor: pointer;
                font-weight: 600;
                font-size: 12px;
                margin-top: 10px;
                transition: all 0.3s ease;
            }
            .delete-btn:hover { background: linear-gradient(135deg, #e63946, #d63031); transform: scale(1.05); }
            .report-btn {
                background: linear-gradient(135deg, #ff4d4f, #e63946);
                border: none;
                color: #ffffff;
                padding: 8px 15px;
                border-radius: 20px;
                cursor: pointer;
                font-weight: 600;
                font-size: 12px;
                margin-top: 10px;
                transition: all 0.3s ease;
            }
            .report-btn:hover { background: linear-gradient(135deg, #e63946, #d63031); transform: scale(1.05); }
            .report-modal {
                display: none;
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0, 0, 0, 0.6);
                z-index: 1000;
                justify-content: center;
                align-items: center;
            }
            .report-modal-content {
                background: #ffffff;
                padding: 40px;
                border-radius: 15px;
                max-width: 600px; /* Increased from 450px */
                width: 90%;
                box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
                animation: zoomIn 0.5s ease;
                position: relative;
            }
            .report-modal-content h3 { color: #1e293b; font-size: 26px; margin-bottom: 25px; text-align: center; } /* Increased font-size */
            .report-modal-content textarea {
                width: 100%;
                padding: 12px;
                border: 1px solid #e2e8f0;
                border-radius: 10px;
                font-size: 15px; /* Increased from 14px */
                background: #f8fafc;
                resize: vertical;
                min-height: 150px; /* Increased from 100px */
            }
            .report-modal-content label { font-size: 18px; color: #1e293b; margin-bottom: 10px; display: block; } /* Increased font-size */
            .submit-report-btn {
                background: linear-gradient(135deg, #f97316, #a855f7);
                border: none;
                color: #ffffff;
                padding: 12px 24px; /* Slightly larger padding */
                border-radius: 20px;
                cursor: pointer;
                font-weight: 600;
                font-size: 15px; /* Increased from 14px */
                margin-top: 15px;
                width: 100%;
            }
            .submit-report-btn:hover { background: linear-gradient(135deg, #a855f7, #7e22ce); }
            .close-report-btn {
                background: linear-gradient(135deg, #6b7280, #4b5563);
                border: none;
                color: #ffffff;
                padding: 12px 24px; /* Slightly larger padding */
                border-radius: 20px;
                cursor: pointer;
                font-weight: 600;
                font-size: 15px; /* Increased from 14px */
                margin-top: 10px;
                width: 100%;
            }
            .close-report-btn:hover { background: linear-gradient(135deg, #4b5563, #374151); }
            .error-message { color: #ef4444; font-size: 15px; margin-top: 8px; display: none; } /* Adjusted font-size */
            @media (max-width: 991px) {
                .container1 { width: 90%; padding: 25px; }
                .content p { font-size: 17px; }
                .question p { font-size: 16px; }
                .answer-option { font-size: 15px; }
            }
            @media (max-width: 576px) {
                .submit-btn, .back-link, .nav-button { font-size: 14px; padding: 12px 20px; }
                h2 { font-size: 26px; }
                .content h3, .quiz-section h3 { font-size: 24px; }
                .content p { font-size: 16px; line-height: 1.8; }
                .question p { font-size: 15px; }
                .answer-option { font-size: 14px; }
                .welcome-content { max-width: 90%; padding: 20px; }
                .chat-frame { width: 90%; height: 400px; right: 5%; }
                .ai-modal-content, .report-modal-content { max-width: 90%; padding: 30px; } /* Adjusted for smaller screens */
                .report-modal-content h3 { font-size: 22px; } /* Adjusted for smaller screens */
                .report-modal-content textarea { font-size: 14px; min-height: 120px; } /* Adjusted for smaller screens */
                .report-modal-content label { font-size: 16px; } /* Adjusted for smaller screens */
                .submit-report-btn, .close-report-btn { font-size: 14px; padding: 10px 20px; } /* Adjusted for smaller screens */
            }
            #additionalRequirements {
                width: 100%;
                padding: 10px;
                border: 1px solid #e2e8f0;
                border-radius: 10px;
                font-size: 14px;
                background: #f8fafc;
            }
        </style>
        <script>
            document.addEventListener('DOMContentLoaded', function () {
                if (!sessionStorage.getItem('modalDisplayed')) {
                    const modal = document.createElement('div');
                    modal.className = 'welcome-modal';
                    modal.innerHTML = `
                        <div class="welcome-content">
                            <h3>Welcome to Your Learning Quest! 🚀</h3>
                            <p>Get ready to explore ${fn:escapeXml(lesson.lessonName)} and conquer the challenges ahead!</p>
                            <button onclick="this.parentElement.parentElement.remove(); sessionStorage.setItem('modalDisplayed', 'true')">Start Adventure!</button>
                        </div>
                    `;
                    document.body.appendChild(modal);
                }

                const questions = document.querySelectorAll('.question');
                const totalQuestions = questions.length;
                const progressFill = document.querySelector('.progress-fill');
                const levelUp = document.querySelector('.level-up');

                function updateProgress() {
                    const answered = Array.from(questions).filter(q =>
                        q.querySelector('input[type="radio"]:checked')).length;
                    const progress = totalQuestions > 0 ? (answered / totalQuestions) * 100 : 0;
                    progressFill.style.width = `${progress}%`;
                    if (answered === totalQuestions && levelUp && totalQuestions > 0) {
                        levelUp.classList.add('show');
                        setTimeout(() => levelUp.classList.remove('show'), 3000);
                    }
                }

                questions.forEach(question => {
                    const radios = question.querySelectorAll('input[type="radio"]');
                    radios.forEach(radio => {
                        radio.addEventListener('change', function () {
                            const label = this.parentElement;
                            label.classList.add('selected');
                            setTimeout(() => label.classList.remove('selected'), 300);
                            updateProgress();
                            if (this.closest('.question').querySelector('.feedback.correct')) {
                                createConfetti();
                            }
                        });
                    });
                });

                updateProgress();

                function createConfetti() {
                    for (let i = 0; i < 50; i++) {
                        const confetti = document.createElement('div');
                        confetti.style.position = 'fixed';
                        confetti.style.width = '10px';
                        confetti.style.height = '10px';
                        confetti.style.background = `hsl(${Math.random() * 360}, 100%, 50%)`;
                        confetti.style.left = `${Math.random() * 100}vw`;
                        confetti.style.top = '-10px';
                        confetti.style.opacity = '0.8';
                        confetti.style.animation = `fall ${1 + Math.random()}s ease-out`;
                        document.body.appendChild(confetti);
                        setTimeout(() => confetti.remove(), 2000);
                    }
                }

                const style = document.createElement('style');
                style.innerHTML = `
                    @keyframes fall {
                        to { transform: translateY(100vh) rotate(${Math.random() * 360}deg); opacity: 0; }
                    }
                `;
                document.head.appendChild(style);

                const contentHeader = document.querySelector('.content h3');
                const contentBody = document.querySelector('.content .content-body');
                const toggleText = document.querySelector('.content h3 .toggle-text');
                contentHeader.addEventListener('click', function () {
                    contentBody.classList.toggle('collapsed');
                    this.classList.toggle('collapsed');
                    toggleText.textContent = this.classList.contains('collapsed') ? 'Show More' : 'Show Less';
                });
            });

            function toggleChat() {
                const chatFrame = document.getElementById('chatFrame');
                chatFrame.classList.toggle('open');
            }

            $(document).ready(function () {
                var lessonId = "${lesson.lessonId}";
                function handleKeyPress(event) {
                    if (event.key === 'Enter') { sendMessage(); }
                }
                $("#sendButton").click(function () { sendMessage(); });
                function sendMessage() {
                    var message = $("#chatInput").val().trim();
                    if (message) {
                        appendMessage(message, 'user');
                        $.ajax({
                            url: "${pageContext.request.contextPath}/aiChat",
                            type: "POST",
                            contentType: "application/x-www-form-urlencoded; charset=UTF-8",
                            data: {message: message, lessonId: lessonId},
                            dataType: "json",
                            success: function (response) {
                                if (response.error) {
                                    appendMessage("Error: " + response.error, 'ai');
                                } else {
                                    appendMessage(response.answer, 'ai');
                                }
                            },
                            error: function (xhr, status, error) {
                                appendMessage("Request failed: " + error, 'ai');
                            }
                        });
                        $("#chatInput").val("");
                    }
                }
                function appendMessage(message, sender) {
                    var messageText = sender === 'user' ? message : 'AI: ' + DOMPurify.sanitize(message);
                    var messageClass = sender === 'user' ? 'user' : '';
                    var messageDiv = $('<div class="chat-message ' + messageClass + '"></div>').html(messageText);
                    $("#chatBody").append(messageDiv);
                    $("#chatBody").scrollTop($("#chatBody")[0].scrollHeight);
                }
            });

            function openAICreateModal() {
                document.getElementById('aiCreateModal').style.display = 'flex';
                document.getElementById('questionCountError').style.display = 'none';
                document.getElementById('questionCount').value = 1;
            }

            function closeAICreateModal() {
                document.getElementById('aiCreateModal').style.display = 'none';
                document.getElementById('generateBtn').classList.remove('loading');
            }

            function changeQuantity(delta) {
                const input = document.getElementById('questionCount');
                let value = parseInt(input.value) + delta;
                if (value < 1) value = 1;
                if (value > 50) value = 50;
                input.value = value;
            }

            function generateAIQuestions() {
                const level = document.getElementById('questionLevel').value;
                const count = parseInt(document.getElementById('questionCount').value);
                const additionalRequirements = document.getElementById('additionalRequirements').value.trim();
                const error = document.getElementById('questionCountError');
                const generateBtn = document.getElementById('generateBtn');

                if (count < 1 || count > 50 || isNaN(count)) {
                    error.style.display = 'block';
                    return;
                }

                error.style.display = 'none';
                generateBtn.classList.add('loading');
                generateBtn.disabled = true;

                const lessonId = "${lesson.lessonId}";
                const userId = "${sessionScope.user.userId}";

                const xhr = new XMLHttpRequest();
                xhr.open("POST", contextPath + "/aiCreateQuestion", true);
                xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
                xhr.onreadystatechange = function () {
                    if (xhr.readyState === 4) {
                        generateBtn.classList.remove('loading');
                        generateBtn.disabled = false;
                        if (xhr.status === 200) {
                            closeAICreateModal();
                            location.reload();
                        } else {
                            alert("Error generating questions: " + xhr.statusText);
                        }
                    }
                };
                const params = "level=" + encodeURIComponent(level) + "&count=" + encodeURIComponent(count) +
                        "&lessonId=" + encodeURIComponent(lessonId) + "&userId=" + encodeURIComponent(userId) +
                        "&additionalRequirements=" + encodeURIComponent(additionalRequirements);
                xhr.send(params);
            }

            function deleteQuestion(questionId) {
                if (confirm('Are you sure you want to delete this question?')) {
                    const xhr = new XMLHttpRequest();
                    xhr.open("POST", contextPath + "/deleteQuestion", true);
                    xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
                    xhr.onreadystatechange = function () {
                        if (xhr.readyState === 4 && xhr.status === 200) {
                            document.getElementById('question-' + questionId).remove();
                            alert('Question deleted successfully!');
                        } else if (xhr.readyState === 4) {
                            alert('Error deleting question: ' + xhr.statusText);
                        }
                    };
                    xhr.send("questionId=" + encodeURIComponent(questionId));
                }
            }

            function openReportModal(questionId) {
                document.getElementById('questionId').value = questionId;
                document.getElementById('reportModal').style.display = 'flex';
                document.getElementById('reportContent').value = '';
                document.getElementById('reportError').style.display = 'none';
            }

            function closeReportModal() {
                document.getElementById('reportModal').style.display = 'none';
            }

            function validateReportForm() {
                const reportContent = document.getElementById('reportContent').value.trim();
                const error = document.getElementById('reportError');
                if (reportContent === '') {
                    error.style.display = 'block';
                    return false;
                }
                error.style.display = 'none';
                return true;
            }
        </script>
    </head>
    <body>
        <%@include file="navbar.jsp" %>
        <div class="container1">
            <a href="lessonListStd?chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="back-link">Back to Lessons</a>
            <h2>${fn:escapeXml(lesson.lessonName)}</h2>
            <c:if test="${not empty error}">
                <p style="color: #ef4444; font-size: 15px;">${error}</p>
            </c:if>
            <c:if test="${not empty message}">
                <p style="color: #065f46; font-size: 15px;">${message}</p>
            </c:if>
            <c:if test="${not empty lesson}">
                <div class="video-container">
                    <c:choose>
                        <c:when test="${not empty lesson.fileUrl}">
                            <iframe src="https://www.youtube.com/embed/${fn:escapeXml(lesson.fileUrl)}" frameborder="0" allowfullscreen></iframe>
                        </c:when>
                        <c:otherwise>
                            <p style="color: #64748b; font-size: 16px;">No video available.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="content">
                    <h3>
                        <i class="fas fa-book-open"></i> Dive into the Lesson! 
                        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;                        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;                        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;  
                        <i class="fas fa-chevron-down toggle-icon"></i>
                        <span class="toggle-text">Show Less</span>
                    </h3>
                    <div class="content-body">
                        <p>${fn:escapeXml(lesson.contentText)}</p>
                    </div>
                </div>
                <div class="quiz-section">
                    <h3><i class="fas fa-star"></i> Conquer the Quiz!</h3>
                    <c:if test="${not empty questions || not empty personalizedQuestions}">
                        <div class="progress-bar">
                            <div class="progress-fill"></div>
                        </div>
                    </c:if>
                    <form action="submitQuiz" method="post">
                        <input type="hidden" name="lessonId" value="${lesson.lessonId}">
                        <input type="hidden" name="chapterId" value="${chapterId}">
                        <input type="hidden" name="subjectId" value="${subjectId}">
                        <input type="hidden" name="gradeId" value="${gradeId}">

                        <!-- Lesson Questions -->
                        <h4>Lesson Questions</h4>
                        <c:if test="${empty questions}">
                            <p style="color: #64748b; font-size: 16px;">No questions available for this lesson.</p>
                        </c:if>
                        <c:forEach var="question" items="${questions}" varStatus="status">
                            <div class="question">
                                <p><i class="fas fa-question-circle"></i> <span class="question-number">Question ${status.index + 1} of ${fn:length(questions)}: </span> ${fn:escapeXml(question.questionContent)}</p>
                                <c:choose>
                                    <c:when test="${not empty question.answer}">
                                        <c:set var="answers" value="${fn:split(fn:trim(question.answer), ',')}" />
                                        <c:if test="${fn:length(answers) > 0}">
                                            <c:forEach var="answer" items="${answers}">
                                                <c:set var="trimmedAnswer" value="${fn:trim(answer)}" />
                                                <label class="answer-option">
                                                    <input type="radio" name="answer_${question.questionId}" value="${fn:escapeXml(trimmedAnswer)}"
                                                           <c:if test="${studentAnswers[question.questionId] eq trimmedAnswer}">checked</c:if>
                                                           required>
                                                    ${fn:escapeXml(trimmedAnswer)}
                                                </label>
                                            </c:forEach>
                                        </c:if>
                                        <c:if test="${fn:length(answers) == 0}">
                                            <p style="color: #ef4444; font-size: 15px;">No answer options available for this question.</p>
                                        </c:if>
                                    </c:when>
                                    <c:otherwise>
                                        <p style="color: #ef4444; font-size: 15px;">No answer options available for this question.</p>
                                    </c:otherwise>
                                </c:choose>
                                <c:if test="${not empty answerFeedback[question.questionId]}">
                                    <p class="feedback ${answerFeedback[question.questionId] eq 'Correct!' ? 'correct' : 'incorrect'}">
                                        ${fn:escapeXml(answerFeedback[question.questionId])}
                                        ${answerFeedback[question.questionId] eq 'Correct!' ? ' Awesome! 🚀' : ' Keep trying! 💪'}
                                    </p>
                                </c:if>
                                <button type="button" class="report-btn" onclick="openReportModal(${question.questionId})">Report Question</button>
                            </div>
                        </c:forEach>

                        <!-- Personalized Questions -->
                        <h4>Personalized Questions</h4>
                        <c:if test="${empty personalizedQuestions}">
                            <p style="color: #64748b; font-size: 16px;">You have not created any personalized questions yet.</p>
                        </c:if>
                        <c:forEach var="question" items="${personalizedQuestions}" varStatus="status">
                            <div class="question" id="question-${question.questionId}">
                                <p><i class="fas fa-question-circle"></i> <span class="question-number">Question ${status.index + 1} of ${fn:length(personalizedQuestions)}: </span> ${fn:escapeXml(question.questionContent)}</p>
                                <c:choose>
                                    <c:when test="${not empty question.answer}">
                                        <c:set var="answers" value="${fn:split(fn:trim(question.answer), ',')}" />
                                        <c:if test="${fn:length(answers) > 0}">
                                            <c:forEach var="answer" items="${answers}">
                                                <c:set var="trimmedAnswer" value="${fn:trim(answer)}" />
                                                <label class="answer-option">
                                                    <input type="radio" name="answer_${question.questionId}" value="${fn:escapeXml(trimmedAnswer)}"
                                                           <c:if test="${studentAnswers[question.questionId] eq trimmedAnswer}">checked</c:if>
                                                           required>
                                                    ${fn:escapeXml(trimmedAnswer)}
                                                </label>
                                            </c:forEach>
                                        </c:if>
                                        <c:if test="${fn:length(answers) == 0}">
                                            <p style="color: #ef4444; font-size: 15px;">No answer options available for this question.</p>
                                        </c:if>
                                    </c:when>
                                    <c:otherwise>
                                        <p style="color: #ef4444; font-size: 15px;">No answer options available for this question.</p>
                                    </c:otherwise>
                                </c:choose>
                                <c:if test="${not empty answerFeedback[question.questionId]}">
                                    <p class="feedback ${answerFeedback[question.questionId] eq 'Correct!' ? 'correct' : 'incorrect'}">
                                        ${fn:escapeXml(answerFeedback[question.questionId])}
                                        ${answerFeedback[question.questionId] eq 'Correct!' ? ' Awesome! 🚀' : ' Keep trying! 💪'}
                                    </p>
                                </c:if>
                                <c:if test="${question.userID eq sessionScope.user.userId}">
                                    <button class="delete-btn" onclick="deleteQuestion(${question.questionId})">Delete</button>
                                </c:if>
                            </div>
                        </c:forEach>

                        <c:if test="${not empty questions || not empty personalizedQuestions}">
                            <button type="submit" class="submit-btn">Submit Quiz!</button>
                        </c:if>
                    </form>

                    <c:if test="${sessionScope.user.role eq 'Student'}">
                        <button class="ai-generate-btn" onclick="openAICreateModal()">Generate Questions with AI</button>
                    </c:if>

                    <div class="ai-modal" id="aiCreateModal">
                        <div class="ai-modal-content">
                            <h3>Generate Personalized Questions with AI</h3>
                            <div class="form-group">
                                <label for="questionLevel">Question Level:</label>
                                <select id="questionLevel" name="questionLevel">
                                    <option value="Remember">Remember</option>
                                    <option value="Understand">Understand</option>
                                    <option value="Apply">Apply</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="questionCount">Number of Questions:</label>
                                <div class="quantity-control">
                                    <button type="button" onclick="changeQuantity(-1)">-</button>
                                    <input type="number" id="questionCount" name="questionCount" min="1" max="50" value="1" readonly>
                                    <button type="button" onclick="changeQuantity(1)">+</button>
                                </div>
                                <p id="questionCountError" class="error-message">Number must be between 1 and 50.</p>
                            </div>
                            <div class="form-group">
                                <label for="additionalRequirements">Additional Requirements (optional):</label>
                                <textarea id="additionalRequirements" name="additionalRequirements" rows="4" maxlength="500" placeholder="e.g., Focus on practical applications, include examples, etc."></textarea>
                            </div>
                            <button id="generateBtn" class="generate-btn" onclick="generateAIQuestions()">Generate</button>
                            <button class="close-btn" onclick="closeAICreateModal()">Close</button>
                        </div>
                    </div>

                    <div class="report-modal" id="reportModal">
                        <div class="report-modal-content">
                            <h3>Report Question</h3>
                            <form action="reportQuestionStd2" method="post" onsubmit="return validateReportForm()">
                                <input type="hidden" name="questionId" id="questionId">
                                <input type="hidden" name="lessonId" value="${lesson.lessonId}">
                                <input type="hidden" name="chapterId" value="${chapterId}">
                                <input type="hidden" name="subjectId" value="${subjectId}">
                                <input type="hidden" name="gradeId" value="${gradeId}">
                                <div class="form-group">
                                    <label for="reportContent">Reason for Reporting:</label>
                                    <textarea id="reportContent" name="reportContent" placeholder="Please provide the reason for reporting this question..." required></textarea>
                                    <p id="reportError" class="error-message">Please provide a reason for reporting.</p>
                                </div>
                                <button type="submit" class="submit-report-btn">Submit Report</button>
                                <button type="button" class="close-report-btn" onclick="closeReportModal()">Close</button>
                            </form>
                        </div>
                    </div>
                </div>
                <div class="navigation">
                    <c:if test="${not empty previousLessonId}">
                        <a href="lessonDetailStd?lessonId=${previousLessonId}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="nav-button">Previous Lesson</a>
                    </c:if>
                    <c:if test="${not empty nextLessonId}">
                        <a href="lessonDetailStd?lessonId=${nextLessonId}&chapterId=${chapterId}&subjectId=${subjectId}&gradeId=${gradeId}" class="nav-button">Next Lesson</a>
                    </c:if>
                </div>
            </c:if>
            <div class="level-up">
                <h3>Level Up! 🏆</h3>
                <p>You've answered all questions! Ready to submit?</p>
            </div>
            <div class="chat-button" onclick="toggleChat()">
                <i class="fa fa-comment"></i>
            </div>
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
        </div>
    </body>
</html>