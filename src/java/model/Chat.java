package model;

import java.sql.Timestamp;

public class Chat {
    private int chatId;
    private int assignmentId;
    private int senderId;
    private String message;
    private Timestamp sendTime;

    public Chat() {
    }

    public Chat(int chatId, int assignmentId, int senderId, String message, Timestamp sendTime) {
        this.chatId = chatId;
        this.assignmentId = assignmentId;
        this.senderId = senderId;
        this.message = message;
        this.sendTime = sendTime;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getSendTime() {
        return sendTime;
    }

    public void setSendTime(Timestamp sendTime) {
        this.sendTime = sendTime;
    }

    @Override
    public String toString() {
        return "Chat{" +
               "chatId=" + chatId +
               ", assignmentId=" + assignmentId +
               ", senderId=" + senderId +
               ", message='" + message + '\'' +
               ", sendTime=" + sendTime +
               '}';
    }
}