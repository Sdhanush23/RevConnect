package com.revconnect.service;

import com.revconnect.dao.NotificationDAO;
import com.revconnect.model.Notification;

import java.util.List;

public class NotificationService {

    private NotificationDAO notificationDAO = new NotificationDAO();

    public NotificationService() {
    }

    public NotificationService(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    // Create notification
    public void createNotification(Notification notification) {
        notificationDAO.insertNotification(notification);
    }

    // Get unread notifications
    public List<Notification> getUnreadNotifications(int userId) {
        return notificationDAO.getUnreadNotifications(userId);
    }

    // Mark all as read
    public int markAllAsRead(int userId) {
        return notificationDAO.markAllAsRead(userId);
    }


    public boolean followNotificationExists(int userId, String message) {
        return notificationDAO.followNotificationExists(userId, message);
    }

    public List<Notification> getAllNotifications(int userId) {
        return notificationDAO.getAllNotifications(userId);
    }

    public boolean markAsRead(int notificationId, int userId) {
        return notificationDAO.markAsRead(notificationId, userId);
    }


}
