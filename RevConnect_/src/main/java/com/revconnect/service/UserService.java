package com.revconnect.service;

import com.revconnect.dao.UserDAO;
import com.revconnect.exception.UserAlreadyExistsException;
import com.revconnect.model.User;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);

    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public boolean registerUser(User user) throws UserAlreadyExistsException {

        logger.info("Attempting to register user with email: {}", user.getEmail());

        // Username validation
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            logger.warn("Registration failed: Username is empty");
            throw new IllegalArgumentException("Username cannot be empty ❌");
        }

        // Email validation
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            logger.warn("Registration failed: Email is empty");
            throw new IllegalArgumentException("Email cannot be empty ❌");
        }

        // Email format validation (basic regex)
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        if (!user.getEmail().matches(emailRegex)) {
            logger.warn("Registration failed: Invalid email format {}", user.getEmail());
            throw new IllegalArgumentException("Invalid email format ❌");
        }

        // Password validation
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            logger.warn("Registration failed: Weak password for email {}", user.getEmail());
            throw new IllegalArgumentException("Password must be at least 6 characters ❌");
        }

        // Security Question validation
        if (user.getSecurityQuestion() == null || user.getSecurityQuestion().trim().isEmpty()) {
            logger.warn("Registration failed: Security question empty for email {}", user.getEmail());
            throw new IllegalArgumentException("Security question cannot be empty ❌");
        }

        // Security Answer validation
        if (user.getSecurityAnswer() == null || user.getSecurityAnswer().trim().isEmpty()) {
            logger.warn("Registration failed: Security answer empty for email {}", user.getEmail());
            throw new IllegalArgumentException("Security answer cannot be empty ❌");
        }

        boolean result = userDAO.registerUser(user);

        if (result) {
            logger.info("User registration successful for email: {}", user.getEmail());
        }

        return result;
    }


    public User loginUser(String email, String password) {

        logger.info("Login attempt for email: {}", email);

        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        User user = userDAO.loginUser(email, password);

        if (user != null) {
            logger.info("Login successful for email: {}", email);
        } else {
            logger.warn("Login failed for email: {}", email);
        }

        return user;
    }

    public boolean changePassword(int userId, String currentPassword, String newPassword) {

        logger.info("Password change attempt for userId: {}", userId);

        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters");
        }

        if (!userDAO.verifyPassword(userId, currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        boolean updated = userDAO.updatePassword(userId, newPassword);

        if (updated) {
            logger.info("Password changed successfully for userId: {}", userId);
        }

        return updated;
    }

    public String getSecurityQuestion(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        email = email.trim().toLowerCase();   // ✅ normalize

        logger.debug("Fetching security question for email: {}", email);

        return userDAO.getSecurityQuestionByEmail(email);
    }


    public boolean validateSecurityAnswer(String email, String answer) {

        logger.debug("Validating security answer for email: {}", email);

        if (answer == null || answer.isEmpty()) {
            throw new IllegalArgumentException("Security answer cannot be empty");
        }

        return userDAO.validateSecurityAnswer(email, answer);
    }

    public boolean resetPassword(String email, String newPassword) {

        logger.info("Password reset attempt for email: {}", email);

        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters");
        }

        boolean updated = userDAO.updatePasswordByEmail(email, newPassword);

        if (updated) {
            logger.info("Password reset successful for email: {}", email);
        }

        return updated;
    }

    public String getUsernameById(int userId) {
        logger.debug("Fetching username for userId: {}", userId);
        return userDAO.getUsernameById(userId);
    }

    public int getUserIdByUsername(String username) {
        logger.debug("Fetching userId for username: {}", username);
        return userDAO.getUserIdByUsername(username);
    }

    public List<User> searchUsers(String keyword, int currentUserId) {

        logger.debug("Searching users with keyword: {}", keyword);

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty");
        }

        return userDAO.searchUsersByUsername(keyword, currentUserId);
    }

    public boolean isAccountPrivate(int userId) {
        logger.debug("Checking privacy status for userId: {}", userId);
        return userDAO.isAccountPrivate(userId);
    }

    public boolean togglePrivacy(int userId) {

        logger.info("Toggling privacy for userId: {}", userId);

        boolean toggled = userDAO.togglePrivacy(userId);

        if (toggled) {
            logger.info("Privacy toggled successfully for userId: {}", userId);
        }

        return toggled;
    }

    public String getUserTypeById(int userId) {
        logger.debug("Fetching userType for userId: {}", userId);
        return userDAO.getUserTypeById(userId);
    }
}
