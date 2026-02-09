package com.revconnect.service;

import com.revconnect.dao.CommentDAO;
import com.revconnect.dao.PostDAO;
import com.revconnect.dao.UserDAO;
import com.revconnect.model.Comment;
import com.revconnect.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentDAO commentDAO;

    @Mock
    private PostDAO postDAO;

    @Mock
    private NotificationService notificationService;

    @Mock
    private UserDAO userDAO;

    @Mock
    private ConnectionService connectionService;

    private CommentService commentService;

    @BeforeEach
    void setUp() {
        commentService = new CommentService(
                commentDAO,
                postDAO,
                notificationService,
                userDAO,
                connectionService
        );
    }

    @Test
    void testAddCommentSuccess() {

        Comment comment = new Comment();
        comment.setPostId(1);
        comment.setUserId(2);
        comment.setCommentText("Nice post!");

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(3);
        when(userDAO.isAccountPrivate(3)).thenReturn(false);
        when(commentDAO.addComment(comment)).thenReturn(true);
        when(userDAO.getUsernameById(2)).thenReturn("dhanu");

        boolean result = commentService.addComment(comment);

        assertTrue(result);
        verify(commentDAO, times(1)).addComment(comment);
        verify(notificationService, times(1)).createNotification(any(Notification.class));
    }

    @Test
    void testAddComment_PostDoesNotExist() {

        Comment comment = new Comment();
        comment.setPostId(99);
        comment.setUserId(2);
        comment.setCommentText("Test");

        when(postDAO.postExists(99)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> commentService.addComment(comment));
    }

    @Test
    void testAddComment_EmptyComment() {

        Comment comment = new Comment();
        comment.setPostId(1);
        comment.setUserId(2);
        comment.setCommentText("");

        assertThrows(IllegalArgumentException.class,
                () -> commentService.addComment(comment));
    }

    @Test
    void testAddComment_PrivateAccount_NotConnected() {

        Comment comment = new Comment();
        comment.setPostId(1);
        comment.setUserId(2);
        comment.setCommentText("Test");

        when(postDAO.postExists(1)).thenReturn(true);
        when(postDAO.getPostOwnerId(1)).thenReturn(3);
        when(userDAO.isAccountPrivate(3)).thenReturn(true);
        when(connectionService.areUsersConnected(2, 3)).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> commentService.addComment(comment));
    }
}
