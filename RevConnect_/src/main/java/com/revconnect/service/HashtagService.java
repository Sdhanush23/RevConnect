package com.revconnect.service;

import com.revconnect.dao.HashtagDAO;

import java.util.*;

public class HashtagService {

    private HashtagDAO hashtagDAO = new HashtagDAO();

    public HashtagService() {}

    public HashtagService(HashtagDAO hashtagDAO) {
        this.hashtagDAO = hashtagDAO;
    }


    public void addHashtagToPost(int postId, String tagName) {

        int hashtagId = hashtagDAO.getOrCreateHashtag(tagName);

        if (hashtagId != -1) {
            hashtagDAO.linkPostHashtag(postId, hashtagId);
        }
    }

    public List<String> getTrendingHashtags() {
        return hashtagDAO.getTrendingHashtags();
    }

}
