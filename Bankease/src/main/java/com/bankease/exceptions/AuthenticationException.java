package com.bankease.exceptions;

/**
 * Custom exception thrown when user authentication fails,
 * such as invalid username/password combinations.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class AuthenticationException extends Exception {
    
    private static final long serialVersionUID = 1L;
    private final String username;
    private final AuthenticationErrorType errorType;
    
    /**
     * Enumeration of authentication error types.
     */
    public enum AuthenticationErrorType {
        INVALID_USERNAME,
        INVALID_PASSWORD,
        ACCOUNT_LOCKED,
        ACCOUNT_FROZEN,
        SESSION_EXPIRED,
        INSUFFICIENT_PRIVILEGES,
        SYSTEM_ERROR
    }
    
    /**
     * Constructs an AuthenticationException with a default message.
     */
    public AuthenticationException() {
        super("Authentication failed.");
        this.username = null;
        this.errorType = AuthenticationErrorType.INVALID_PASSWORD;
    }
    
    /**
     * Constructs an AuthenticationException with a custom message.
     * 
     * @param message the detail message
     */
    public AuthenticationException(String message) {
        super(message);
        this.username = null;
        this.errorType = AuthenticationErrorType.INVALID_PASSWORD;
    }
    
    /**
     * Constructs an AuthenticationException with username and error type.
     * 
     * @param message the detail message
     * @param username the username that failed authentication
     * @param errorType the type of authentication error
     */
    public AuthenticationException(String message, String username, AuthenticationErrorType errorType) {
        super(message);
        this.username = username;
        this.errorType = errorType;
    }
    
    /**
     * Constructs an AuthenticationException with cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
        this.username = null;
        this.errorType = AuthenticationErrorType.INVALID_PASSWORD;
    }
    
    /**
     * Gets the username that failed authentication.
     * 
     * @return the username, or null if not provided
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Gets the type of authentication error that occurred.
     * 
     * @return the authentication error type
     */
    public AuthenticationErrorType getErrorType() {
        return errorType;
    }
    
    /**
     * Gets a formatted message with authentication details.
     * 
     * @return formatted error message
     */
    public String getDetailedMessage() {
        if (username != null) {
            return String.format("Authentication failed for user '%s': %s", username, errorType);
        }
        return getMessage();
    }
    
    /**
     * Checks if the account is locked or frozen.
     * 
     * @return true if account is locked or frozen
     */
    public boolean isAccountBlocked() {
        return errorType == AuthenticationErrorType.ACCOUNT_LOCKED || 
               errorType == AuthenticationErrorType.ACCOUNT_FROZEN;
    }
}
