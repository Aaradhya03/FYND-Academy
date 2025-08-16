package com.bankease.services;

import com.bankease.models.Transaction;
import com.bankease.models.BankAccount;
import com.bankease.dao.TransactionDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * TransactionService class for transaction management operations.
 * Uses database persistence for real banking operations.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class TransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);
    
    private final AccountService accountService;
    private final TransactionDAO transactionDAO;
    
    /**
     * Constructor for TransactionService.
     */
    public TransactionService() {
        this.accountService = new AccountService();
        this.transactionDAO = new TransactionDAO();
    }
    
    /**
     * Processes a deposit transaction.
     * 
     * @param accountNumber the account number
     * @param amount the amount to deposit
     * @param description the transaction description
     * @return the transaction ID
     */
    public String deposit(String accountNumber, double amount, String description) {
        try {
            BankAccount account = accountService.getAccountByNumber(accountNumber);
            if (account == null) {
                throw new RuntimeException("Account not found: " + accountNumber);
            }
            
            if (!account.isActive()) {
                throw new RuntimeException("Account is not active: " + accountNumber);
            }
            
            // Create transaction
            Transaction transaction = new Transaction(accountNumber, Transaction.TransactionType.DEPOSIT, amount, description);
            transaction.markAsCompleted();
            transaction.setBalanceAfterTransaction(account.getBalance() + amount);
            
            // Save transaction to database
            boolean transactionSaved = transactionDAO.createTransaction(transaction);
            if (!transactionSaved) {
                throw new RuntimeException("Failed to save transaction to database");
            }
            
            // Update account balance
            account.setBalance(account.getBalance() + amount);
            account.setLastTransactionDate(transaction.getTimestamp());
            accountService.updateAccount(account);
            
            logger.info("Deposit successful: {} for account: {}", amount, accountNumber);
            return transaction.getTransactionId();
            
        } catch (Exception e) {
            logger.error("Error processing deposit: {}", e.getMessage(), e);
            throw new RuntimeException("Deposit failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Processes a withdrawal transaction.
     * 
     * @param accountNumber the account number
     * @param amount the amount to withdraw
     * @param description the transaction description
     * @return the transaction ID
     */
    public String withdraw(String accountNumber, double amount, String description) {
        try {
            BankAccount account = accountService.getAccountByNumber(accountNumber);
            if (account == null) {
                throw new RuntimeException("Account not found: " + accountNumber);
            }
            
            if (!account.isActive()) {
                throw new RuntimeException("Account is not active: " + accountNumber);
            }
            
            // Check sufficient funds
            if (account.getBalance() - amount < account.getMinimumBalance()) {
                throw new RuntimeException("Insufficient funds. Available: " + account.getBalance() + ", Required: " + amount);
            }
            
            // Create transaction
            Transaction transaction = new Transaction(accountNumber, Transaction.TransactionType.WITHDRAWAL, amount, description);
            transaction.markAsCompleted();
            transaction.setBalanceAfterTransaction(account.getBalance() - amount);
            
            // Save transaction to database
            boolean transactionSaved = transactionDAO.createTransaction(transaction);
            if (!transactionSaved) {
                throw new RuntimeException("Failed to save transaction to database");
            }
            
            // Update account balance
            account.setBalance(account.getBalance() - amount);
            account.setLastTransactionDate(transaction.getTimestamp());
            accountService.updateAccount(account);
            
            logger.info("Withdrawal successful: {} for account: {}", amount, accountNumber);
            return transaction.getTransactionId();
            
        } catch (Exception e) {
            logger.error("Error processing withdrawal: {}", e.getMessage(), e);
            throw new RuntimeException("Withdrawal failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Processes a transfer transaction.
     * 
     * @param fromAccountNumber the source account number
     * @param toAccountNumber the target account number
     * @param amount the amount to transfer
     * @param description the transaction description
     * @return the transaction ID
     */
    public String transfer(String fromAccountNumber, String toAccountNumber, double amount, String description) {
        try {
            BankAccount fromAccount = accountService.getAccountByNumber(fromAccountNumber);
            BankAccount toAccount = accountService.getAccountByNumber(toAccountNumber);
            
            if (fromAccount == null) {
                throw new RuntimeException("Source account not found: " + fromAccountNumber);
            }
            
            if (toAccount == null) {
                throw new RuntimeException("Target account not found: " + toAccountNumber);
            }
            
            if (!fromAccount.isActive()) {
                throw new RuntimeException("Source account is not active: " + fromAccountNumber);
            }
            
            if (!toAccount.isActive()) {
                throw new RuntimeException("Target account is not active: " + toAccountNumber);
            }
            
            // Check sufficient funds
            if (fromAccount.getBalance() - amount < fromAccount.getMinimumBalance()) {
                throw new RuntimeException("Insufficient funds in source account. Available: " + fromAccount.getBalance() + ", Required: " + amount);
            }
            
            // Create withdrawal transaction
            Transaction withdrawalTransaction = new Transaction(fromAccountNumber, Transaction.TransactionType.TRANSFER_OUT, amount, description);
            withdrawalTransaction.markAsCompleted();
            withdrawalTransaction.setBalanceAfterTransaction(fromAccount.getBalance() - amount);
            
            // Create deposit transaction
            Transaction depositTransaction = new Transaction(toAccountNumber, Transaction.TransactionType.TRANSFER_IN, amount, description);
            depositTransaction.markAsCompleted();
            depositTransaction.setBalanceAfterTransaction(toAccount.getBalance() + amount);
            
            // Save transactions to database
            boolean withdrawalSaved = transactionDAO.createTransaction(withdrawalTransaction);
            boolean depositSaved = transactionDAO.createTransaction(depositTransaction);
            
            if (!withdrawalSaved || !depositSaved) {
                throw new RuntimeException("Failed to save transfer transactions to database");
            }
            
            // Update account balances
            fromAccount.setBalance(fromAccount.getBalance() - amount);
            fromAccount.setLastTransactionDate(withdrawalTransaction.getTimestamp());
            accountService.updateAccount(fromAccount);
            
            toAccount.setBalance(toAccount.getBalance() + amount);
            toAccount.setLastTransactionDate(depositTransaction.getTimestamp());
            accountService.updateAccount(toAccount);
            
            logger.info("Transfer successful: {} from {} to {}", amount, fromAccountNumber, toAccountNumber);
            return withdrawalTransaction.getTransactionId();
            
        } catch (Exception e) {
            logger.error("Error processing transfer: {}", e.getMessage(), e);
            throw new RuntimeException("Transfer failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets transaction history for an account.
     * 
     * @param accountNumber the account number
     * @return list of transactions
     */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        try {
            return transactionDAO.getTransactionsByAccount(accountNumber);
        } catch (Exception e) {
            logger.error("Error getting transaction history: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Gets all transactions.
     * 
     * @return list of all transactions
     */
    public List<Transaction> getAllTransactions() {
        try {
            return transactionDAO.getAllTransactions();
        } catch (Exception e) {
            logger.error("Error getting all transactions: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Gets a transaction by ID.
     * 
     * @param transactionId the transaction ID
     * @return the transaction, or null if not found
     */
    public Transaction getTransactionById(String transactionId) {
        try {
            return transactionDAO.getTransactionById(transactionId).orElse(null);
        } catch (Exception e) {
            logger.error("Error getting transaction by ID: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Updates transaction status.
     * 
     * @param transactionId the transaction ID
     * @param status the new status
     * @return true if successful
     */
    public boolean updateTransactionStatus(String transactionId, Transaction.TransactionStatus status) {
        try {
            return transactionDAO.updateTransactionStatus(transactionId, status);
        } catch (Exception e) {
            logger.error("Error updating transaction status: {}", e.getMessage(), e);
            return false;
        }
    }
}
