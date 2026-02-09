package com.revconnect.service;

import com.revconnect.dao.FollowDAO;
import com.revconnect.dao.UserDAO;
import com.revconnect.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FollowServiceTest {

    @Mock
    private FollowDAO mockFollowDAO;

    @Mock
    private UserDAO mockUserDAO;

    @Mock
    private NotificationService mockNotificationService;

    @InjectMocks
    private FollowService followService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        followService = new FollowService(
                mockFollowDAO,
                mockNotificationService,
                mockUserDAO
        );
    }

    // 1. Successful Follow
    @Test
    void testFollowUser_Success() {

        when(mockUserDAO.userExistsById(2)).thenReturn(true);
        when(mockFollowDAO.followUser(1, 2)).thenReturn(true);
        when(mockUserDAO.getUsernameById(1)).thenReturn("dhanu");
        when(mockNotificationService.followNotificationExists(anyInt(), anyString()))
                .thenReturn(false);

        boolean result = followService.followUser(1, 2);

        assertTrue(result);
        verify(mockFollowDAO, times(1)).followUser(1, 2);
        verify(mockNotificationService, times(1))
                .createNotification(any(Notification.class));
    }

    // 2. Cannot Follow Yourself
    @Test
    void testFollowUser_CannotFollowSelf() {

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> followService.followUser(1, 1)
        );

        assertEquals("You cannot follow yourself", exception.getMessage());
    }

    // 3. User Does Not Exist
    @Test
    void testFollowUser_UserDoesNotExist() {

        when(mockUserDAO.userExistsById(2)).thenReturn(false);

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> followService.followUser(1, 2)
        );

        assertEquals("User does not exist", exception.getMessage());
    }

    // 4. Notification Already Exists (should not create again)
    @Test
    void testFollowUser_NotificationAlreadyExists() {

        when(mockUserDAO.userExistsById(2)).thenReturn(true);
        when(mockFollowDAO.followUser(1, 2)).thenReturn(true);
        when(mockUserDAO.getUsernameById(1)).thenReturn("dhanu");
        when(mockNotificationService.followNotificationExists(anyInt(), anyString()))
                .thenReturn(true);

        boolean result = followService.followUser(1, 2);

        assertTrue(result);
        verify(mockNotificationService, never())
                .createNotification(any(Notification.class));
    }

    @Test
    void testUnfollowUser_Success() {

        when(mockFollowDAO.unfollowUser(1, 2)).thenReturn(true);

        boolean result = followService.unfollowUser(1, 2);

        assertTrue(result);
        verify(mockFollowDAO, times(1)).unfollowUser(1, 2);
    }

    @Test
    void testGetFollowerDemographics() {

        when(mockFollowDAO.getFollowerIdsWithTypes(1))
                .thenReturn(List.of(2, 3, 4));

        when(mockUserDAO.getUserTypeById(2)).thenReturn("PERSONAL");
        when(mockUserDAO.getUserTypeById(3)).thenReturn("CREATOR");
        when(mockUserDAO.getUserTypeById(4)).thenReturn("BUSINESS");

        var result = followService.getFollowerDemographics(1);

        assertEquals(1, result.get("PERSONAL"));
        assertEquals(1, result.get("CREATOR"));
        assertEquals(1, result.get("BUSINESS"));
    }

    @Test
    void testGetFollowerDemographics_NullUserType() {

        when(mockFollowDAO.getFollowerIdsWithTypes(1))
                .thenReturn(List.of(2));

        when(mockUserDAO.getUserTypeById(2)).thenReturn(null);

        var result = followService.getFollowerDemographics(1);

        assertEquals(0, result.get("PERSONAL"));
        assertEquals(0, result.get("CREATOR"));
        assertEquals(0, result.get("BUSINESS"));
    }


}
