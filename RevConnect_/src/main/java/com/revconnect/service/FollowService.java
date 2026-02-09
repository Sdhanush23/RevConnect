package com.revconnect.service;

import com.revconnect.dao.FollowDAO;
import com.revconnect.dao.UserDAO;
import com.revconnect.model.Notification;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FollowService {

    private static final Logger logger = LogManager.getLogger(FollowService.class);

    private FollowDAO followDAO = new FollowDAO();
    private NotificationService notificationService = new NotificationService();
    private UserDAO userDAO = new UserDAO();

    public FollowService(){ }

    public FollowService(FollowDAO followDAO,
                         NotificationService notificationService,
                         UserDAO userDAO) {
        this.followDAO = followDAO;
        this.notificationService = notificationService;
        this.userDAO = userDAO;
    }

    // Follow User
    public boolean followUser(int followerId, int followingId) {

        logger.info("User {} attempting to follow user {}", followerId, followingId);

        if (followerId == followingId) {
            logger.warn("User {} tried to follow themselves", followerId);
            throw new IllegalArgumentException("You cannot follow yourself");
        }

        if (!userDAO.userExistsById(followingId)) {
            logger.warn("Follow failed: Target user {} does not exist", followingId);
            throw new IllegalArgumentException("User does not exist");
        }

        boolean result = followDAO.followUser(followerId, followingId);

        if (result) {
            logger.info("User {} successfully followed user {}", followerId, followingId);

            String followerUsername = userDAO.getUsernameById(followerId);
            String message = "@" + followerUsername + " started following you";

            if (!notificationService.followNotificationExists(followingId, message)) {

                Notification notification = new Notification();
                notification.setUserId(followingId);
                notification.setType("FOLLOW");
                notification.setMessage(message);

                notificationService.createNotification(notification);

                logger.info("Follow notification created for user {}", followingId);
            }

        } else {
            logger.warn("Follow failed: User {} -> User {}", followerId, followingId);
        }

        return result;
    }

    // Unfollow User
    public boolean unfollowUser(int followerId, int followingId) {

        logger.info("User {} attempting to unfollow user {}", followerId, followingId);

        boolean result = followDAO.unfollowUser(followerId, followingId);

        if (result) {
            logger.info("User {} successfully unfollowed user {}", followerId, followingId);
        } else {
            logger.warn("Unfollow failed: User {} was not following user {}", followerId, followingId);
        }

        return result;
    }

    public List<Integer> getFollowing(int userId) {
        logger.info("Fetching following list for user {}", userId);
        return followDAO.getFollowingIds(userId);
    }

    public List<Integer> getFollowers(int userId) {
        logger.info("Fetching followers list for user {}", userId);
        return followDAO.getFollowerIds(userId);
    }

    public int getFollowerCount(int userId) {
        logger.info("Fetching follower count for user {}", userId);
        return followDAO.getFollowerCount(userId);
    }

    public int getFollowingCount(int userId) {
        logger.info("Fetching following count for user {}", userId);
        return followDAO.getFollowingCount(userId);
    }

    public Map<String, Integer> getFollowerDemographics(int userId) {

        logger.info("Fetching follower demographics for user {}", userId);

        Map<String, Integer> demographics = new HashMap<>();

        demographics.put("PERSONAL", 0);
        demographics.put("CREATOR", 0);
        demographics.put("BUSINESS", 0);

        List<Integer> followerIds = followDAO.getFollowerIdsWithTypes(userId);

        for (Integer followerId : followerIds) {

            String userType = userDAO.getUserTypeById(followerId);

            if (userType != null && demographics.containsKey(userType.toUpperCase())) {
                demographics.put(userType.toUpperCase(),
                        demographics.get(userType.toUpperCase()) + 1);
            }
        }

        return demographics;
    }
}
