package com.bankease.utils;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * PasswordUtil utility class for password hashing and validation.
 * Uses BCrypt for secure password hashing.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class PasswordUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordUtil.class);
    
    // Password validation patterns - Simplified for demo/learning purposes
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^.{4,}$"  // Just require minimum 4 characters
    );
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    // BCrypt configuration
    private static final int BCRYPT_ROUNDS = 12;
    
    // Secure random for salt generation
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    
    /**
     * Private constructor to prevent instantiation.
     */
    private PasswordUtil() {
        // Utility class, no instantiation needed
    }
    
    /**
     * Hashes a password using BCrypt.
     * 
     * @param plainPassword the plain text password to hash
     * @return the hashed password
     * @throws IllegalArgumentException if password is null or empty
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        try {
            String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
            logger.debug("Password hashed successfully");
            return hashedPassword;
        } catch (Exception e) {
            logger.error("Error hashing password: {}", e.getMessage());
            throw new RuntimeException("Password hashing failed", e);
        }
    }
    
    /**
     * Verifies a password against a hash.
     * 
     * @param plainPassword the plain text password to verify
     * @param hashedPassword the hashed password to check against
     * @return true if the password matches the hash
     * @throws IllegalArgumentException if either parameter is null or empty
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Plain password cannot be null or empty");
        }
        
        if (hashedPassword == null || hashedPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Hashed password cannot be null or empty");
        }
        
        try {
            boolean isValid = BCrypt.checkpw(plainPassword, hashedPassword);
            logger.debug("Password verification result: {}", isValid);
            return isValid;
        } catch (Exception e) {
            logger.error("Error verifying password: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Validates password strength according to security requirements.
     * Simplified for demo/learning purposes.
     * 
     * @param password the password to validate
     * @return true if the password meets security requirements
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        
        // Check minimum length (simplified to 4 characters)
        if (password.length() < 4) {
            logger.debug("Password too short: {}", password.length());
            return false;
        }
        
        // Check maximum length
        if (password.length() > 50) {
            logger.debug("Password too long: {}", password.length());
            return false;
        }
        
        // Check pattern requirements (simplified)
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            logger.debug("Password does not meet basic requirements");
            return false;
        }
        
        logger.debug("Password validation successful");
        return true;
    }
    
    /**
     * Validates email format.
     * 
     * @param email the email to validate
     * @return true if the email format is valid
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        boolean isValid = EMAIL_PATTERN.matcher(email).matches();
        logger.debug("Email validation result: {}", isValid);
        return isValid;
    }
    
    /**
     * Generates a secure random password.
     * 
     * @param length the length of the password to generate
     * @return the generated password
     * @throws IllegalArgumentException if length is less than 8
     */
    public static String generateSecurePassword(int length) {
        if (length < 8) {
            throw new IllegalArgumentException("Password length must be at least 8 characters");
        }
        
        // Character sets for password generation
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String digits = "0123456789";
        String special = "@#$%^&+=!";
        String allChars = lowercase + uppercase + digits + special;
        
        StringBuilder password = new StringBuilder();
        
        // Ensure at least one character from each set
        password.append(lowercase.charAt(SECURE_RANDOM.nextInt(lowercase.length())));
        password.append(uppercase.charAt(SECURE_RANDOM.nextInt(uppercase.length())));
        password.append(digits.charAt(SECURE_RANDOM.nextInt(digits.length())));
        password.append(special.charAt(SECURE_RANDOM.nextInt(special.length())));
        
        // Fill the rest with random characters
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt(SECURE_RANDOM.nextInt(allChars.length())));
        }
        
        // Shuffle the password
        String shuffledPassword = shuffleString(password.toString());
        
        logger.debug("Secure password generated with length: {}", length);
        return shuffledPassword;
    }
    
    /**
     * Generates a secure random password with default length (12 characters).
     * 
     * @return the generated password
     */
    public static String generateSecurePassword() {
        return generateSecurePassword(12);
    }
    
    /**
     * Shuffles a string using Fisher-Yates algorithm.
     * 
     * @param input the string to shuffle
     * @return the shuffled string
     */
    private static String shuffleString(String input) {
        char[] characters = input.toCharArray();
        for (int i = characters.length - 1; i > 0; i--) {
            int j = SECURE_RANDOM.nextInt(i + 1);
            char temp = characters[i];
            characters[i] = characters[j];
            characters[j] = temp;
        }
        return new String(characters);
    }
    
    /**
     * Gets password strength score (0-4).
     * 
     * @param password the password to evaluate
     * @return the strength score (0=very weak, 4=very strong)
     */
    public static int getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        
        int score = 0;
        
        // Length check
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        
        // Character variety checks
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[@#$%^&+=!].*")) score++;
        
        // Cap the score at 4
        return Math.min(score, 4);
    }
    
    /**
     * Gets a human-readable password strength description.
     * 
     * @param password the password to evaluate
     * @return the strength description
     */
    public static String getPasswordStrengthDescription(String password) {
        int strength = getPasswordStrength(password);
        
        switch (strength) {
            case 0:
            case 1:
                return "Very Weak";
            case 2:
                return "Weak";
            case 3:
                return "Moderate";
            case 4:
                return "Strong";
            default:
                return "Unknown";
        }
    }
    
    /**
     * Checks if a password is commonly used (basic check).
     * 
     * @param password the password to check
     * @return true if the password is commonly used
     */
    public static boolean isCommonPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        
        // List of common passwords (in practice, this would be a much larger list)
        String[] commonPasswords = {
            "password", "123456", "123456789", "qwerty", "abc123", "password123",
            "admin", "letmein", "welcome", "monkey", "dragon", "master", "hello",
            "freedom", "whatever", "qazwsx", "trustno1", "jordan", "harley",
            "ranger", "iwantu", "jennifer", "hunter", "buster", "soccer",
            "baseball", "tiger", "charlie", "andrew", "michelle", "love",
            "sunshine", "jessica", "asshole", "696969", "amanda", "apple",
            "fuckme", "test", "jordan", "harley", "hunter", "2000", "2001"
        };
        
        String lowerPassword = password.toLowerCase();
        for (String common : commonPasswords) {
            if (lowerPassword.equals(common)) {
                logger.debug("Common password detected: {}", common);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Provides password requirements as a string.
     * Simplified for demo/learning purposes.
     * 
     * @return the password requirements
     */
    public static String getPasswordRequirements() {
        return "Password must be at least 4 characters long (for demo purposes)";
    }
    
    /**
     * Validates username format.
     * 
     * @param username the username to validate
     * @return true if the username format is valid
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        // Username requirements: 3-20 characters, alphanumeric and underscore only
        return username.matches("^[a-zA-Z0-9_]{3,20}$");
    }
    
    /**
     * Sanitizes input to prevent SQL injection (basic).
     * 
     * @param input the input to sanitize
     * @return the sanitized input
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        
        // Remove or escape potentially dangerous characters
        return input.replaceAll("['\"\\-;]", "");
    }
}
