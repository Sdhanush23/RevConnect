package com.revconnect.model;

import java.sql.Timestamp;

public class Notification {

    private int notificationId;
    private int userId;          // who receives the notification
    private String type;         // LIKE / COMMENT / FOLLOW etc.
    private String message;
    private int isRead;          // 0 = unread, 1 = read
    private Timestamp createdAt;

    // Default constructor
    public Notification() {}

    // Constructor for creating notification
    public Notification(int userId, String type, String message) {
        this.userId = userId;
        this.type = type;
        this.message = message;
    }

    // Getters and Setters

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getIsRead() {
        return isRead;
    }

    public void setIsRead(int isRead) {
        this.isRead = isRead;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
