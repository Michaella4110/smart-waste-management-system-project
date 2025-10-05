package com.smartwaste.management.model;

import com.smartwaste.management.exception.InvalidDataException;

public abstract class User {
    private String username;
    private String password;

    private static final int MAX_USERNAME_LENGTH = 20;

    public User(String username, String password) {
        this.username = validateText(username, "Username", MAX_USERNAME_LENGTH);
        if (password == null || password.trim().isEmpty())
            throw new InvalidDataException("Password cannot be empty.");
        this.password = password;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = validateText(username, "Username", MAX_USERNAME_LENGTH); }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty())
            throw new InvalidDataException("Password cannot be empty.");
        this.password = password;
    }

    protected String validateText(String text, String fieldName, int maxLength) {
        if (text == null) throw new InvalidDataException(fieldName + " cannot be null.");
        text = text.trim();
        if (text.isEmpty()) throw new InvalidDataException(fieldName + " cannot be empty.");
        if (text.length() > maxLength) throw new InvalidDataException(fieldName + " too long, max " + maxLength + " chars.");
        if (!text.matches("[\\p{Print}]+")) throw new InvalidDataException(fieldName + " contains invalid characters.");
        return text;
    }
}
