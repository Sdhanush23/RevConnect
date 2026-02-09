package com.revconnect.dao;

import com.revconnect.util.DBConnection;

import java.sql.*;
import java.util.*;

public class HashtagDAO {

    public int getOrCreateHashtag(String tagName) {

        String selectSql = "SELECT hashtag_id FROM hashtags WHERE name = ?";
        String insertSql = "INSERT INTO hashtags (hashtag_id, name) VALUES (hashtags_seq.NEXTVAL, ?)";

        try (Connection con = DBConnection.getConnection()) {

            // 1️⃣ Check if exists
            try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                ps.setString(1, tagName);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    return rs.getInt("hashtag_id");
                }
            }

            // 2️⃣ Insert if not exists
            try (PreparedStatement ps = con.prepareStatement(insertSql, new String[]{"hashtag_id"})) {
                ps.setString(1, tagName);
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    public void linkPostHashtag(int postId, int hashtagId) {

        String sql = "INSERT INTO post_hashtags (post_id, hashtag_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, hashtagId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<String> getTrendingHashtags() {

        List<String> trending = new ArrayList<>();

        String sql = """
        SELECT h.name, COUNT(ph.post_id) AS usage_count
        FROM hashtags h
        JOIN post_hashtags ph ON h.hashtag_id = ph.hashtag_id
        GROUP BY h.name
        ORDER BY usage_count DESC, h.name ASC
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String tagName = rs.getString("name");
                int count = rs.getInt("usage_count");

                trending.add("#" + tagName + " (" + count + " posts)");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return trending;
    }


}
