package com.revconnect.service;

import com.revconnect.dao.LikeDAO;
import com.revconnect.dao.PostDAO;
import com.revconnect.model.Post;

import java.util.List;

public class AnalyticsService {

    private PostDAO postDAO;
    private LikeDAO likeDAO;
    private PostService postService;
    private FollowService followService;

    // Default constructor (production)
    public AnalyticsService() {
        this.postDAO = new PostDAO();
        this.likeDAO = new LikeDAO();
        this.postService = new PostService();
        this.followService = new FollowService();
    }

    // Constructor injection (for testing)
    public AnalyticsService(PostDAO postDAO,
                            LikeDAO likeDAO,
                            PostService postService,
                            FollowService followService) {
        this.postDAO = postDAO;
        this.likeDAO = likeDAO;
        this.postService = postService;
        this.followService = followService;
    }

    public void showAnalytics(int userId) {

        int totalPosts = postDAO.getPostCountByUser(userId);
        int totalLikes = likeDAO.getTotalLikesReceived(userId);
        int totalComments = postDAO.getTotalCommentsReceived(userId);
        int totalShares = postDAO.getTotalSharesReceived(userId);
        int totalViews = postDAO.getTotalViewsReceived(userId);


        String mostLiked = postDAO.getMostLikedPost(userId);
        String mostCommented = postDAO.getMostCommentedPost(userId);

        double engagementRate = 0;

        if (totalViews > 0) {
            engagementRate = ((double)(totalLikes + totalComments + totalShares) / totalViews) * 100;
        }


        System.out.println("\n--- 📊 Analytics Dashboard ---");
        System.out.println("Total Posts: " + totalPosts);
        System.out.println("Total Likes Received: " + totalLikes);
        System.out.println("Total Comments Received: " + totalComments);
        System.out.println("Total Shares Received: " + totalShares);
        System.out.println("Total Reach (Views): " + totalViews);
        System.out.printf("Engagement Rate: %.2f%%\n", engagementRate);
        // 👥 Follower Demographics

        java.util.Map<String, Integer> demographics =
                followService.getFollowerDemographics(userId);

        System.out.println("\n👥 Follower Demographics:");
        System.out.println("Personal: " + demographics.get("PERSONAL"));
        System.out.println("Creators: " + demographics.get("CREATOR"));
        System.out.println("Businesses: " + demographics.get("BUSINESS"));

        System.out.println();
        System.out.println("🔥 Most Liked Post: " + mostLiked);
        System.out.println("💬 Most Commented Post: " + mostCommented);
        System.out.println("\n📊 Per Post Breakdown:");

        List<Post> breakdownPosts = postService.getPostAnalyticsBreakdown(userId);


        for (Post p : breakdownPosts) {

            double postEngagement = 0;

            if (p.getUniqueReach() > 0) {
                postEngagement =
                        ((double)(p.getLikeCount()
                                + p.getCommentCount()
                                + p.getShareCount())
                                / p.getUniqueReach()) * 100;
            }

            System.out.println("-----------------------------------");
            System.out.println("Post ID: " + p.getPostId());
            System.out.println("Content: " + p.getContent());
            System.out.println("Impressions: " + p.getViewCount());
            System.out.println("Unique Reach: " + p.getUniqueReach());
            System.out.println("Likes: " + p.getLikeCount());
            System.out.println("Comments: " + p.getCommentCount());
            System.out.println("Shares: " + p.getShareCount());
            System.out.printf("Post Engagement: %.2f%%\n", postEngagement);
        }

    }
}
