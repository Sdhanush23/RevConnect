package com.revconnect.dao;

import com.revconnect.model.Profile;
import com.revconnect.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProfileDAO {

    public boolean createProfile(Profile profile) {

        String sql = """
            INSERT INTO profiles 
            (profile_id, user_id, full_name, bio, profile_picture_path, location, website)
            VALUES (profiles_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, profile.getUserId());
            ps.setString(2, profile.getFullName());
            ps.setString(3, profile.getBio());
            ps.setString(4, profile.getProfilePicturePath());
            ps.setString(5, profile.getLocation());
            ps.setString(6, profile.getWebsite());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public Profile getProfileByUserId(int userId) {

        String sql = """
        SELECT profile_id,
               user_id,
               full_name,
               bio,
               profile_picture_path,
               location,
               website,
               category,
               detailed_bio,
               business_address,
               contact_info,
               business_hours
        FROM profiles
        WHERE user_id = ?
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Profile profile = new Profile();

                profile.setProfileId(rs.getInt("profile_id"));
                profile.setUserId(rs.getInt("user_id"));
                profile.setFullName(rs.getString("full_name"));
                profile.setBio(rs.getString("bio"));
                profile.setProfilePicturePath(rs.getString("profile_picture_path"));
                profile.setLocation(rs.getString("location"));
                profile.setWebsite(rs.getString("website"));

                // 🔥 Enhanced fields
                profile.setCategory(rs.getString("category"));
                profile.setDetailedBio(rs.getString("detailed_bio"));
                profile.setBusinessAddress(rs.getString("business_address"));
                profile.setContactInfo(rs.getString("contact_info"));
                profile.setBusinessHours(rs.getString("business_hours"));

                return profile;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    public boolean updateProfile(Profile profile) {

        String sql = """
            UPDATE profiles
            SET full_name = ?, bio = ?, profile_picture_path = ?, location = ?, website = ?
            WHERE user_id = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, profile.getFullName());
            ps.setString(2, profile.getBio());
            ps.setString(3, profile.getProfilePicturePath());
            ps.setString(4, profile.getLocation());
            ps.setString(5, profile.getWebsite());
            ps.setInt(6, profile.getUserId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean profileExists(int userId) {

        String sql = "SELECT 1 FROM profiles WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateEnhancedProfile(Profile profile) {

        String checkSql = "SELECT 1 FROM profiles WHERE user_id = ?";
        String insertSql = """
        INSERT INTO profiles
        (profile_id, user_id, full_name, bio, location, website,
         category, detailed_bio, business_address,
         contact_info, business_hours)
        VALUES (profiles_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

        String updateSql = """
        UPDATE profiles
        SET full_name = ?,
            bio = ?,
            location = ?,
            website = ?,
            category = ?,
            detailed_bio = ?,
            business_address = ?,
            contact_info = ?,
            business_hours = ?
        WHERE user_id = ?
    """;

        try (Connection con = DBConnection.getConnection()) {

            // 🔎 Check if exists
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, profile.getUserId());
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                // 🔁 UPDATE
                PreparedStatement ps = con.prepareStatement(updateSql);

                ps.setString(1, profile.getFullName());
                ps.setString(2, profile.getBio());
                ps.setString(3, profile.getLocation());
                ps.setString(4, profile.getWebsite());
                ps.setString(5, profile.getCategory());
                ps.setString(6, profile.getDetailedBio());
                ps.setString(7, profile.getBusinessAddress());
                ps.setString(8, profile.getContactInfo());
                ps.setString(9, profile.getBusinessHours());
                ps.setInt(10, profile.getUserId());

                return ps.executeUpdate() > 0;

            } else {
                // ➕ INSERT
                PreparedStatement ps = con.prepareStatement(insertSql);

                ps.setInt(1, profile.getUserId());
                ps.setString(2, profile.getFullName());
                ps.setString(3, profile.getBio());
                ps.setString(4, profile.getLocation());
                ps.setString(5, profile.getWebsite());
                ps.setString(6, profile.getCategory());
                ps.setString(7, profile.getDetailedBio());
                ps.setString(8, profile.getBusinessAddress());
                ps.setString(9, profile.getContactInfo());
                ps.setString(10, profile.getBusinessHours());

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

}
