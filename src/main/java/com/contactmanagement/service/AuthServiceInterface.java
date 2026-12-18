package com.contactmanagement.service;

import com.contactmanagement.model.User;
import java.util.List;

/**
 * Service interface defining user authentication, registration, and profile operations.
 */
public interface AuthServiceInterface {

    /**
     * Registers a new user account with validated input and hashed credentials.
     *
     * @param username User's chosen username
     * @param email    User's unique email address
     * @param password Plain-text password to be securely hashed
     * @param fullName Full name of the user
     * @return Created User entity
     * @throws Exception If input is invalid or account already exists
     */
    User register(String username, String email, String password, String fullName) throws Exception;

    /**
     * Authenticates a user by either username or email and verifies password hash.
     *
     * @param usernameOrEmail Username or email address
     * @param password        Plain-text candidate password
     * @return Authenticated User object
     * @throws Exception If authentication fails
     */
    User login(String usernameOrEmail, String password) throws Exception;

    /**
     * Finds a user by their unique user ID.
     *
     * @param userId Unique identifier
     * @return User object or null if not found
     */
    User getUserById(String userId);

    /**
     * Checks if a username is already taken.
     *
     * @param username The username to test
     * @return true if taken, false otherwise
     */
    boolean isUsernameTaken(String username);

    /**
     * Checks if an email is already registered.
     *
     * @param email The email to test
     * @return true if taken, false otherwise
     */
    boolean isEmailTaken(String email);

    /**
     * Retrieves all registered users.
     *
     * @return List of all users
     */
    List<User> getAllUsers();
}
