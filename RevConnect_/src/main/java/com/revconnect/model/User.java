package com.revconnect.model;

import java.sql.Timestamp;

public class User {

    private int userId;
    private String username;
    private String email;
    private String password;
    private String userType;
    private boolean isPrivate;
    private Timestamp createdAt;
    private String securityQuestion;
    private String securityAnswer;

    // Default Constructor
    public User() {
    }

    // Constructor for Registration
    public User(String username, String email, String password, String userType,String securityQuestion,String securityAnswer) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.userType = userType;
        this.securityQuestion=securityQuestion;
        this.securityAnswer=securityAnswer;
    }

    // Getters and Setters

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public String getSecurityAnswer() {
        return securityAnswer;
    }

    public void setSecurityAnswer(String securityAnswer) {
        this.securityAnswer = securityAnswer;
    }
}
