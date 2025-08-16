package com.bankease.exceptions;

/**
 * Custom exception thrown when an invalid account number is provided
 * or when an account doesn't exist in the system.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class InvalidAccountException extends Exception {
    
    private static final long serialVersionUID = 1L;
    private final String accountNumber;
    
    /**
     * Constructs an InvalidAccountException with a default message.
     */
    public InvalidAccountException() {
        super("Invalid account number provided.");
        this.accountNumber = null;
    }
    
    /**
     * Constructs an InvalidAccountException with a custom message.
     * 
     * @param message the detail message
     */
    public InvalidAccountException(String message) {
        super(message);
        this.accountNumber = null;
    }
    
    /**
     * Constructs an InvalidAccountException with account number details.
     * 
     * @param message the detail message
     * @param accountNumber the invalid account number
     */
    public InvalidAccountException(String message, String accountNumber) {
        super(message);
        this.accountNumber = accountNumber;
    }
    
    /**
     * Constructs an InvalidAccountException with cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public InvalidAccountException(String message, Throwable cause) {
        super(message, cause);
        this.accountNumber = null;
    }
    
    /**
     * Gets the invalid account number that caused this exception.
     * 
     * @return the invalid account number, or null if not provided
     */
    public String getAccountNumber() {
        return accountNumber;
    }
    
    /**
     * Gets a formatted message with account details.
     * 
     * @return formatted error message
     */
    public String getDetailedMessage() {
        if (accountNumber != null) {
            return String.format("Invalid account number: %s", accountNumber);
        }
        return getMessage();
    }
}
