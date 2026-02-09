package com.revconnect.dao;

import com.revconnect.model.Comment;
import com.revconnect.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommentDAO {

    private static final Logger logger = LogManager.getLogger(CommentDAO.class);

    public boolean addComment(Comment comment) {

        String sql = "INSERT INTO comments (comment_id, post_id, user_id, comment_text) " +
                "VALUES (comments_seq.NEXTVAL, ?, ?, ?)";

        logger.info("Attempting to add comment for postId: {} by userId: {}",
                comment.getPostId(), comment.getUserId());

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, comment.getPostId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getCommentText());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Comment added successfully for postId: {} by userId: {}",
                        comment.getPostId(), comment.getUserId());
                return true;
            } else {
                logger.warn("Comment insertion failed for postId: {} by userId: {}",
                        comment.getPostId(), comment.getUserId());
            }

        } catch (Exception e) {
            logger.error("Error adding comment for postId: {} by userId: {}",
                    comment.getPostId(), comment.getUserId(), e);
        }

        return false;
    }

    public List<Comment> getCommentsByPost(int postId) {

        logger.info("Fetching comments for postId: {}", postId);

        List<Comment> comments = new ArrayList<>();

        String sql = """
        SELECT c.comment_id,
               c.user_id,
               u.username,
               c.comment_text,
               c.created_at
        FROM comments c
        JOIN users u ON c.user_id = u.user_id
        WHERE c.post_id = ?
        ORDER BY c.created_at ASC
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Comment comment = new Comment();
                comment.setCommentId(rs.getInt("comment_id"));
                comment.setUserId(rs.getInt("user_id"));
                comment.setUsername(rs.getString("username"));
                comment.setCommentText(rs.getString("comment_text"));
                comment.setCreatedAt(rs.getTimestamp("created_at"));
                comments.add(comment);
            }

            logger.info("Fetched {} comments for postId: {}", comments.size(), postId);

        } catch (Exception e) {
            logger.error("Error fetching comments for postId: {}", postId, e);
        }

        return comments;
    }

    public boolean deleteComment(int commentId, int userId) {

        logger.info("User {} attempting to delete comment {}", userId, commentId);

        String sql = "DELETE FROM comments WHERE comment_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, commentId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Comment {} deleted successfully by user {}", commentId, userId);
                return true;
            } else {
                logger.warn("Delete attempt failed for commentId {} by user {}", commentId, userId);
            }

        } catch (Exception e) {
            logger.error("Error deleting commentId: {} by userId: {}", commentId, userId, e);
        }

        return false;
    }

}
