package com.bankease.models;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Transaction class representing a banking transaction.
 * Implements encapsulation and provides transaction details.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class Transaction {
    
    // Encapsulated fields with private access
    private String transactionId;
    private String accountNumber;
    private TransactionType transactionType;
    private double amount;
    private String description;
    private LocalDateTime timestamp;
    private TransactionStatus status;
    private String referenceNumber;
    private String currency;
    private double balanceAfterTransaction;
    
    /**
     * Enumeration of transaction types.
     */
    public enum TransactionType {
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER_IN,
        TRANSFER_OUT,
        INTEREST,
        FEE,
        REFUND,
        PAYMENT
    }
    
    /**
     * Enumeration of transaction statuses.
     */
    public enum TransactionStatus {
        PENDING,
        COMPLETED,
        FAILED,
        CANCELLED,
        REVERSED
    }
    
    /**
     * Default constructor for Transaction.
     */
    public Transaction() {
        this.transactionId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
        this.status = TransactionStatus.PENDING;
        this.currency = "USD";
    }
    
    /**
     * Constructor with basic transaction information.
     * 
     * @param accountNumber the account number involved in the transaction
     * @param transactionType the type of transaction
     * @param amount the transaction amount
     * @param description the transaction description
     */
    public Transaction(String accountNumber, TransactionType transactionType, double amount, String description) {
        this();
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.referenceNumber = generateReferenceNumber();
    }
    
    /**
     * Full constructor with all transaction details.
     * 
     * @param transactionId the unique transaction identifier
     * @param accountNumber the account number involved in the transaction
     * @param transactionType the type of transaction
     * @param amount the transaction amount
     * @param description the transaction description
     * @param timestamp the transaction timestamp
     * @param status the transaction status
     * @param referenceNumber the reference number
     * @param currency the currency of the transaction
     * @param balanceAfterTransaction the balance after the transaction
     */
    public Transaction(String transactionId, String accountNumber, TransactionType transactionType,
                      double amount, String description, LocalDateTime timestamp, TransactionStatus status,
                      String referenceNumber, String currency, double balanceAfterTransaction) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
        this.status = status;
        this.referenceNumber = referenceNumber;
        this.currency = currency;
        this.balanceAfterTransaction = balanceAfterTransaction;
    }
    
    // Getters and Setters with proper encapsulation
    
    /**
     * Gets the unique transaction identifier.
     * 
     * @return the transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }
    
    /**
     * Sets the unique transaction identifier.
     * 
     * @param transactionId the transaction ID to set
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    /**
     * Gets the account number involved in the transaction.
     * 
     * @return the account number
     */
    public String getAccountNumber() {
        return accountNumber;
    }
    
    /**
     * Sets the account number involved in the transaction.
     * 
     * @param accountNumber the account number to set
     */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    /**
     * Gets the type of transaction.
     * 
     * @return the transaction type
     */
    public TransactionType getTransactionType() {
        return transactionType;
    }
    
    /**
     * Sets the type of transaction.
     * 
     * @param transactionType the transaction type to set
     */
    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }
    
    /**
     * Gets the transaction amount.
     * 
     * @return the amount
     */
    public double getAmount() {
        return amount;
    }
    
    /**
     * Sets the transaction amount.
     * 
     * @param amount the amount to set
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    /**
     * Gets the transaction description.
     * 
     * @return the description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets the transaction description.
     * 
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Gets the transaction timestamp.
     * 
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Sets the transaction timestamp.
     * 
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    /**
     * Gets the transaction status.
     * 
     * @return the status
     */
    public TransactionStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the transaction status.
     * 
     * @param status the status to set
     */
    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
    
    /**
     * Gets the reference number.
     * 
     * @return the reference number
     */
    public String getReferenceNumber() {
        return referenceNumber;
    }
    
    /**
     * Sets the reference number.
     * 
     * @param referenceNumber the reference number to set
     */
    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }
    
    /**
     * Gets the currency of the transaction.
     * 
     * @return the currency
     */
    public String getCurrency() {
        return currency;
    }
    
    /**
     * Sets the currency of the transaction.
     * 
     * @param currency the currency to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    /**
     * Gets the balance after the transaction.
     * 
     * @return the balance after transaction
     */
    public double getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }
    
    /**
     * Sets the balance after the transaction.
     * 
     * @param balanceAfterTransaction the balance after transaction to set
     */
    public void setBalanceAfterTransaction(double balanceAfterTransaction) {
        this.balanceAfterTransaction = balanceAfterTransaction;
    }
    
    // Transaction Operations
    
    /**
     * Marks the transaction as completed.
     */
    public void markAsCompleted() {
        this.status = TransactionStatus.COMPLETED;
    }
    
    /**
     * Marks the transaction as failed.
     */
    public void markAsFailed() {
        this.status = TransactionStatus.FAILED;
    }
    
    /**
     * Marks the transaction as cancelled.
     */
    public void markAsCancelled() {
        this.status = TransactionStatus.CANCELLED;
    }
    
    /**
     * Marks the transaction as reversed.
     */
    public void markAsReversed() {
        this.status = TransactionStatus.REVERSED;
    }
    
    /**
     * Checks if the transaction is completed.
     * 
     * @return true if the transaction is completed
     */
    public boolean isCompleted() {
        return status == TransactionStatus.COMPLETED;
    }
    
    /**
     * Checks if the transaction is pending.
     * 
     * @return true if the transaction is pending
     */
    public boolean isPending() {
        return status == TransactionStatus.PENDING;
    }
    
    /**
     * Checks if the transaction is failed.
     * 
     * @return true if the transaction is failed
     */
    public boolean isFailed() {
        return status == TransactionStatus.FAILED;
    }
    
    /**
     * Checks if the transaction is a credit transaction (money coming in).
     * 
     * @return true if the transaction is a credit
     */
    public boolean isCredit() {
        return transactionType == TransactionType.DEPOSIT || 
               transactionType == TransactionType.TRANSFER_IN || 
               transactionType == TransactionType.INTEREST || 
               transactionType == TransactionType.REFUND;
    }
    
    /**
     * Checks if the transaction is a debit transaction (money going out).
     * 
     * @return true if the transaction is a debit
     */
    public boolean isDebit() {
        return transactionType == TransactionType.WITHDRAWAL || 
               transactionType == TransactionType.TRANSFER_OUT || 
               transactionType == TransactionType.FEE || 
               transactionType == TransactionType.PAYMENT;
    }
    
    /**
     * Gets the formatted amount with currency.
     * 
     * @return the formatted amount
     */
    public String getFormattedAmount() {
        return String.format("%.2f %s", amount, currency);
    }
    
    /**
     * Gets the formatted balance after transaction.
     * 
     * @return the formatted balance
     */
    public String getFormattedBalanceAfterTransaction() {
        return String.format("%.2f %s", balanceAfterTransaction, currency);
    }
    
    /**
     * Gets the transaction date as a string.
     * 
     * @return the formatted date
     */
    public String getFormattedDate() {
        return timestamp.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    /**
     * Gets the transaction age in minutes.
     * 
     * @return the transaction age in minutes
     */
    public long getAgeInMinutes() {
        return java.time.Duration.between(timestamp, LocalDateTime.now()).toMinutes();
    }
    
    /**
     * Gets the transaction age in hours.
     * 
     * @return the transaction age in hours
     */
    public long getAgeInHours() {
        return java.time.Duration.between(timestamp, LocalDateTime.now()).toHours();
    }
    
    /**
     * Gets the transaction age in days.
     * 
     * @return the transaction age in days
     */
    public long getAgeInDays() {
        return java.time.Duration.between(timestamp, LocalDateTime.now()).toDays();
    }
    
    /**
     * Checks if the transaction is recent (within the last 24 hours).
     * 
     * @return true if the transaction is recent
     */
    public boolean isRecent() {
        return getAgeInHours() < 24;
    }
    
    /**
     * Checks if the transaction is from today.
     * 
     * @return true if the transaction is from today
     */
    public boolean isFromToday() {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        return timestamp.isAfter(today);
    }
    
    /**
     * Checks if the transaction is from this month.
     * 
     * @return true if the transaction is from this month
     */
    public boolean isFromThisMonth() {
        LocalDateTime monthStart = LocalDateTime.now()
                                               .withDayOfMonth(1)
                                               .toLocalDate()
                                               .atStartOfDay();
        return timestamp.isAfter(monthStart);
    }
    
    /**
     * Gets a summary of the transaction.
     * 
     * @return the transaction summary
     */
    public String getSummary() {
        return String.format("%s - %s - %s", 
                           getFormattedDate(), 
                           transactionType.toString(), 
                           getFormattedAmount());
    }
    
    /**
     * Gets a detailed summary of the transaction.
     * 
     * @return the detailed transaction summary
     */
    public String getDetailedSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Transaction ID: ").append(transactionId).append("\n");
        summary.append("Account: ").append(accountNumber).append("\n");
        summary.append("Type: ").append(transactionType).append("\n");
        summary.append("Amount: ").append(getFormattedAmount()).append("\n");
        summary.append("Description: ").append(description).append("\n");
        summary.append("Date: ").append(getFormattedDate()).append("\n");
        summary.append("Status: ").append(status).append("\n");
        summary.append("Reference: ").append(referenceNumber).append("\n");
        summary.append("Balance After: ").append(getFormattedBalanceAfterTransaction());
        
        return summary.toString();
    }
    
    /**
     * Generates a unique reference number.
     * 
     * @return the generated reference number
     */
    private String generateReferenceNumber() {
        return "REF" + System.currentTimeMillis() + String.format("%06d", (int)(Math.random() * 1000000));
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Transaction that = (Transaction) obj;
        return Objects.equals(transactionId, that.transactionId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }
    
    @Override
    public String toString() {
        return String.format("Transaction{id='%s', account='%s', type=%s, amount=%.2f %s, status=%s, date=%s}",
                           transactionId, accountNumber, transactionType, amount, currency, status, getFormattedDate());
    }
}
