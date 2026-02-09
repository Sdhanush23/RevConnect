package com.revconnect.service;

import com.revconnect.dao.UserDAO;
import com.revconnect.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserDAO mockUserDAO;

    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(mockUserDAO);
    }

    // ---------------- REGISTER ----------------

    @Test
    void registerUser_shouldCallDAO_whenValid() throws Exception {

        User user = new User();
        user.setUsername("dhanu");
        user.setEmail("test@gmail.com");
        user.setPassword("123456");   // ✅ 6 characters
        user.setSecurityQuestion("pet name?");
        user.setSecurityAnswer("tommy");

        when(mockUserDAO.registerUser(user)).thenReturn(true);

        boolean result = userService.registerUser(user);

        assertTrue(result);
        verify(mockUserDAO, times(1)).registerUser(user);
    }

    @Test
    void registerUser_shouldThrowException_whenEmailEmpty() throws Exception {

        User user = new User();
        user.setUsername("dhanu");
        user.setEmail("");
        user.setPassword("1234");

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(user));

        verify(mockUserDAO, never()).registerUser(any());
    }

    // ---------------- LOGIN ----------------

    @Test
    void loginUser_shouldReturnUser_whenValid() {

        User user = new User();
        when(mockUserDAO.loginUser("test@gmail.com", "1234"))
                .thenReturn(user);

        User result = userService.loginUser("test@gmail.com", "1234");

        assertNotNull(result);
        verify(mockUserDAO).loginUser("test@gmail.com", "1234");
    }

    // ---------------- CHANGE PASSWORD ----------------

    @Test
    void changePassword_shouldUpdate_whenCurrentPasswordCorrect() {

        when(mockUserDAO.verifyPassword(1, "oldPass")).thenReturn(true);
        when(mockUserDAO.updatePassword(1, "newPass")).thenReturn(true);

        boolean result = userService.changePassword(1, "oldPass", "newPass");

        assertTrue(result);
        verify(mockUserDAO).updatePassword(1, "newPass");
    }

    @Test
    void changePassword_shouldThrow_whenWrongCurrentPassword() {

        when(mockUserDAO.verifyPassword(1, "wrongPass"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> userService.changePassword(1, "wrongPass", "newPass"));
    }

    // ---------------- SEARCH USERS ----------------

    @Test
    void searchUsers_shouldCallDAO_whenValidKeyword() {

        when(mockUserDAO.searchUsersByUsername("john", 1))
                .thenReturn(List.of(new User()));

        List<User> result = userService.searchUsers("john", 1);

        assertEquals(1, result.size());
        verify(mockUserDAO).searchUsersByUsername("john", 1);
    }

    @Test
    void searchUsers_shouldThrow_whenKeywordEmpty() {

        assertThrows(IllegalArgumentException.class,
                () -> userService.searchUsers("   ", 1));
    }

    @Test
    void resetPassword_shouldCallDAO_whenValid() {

        when(mockUserDAO.updatePasswordByEmail("test@gmail.com", "new123"))
                .thenReturn(true);

        boolean result = userService.resetPassword("test@gmail.com", "new123");

        assertTrue(result);
        verify(mockUserDAO).updatePasswordByEmail("test@gmail.com", "new123");
    }

    @Test
    void resetPassword_shouldThrow_whenPasswordTooShort() {

        assertThrows(IllegalArgumentException.class,
                () -> userService.resetPassword("test@gmail.com", "12"));
    }

    @Test
    void getSecurityQuestion_shouldThrow_whenEmailEmpty() {

        assertThrows(IllegalArgumentException.class,
                () -> userService.getSecurityQuestion(""));
    }

    @Test
    void validateSecurityAnswer_shouldCallDAO() {

        when(mockUserDAO.validateSecurityAnswer("test@gmail.com", "dog"))
                .thenReturn(true);

        boolean result =
                userService.validateSecurityAnswer("test@gmail.com", "dog");

        assertTrue(result);
        verify(mockUserDAO)
                .validateSecurityAnswer("test@gmail.com", "dog");
    }

    @Test
    void changePassword_shouldThrow_whenNewPasswordTooShort() {

        assertThrows(IllegalArgumentException.class,
                () -> userService.changePassword(1, "oldPass", "12"));
    }

    @Test
    void getUsernameById_shouldReturnUsername() {

        when(mockUserDAO.getUsernameById(1)).thenReturn("dhanu");

        String result = userService.getUsernameById(1);

        assertEquals("dhanu", result);
        verify(mockUserDAO).getUsernameById(1);
    }

    @Test
    void getUserIdByUsername_shouldReturnUserId() {

        when(mockUserDAO.getUserIdByUsername("dhanu")).thenReturn(5);

        int result = userService.getUserIdByUsername("dhanu");

        assertEquals(5, result);
        verify(mockUserDAO).getUserIdByUsername("dhanu");
    }

    @Test
    void isAccountPrivate_shouldReturnTrue() {

        when(mockUserDAO.isAccountPrivate(1)).thenReturn(true);

        boolean result = userService.isAccountPrivate(1);

        assertTrue(result);
        verify(mockUserDAO).isAccountPrivate(1);
    }

    @Test
    void togglePrivacy_shouldCallDAO() {

        when(mockUserDAO.togglePrivacy(1)).thenReturn(true);

        boolean result = userService.togglePrivacy(1);

        assertTrue(result);
        verify(mockUserDAO).togglePrivacy(1);
    }

    @Test
    void getUserTypeById_shouldReturnType() {

        when(mockUserDAO.getUserTypeById(1)).thenReturn("PERSONAL");

        String result = userService.getUserTypeById(1);

        assertEquals("PERSONAL", result);
        verify(mockUserDAO).getUserTypeById(1);
    }


}
