package com.smartwaste.management.model;

public class MaintenanceRequest {
    private String username;
    private String message;

    public MaintenanceRequest(String username, String message) {
        this.username = username;
        this.message = message;
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "MaintenanceRequest{user='" + username + "', message='" + message + "'}";
    }
}
