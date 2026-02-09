package com.revconnect.service;

import com.revconnect.dao.HashtagDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class HashtagServiceTest {

    @Mock
    private HashtagDAO mockDAO;

    private HashtagService service;

    @BeforeEach
    void setUp() {
        service = new HashtagService(mockDAO);
    }

    // ✅ Test 1 — Should link hashtag when valid ID returned
    @Test
    void addHashtagToPost_shouldLinkWhenIdValid() {

        when(mockDAO.getOrCreateHashtag("java")).thenReturn(5);

        service.addHashtagToPost(10, "java");

        verify(mockDAO, times(1))
                .linkPostHashtag(10, 5);
    }

    // ✅ Test 2 — Should NOT link when ID is -1
    @Test
    void addHashtagToPost_shouldNotLinkWhenIdInvalid() {

        when(mockDAO.getOrCreateHashtag("java")).thenReturn(-1);

        service.addHashtagToPost(10, "java");

        verify(mockDAO, never())
                .linkPostHashtag(anyInt(), anyInt());
    }

    // ✅ Test 3 — Trending hashtags passthrough
    @Test
    void getTrendingHashtags_shouldReturnDAOResult() {

        List<String> mockTags = List.of("java", "spring", "react");

        when(mockDAO.getTrendingHashtags()).thenReturn(mockTags);

        List<String> result = service.getTrendingHashtags();

        assertEquals(3, result.size());
        assertEquals("java", result.get(0));
    }
}
