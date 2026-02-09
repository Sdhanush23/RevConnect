package com.revconnect.service;

import com.revconnect.dao.ConnectionDAO;
import com.revconnect.model.ConnectionRequest;
import java.sql.ResultSet;
import java.util.*;
import com.revconnect.dao.UserDAO;
import com.revconnect.model.Notification;
import com.revconnect.service.NotificationService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConnectionService {

    private static final Logger logger = LogManager.getLogger(ConnectionService.class);

    private ConnectionDAO connectionDAO = new ConnectionDAO();
    private UserDAO userDAO = new UserDAO();
    private NotificationService notificationService = new NotificationService();

    public ConnectionService() {
    }

    public ConnectionService(ConnectionDAO connectionDAO,
                             UserDAO userDAO,
                             NotificationService notificationService) {
        this.connectionDAO = connectionDAO;
        this.userDAO = userDAO;
        this.notificationService = notificationService;
    }

    // Send request
    public boolean sendRequest(int senderId, int receiverId) {

        logger.info("User {} attempting to send connection request to user {}", senderId, receiverId);

        if (senderId == receiverId) {
            logger.warn("User {} attempted to send connection request to self", senderId);
            throw new IllegalArgumentException("You cannot send request to yourself");
        }

        String senderType = userDAO.getUserTypeById(senderId);
        String receiverType = userDAO.getUserTypeById(receiverId);

        if (!"PERSONAL".equals(senderType) || !"PERSONAL".equals(receiverType)) {
            logger.warn("Connection blocked: {} ({}) -> {} ({})",
                    senderId, senderType, receiverId, receiverType);
            throw new IllegalStateException("Connections are allowed only between PERSONAL users");
        }

        String status = connectionDAO.getConnectionStatus(senderId, receiverId);

        if (status != null) {

            if (status.equals("PENDING")) {
                logger.warn("Duplicate connection request: {} -> {}", senderId, receiverId);
                throw new IllegalStateException("Connection request already sent");
            }

            if (status.equals("ACCEPTED")) {
                logger.warn("Users already connected: {} and {}", senderId, receiverId);
                throw new IllegalStateException("You are already connected");
            }
        }

        boolean result = connectionDAO.sendConnectionRequest(senderId, receiverId);

        if (result) {

            logger.info("Connection request sent successfully: {} -> {}", senderId, receiverId);

            String senderUsername = userDAO.getUsernameById(senderId);

            Notification notification = new Notification();
            notification.setUserId(receiverId);
            notification.setType("CONNECTION_REQUEST");
            notification.setMessage("@" + senderUsername + " sent you a connection request");

            notificationService.createNotification(notification);

            logger.info("Connection request notification created for user {}", receiverId);
        }

        return result;
    }

    // View pending requests
    public List<ConnectionRequest> viewPendingRequests(int userId) {
        return connectionDAO.getPendingRequests(userId);
    }

    public boolean rejectConnection(int receiverId, String senderUsername) {

        logger.info("User {} attempting to reject connection request from {}", receiverId, senderUsername);

        int senderId = userDAO.getUserIdByUsername(senderUsername);

        if (senderId == -1) {
            logger.warn("Reject failed: username {} does not exist", senderUsername);
            throw new IllegalArgumentException("User does not exist");
        }

        int connectionId = connectionDAO.getPendingConnectionId(senderId, receiverId);

        if (connectionId == -1) {
            logger.warn("No pending request found from {} to {}", senderId, receiverId);
            throw new IllegalStateException("No pending request from this user");
        }

        boolean rejected = connectionDAO.rejectRequest(connectionId);

        if (rejected) {
            logger.info("Connection request rejected: {} -> {}", senderId, receiverId);
        }

        return rejected;
    }



    public boolean acceptRequestByUsername(int receiverId, String senderUsername) {

        logger.info("User {} attempting to accept connection request from {}", receiverId, senderUsername);

        int senderId = userDAO.getUserIdByUsername(senderUsername);

        if (senderId == -1) {
            logger.warn("Accept failed: username {} does not exist", senderUsername);
            throw new IllegalArgumentException("User does not exist");
        }

        int connectionId = connectionDAO.getPendingConnectionId(senderId, receiverId);

        if (connectionId == -1) {
            logger.warn("No pending request found from {} to {}", senderId, receiverId);
            throw new IllegalStateException("No pending request from this user");
        }

        boolean accepted = connectionDAO.acceptRequest(connectionId);

        if (accepted) {

            logger.info("Connection accepted between {} and {}", receiverId, senderId);

            String receiverUsername = userDAO.getUsernameById(receiverId);

            Notification notification = new Notification();
            notification.setUserId(senderId);
            notification.setType("CONNECTION_ACCEPTED");
            notification.setMessage("@" + receiverUsername + " accepted your connection request");

            notificationService.createNotification(notification);

            logger.info("Connection accepted notification created for user {}", senderId);
        }

        return accepted;
    }

    public List<String> viewMyConnections(int userId) {
        return connectionDAO.getAcceptedConnections(userId);
    }

    public boolean removeConnection(int userId, int otherUserId) {

        logger.info("User {} attempting to remove connection with {}", userId, otherUserId);

        String status = connectionDAO.getConnectionStatus(userId, otherUserId);

        if (status == null || !status.equals("ACCEPTED")) {
            logger.warn("Remove failed: {} and {} are not connected", userId, otherUserId);
            throw new IllegalStateException("You are not connected with this user");
        }

        boolean removed = connectionDAO.removeConnection(userId, otherUserId);

        if (removed) {
            logger.info("Connection removed successfully between {} and {}", userId, otherUserId);
        }

        return removed;
    }


    public boolean areUsersConnected(int user1, int user2) {
        String status = connectionDAO.getConnectionStatus(user1, user2);
        return status != null && status.equals("ACCEPTED");
    }


}
