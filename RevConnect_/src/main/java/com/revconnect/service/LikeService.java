package com.revconnect.service;

import com.revconnect.dao.LikeDAO;
import com.revconnect.dao.PostDAO;
import com.revconnect.model.Notification;
import com.revconnect.dao.UserDAO;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LikeService {

    private static final Logger logger = LogManager.getLogger(LikeService.class);

    private LikeDAO likeDAO = new LikeDAO();
    private PostDAO postDAO = new PostDAO();
    private NotificationService notificationService = new NotificationService();
    private UserDAO userDAO = new UserDAO();
    private ConnectionService connectionService = new ConnectionService();

    public LikeService() {
    }

    public LikeService(LikeDAO likeDAO,
                       PostDAO postDAO,
                       NotificationService notificationService,
                       UserDAO userDAO,
                       ConnectionService connectionService) {
        this.likeDAO = likeDAO;
        this.postDAO = postDAO;
        this.notificationService = notificationService;
        this.userDAO = userDAO;
        this.connectionService = connectionService;
    }

    public boolean likePost(int postId, int userId) {

        logger.info("User {} attempting to like post {}", userId, postId);

        // Step 1: Check if post exists
        if (!postDAO.postExists(postId)) {
            logger.warn("Like failed: Post {} does not exist (User {})", postId, userId);
            throw new IllegalArgumentException("Post does not exist ❌");
        }

        int ownerId = postDAO.getPostOwnerId(postId);

        // Step 2: Check privacy
        boolean isPrivate = userDAO.isAccountPrivate(ownerId);

        if (isPrivate && ownerId != userId) {

            boolean isConnected = connectionService.areUsersConnected(userId, ownerId);

            if (!isConnected) {
                logger.warn("Like blocked: User {} tried liking private account {} post {}",
                        userId, ownerId, postId);
                throw new IllegalStateException("Cannot like post of private account ❌");
            }
        }

        boolean liked = likeDAO.likePost(postId, userId);

        if (liked) {

            logger.info("User {} liked post {}", userId, postId);

            if (ownerId != userId) {

                String username = userDAO.getUsernameById(userId);

                Notification notification = new Notification(
                        ownerId,
                        "LIKE",
                        "@" + username + " liked your post (Post ID: " + postId + ")"
                );

                notificationService.createNotification(notification);

                logger.info("Notification created for user {} about like on post {}", ownerId, postId);
            }

        } else {
            logger.warn("Like failed or duplicate: User {} post {}", userId, postId);
        }

        return liked;
    }

    public boolean unlikePost(int postId, int userId) {

        logger.info("User {} attempting to unlike post {}", userId, postId);

        boolean removed = likeDAO.unlikePost(postId, userId);

        if (removed) {
            logger.info("User {} unliked post {}", userId, postId);
        } else {
            logger.warn("Unlike failed: User {} post {}", userId, postId);
        }

        return removed;
    }
    public int getLikeCount(int postId) {
        logger.info("Fetching like count for post {}", postId);
        return likeDAO.getLikeCount(postId);
    }

    public int getTotalLikesReceived(int userId) {
        logger.info("Fetching total likes received for user {}", userId);
        return likeDAO.getTotalLikesReceived(userId);
    }


}


