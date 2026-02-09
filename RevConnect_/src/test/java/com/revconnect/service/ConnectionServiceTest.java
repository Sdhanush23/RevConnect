package com.revconnect.service;

import com.revconnect.dao.ConnectionDAO;
import com.revconnect.dao.UserDAO;
import com.revconnect.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ConnectionServiceTest {

    private ConnectionDAO connectionDAO;
    private UserDAO userDAO;
    private NotificationService notificationService;

    private ConnectionService connectionService;

    @BeforeEach
    void setUp() {
        connectionDAO = mock(ConnectionDAO.class);
        userDAO = mock(UserDAO.class);
        notificationService = mock(NotificationService.class);

        connectionService = new ConnectionService(
                connectionDAO,
                userDAO,
                notificationService
        );
    }

    // 1 Cannot send to self
    @Test
    void sendRequest_ToSelf_ShouldThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> connectionService.sendRequest(1, 1));
    }

    // 2️ Only PERSONAL allowed
    @Test
    void sendRequest_NotPersonalUsers_ShouldThrow() {

        when(userDAO.getUserTypeById(1)).thenReturn("BUSINESS");
        when(userDAO.getUserTypeById(2)).thenReturn("PERSONAL");

        assertThrows(IllegalStateException.class,
                () -> connectionService.sendRequest(1, 2));
    }

    // 3️ Already pending
    @Test
    void sendRequest_AlreadyPending_ShouldThrow() {

        when(userDAO.getUserTypeById(1)).thenReturn("PERSONAL");
        when(userDAO.getUserTypeById(2)).thenReturn("PERSONAL");

        when(connectionDAO.getConnectionStatus(1,2))
                .thenReturn("PENDING");

        assertThrows(IllegalStateException.class,
                () -> connectionService.sendRequest(1,2));
    }

    // 4️ Already connected
    @Test
    void sendRequest_AlreadyAccepted_ShouldThrow() {

        when(userDAO.getUserTypeById(1)).thenReturn("PERSONAL");
        when(userDAO.getUserTypeById(2)).thenReturn("PERSONAL");

        when(connectionDAO.getConnectionStatus(1,2))
                .thenReturn("ACCEPTED");

        assertThrows(IllegalStateException.class,
                () -> connectionService.sendRequest(1,2));
    }

    // 5️ Success case
    @Test
    void sendRequest_Success_ShouldCreateNotification() {

        when(userDAO.getUserTypeById(1)).thenReturn("PERSONAL");
        when(userDAO.getUserTypeById(2)).thenReturn("PERSONAL");

        when(connectionDAO.getConnectionStatus(1,2))
                .thenReturn(null);

        when(connectionDAO.sendConnectionRequest(1,2))
                .thenReturn(true);

        when(userDAO.getUsernameById(1))
                .thenReturn("dhanu");

        boolean result = connectionService.sendRequest(1,2);

        assertTrue(result);

        verify(notificationService, times(1))
                .createNotification(any(Notification.class));
    }

    // 6️ Reject - user not found
    @Test
    void rejectConnection_UserNotFound_ShouldThrow() {

        when(userDAO.getUserIdByUsername("abc"))
                .thenReturn(-1);

        assertThrows(IllegalArgumentException.class,
                () -> connectionService.rejectConnection(2, "abc"));
    }

    // 7️ Reject - no pending request
    @Test
    void rejectConnection_NoPending_ShouldThrow() {

        when(userDAO.getUserIdByUsername("abc"))
                .thenReturn(1);

        when(connectionDAO.getPendingConnectionId(1,2))
                .thenReturn(-1);

        assertThrows(IllegalStateException.class,
                () -> connectionService.rejectConnection(2, "abc"));
    }

    // 8️ Accept success
    @Test
    void acceptRequest_Success_ShouldNotifySender() {

        when(userDAO.getUserIdByUsername("abc"))
                .thenReturn(1);

        when(connectionDAO.getPendingConnectionId(1,2))
                .thenReturn(100);

        when(connectionDAO.acceptRequest(100))
                .thenReturn(true);

        when(userDAO.getUsernameById(2))
                .thenReturn("receiver");

        boolean result =
                connectionService.acceptRequestByUsername(2, "abc");

        assertTrue(result);

        verify(notificationService, times(1))
                .createNotification(any(Notification.class));
    }

    @Test
    void removeConnection_NotConnected_ShouldThrow() {

        when(connectionDAO.getConnectionStatus(1,2))
                .thenReturn(null);

        assertThrows(IllegalStateException.class,
                () -> connectionService.removeConnection(1,2));
    }

    @Test
    void removeConnection_Success() {

        when(connectionDAO.getConnectionStatus(1,2))
                .thenReturn("ACCEPTED");

        when(connectionDAO.removeConnection(1,2))
                .thenReturn(true);

        boolean result =
                connectionService.removeConnection(1,2);

        assertTrue(result);
    }

    @Test
    void areUsersConnected_ShouldReturnTrueIfAccepted() {

        when(connectionDAO.getConnectionStatus(1,2))
                .thenReturn("ACCEPTED");

        boolean result =
                connectionService.areUsersConnected(1,2);

        assertTrue(result);
    }

}
