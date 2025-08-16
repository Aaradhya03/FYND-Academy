package com.bankease.exceptions;

/**
 * Custom exception thrown when a user attempts to withdraw or transfer
 * more money than available in their account.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class InsufficientFundsException extends Exception {
    
    private static final long serialVersionUID = 1L;
    private final double requestedAmount;
    private final double availableBalance;
    
    /**
     * Constructs an InsufficientFundsException with a default message.
     */
    public InsufficientFundsException() {
        super("Insufficient funds for this transaction.");
        this.requestedAmount = 0.0;
        this.availableBalance = 0.0;
    }
    
    /**
     * Constructs an InsufficientFundsException with a custom message.
     * 
     * @param message the detail message
     */
    public InsufficientFundsException(String message) {
        super(message);
        this.requestedAmount = 0.0;
        this.availableBalance = 0.0;
    }
    
    /**
     * Constructs an InsufficientFundsException with detailed information.
     * 
     * @param message the detail message
     * @param requestedAmount the amount that was requested
     * @param availableBalance the current available balance
     */
    public InsufficientFundsException(String message, double requestedAmount, double availableBalance) {
        super(message);
        this.requestedAmount = requestedAmount;
        this.availableBalance = availableBalance;
    }
    
    /**
     * Constructs an InsufficientFundsException with cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public InsufficientFundsException(String message, Throwable cause) {
        super(message, cause);
        this.requestedAmount = 0.0;
        this.availableBalance = 0.0;
    }
    
    /**
     * Gets the amount that was requested for the transaction.
     * 
     * @return the requested amount
     */
    public double getRequestedAmount() {
        return requestedAmount;
    }
    
    /**
     * Gets the available balance at the time of the exception.
     * 
     * @return the available balance
     */
    public double getAvailableBalance() {
        return availableBalance;
    }
    
    /**
     * Gets a formatted message with transaction details.
     * 
     * @return formatted error message
     */
    public String getDetailedMessage() {
        return String.format("Insufficient funds. Requested: $%.2f, Available: $%.2f", 
                           requestedAmount, availableBalance);
    }
}
