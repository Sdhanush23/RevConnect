package com.revconnect.dao;

import com.revconnect.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.*;
import com.revconnect.model.ConnectionRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConnectionDAO {
    private static final Logger logger = LogManager.getLogger(ConnectionDAO.class);

    public boolean sendConnectionRequest(int senderId, int receiverId) {

        logger.info("Attempting to insert connection request: {} -> {}", senderId, receiverId);

        String sql = "INSERT INTO connections " +
                "(connection_id, sender_id, receiver_id, status) " +
                "VALUES (connections_seq.NEXTVAL, ?, ?, 'PENDING')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);

            boolean result = ps.executeUpdate() > 0;

            if (result) {
                logger.info("Connection request inserted successfully: {} -> {}", senderId, receiverId);
            }

            return result;

        } catch (Exception e) {
            logger.error("Error sending connection request {} -> {}", senderId, receiverId, e);
            throw new RuntimeException("Error sending connection request");
        }
    }

    public List<ConnectionRequest> getPendingRequests(int receiverId) {

        logger.info("Fetching pending requests for user {}", receiverId);

        List<ConnectionRequest> list = new ArrayList<>();

        String sql = """
        SELECT c.connection_id, c.sender_id, u.username
        FROM connections c
        JOIN users u ON c.sender_id = u.user_id
        WHERE c.receiver_id = ? AND c.status = 'PENDING'
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, receiverId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new ConnectionRequest(
                        rs.getInt("connection_id"),
                        rs.getInt("sender_id"),
                        rs.getString("username")
                ));
            }

            logger.info("Fetched {} pending requests for user {}", list.size(), receiverId);

        } catch (Exception e) {
            logger.error("Error fetching pending requests for user {}", receiverId, e);
            throw new RuntimeException("Error fetching pending requests");
        }

        return list;
    }


    public boolean acceptRequest(int connectionId) {

        logger.info("Attempting to accept connectionId {}", connectionId);

        String sql = "UPDATE connections SET status = 'ACCEPTED' WHERE connection_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, connectionId);
            boolean result = ps.executeUpdate() > 0;

            if (result) {
                logger.info("Connection {} accepted successfully", connectionId);
            }

            return result;

        } catch (Exception e) {
            logger.error("Error accepting connectionId {}", connectionId, e);
            throw new RuntimeException("Error accepting request");
        }
    }

    public boolean rejectRequest(int connectionId) {

        logger.info("Attempting to reject connectionId {}", connectionId);

        String sql = "UPDATE connections SET status = 'REJECTED' WHERE connection_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, connectionId);
            boolean result = ps.executeUpdate() > 0;

            if (result) {
                logger.info("Connection {} rejected successfully", connectionId);
            }

            return result;

        } catch (Exception e) {
            logger.error("Error rejecting connectionId {}", connectionId, e);
            throw new RuntimeException("Error rejecting request");
        }
    }

//    public boolean connectionRequestExists(int senderId, int receiverId) {
//
//        String sql = """
//        SELECT 1 FROM connections
//        WHERE sender_id = ? AND receiver_id = ?
//        AND status = 'PENDING'
//        """;
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps = con.prepareStatement(sql)) {
//
//            ps.setInt(1, senderId);
//            ps.setInt(2, receiverId);
//
//            ResultSet rs = ps.executeQuery();
//            return rs.next();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error checking existing connection request");
//        }
//    }

//    public int getSenderId(int connectionId) {
//
//        String sql = "SELECT sender_id FROM connections WHERE connection_id = ?";
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps = con.prepareStatement(sql)) {
//
//            ps.setInt(1, connectionId);
//            ResultSet rs = ps.executeQuery();
//
//            if (rs.next()) {
//                return rs.getInt("sender_id");
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return -1;
//    }

    public String getConnectionStatus(int user1, int user2) {

        String sql = """
        SELECT status FROM connections
        WHERE (sender_id = ? AND receiver_id = ?)
           OR (sender_id = ? AND receiver_id = ?)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, user1);
            ps.setInt(2, user2);
            ps.setInt(3, user2);
            ps.setInt(4, user1);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                logger.info("Connection status between {} and {} is {}", user1, user2, status);
                return status;
            }

        } catch (Exception e) {
            logger.error("Error checking connection status {} <-> {}", user1, user2, e);
            throw new RuntimeException("Error checking connection status");
        }

        return null;
    }

    public int getPendingConnectionId(int senderId, int receiverId) {

        String sql = """
        SELECT connection_id FROM connections
        WHERE sender_id = ?
        AND receiver_id = ?
        AND status = 'PENDING'
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("connection_id");
            }

        } catch (Exception e) {
            throw new RuntimeException("Error fetching connection id");
        }

        return -1;
    }

    public List<String> getAcceptedConnections(int userId) {

        List<String> connections = new ArrayList<>();

        String sql = """
        SELECT u.username
        FROM connections c
        JOIN users u
          ON (u.user_id = CASE
                            WHEN c.sender_id = ? THEN c.receiver_id
                            ELSE c.sender_id
                          END)
        WHERE (c.sender_id = ? OR c.receiver_id = ?)
        AND c.status = 'ACCEPTED'
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                connections.add(rs.getString("username"));
            }

        } catch (Exception e) {
            throw new RuntimeException("Error fetching connections");
        }

        return connections;
    }

    public boolean removeConnection(int user1, int user2) {

        logger.info("Attempting to remove connection between {} and {}", user1, user2);

        String sql = """
        DELETE FROM connections
        WHERE ((sender_id = ? AND receiver_id = ?)
           OR  (sender_id = ? AND receiver_id = ?))
        AND status = 'ACCEPTED'
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, user1);
            ps.setInt(2, user2);
            ps.setInt(3, user2);
            ps.setInt(4, user1);

            boolean result = ps.executeUpdate() > 0;

            if (result) {
                logger.info("Connection removed successfully between {} and {}", user1, user2);
            } else {
                logger.warn("No accepted connection found between {} and {}", user1, user2);
            }

            return result;

        } catch (Exception e) {
            logger.error("Error removing connection between {} and {}", user1, user2, e);
            throw new RuntimeException("Error removing connection");
        }
    }


}
