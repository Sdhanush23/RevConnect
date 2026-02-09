package com.revconnect.model;

public class ConnectionRequest {

    private int connectionId;
    private int senderId;
    private String username;

    public ConnectionRequest(int connectionId, int senderId, String username) {
        this.connectionId = connectionId;
        this.senderId = senderId;
        this.username = username;
    }

    public int getConnectionId() {
        return connectionId;
    }

    public int getSenderId() {
        return senderId;
    }

    public String getUsername() {
        return username;
    }
}
