package com.revconnect.service;

import com.revconnect.dao.UserDAO;
import com.revconnect.exception.UserAlreadyExistsException;
import com.revconnect.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceMockTest {

    @Test
    void testRegisterUser_Success() throws UserAlreadyExistsException {

        UserDAO mockDAO = Mockito.mock(UserDAO.class);

        when(mockDAO.registerUser(any(User.class))).thenReturn(true);

        UserService service = new UserService(mockDAO);

        User user = new User();
        user.setUsername("test");
        user.setEmail("test@gmail.com");
        user.setPassword("123456"); // ✅ 6+ characters
        user.setSecurityQuestion("pet name?");
        user.setSecurityAnswer("tommy");

        boolean result = service.registerUser(user);

        assertTrue(result);

        verify(mockDAO, times(1)).registerUser(user);
    }

    @Test
    void testRegisterUser_DAOThrowsException() throws UserAlreadyExistsException  {

        UserDAO mockDAO = mock(UserDAO.class);

        when(mockDAO.registerUser(any(User.class)))
                .thenThrow(new RuntimeException("DB Error"));

        UserService service = new UserService(mockDAO);

        User user = new User();
        user.setUsername("test");
        user.setEmail("test@gmail.com");
        user.setPassword("1234");

        assertThrows(RuntimeException.class, () -> {
            service.registerUser(user);
        });
    }
}
