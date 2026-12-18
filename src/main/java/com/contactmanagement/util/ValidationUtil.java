package com.contactmanagement.util;

import org.mindrot.jbcrypt.BCrypt;
import java.util.regex.Pattern;

/**
 * Utility class providing validation, password hashing, and HTML sanitization routines.
 * Designed to help college students explain input security and defense against XSS and injection.
 */
public class ValidationUtil {

    // Regex pattern for RFC-5322 compliant email addresses
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    // Regex for username: 3 to 20 alphanumeric characters or underscores
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    // Regex for phone number: 10 to 15 digits with optional leading '+' and separators (dashes/spaces)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\s\\-]{10,18}$");

    private ValidationUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Checks if a string is non-null and contains non-whitespace characters.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates if a username meets format requirements (3-20 characters, alphanumeric/underscore).
     */
    public static boolean isValidUsername(String username) {
        if (!isNotEmpty(username)) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    /**
     * Validates if an email address conforms to standard email format.
     */
    public static boolean isValidEmail(String email) {
        if (!isNotEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates if a phone number is valid and contains between 10 and 15 actual digits.
     */
    public static boolean isValidPhone(String phone) {
        if (!isNotEmpty(phone)) {
            return false;
        }
        String trimmed = phone.trim();
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        // Count actual numeric digits
        long digitCount = trimmed.chars().filter(Character::isDigit).count();
        return digitCount >= 10 && digitCount <= 15;
    }

    /**
     * Hashes a plain-text password using the BCrypt key derivation function with cost factor 12.
     *
     * @param plainPassword Plain-text user password
     * @return Secure salted BCrypt hash string
     */
    public static String hashPassword(String plainPassword) {
        if (!isNotEmpty(plainPassword)) {
            throw new IllegalArgumentException("Password cannot be null or empty for hashing.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    /**
     * Verifies if a candidate plain-text password matches a stored BCrypt hash.
     *
     * @param plainPassword  Plain-text password provided during login
     * @param hashedPassword Stored BCrypt password hash
     * @return true if credentials match, false otherwise
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (!isNotEmpty(plainPassword) || !isNotEmpty(hashedPassword)) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Escapes critical HTML characters to defend against Cross-Site Scripting (XSS) attacks
     * when rendering user input in web pages.
     *
     * @param input Raw text from user
     * @return HTML-safe escaped string
     */
    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(input.length() + 16);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '<':
                    escaped.append("&lt;");
                    break;
                case '>':
                    escaped.append("&gt;");
                    break;
                case '&':
                    escaped.append("&amp;");
                    break;
                case '"':
                    escaped.append("&quot;");
                    break;
                case '\'':
                    escaped.append("&#x27;");
                    break;
                case '/':
                    escaped.append("&#x2F;");
                    break;
                default:
                    escaped.append(c);
                    break;
            }
        }
        return escaped.toString();
    }
}
