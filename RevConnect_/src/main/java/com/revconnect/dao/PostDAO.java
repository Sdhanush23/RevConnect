package com.revconnect.dao;

import com.revconnect.model.Post;
import com.revconnect.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



public class PostDAO {
    private static final Logger logger = LogManager.getLogger(PostDAO.class);

    public int createPost(Post post) {

        String sql = """
        INSERT INTO posts 
        (post_id, user_id, content, is_scheduled, scheduled_time)
        VALUES (posts_seq.NEXTVAL, ?, ?, ?, ?)
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"post_id"})) {

            ps.setInt(1, post.getUserId());
            ps.setString(2, post.getContent());
            ps.setInt(3, post.isScheduled() ? 1 : 0);

            if (post.isScheduled()) {
                ps.setTimestamp(4, post.getScheduledTime());
            } else {
                ps.setNull(4, Types.TIMESTAMP);
            }

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if (rs.next()) {
                int postId = rs.getInt(1);
                logger.info("Post created successfully. postId: {} for userId: {}", postId, post.getUserId());
                return postId;
            }

        } catch (Exception e) {
            logger.error("Error creating post for userId: {}", post.getUserId(), e);
        }

        return -1;
    }



    public List<Post> getPostsByUser(int userId) {

        List<Post> posts = new ArrayList<>();

        String sql = """
                SELECT p.post_id,
                       p.user_id,
                       u.username,
                       p.content,
                       p.created_at,
                       p.is_pinned,
                       p.original_post_id,
                       opu.username AS original_username
                FROM posts p
                JOIN users u ON p.user_id = u.user_id
                LEFT JOIN posts op ON p.original_post_id = op.post_id
                LEFT JOIN users opu ON op.user_id = opu.user_id
                WHERE p.user_id = ?
                ORDER BY p.is_pinned DESC, p.created_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Post post = new Post();

                post.setPostId(rs.getInt("post_id"));
                post.setUserId(rs.getInt("user_id"));
                post.setUsername(rs.getString("username"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));

                post.setOriginalPostId(
                        rs.getObject("original_post_id") != null
                                ? rs.getInt("original_post_id")
                                : null
                );

                post.setOriginalUsername(rs.getString("original_username"));
                post.setPinned(rs.getInt("is_pinned") == 1);

                posts.add(post);
            }

        } catch (Exception e) {
            logger.error("Error fetching posts for userId: {}", userId, e);

        }

        return posts;
    }

    public boolean updatePost(int postId, int userId, String newContent) {

        String sql = "UPDATE posts SET content = ? WHERE post_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newContent);
            ps.setInt(2, postId);
            ps.setInt(3, userId);

            int rows = ps.executeUpdate();
            boolean updated = rows > 0;

            if (updated) {
                logger.info("Post updated successfully. postId: {} userId: {}", postId, userId);
            } else {
                logger.warn("Post update failed. postId: {} userId: {}", postId, userId);
            }

            return updated;

        } catch (Exception e) {
            logger.error("Error updating postId: {} for userId: {}", postId, userId, e);

        }

        return false;
    }

    public boolean deletePost(int postId, int userId) {

        String deleteLikes = "DELETE FROM likes WHERE post_id = ?";
        String deletePost = "DELETE FROM posts WHERE post_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            // Step 1: Delete likes for that post
            try (PreparedStatement psLikes = con.prepareStatement(deleteLikes)) {
                psLikes.setInt(1, postId);
                psLikes.executeUpdate();
            }

            // Step 2: Delete the post
            try (PreparedStatement psPost = con.prepareStatement(deletePost)) {
                psPost.setInt(1, postId);
                psPost.setInt(2, userId);

                int rows = psPost.executeUpdate();
                boolean deleted = rows > 0;

                if (deleted) {
                    logger.info("Post deleted successfully. postId: {} userId: {}", postId, userId);
                } else {
                    logger.warn("Post deletion failed. postId: {} userId: {}", postId, userId);
                }

                return deleted;
            }

        } catch (Exception e) {
            logger.error("Error deleting postId: {} for userId: {}", postId, userId, e);
        }

        return false;
    }

    public boolean unpinAllPosts(int userId) {

        String sql = "UPDATE posts SET is_pinned = 0 WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            logger.error("Error unpinning all posts for userId: {}", userId, e);
        }

        return false;
    }

    public boolean pinPost(int postId, int userId) {

        String sql = "UPDATE posts SET is_pinned = 1 WHERE post_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            boolean pinned = ps.executeUpdate() > 0;

            if (pinned) {
                logger.info("Post pinned successfully. postId: {} userId: {}", postId, userId);
            }

            return pinned;

        } catch (Exception e) {
            logger.error("Error pinning postId: {} for userId: {}", postId, userId, e);
        }

        return false;
    }

    public boolean unpinPost(int postId, int userId) {

        String sql = "UPDATE posts SET is_pinned = 0 WHERE post_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            boolean unpinned = ps.executeUpdate() > 0;

            if (unpinned) {
                logger.info("Post unpinned successfully. postId: {} userId: {}", postId, userId);
            }

            return unpinned;

        } catch (Exception e) {
            logger.error("Error unpinning postId: {} for userId: {}", postId, userId, e);
        }

        return false;
    }

    public boolean isPostPinned(int postId) {

        String sql = "SELECT is_pinned FROM posts WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("is_pinned") == 1;
            }

        } catch (Exception e) {
            logger.error("Error checking pinned status for postId: {}", postId, e);
        }

        return false;
    }



    public List<Post> getAllPostsWithLikes() {

        List<Post> posts = new ArrayList<>();

        String sql = """
            SELECT p.post_id,
                   p.user_id,
                   u.username,
                   p.content,
                   p.created_at,
                   (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.post_id) AS like_count,
                   (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.post_id) AS comment_count
            FROM posts p
            JOIN users u ON p.user_id = u.user_id
            ORDER BY p.created_at DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Post post = new Post();
                post.setPostId(rs.getInt("post_id"));
                post.setUserId(rs.getInt("user_id"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));
                post.setLikeCount(rs.getInt("like_count"));
                post.setCommentCount(rs.getInt("comment_count"));
                post.setUsername(rs.getString("username"));


                posts.add(post);
            }

        } catch (Exception e) {
            logger.error("Error fetching all posts with likes", e);

        }

        return posts;
    }

    public List<Post> getFeedPosts(int userId) {

        List<Post> posts = new ArrayList<>();

        String sql = """
                    SELECT p.post_id,
                           p.user_id,
                           u.username,
                           p.content,
                           p.created_at,
                           p.original_post_id,
                           opu.username AS original_username,
                           p.is_promotional,
                           p.cta_text,
                           p.is_pinned,
                           p.share_count,
                           p.view_count,
                           pr.name AS product_name,
                           (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.post_id) AS like_count,
                           (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.post_id) AS comment_count
                    FROM posts p
                    JOIN users u ON p.user_id = u.user_id
                    LEFT JOIN posts op ON p.original_post_id = op.post_id
                    LEFT JOIN users opu ON op.user_id = opu.user_id
                    LEFT JOIN products pr ON p.product_id = pr.product_id
                    WHERE
                    (
                        (
                            p.user_id = ?
                        )
                        OR
                        (
                            p.user_id IN (
                                SELECT following_id
                                FROM follows
                                WHERE follower_id = ?
                            )
                            AND
                            (
                                u.is_private = 0
                                OR
                                (
                                    u.is_private = 1
                                    AND EXISTS (
                                        SELECT 1
                                        FROM connections c
                                        WHERE
                                        (
                                            (c.sender_id = ? AND c.receiver_id = p.user_id)
                                            OR
                                            (c.sender_id = p.user_id AND c.receiver_id = ?)
                                        )
                                        AND c.status = 'ACCEPTED'
                                    )
                                )
                            )
                        )
                    )
                    AND
                    (
                        p.is_scheduled = 0
                        OR
                        (
                            p.is_scheduled = 1
                            AND p.scheduled_time <= CURRENT_TIMESTAMP
                        )
                    )
                    ORDER BY p.created_at DESC
                """;



        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId); // own posts
            ps.setInt(2, userId); // following check
            ps.setInt(3, userId); // connection check (sender side)
            ps.setInt(4, userId); // connection check (receiver side)


            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Post post = new Post();
                post.setPostId(rs.getInt("post_id"));
                post.setUserId(rs.getInt("user_id"));
                post.setUsername(rs.getString("username"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));
                post.setLikeCount(rs.getInt("like_count"));
                post.setCommentCount(rs.getInt("comment_count"));
                post.setOriginalPostId(
                        rs.getObject("original_post_id") != null
                                ? rs.getInt("original_post_id")
                                : null
                );

                post.setOriginalUsername(rs.getString("original_username"));
                post.setPromotional(rs.getInt("is_promotional") == 1);
                post.setCtaText(rs.getString("cta_text"));
                String productName = rs.getString("product_name");
                if (productName != null) {
                    post.setProductName(productName);
                }
                post.setPinned(rs.getInt("is_pinned") == 1);
                post.setShareCount(rs.getInt("share_count"));
                post.setViewCount(rs.getInt("view_count"));



                posts.add(post);
            }

        } catch (Exception e) {
            logger.error("Error fetching feed posts for userId: {}", userId, e);
        }

        return posts;
    }


    public boolean postExists(int postId) {

        String sql = "SELECT COUNT(*) FROM posts WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            logger.error("Error checking existence of postId: {}", postId, e);
        }

        return false;
    }

    public int getPostOwnerId(int postId) {

        String sql = "SELECT user_id FROM posts WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (Exception e) {
            logger.error("Error fetching owner for postId: {}", postId, e);
        }

        return -1; // post not found
    }

    public int getPostCountByUser(int userId) {

        String sql = "SELECT COUNT(*) FROM posts WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            logger.error("Error fetching post count for userId: {}", userId, e);
        }

        return 0;
    }

    public List<Post> getPostsByHashtag(String hashtag) {

        List<Post> posts = new ArrayList<>();

        String sql = """
        SELECT p.post_id,
               p.user_id,
               u.username,
               p.content,
               p.created_at,
               (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.post_id) AS like_count,
               (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.post_id) AS comment_count
        FROM posts p
        JOIN users u ON p.user_id = u.user_id
        JOIN post_hashtags ph ON p.post_id = ph.post_id
        JOIN hashtags h ON ph.hashtag_id = h.hashtag_id
        WHERE LOWER(h.name) = ?
        ORDER BY p.created_at DESC
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hashtag.toLowerCase());

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Post post = new Post();
                post.setPostId(rs.getInt("post_id"));
                post.setUserId(rs.getInt("user_id"));
                post.setUsername(rs.getString("username"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));
                post.setLikeCount(rs.getInt("like_count"));
                post.setCommentCount(rs.getInt("comment_count"));

                posts.add(post);
            }

        } catch (Exception e) {
            logger.error("Error fetching posts for hashtag: {}", hashtag, e);
        }

        return posts;
    }

    public boolean createRepost(int userId, int originalPostId) {

        String sql = """
        INSERT INTO posts (post_id, user_id, original_post_id, content)
        SELECT posts_seq.NEXTVAL, ?, post_id, content
        FROM posts
        WHERE post_id = ?
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, originalPostId);

            boolean reposted = ps.executeUpdate() > 0;

            if (reposted) {
                logger.info("Repost created successfully. originalPostId: {} by userId: {}", originalPostId, userId);
            }

            return reposted;

        } catch (Exception e) {
            logger.error("Error creating repost for userId: {} originalPostId: {}", userId, originalPostId, e);
        }

        return false;
    }

    public boolean hasUserAlreadyReposted(int userId, int originalPostId) {

        String sql = """
        SELECT COUNT(*)
        FROM posts
        WHERE user_id = ?
        AND original_post_id = ?
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, originalPostId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            logger.error("Error checking repost status for userId: {} originalPostId: {}", userId, originalPostId, e);
        }

        return false;
    }

    public int getTotalCommentsReceived(int userId) {

        String sql = """
        SELECT COUNT(*)
        FROM comments c
        JOIN posts p ON c.post_id = p.post_id
        WHERE p.user_id = ?
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            logger.error("Error fetching total comments received for userId: {}", userId, e);
        }

        return 0;
    }

    public int getTotalSharesReceived(int userId) {

        String sql = """
        SELECT COUNT(*)
        FROM posts
        WHERE original_post_id IN (
            SELECT post_id FROM posts WHERE user_id = ?
        )
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            logger.error("Error fetching total shares received for userId: {}", userId, e);
        }

        return 0;
    }

    public String getMostLikedPost(int userId) {

        String sql = """
        SELECT p.post_id
        FROM posts p
        LEFT JOIN likes l ON p.post_id = l.post_id
        WHERE p.user_id = ?
        GROUP BY p.post_id
        ORDER BY COUNT(l.like_id) DESC
        FETCH FIRST 1 ROWS ONLY
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int postId = rs.getInt("post_id");
                return getPostContentById(postId);
            }

        } catch (Exception e) {
            logger.error("Error fetching total shares received for userId: {}", userId, e);
        }

        return "No posts yet";
    }

    public String getPostContentById(int postId) {

        String sql = "SELECT content FROM posts WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("content");
            }

        } catch (Exception e) {
            logger.error("Error fetching content for postId: {}", postId, e);
        }

        return "No content";
    }



    public String getMostCommentedPost(int userId) {

        String sql = """
        SELECT p.post_id
        FROM posts p
        LEFT JOIN comments c ON p.post_id = c.post_id
        WHERE p.user_id = ?
        GROUP BY p.post_id
        ORDER BY COUNT(c.comment_id) DESC
        FETCH FIRST 1 ROWS ONLY
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int postId = rs.getInt("post_id");
                return getPostContentById(postId);
            }

        } catch (Exception e) {
            logger.error("Error fetching most commented post for userId: {}", userId, e);
        }

        return "No posts yet";
    }

    public boolean createPromotionalPost(Post post) {

        String sql = """
            INSERT INTO posts
            (post_id, user_id, content, is_promotional, cta_text, product_id, is_scheduled, scheduled_time)
            VALUES (posts_seq.NEXTVAL, ?, ?, 1, ?, ?, ?, ?)
        """;



        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, post.getUserId());
            ps.setString(2, post.getContent());
            ps.setString(3, post.getCtaText());

            if (post.getProductId() != null) {
                ps.setInt(4, post.getProductId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setInt(5, post.isScheduled() ? 1 : 0);

            if (post.isScheduled()) {
                ps.setTimestamp(6, post.getScheduledTime());
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }

            boolean created = ps.executeUpdate() > 0;

            if (created) {
                logger.info("Promotional post created successfully for userId: {}", post.getUserId());
            }

            return created;


        } catch (Exception e) {
            logger.error("Error creating promotional post for userId: {}", post.getUserId(), e);
        }

        return false;
    }


    public void incrementViewCount(int postId) {

        String sql = "UPDATE posts SET view_count = NVL(view_count, 0) + 1 WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.executeUpdate();

        } catch (Exception e) {
            logger.error("Error incrementing view count for postId: {}", postId, e);

        }
    }

    public int getTotalViewsReceived(int userId) {

        String sql = """
        SELECT NVL(SUM(view_count),0)
        FROM posts
        WHERE user_id = ?
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            logger.error("Error fetching total views for userId: {}", userId, e);
        }

        return 0;
    }

    public List<Post> getFeedPostsByUserType(int userId, String userType) {

        List<Post> posts = new ArrayList<>();

        String sql = """
        SELECT p.post_id,
               p.user_id,
               u.username,
               p.content,
               p.created_at,
               p.original_post_id,
               opu.username AS original_username,
               p.is_promotional,
               p.cta_text,
               p.is_pinned,
               p.share_count,
               p.view_count,
               (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.post_id) AS like_count,
               (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.post_id) AS comment_count
        FROM posts p
        JOIN users u ON p.user_id = u.user_id
        LEFT JOIN posts op ON p.original_post_id = op.post_id
        LEFT JOIN users opu ON op.user_id = opu.user_id
        WHERE
        (
            p.user_id = ?
            OR
            p.user_id IN (
                SELECT following_id
                FROM follows
                WHERE follower_id = ?
            )
        )
        AND u.user_type = ?
        AND
        (
           p.is_scheduled = 0
           OR
           (
               p.is_scheduled = 1
               AND p.scheduled_time <= CURRENT_TIMESTAMP
           )
        )
        ORDER BY p.created_at DESC
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setString(3, userType);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Post post = new Post();
                post.setPostId(rs.getInt("post_id"));
                post.setUserId(rs.getInt("user_id"));
                post.setUsername(rs.getString("username"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));
                post.setLikeCount(rs.getInt("like_count"));
                post.setCommentCount(rs.getInt("comment_count"));
                post.setViewCount(rs.getInt("view_count"));
                post.setShareCount(rs.getInt("share_count"));
                post.setPinned(rs.getInt("is_pinned") == 1);

                post.setOriginalPostId(
                        rs.getObject("original_post_id") != null
                                ? rs.getInt("original_post_id")
                                : null
                );

                post.setOriginalUsername(rs.getString("original_username"));
                post.setPromotional(rs.getInt("is_promotional") == 1);
                post.setCtaText(rs.getString("cta_text"));

                posts.add(post);
            }

        } catch (Exception e) {
            logger.error("Error fetching feed by userType: {} for userId: {}", userType, userId, e);
        }

        return posts;
    }

    public boolean addPostView(int postId, int userId) {

        String sql = """
        INSERT INTO post_views (view_id, post_id, user_id)
        VALUES (post_views_seq.NEXTVAL, ?, ?)
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            ps.executeUpdate();
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            // already viewed — ignore
            return false;
        } catch (Exception e) {
            logger.error("Error adding post view for postId: {} userId: {}", postId, userId, e);
        }

        return false;
    }

    public int getUniqueReach(int postId) {

        String sql = "SELECT COUNT(*) FROM post_views WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            logger.error("Error fetching unique reach for postId: {}", postId, e);
        }

        return 0;
    }

    public List<Post> getPostAnalyticsBreakdown(int userId) {

        List<Post> posts = new ArrayList<>();

        String sql = """
        SELECT p.post_id,
               p.content,
               NVL(p.view_count,0) AS impressions,
               (SELECT COUNT(*) FROM post_views pv WHERE pv.post_id = p.post_id) AS unique_reach,
               (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.post_id) AS like_count,
               (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.post_id) AS comment_count,
               NVL(p.share_count,0) AS share_count
        FROM posts p
        WHERE p.user_id = ?
        ORDER BY p.created_at DESC
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Post post = new Post();

                post.setPostId(rs.getInt("post_id"));
                post.setContent(rs.getString("content"));
                post.setViewCount(rs.getInt("impressions"));
                post.setLikeCount(rs.getInt("like_count"));
                post.setCommentCount(rs.getInt("comment_count"));
                post.setShareCount(rs.getInt("share_count"));

                // temporarily store unique reach in a field we don’t use yet
                post.setUniqueReach(rs.getInt("unique_reach"));

                posts.add(post);
            }

        } catch (Exception e) {
            logger.error("Error fetching analytics breakdown for userId: {}", userId, e);
        }

        return posts;
    }


}
