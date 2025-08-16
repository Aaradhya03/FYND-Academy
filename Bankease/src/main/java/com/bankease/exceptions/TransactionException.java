package com.bankease.exceptions;

import java.time.LocalDateTime;

/**
 * Custom exception thrown when a transaction fails to process,
 * such as database errors, network issues, or invalid transaction data.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class TransactionException extends Exception {
    
    private static final long serialVersionUID = 1L;
    private final String transactionId;
    private final TransactionErrorType errorType;
    private final LocalDateTime timestamp;
    
    /**
     * Enumeration of transaction error types.
     */
    public enum TransactionErrorType {
        DATABASE_ERROR,
        NETWORK_ERROR,
        INVALID_AMOUNT,
        ACCOUNT_NOT_FOUND,
        TRANSACTION_TIMEOUT,
        SYSTEM_ERROR,
        VALIDATION_ERROR
    }
    
    /**
     * Constructs a TransactionException with a default message.
     */
    public TransactionException() {
        super("Transaction processing failed.");
        this.transactionId = null;
        this.errorType = TransactionErrorType.SYSTEM_ERROR;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructs a TransactionException with a custom message.
     * 
     * @param message the detail message
     */
    public TransactionException(String message) {
        super(message);
        this.transactionId = null;
        this.errorType = TransactionErrorType.SYSTEM_ERROR;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructs a TransactionException with transaction details.
     * 
     * @param message the detail message
     * @param transactionId the transaction ID that failed
     * @param errorType the type of transaction error
     */
    public TransactionException(String message, String transactionId, TransactionErrorType errorType) {
        super(message);
        this.transactionId = transactionId;
        this.errorType = errorType;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructs a TransactionException with cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public TransactionException(String message, Throwable cause) {
        super(message, cause);
        this.transactionId = null;
        this.errorType = TransactionErrorType.SYSTEM_ERROR;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Gets the transaction ID that failed.
     * 
     * @return the transaction ID, or null if not provided
     */
    public String getTransactionId() {
        return transactionId;
    }
    
    /**
     * Gets the type of transaction error that occurred.
     * 
     * @return the transaction error type
     */
    public TransactionErrorType getErrorType() {
        return errorType;
    }
    
    /**
     * Gets the timestamp when the exception occurred.
     * 
     * @return the exception timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Gets a formatted message with transaction details.
     * 
     * @return formatted error message
     */
    public String getDetailedMessage() {
        if (transactionId != null) {
            return String.format("Transaction %s failed at %s: %s", 
                               transactionId, timestamp, errorType);
        }
        return String.format("Transaction failed at %s: %s", timestamp, errorType);
    }
    
    /**
     * Checks if the error is recoverable.
     * 
     * @return true if the error is recoverable
     */
    public boolean isRecoverable() {
        return errorType == TransactionErrorType.NETWORK_ERROR || 
               errorType == TransactionErrorType.TRANSACTION_TIMEOUT;
    }
    
    /**
     * Checks if the error is related to validation.
     * 
     * @return true if the error is validation-related
     */
    public boolean isValidationError() {
        return errorType == TransactionErrorType.INVALID_AMOUNT || 
               errorType == TransactionErrorType.VALIDATION_ERROR;
    }
}
