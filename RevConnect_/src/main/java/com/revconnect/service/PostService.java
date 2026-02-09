package com.revconnect.service;

import com.revconnect.dao.PostDAO;
import com.revconnect.model.Post;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PostService {

    private static final Logger logger = LogManager.getLogger(PostService.class);

    private PostDAO postDAO;
    private HashtagService hashtagService;

    public PostService() {
        this.postDAO = new PostDAO();
        this.hashtagService = new HashtagService();
    }

    public PostService(PostDAO postDAO, HashtagService hashtagService) {
        this.postDAO = postDAO;
        this.hashtagService = hashtagService;
    }

    public boolean createPost(Post post) {

        logger.info("User {} attempting to create post", post.getUserId());

        if (post.getContent() == null || post.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Post content cannot be empty");
        }

        int postId = postDAO.createPost(post);

        if (postId == -1) {
            logger.warn("Post creation failed for userId: {}", post.getUserId());
            return false;
        }

        processHashtags(postId, post.getContent());

        logger.info("Post creation completed for userId: {} postId: {}", post.getUserId(), postId);

        return true;
    }

    public List<Post> getPostsByUser(int userId) {
        logger.debug("Fetching posts for userId: {}", userId);
        return postDAO.getPostsByUser(userId);
    }

    public boolean updatePost(int postId, int userId, String newContent) {

        logger.info("User {} attempting to update post {}", userId, postId);

        if (newContent == null || newContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Updated content cannot be empty");
        }

        return postDAO.updatePost(postId, userId, newContent);
    }

    public boolean deletePost(int postId, int userId) {

        logger.info("User {} attempting to delete post {}", userId, postId);

        return postDAO.deletePost(postId, userId);
    }

    public List<Post> getAllPosts() {
        logger.debug("Fetching all posts");
        return postDAO.getAllPostsWithLikes();
    }

    public List<Post> getFeedPosts(int userId) {
        logger.debug("Fetching feed for userId: {}", userId);
        return postDAO.getFeedPosts(userId);
    }

    public int getPostCountByUser(int userId) {
        logger.debug("Fetching post count for userId: {}", userId);
        return postDAO.getPostCountByUser(userId);
    }

    private void processHashtags(int postId, String content) {

        String[] words = content.split("\\s+");
        Set<String> uniqueTags = new HashSet<>();

        for (String word : words) {

            if (word.startsWith("#") && word.length() > 1) {

                String tag = word.substring(1)
                        .toLowerCase()
                        .replaceAll("[^a-zA-Z0-9]", "");

                if (!tag.isEmpty()) {
                    uniqueTags.add(tag);
                }
            }
        }

        for (String tag : uniqueTags) {
            hashtagService.addHashtagToPost(postId, tag);
        }
    }

    public List<Post> getPostsByHashtag(String hashtag) {

        logger.info("Fetching posts by hashtag: {}", hashtag);

        if (hashtag == null || hashtag.trim().isEmpty()) {
            throw new IllegalArgumentException("Hashtag cannot be empty");
        }

        return postDAO.getPostsByHashtag(hashtag.trim().toLowerCase());
    }

    public boolean sharePost(int originalPostId, int userId) {

        logger.info("User {} attempting to repost post {}", userId, originalPostId);

        if (!postDAO.postExists(originalPostId)) {
            throw new IllegalArgumentException("Post does not exist ❌");
        }

        int originalOwnerId = postDAO.getPostOwnerId(originalPostId);

        if (originalOwnerId == -1) {
            throw new IllegalArgumentException("Post does not exist ❌");
        }

        if (originalOwnerId == userId) {
            throw new IllegalStateException("You cannot repost your own post ❌");
        }

        if (postDAO.hasUserAlreadyReposted(userId, originalPostId)) {
            throw new IllegalStateException("Cannot repost same post twice ❌");
        }

        return postDAO.createRepost(userId, originalPostId);
    }

    public int getTotalCommentsReceived(int userId) {
        logger.debug("Fetching total comments for userId: {}", userId);
        return postDAO.getTotalCommentsReceived(userId);
    }

    public boolean createPromotionalPost(Post post) {
        logger.info("User {} attempting to create promotional post", post.getUserId());
        return postDAO.createPromotionalPost(post);
    }

    public void incrementViewCount(int postId) {
        logger.debug("Incrementing view count for postId: {}", postId);
        postDAO.incrementViewCount(postId);
    }

    public boolean pinPost(int postId, int userId) {

        logger.info("User {} attempting to pin post {}", userId, postId);

        if (!postDAO.postExists(postId)) {
            throw new IllegalArgumentException("Post does not exist ❌");
        }

        int ownerId = postDAO.getPostOwnerId(postId);

        if (ownerId != userId) {
            throw new IllegalStateException("You can only pin your own post ❌");
        }

        if (postDAO.isPostPinned(postId)) {
            throw new IllegalStateException("Post is already pinned 📌");
        }

        postDAO.unpinAllPosts(userId);

        return postDAO.pinPost(postId, userId);
    }

    public boolean unpinPost(int postId, int userId) {

        logger.info("User {} attempting to unpin post {}", userId, postId);

        if (!postDAO.postExists(postId)) {
            throw new IllegalArgumentException("Post does not exist ❌");
        }

        int ownerId = postDAO.getPostOwnerId(postId);

        if (ownerId != userId) {
            throw new IllegalStateException("You can only unpin your own post ❌");
        }

        if (!postDAO.isPostPinned(postId)) {
            throw new IllegalStateException("Post is not pinned ❌");
        }

        return postDAO.unpinPost(postId, userId);
    }

    public List<Post> getFeedPostsByUserType(int userId, String userType) {
        logger.debug("Fetching feed by userType: {} for userId: {}", userType, userId);
        return postDAO.getFeedPostsByUserType(userId, userType);
    }

    public int getPostOwnerId(int postId) {
        logger.debug("Fetching owner for postId: {}", postId);
        return postDAO.getPostOwnerId(postId);
    }

    public void recordUniqueView(int postId, int userId) {
        logger.debug("Recording unique view for postId: {} userId: {}", postId, userId);
        postDAO.addPostView(postId, userId);
    }

    public int getUniqueReach(int postId) {
        logger.debug("Fetching unique reach for postId: {}", postId);
        return postDAO.getUniqueReach(postId);
    }

    public List<Post> getPostAnalyticsBreakdown(int userId) {
        logger.debug("Fetching analytics breakdown for userId: {}", userId);
        return postDAO.getPostAnalyticsBreakdown(userId);
    }
}
