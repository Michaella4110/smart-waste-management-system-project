package com.smartwaste.management.model;

public class Feedback {
    private String username;
    private String message;

    public Feedback(String username, String message) {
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
        return "Feedback{user='" + username + "', message='" + message + "'}";
    }
}
