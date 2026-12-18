package com.contactmanagement.service;

import com.contactmanagement.model.User;
import com.contactmanagement.util.JsonStorageUtil;
import com.contactmanagement.util.ValidationUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Service implementation handling user registration, authentication, and credential validation.
 * Interacts with JsonStorageUtil to maintain persistent user accounts.
 */
public class UserService implements AuthServiceInterface {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public synchronized User register(String username, String email, String password, String fullName) throws Exception {
        // Input sanitization and trimming
        String cleanUsername = username != null ? username.trim() : "";
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        String cleanFullName = fullName != null ? fullName.trim() : "";

        // Server-side validation
        if (!ValidationUtil.isValidUsername(cleanUsername)) {
            throw new IllegalArgumentException("Username must be 3-20 characters long and contain only letters, numbers, or underscores.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }
        if (!ValidationUtil.isNotEmpty(password) || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!ValidationUtil.isNotEmpty(cleanFullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }

        // Check for duplicates
        List<User> users = JsonStorageUtil.loadUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(cleanUsername)) {
                throw new IllegalStateException("Username '" + cleanUsername + "' is already registered. Please choose another.");
            }
            if (u.getEmail().equalsIgnoreCase(cleanEmail)) {
                throw new IllegalStateException("An account with email '" + cleanEmail + "' already exists.");
            }
        }

        // Hash password securely with BCrypt
        String hashedPassword = ValidationUtil.hashPassword(password);

        // Generate unique user identifier
        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String createdAt = LocalDateTime.now().format(DATE_FORMATTER);

        User newUser = new User(userId, cleanUsername, cleanEmail, hashedPassword, cleanFullName, createdAt);
        users.add(newUser);

        // Persist to users.json
        JsonStorageUtil.saveUsers(users);

        return newUser;
    }

    @Override
    public User login(String usernameOrEmail, String password) throws Exception {
        if (!ValidationUtil.isNotEmpty(usernameOrEmail) || !ValidationUtil.isNotEmpty(password)) {
            throw new IllegalArgumentException("Username/Email and password cannot be empty.");
        }

        String input = usernameOrEmail.trim();
        List<User> users = JsonStorageUtil.loadUsers();

        User matchedUser = null;
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(input) || u.getEmail().equalsIgnoreCase(input)) {
                matchedUser = u;
                break;
            }
        }

        if (matchedUser == null) {
            throw new IllegalArgumentException("Invalid username/email or password.");
        }

        // Verify BCrypt hash
        boolean passwordMatches = ValidationUtil.checkPassword(password, matchedUser.getPasswordHash());
        if (!passwordMatches) {
            throw new IllegalArgumentException("Invalid username/email or password.");
        }

        return matchedUser;
    }

    @Override
    public User getUserById(String userId) {
        if (!ValidationUtil.isNotEmpty(userId)) {
            return null;
        }
        List<User> users = JsonStorageUtil.loadUsers();
        for (User u : users) {
            if (userId.equals(u.getUserId())) {
                return u;
            }
        }
        return null;
    }

    @Override
    public boolean isUsernameTaken(String username) {
        if (!ValidationUtil.isNotEmpty(username)) {
            return false;
        }
        String clean = username.trim();
        List<User> users = JsonStorageUtil.loadUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(clean)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isEmailTaken(String email) {
        if (!ValidationUtil.isNotEmpty(email)) {
            return false;
        }
        String clean = email.trim().toLowerCase();
        List<User> users = JsonStorageUtil.loadUsers();
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(clean)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<User> getAllUsers() {
        return JsonStorageUtil.loadUsers();
    }
}
