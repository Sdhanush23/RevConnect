package com.revconnect.service;

import com.revconnect.dao.LikeDAO;
import com.revconnect.dao.PostDAO;
import com.revconnect.dao.UserDAO;
import com.revconnect.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LikeServiceTest {

    private LikeDAO likeDAO;
    private PostDAO postDAO;
    private NotificationService notificationService;
    private UserDAO userDAO;
    private ConnectionService connectionService;

    private LikeService likeService;

    @BeforeEach
    void setup() {
        likeDAO = mock(LikeDAO.class);
        postDAO = mock(PostDAO.class);
        notificationService = mock(NotificationService.class);
        userDAO = mock(UserDAO.class);
        connectionService = mock(ConnectionService.class);

        likeService = new LikeService(
                likeDAO,
                postDAO,
                notificationService,
                userDAO,
                connectionService
        );
    }

    // Test 1: Successful like
    @Test
    void testLikePostSuccess() {

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(2);
        when(userDAO.isAccountPrivate(2)).thenReturn(false);
        when(likeDAO.likePost(1, 10)).thenReturn(true);
        when(userDAO.getUsernameById(10)).thenReturn("dhanu");

        boolean result = likeService.likePost(1, 10);

        assertTrue(result);
        verify(notificationService, times(1))
                .createNotification(any(Notification.class));
    }

    // Test 2: Post does not exist
    @Test
    void testLikePostPostDoesNotExist() {

        when(postDAO.postExists(99)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> likeService.likePost(99, 10));
    }

    // Test 3: Private account not connected
    @Test
    void testLikePrivatePostNotConnected() {

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(2);
        when(userDAO.isAccountPrivate(2)).thenReturn(true);
        when(connectionService.areUsersConnected(10, 2)).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> likeService.likePost(1, 10));
    }

    // Test 4: Private account connected
    @Test
    void testLikePrivatePostConnected() {

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(2);
        when(userDAO.isAccountPrivate(2)).thenReturn(true);
        when(connectionService.areUsersConnected(10, 2)).thenReturn(true);
        when(likeDAO.likePost(1, 10)).thenReturn(true);
        when(userDAO.getUsernameById(10)).thenReturn("dhanu");

        boolean result = likeService.likePost(1, 10);

        assertTrue(result);
        verify(notificationService).createNotification(any(Notification.class));
    }

    // Test 5: Liking own post → no notification
    @Test
    void testLikeOwnPostNoNotification() {

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(10); // same user
        when(userDAO.isAccountPrivate(10)).thenReturn(false);
        when(likeDAO.likePost(1, 10)).thenReturn(true);

        boolean result = likeService.likePost(1, 10);

        assertTrue(result);
        verify(notificationService, never())
                .createNotification(any(Notification.class));
    }

    @Test
    void testLikePost_DaoReturnsFalse() {

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(2);
        when(userDAO.isAccountPrivate(2)).thenReturn(false);
        when(likeDAO.likePost(1, 10)).thenReturn(false);

        boolean result = likeService.likePost(1, 10);

        assertFalse(result);

        verify(notificationService, never())
                .createNotification(any(Notification.class));
    }

    @Test
    void testUnlikePost() {

        when(likeDAO.unlikePost(1, 10)).thenReturn(true);

        boolean result = likeService.unlikePost(1, 10);

        assertTrue(result);
        verify(likeDAO).unlikePost(1, 10);
    }

    @Test
    void testGetLikeCount() {

        when(likeDAO.getLikeCount(1)).thenReturn(25);

        int count = likeService.getLikeCount(1);

        assertEquals(25, count);
        verify(likeDAO).getLikeCount(1);
    }

    @Test
    void testGetTotalLikesReceived() {

        when(likeDAO.getTotalLikesReceived(10)).thenReturn(100);

        int total = likeService.getTotalLikesReceived(10);

        assertEquals(100, total);
        verify(likeDAO).getTotalLikesReceived(10);
    }

    @Test
    void testLikePost_InvalidOwner() {

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(-1);
        when(userDAO.isAccountPrivate(-1)).thenReturn(false);
        when(likeDAO.likePost(1, 10)).thenReturn(true);
        when(userDAO.getUsernameById(10)).thenReturn("dhanu");

        boolean result = likeService.likePost(1, 10);

        assertTrue(result);
        verify(notificationService).createNotification(any(Notification.class));
    }

    @Test
    void testLikePost_UsernameNull() {

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(2);
        when(userDAO.isAccountPrivate(2)).thenReturn(false);
        when(likeDAO.likePost(1, 10)).thenReturn(true);
        when(userDAO.getUsernameById(10)).thenReturn(null);

        boolean result = likeService.likePost(1, 10);

        assertTrue(result);
        verify(notificationService).createNotification(any(Notification.class));
    }

    
}
