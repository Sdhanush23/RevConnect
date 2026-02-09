package com.revconnect.dao;

import com.revconnect.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LikeDAO {

    private static final Logger logger = LogManager.getLogger(LikeDAO.class);

    public boolean likePost(int postId, int userId) {

        logger.info("Attempting to insert like for postId {} by userId {}", postId, userId);

        String sql = "INSERT INTO likes (like_id, post_id, user_id) " +
                "VALUES (likes_seq.NEXTVAL, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Like inserted successfully for postId {} by userId {}", postId, userId);
            }

            return rows > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            logger.warn("Duplicate like attempt: User {} already liked post {}", userId, postId);
            throw new IllegalStateException("You already liked this post ❌");

        } catch (Exception e) {
            logger.error("Database error while liking postId {} by userId {}", postId, userId, e);
            throw new RuntimeException("Error while liking post");
        }
    }


    public boolean unlikePost(int postId, int userId) {

        logger.info("Attempting to unlike postId {} by userId {}", postId, userId);

        String sql = "DELETE FROM likes WHERE post_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Unlike successful for postId {} by userId {}", postId, userId);
            } else {
                logger.warn("Unlike failed: No like found for postId {} by userId {}", postId, userId);
            }

            return rows > 0;

        } catch (Exception e) {
            logger.error("Database error while unliking postId {} by userId {}", postId, userId, e);
        }

        return false;
    }
    public int getLikeCount(int postId) {

        logger.info("Fetching like count for postId {}", postId);

        String sql = "SELECT COUNT(*) FROM likes WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                logger.info("Like count for postId {} is {}", postId, count);
                return count;
            }

        } catch (Exception e) {
            logger.error("Error fetching like count for postId {}", postId, e);
        }

        return 0;
    }

    public int getTotalLikesReceived(int userId) {

        logger.info("Fetching total likes received for userId {}", userId);

        String sql = """
        SELECT COUNT(*) 
        FROM likes l
        JOIN posts p ON l.post_id = p.post_id
        WHERE p.user_id = ?
    """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt(1);
                logger.info("Total likes received by userId {} is {}", userId, total);
                return total;
            }

        } catch (Exception e) {
            logger.error("Error counting total likes for userId {}", userId, e);
            throw new RuntimeException("Error counting total likes");
        }

        return 0;
    }

}
