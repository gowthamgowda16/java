package com.contactmanagement.model;

import java.io.Serializable;

/**
 * Model class representing an authenticated user in the Contact Management System.
 * Contains user credentials, identification, and profile metadata.
 * Passwords are never stored in plain text; only secure hashes are held in passwordHash.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String username;
    private String email;
    private String passwordHash;
    private String fullName;
    private String createdAt;

    /**
     * Default no-argument constructor required for Gson serialization/deserialization.
     */
    public User() {
    }

    /**
     * Parameterized constructor for creating a new user instance.
     *
     * @param userId       Unique identifier for the user (e.g. USR-uuid)
     * @param username     Unique alphanumeric username chosen by the user
     * @param email        Unique verified email address
     * @param passwordHash BCrypt hashed password
     * @param fullName     Full display name of the user
     * @param createdAt    Timestamp when the account was registered
     */
    public User(String userId, String username, String email, String passwordHash, String fullName, String createdAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.createdAt = createdAt;
    }

    // Getters and Setters

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
