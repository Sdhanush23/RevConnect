package com.revconnect.service;

import com.revconnect.dao.LikeDAO;
import com.revconnect.dao.PostDAO;
import com.revconnect.model.Post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceTest {

    private PostDAO postDAO;
    private LikeDAO likeDAO;
    private PostService postService;
    private FollowService followService;

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        postDAO = mock(PostDAO.class);
        likeDAO = mock(LikeDAO.class);
        postService = mock(PostService.class);
        followService = mock(FollowService.class);

        analyticsService = new AnalyticsService(
                postDAO,
                likeDAO,
                postService,
                followService
        );
    }

    @Test
    void showAnalytics_shouldPrintCorrectData() {

        int userId = 1;

        // Mock totals
        when(postDAO.getPostCountByUser(userId)).thenReturn(5);
        when(likeDAO.getTotalLikesReceived(userId)).thenReturn(20);
        when(postDAO.getTotalCommentsReceived(userId)).thenReturn(10);
        when(postDAO.getTotalSharesReceived(userId)).thenReturn(5);
        when(postDAO.getTotalViewsReceived(userId)).thenReturn(100);

        when(postDAO.getMostLikedPost(userId)).thenReturn("Post A");
        when(postDAO.getMostCommentedPost(userId)).thenReturn("Post B");

        Map<String, Integer> demo = new HashMap<>();
        demo.put("PERSONAL", 3);
        demo.put("CREATOR", 2);
        demo.put("BUSINESS", 1);

        when(followService.getFollowerDemographics(userId)).thenReturn(demo);

        // Mock breakdown posts
        Post post = new Post();
        post.setPostId(101);
        post.setContent("Hello World");
        post.setViewCount(50);
        post.setUniqueReach(40);
        post.setLikeCount(10);
        post.setCommentCount(5);
        post.setShareCount(2);

        when(postService.getPostAnalyticsBreakdown(userId))
                .thenReturn(List.of(post));

        // Capture console output
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        analyticsService.showAnalytics(userId);

        String output = outputStream.toString();

        // Assertions
        assertTrue(output.contains("Total Posts: 5"));
        assertTrue(output.contains("Total Likes Received: 20"));
        assertTrue(output.contains("Most Liked Post: Post A"));
        assertTrue(output.contains("Post ID: 101"));
    }

    @Test
    void showAnalytics_shouldCalculateEngagementRateCorrectly() {

        int userId = 1;

        when(postDAO.getPostCountByUser(userId)).thenReturn(1);
        when(likeDAO.getTotalLikesReceived(userId)).thenReturn(20);
        when(postDAO.getTotalCommentsReceived(userId)).thenReturn(10);
        when(postDAO.getTotalSharesReceived(userId)).thenReturn(5);
        when(postDAO.getTotalViewsReceived(userId)).thenReturn(100);

        when(postDAO.getMostLikedPost(userId)).thenReturn("X");
        when(postDAO.getMostCommentedPost(userId)).thenReturn("Y");

        when(followService.getFollowerDemographics(userId))
                .thenReturn(Map.of("PERSONAL",0,"CREATOR",0,"BUSINESS",0));

        when(postService.getPostAnalyticsBreakdown(userId))
                .thenReturn(Collections.emptyList());

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        analyticsService.showAnalytics(userId);

        String output = outputStream.toString();

        assertTrue(output.contains("Engagement Rate: 35.00%"));
    }

    @Test
    void showAnalytics_shouldHandleZeroViews() {

        int userId = 1;

        when(postDAO.getPostCountByUser(userId)).thenReturn(1);
        when(likeDAO.getTotalLikesReceived(userId)).thenReturn(20);
        when(postDAO.getTotalCommentsReceived(userId)).thenReturn(10);
        when(postDAO.getTotalSharesReceived(userId)).thenReturn(5);
        when(postDAO.getTotalViewsReceived(userId)).thenReturn(0);

        when(postDAO.getMostLikedPost(userId)).thenReturn("X");
        when(postDAO.getMostCommentedPost(userId)).thenReturn("Y");

        when(followService.getFollowerDemographics(userId))
                .thenReturn(Map.of("PERSONAL",0,"CREATOR",0,"BUSINESS",0));

        when(postService.getPostAnalyticsBreakdown(userId))
                .thenReturn(Collections.emptyList());

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        analyticsService.showAnalytics(userId);

        String output = outputStream.toString();

        assertTrue(output.contains("Engagement Rate: 0.00%"));
    }

    @Test
    void showAnalytics_shouldCalculatePostEngagementCorrectly() {

        int userId = 1;

        when(postDAO.getPostCountByUser(userId)).thenReturn(1);
        when(likeDAO.getTotalLikesReceived(userId)).thenReturn(0);
        when(postDAO.getTotalCommentsReceived(userId)).thenReturn(0);
        when(postDAO.getTotalSharesReceived(userId)).thenReturn(0);
        when(postDAO.getTotalViewsReceived(userId)).thenReturn(1);

        when(postDAO.getMostLikedPost(userId)).thenReturn("X");
        when(postDAO.getMostCommentedPost(userId)).thenReturn("Y");

        when(followService.getFollowerDemographics(userId))
                .thenReturn(Map.of("PERSONAL",0,"CREATOR",0,"BUSINESS",0));

        Post post = new Post();
        post.setPostId(1);
        post.setContent("Test");
        post.setViewCount(50);
        post.setUniqueReach(40);
        post.setLikeCount(10);
        post.setCommentCount(5);
        post.setShareCount(2);

        when(postService.getPostAnalyticsBreakdown(userId))
                .thenReturn(List.of(post));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        analyticsService.showAnalytics(userId);

        String output = outputStream.toString();

        assertTrue(output.contains("Post Engagement: 42.50%"));
    }

}
