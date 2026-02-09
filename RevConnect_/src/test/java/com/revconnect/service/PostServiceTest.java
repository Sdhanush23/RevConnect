package com.revconnect.service;

import com.revconnect.dao.PostDAO;
import com.revconnect.model.Post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostServiceTest {

    @Mock
    private PostDAO mockPostDAO;

    @Mock
    private HashtagService mockHashtagService;

    private PostService postService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        postService = new PostService(mockPostDAO, mockHashtagService);
    }

    // Test 1: createPost success
    @Test
    void testCreatePost_Success() {

        Post post = new Post();
        post.setContent("Hello #Java #JDBC");

        when(mockPostDAO.createPost(post)).thenReturn(1);

        boolean result = postService.createPost(post);

        assertTrue(result);
        verify(mockPostDAO, times(1)).createPost(post);
        verify(mockHashtagService, times(2))
                .addHashtagToPost(eq(1), anyString());
    }

    //Test 2: createPost empty content
    @Test
    void testCreatePost_EmptyContent() {

        Post post = new Post();
        post.setContent("   ");

        assertThrows(IllegalArgumentException.class,
                () -> postService.createPost(post));

        verify(mockPostDAO, never()).createPost(any());
    }

    //Test 3: sharePost - post does not exist
    @Test
    void testSharePost_PostDoesNotExist() {

        when(mockPostDAO.postExists(10)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> postService.sharePost(10, 1));
    }

    //Test 4: sharePost - repost own post
    @Test
    void testSharePost_RepostOwnPost() {

        when(mockPostDAO.postExists(10)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(10)).thenReturn(1);

        assertThrows(IllegalStateException.class,
                () -> postService.sharePost(10, 1));
    }

    // Test 5: pinPost - not owner
    @Test
    void testPinPost_NotOwner() {

        when(mockPostDAO.postExists(5)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(5)).thenReturn(2);

        assertThrows(IllegalStateException.class,
                () -> postService.pinPost(5, 1));
    }

    // Test 6: pinPost success
    @Test
    void testPinPost_Success() {

        when(mockPostDAO.postExists(5)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(5)).thenReturn(1);
        when(mockPostDAO.isPostPinned(5)).thenReturn(false);
        when(mockPostDAO.pinPost(5, 1)).thenReturn(true);

        boolean result = postService.pinPost(5, 1);

        assertTrue(result);

        verify(mockPostDAO).unpinAllPosts(1);
        verify(mockPostDAO).pinPost(5, 1);
    }

    @Test
    void testSharePost_AlreadyReposted() {

        when(mockPostDAO.postExists(10)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(10)).thenReturn(2);
        when(mockPostDAO.hasUserAlreadyReposted(1, 10)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> postService.sharePost(10, 1));
    }

    @Test
    void testPinPost_AlreadyPinned() {

        when(mockPostDAO.postExists(5)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(5)).thenReturn(1);
        when(mockPostDAO.isPostPinned(5)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> postService.pinPost(5, 1));
    }

    @Test
    void testUnpinPost_NotPinned() {

        when(mockPostDAO.postExists(5)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(5)).thenReturn(1);
        when(mockPostDAO.isPostPinned(5)).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> postService.unpinPost(5, 1));
    }

    @Test
    void testUnpinPost_Success() {

        when(mockPostDAO.postExists(5)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(5)).thenReturn(1);
        when(mockPostDAO.isPostPinned(5)).thenReturn(true);
        when(mockPostDAO.unpinPost(5, 1)).thenReturn(true);

        boolean result = postService.unpinPost(5, 1);

        assertTrue(result);
        verify(mockPostDAO).unpinPost(5, 1);
    }

    @Test
    void testCreatePost_DaoFails() {

        Post post = new Post();
        post.setContent("Hello #Java");

        when(mockPostDAO.createPost(post)).thenReturn(-1);

        boolean result = postService.createPost(post);

        assertFalse(result);
        verify(mockHashtagService, never())
                .addHashtagToPost(anyInt(), anyString());
    }

    @Test
    void testSharePost_Success() {

        when(mockPostDAO.postExists(10)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(10)).thenReturn(2);
        when(mockPostDAO.hasUserAlreadyReposted(1, 10)).thenReturn(false);
        when(mockPostDAO.createRepost(1, 10)).thenReturn(true);

        boolean result = postService.sharePost(10, 1);

        assertTrue(result);
        verify(mockPostDAO).createRepost(1, 10);
    }

    @Test
    void testUnpinPost_NotOwner() {

        when(mockPostDAO.postExists(5)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(5)).thenReturn(2);

        assertThrows(IllegalStateException.class,
                () -> postService.unpinPost(5, 1));
    }

    @Test
    void testGetPostsByHashtag_Empty() {

        assertThrows(IllegalArgumentException.class,
                () -> postService.getPostsByHashtag("   "));
    }

    @Test
    void testUpdatePost_EmptyContent() {

        assertThrows(IllegalArgumentException.class,
                () -> postService.updatePost(1, 1, "   "));
    }

    @Test
    void testGetPostsByUser() {

        when(mockPostDAO.getPostsByUser(1)).thenReturn(List.of());

        postService.getPostsByUser(1);

        verify(mockPostDAO).getPostsByUser(1);
    }

    @Test
    void testGetAllPosts() {

        when(mockPostDAO.getAllPostsWithLikes()).thenReturn(List.of());

        postService.getAllPosts();

        verify(mockPostDAO).getAllPostsWithLikes();
    }

    @Test
    void testGetFeedPosts() {

        when(mockPostDAO.getFeedPosts(1)).thenReturn(List.of());

        postService.getFeedPosts(1);

        verify(mockPostDAO).getFeedPosts(1);
    }

    @Test
    void testCreatePromotionalPost() {

        Post post = new Post();
        when(mockPostDAO.createPromotionalPost(post)).thenReturn(true);

        boolean result = postService.createPromotionalPost(post);

        assertTrue(result);
        verify(mockPostDAO).createPromotionalPost(post);
    }

    @Test
    void testIncrementViewCount() {

        postService.incrementViewCount(10);

        verify(mockPostDAO).incrementViewCount(10);
    }

    @Test
    void testGetFeedPostsByUserType() {

        when(mockPostDAO.getFeedPostsByUserType(1, "PERSONAL"))
                .thenReturn(List.of());

        postService.getFeedPostsByUserType(1, "PERSONAL");

        verify(mockPostDAO).getFeedPostsByUserType(1, "PERSONAL");
    }

    @Test
    void testRecordUniqueView() {

        postService.recordUniqueView(5, 2);

        verify(mockPostDAO).addPostView(5, 2);
    }

    @Test
    void testGetUniqueReach() {

        when(mockPostDAO.getUniqueReach(5)).thenReturn(100);

        int result = postService.getUniqueReach(5);

        assertEquals(100, result);
    }

    @Test
    void testGetPostOwnerId() {

        when(mockPostDAO.getPostOwnerId(5)).thenReturn(2);

        int owner = postService.getPostOwnerId(5);

        assertEquals(2, owner);
    }

    @Test
    void testCreatePost_Failure() {

        Post post = new Post();
        post.setContent("Hello world");

        when(mockPostDAO.createPost(post)).thenReturn(-1);

        boolean result = postService.createPost(post);

        assertFalse(result);
        verify(mockHashtagService, never())
                .addHashtagToPost(anyInt(), anyString());
    }

    @Test
    void testCreatePost_DuplicateHashtags() {

        Post post = new Post();
        post.setContent("Hello #Java #Java #JAVA");

        when(mockPostDAO.createPost(post)).thenReturn(1);

        postService.createPost(post);

        // should call only once due to Set uniqueness
        verify(mockHashtagService, times(1))
                .addHashtagToPost(eq(1), eq("java"));
    }

    // sharePost - ownerId == -1
    @Test
    void testSharePost_OwnerIdMinusOne() {

        when(mockPostDAO.postExists(10)).thenReturn(true);
        when(mockPostDAO.getPostOwnerId(10)).thenReturn(-1);

        assertThrows(IllegalArgumentException.class,
                () -> postService.sharePost(10, 1));
    }

    // pinPost - post does not exist
    @Test
    void testPinPost_PostDoesNotExist() {

        when(mockPostDAO.postExists(5)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> postService.pinPost(5, 1));
    }

    // unpinPost - post does not exist
    @Test
    void testUnpinPost_PostDoesNotExist() {

        when(mockPostDAO.postExists(5)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> postService.unpinPost(5, 1));
    }

    // updatePost success
    @Test
    void testUpdatePost_Success() {

        when(mockPostDAO.updatePost(1, 1, "Updated"))
                .thenReturn(true);

        boolean result = postService.updatePost(1, 1, "Updated");

        assertTrue(result);
        verify(mockPostDAO).updatePost(1, 1, "Updated");
    }

    // deletePost
    @Test
    void testDeletePost() {

        when(mockPostDAO.deletePost(1, 1))
                .thenReturn(true);

        boolean result = postService.deletePost(1, 1);

        assertTrue(result);
        verify(mockPostDAO).deletePost(1, 1);
    }

    // getPostsByHashtag success
    @Test
    void testGetPostsByHashtag_Success() {

        when(mockPostDAO.getPostsByHashtag("java"))
                .thenReturn(List.of());

        postService.getPostsByHashtag("Java");

        verify(mockPostDAO).getPostsByHashtag("java");
    }

    // getPostCountByUser
    @Test
    void testGetPostCountByUser() {

        when(mockPostDAO.getPostCountByUser(1)).thenReturn(5);

        int count = postService.getPostCountByUser(1);

        assertEquals(5, count);
    }

    // getTotalCommentsReceived
    @Test
    void testGetTotalCommentsReceived() {

        when(mockPostDAO.getTotalCommentsReceived(1))
                .thenReturn(10);

        int result = postService.getTotalCommentsReceived(1);

        assertEquals(10, result);
    }

    // getPostAnalyticsBreakdown
    @Test
    void testGetPostAnalyticsBreakdown() {

        when(mockPostDAO.getPostAnalyticsBreakdown(1))
                .thenReturn(List.of());

        postService.getPostAnalyticsBreakdown(1);

        verify(mockPostDAO).getPostAnalyticsBreakdown(1);
    }

}
