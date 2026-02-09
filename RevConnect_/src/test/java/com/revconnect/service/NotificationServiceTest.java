package com.revconnect.service;

import com.revconnect.dao.NotificationDAO;
import com.revconnect.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    @Mock
    private NotificationDAO notificationDAO;

    private NotificationService notificationService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        notificationService = new NotificationService(notificationDAO);
    }

    @Test
    void testCreateNotification() {
        Notification notification = new Notification();
        notificationService.createNotification(notification);

        verify(notificationDAO, times(1)).insertNotification(notification);
    }

    @Test
    void testGetUnreadNotifications() {
        List<Notification> mockList = new ArrayList<>();
        when(notificationDAO.getUnreadNotifications(1)).thenReturn(mockList);

        List<Notification> result = notificationService.getUnreadNotifications(1);

        assertEquals(mockList, result);
        verify(notificationDAO).getUnreadNotifications(1);
    }

    @Test
    void testMarkAllAsRead() {
        when(notificationDAO.markAllAsRead(1)).thenReturn(3);

        int result = notificationService.markAllAsRead(1);

        assertEquals(3, result);
        verify(notificationDAO).markAllAsRead(1);
    }

    @Test
    void testFollowNotificationExists() {
        when(notificationDAO.followNotificationExists(1, "msg")).thenReturn(true);

        boolean result = notificationService.followNotificationExists(1, "msg");

        assertTrue(result);
        verify(notificationDAO).followNotificationExists(1, "msg");
    }

    @Test
    void testMarkAsRead() {
        when(notificationDAO.markAsRead(10, 1)).thenReturn(true);

        boolean result = notificationService.markAsRead(10, 1);

        assertTrue(result);
        verify(notificationDAO).markAsRead(10, 1);
    }
}
