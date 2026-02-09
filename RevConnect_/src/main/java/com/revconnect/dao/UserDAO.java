package com.revconnect.dao;

import com.revconnect.model.User;
import com.revconnect.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.List;
import java.util.ArrayList;
import com.revconnect.exception.UserAlreadyExistsException;
import java.sql.SQLIntegrityConstraintViolationException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserDAO {

    private static final Logger logger = LogManager.getLogger(UserDAO.class);

    public boolean registerUser(User user) throws UserAlreadyExistsException {

        String sql = "INSERT INTO users (user_id, username, email, password, user_type, security_question, security_answer) " +
                "VALUES (users_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getUserType());
            ps.setString(5, user.getSecurityQuestion());
            ps.setString(6, user.getSecurityAnswer());

            int rowsInserted = ps.executeUpdate();

            if (rowsInserted > 0) {
                logger.info("User registered successfully. Email: {}", user.getEmail());
            }

            return rowsInserted > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            logger.warn("Duplicate user attempt for email: {}", user.getEmail());
            throw new UserAlreadyExistsException("User with this username or email already exists.");
        }
        catch (Exception e) {
            logger.error("Error while registering user with email: {}", user.getEmail(), e);
        }

        return false;
    }

    public User loginUser(String email, String password) {

        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setUserType(rs.getString("user_type"));

                logger.info("User login successful for email: {}", email);
                return user;
            }

        } catch (Exception e) {
            logger.error("Error during login attempt for email: {}", email, e);
        }

        logger.warn("Failed login attempt for email: {}", email);
        return null;
    }

    public boolean verifyPassword(int userId, String currentPassword) {

        String sql = "SELECT 1 FROM users WHERE user_id = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, currentPassword);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            logger.error("Error verifying password for userId: {}", userId, e);
        }

        return false;
    }

    public String getSecurityQuestionByEmail(String email) {

        String sql = "SELECT security_question FROM users WHERE LOWER(email) = LOWER(?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("security_question");
            }

        } catch (Exception e) {
            logger.error("Error fetching security question for email: {}", email, e);
        }

        return null;
    }

    public boolean validateSecurityAnswer(String email, String answer) {

        String sql = """
        SELECT 1 FROM users
        WHERE email = ?
        AND LOWER(security_answer) = LOWER(?)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ps.setString(2, answer.trim());

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            logger.error("Error validating security answer for email: {}", email, e);
        }

        return false;
    }

    public boolean updatePassword(int userId, String newPassword) {

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newPassword);
            ps.setInt(2, userId);

            boolean updated = ps.executeUpdate() > 0;

            if (updated) {
                logger.info("Password updated successfully for userId: {}", userId);
            }

            return updated;

        } catch (Exception e) {
            logger.error("Error updating password for userId: {}", userId, e);
        }

        return false;
    }

    public boolean updatePasswordByEmail(String email, String newPassword) {

        String sql = "UPDATE users SET password = ? WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newPassword);
            ps.setString(2, email.trim());


            boolean updated = ps.executeUpdate() > 0;

            if (updated) {
                logger.info("Password updated successfully for email: {}", email);
            }

            return updated;

        } catch (Exception e) {
            logger.error("Error updating password for email: {}", email, e);
        }

        return false;
    }

    public String getUsernameById(int userId) {

        String sql = "SELECT username FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("username");
            }

        } catch (Exception e) {
            logger.error("Error fetching username for userId: {}", userId, e);
        }

        return "Unknown";
    }

    public boolean userExistsById(int userId) {

        String sql = "SELECT 1 FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            logger.error("Error checking user existence for userId: {}", userId, e);
            throw new RuntimeException("Error checking user existence");
        }
    }

    public int getUserIdByUsername(String username) {

        String sql = "SELECT user_id FROM users WHERE LOWER(username) = LOWER(?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (Exception e) {
            logger.error("Error fetching userId for username: {}", username, e);
        }

        return -1;
    }

    public List<User> searchUsersByUsername(String keyword, int currentUserId) {

        List<User> users = new ArrayList<>();

        String sql = """
            SELECT user_id, username
            FROM users
            WHERE LOWER(username) LIKE ?
            AND user_id != ?
            ORDER BY username
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ps.setInt(2, currentUserId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                users.add(user);
            }

        } catch (Exception e) {
            logger.error("Error searching users with keyword: {}", keyword, e);
        }

        return users;
    }

    public String getUserTypeById(int userId) {

        String sql = "SELECT user_type FROM users WHERE user_id = ?";
        String userType = null;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                userType = rs.getString("user_type");
            }

        } catch (Exception e) {
            logger.error("Error fetching userType for userId: {}", userId, e);
        }

        return userType;
    }

    public boolean isAccountPrivate(int userId) {

        String sql = "SELECT is_private FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("is_private") == 1;
            }

        } catch (Exception e) {
            logger.error("Error checking privacy status for userId: {}", userId, e);
        }

        return false;
    }

    public boolean togglePrivacy(int userId) {

        String sql = """
        UPDATE users
        SET is_private = CASE
            WHEN is_private = 1 THEN 0
            ELSE 1
        END
        WHERE user_id = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            boolean toggled = ps.executeUpdate() > 0;

            if (toggled) {
                logger.info("Privacy toggled successfully for userId: {}", userId);
            }
            return toggled;

        } catch (Exception e) {
            logger.error("Error toggling privacy for userId: {}", userId, e);
        }

        return false;
    }
}
