package com.revconnect.dao;

import com.revconnect.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FollowDAO {

    private static final Logger logger = LogManager.getLogger(FollowDAO.class);

    // Follow User
    public boolean followUser(int followerId, int followingId) {

        logger.info("Attempting to insert follow: {} -> {}", followerId, followingId);

        String sql = "INSERT INTO follows (follower_id, following_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Follow inserted successfully: {} -> {}", followerId, followingId);
                return true;
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            logger.warn("Duplicate follow attempt: User {} already follows user {}", followerId, followingId);
            throw new IllegalStateException("You are already following this user");
        } catch (Exception e) {
            logger.error("Error while following user {} -> {}", followerId, followingId, e);
            throw new RuntimeException("Error while following user");
        }

        return false;
    }

    // Unfollow User
    public boolean unfollowUser(int followerId, int followingId) {

        logger.info("Attempting to delete follow: {} -> {}", followerId, followingId);

        String sql = "DELETE FROM follows WHERE follower_id = ? AND following_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Unfollow successful: {} -> {}", followerId, followingId);
                return true;
            } else {
                logger.warn("Unfollow failed: No follow found {} -> {}", followerId, followingId);
                return false;
            }

        } catch (Exception e) {
            logger.error("Error while unfollowing user {} -> {}", followerId, followingId, e);
            throw new RuntimeException("Error while unfollowing user");
        }
    }

    public boolean isFollowing(int followerId, int followingId) {

        String sql = "SELECT 1 FROM follows WHERE follower_id = ? AND following_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            logger.error("Error checking follow status {} -> {}", followerId, followingId, e);
            throw new RuntimeException("Error checking follow status");
        }
    }

    public List<Integer> getFollowingIds(int followerId) {

        logger.info("Fetching following list for user {}", followerId);

        List<Integer> followingList = new ArrayList<>();
        String sql = "SELECT following_id FROM follows WHERE follower_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                followingList.add(rs.getInt("following_id"));
            }

        } catch (Exception e) {
            logger.error("Error fetching following list for user {}", followerId, e);
            throw new RuntimeException("Error fetching following list");
        }

        return followingList;
    }

    public List<Integer> getFollowerIds(int followingId) {

        logger.info("Fetching followers list for user {}", followingId);

        List<Integer> followerList = new ArrayList<>();
        String sql = "SELECT follower_id FROM follows WHERE following_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followingId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                followerList.add(rs.getInt("follower_id"));
            }

        } catch (Exception e) {
            logger.error("Error fetching followers for user {}", followingId, e);
            throw new RuntimeException("Error fetching followers");
        }

        return followerList;
    }

    public int getFollowerCount(int userId) {

        String sql = "SELECT COUNT(*) FROM follows WHERE following_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            logger.error("Error counting followers for user {}", userId, e);
            throw new RuntimeException("Error counting followers");
        }

        return 0;
    }

    public int getFollowingCount(int userId) {

        String sql = "SELECT COUNT(*) FROM follows WHERE follower_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            logger.error("Error counting following for user {}", userId, e);
            throw new RuntimeException("Error counting following");
        }

        return 0;
    }

    public List<Integer> getFollowerIdsWithTypes(int userId) {

        List<Integer> followerIds = new ArrayList<>();
        String sql = "SELECT follower_id FROM follows WHERE following_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                followerIds.add(rs.getInt("follower_id"));
            }

        } catch (Exception e) {
            logger.error("Error fetching follower IDs for user {}", userId, e);
            throw new RuntimeException("Error fetching follower IDs");
        }

        return followerIds;
    }
}
