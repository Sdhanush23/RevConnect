package com.revconnect.service;

import com.revconnect.dao.CommentDAO;
import com.revconnect.model.Comment;
import com.revconnect.dao.PostDAO;
import com.revconnect.model.Notification;
import com.revconnect.dao.UserDAO;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class CommentService {

    private static final Logger logger = LogManager.getLogger(CommentService.class);

    private CommentDAO commentDAO = new CommentDAO();
    private PostDAO postDAO = new PostDAO();
    private NotificationService notificationService = new NotificationService();
    private UserDAO userDAO = new UserDAO();
    private ConnectionService connectionService = new ConnectionService();

    public CommentService() {}

    public CommentService(CommentDAO commentDAO,
                          PostDAO postDAO,
                          NotificationService notificationService,
                          UserDAO userDAO,
                          ConnectionService connectionService) {
        this.commentDAO = commentDAO;
        this.postDAO = postDAO;
        this.notificationService = notificationService;
        this.userDAO = userDAO;
        this.connectionService = connectionService;
    }

    public boolean addComment(Comment comment) {

        logger.info("User {} attempting to comment on post {}",
                comment.getUserId(), comment.getPostId());

        if (comment.getCommentText() == null || comment.getCommentText().trim().isEmpty()) {
            logger.warn("Comment failed: Empty comment by user {}",
                    comment.getUserId());
            throw new IllegalArgumentException("Comment cannot be empty ❌");
        }

        if (!postDAO.postExists(comment.getPostId())) {
            logger.warn("Comment failed: Post {} does not exist",
                    comment.getPostId());
            throw new IllegalArgumentException("Post does not exist ❌");
        }

        int ownerId = postDAO.getPostOwnerId(comment.getPostId());

        boolean isPrivate = userDAO.isAccountPrivate(ownerId);

        if (isPrivate && ownerId != comment.getUserId()) {

            boolean isConnected =
                    connectionService.areUsersConnected(comment.getUserId(), ownerId);

            if (!isConnected) {
                logger.warn("Comment blocked: User {} tried commenting on private account {}",
                        comment.getUserId(), ownerId);
                throw new IllegalStateException(
                        "Cannot comment on private account post ❌"
                );
            }
        }

        boolean added = commentDAO.addComment(comment);

        if (added) {

            logger.info("Comment added successfully by user {} on post {}",
                    comment.getUserId(), comment.getPostId());

            if (ownerId != -1 && ownerId != comment.getUserId()) {

                String username = userDAO.getUsernameById(comment.getUserId());

                Notification notification = new Notification(
                        ownerId,
                        "COMMENT",
                        "@" + username + " commented on your post (Post ID: "
                                + comment.getPostId() + ")"
                );

                notificationService.createNotification(notification);

                logger.info("Notification created for user {} about comment on post {}",
                        ownerId, comment.getPostId());
            }
        } else {
            logger.warn("Comment DAO failed for user {} on post {}",
                    comment.getUserId(), comment.getPostId());
        }

        return added;
    }

    public List<Comment> getCommentsByPost(int postId) {

        logger.info("Fetching comments for post {}", postId);
        return commentDAO.getCommentsByPost(postId);
    }

    public boolean deleteComment(int commentId, int userId) {

        logger.info("User {} attempting to delete comment {}", userId, commentId);

        boolean deleted = commentDAO.deleteComment(commentId, userId);

        if (deleted) {
            logger.info("Comment {} deleted successfully by user {}",
                    commentId, userId);
        } else {
            logger.warn("Failed deletion attempt for comment {} by user {}",
                    commentId, userId);
        }

        return deleted;
    }
}
