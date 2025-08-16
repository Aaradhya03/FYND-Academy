package com.bankease.services;

import com.bankease.models.BankAccount;
import com.bankease.dao.BankAccountDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

/**
 * AccountService class for account management operations.
 * Uses database persistence for real banking operations.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class AccountService {
    
    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);
    
    private final BankAccountDAO bankAccountDAO;
    
    /**
     * Constructor for AccountService.
     */
    public AccountService() {
        this.bankAccountDAO = new BankAccountDAO();
        initializeDemoAccounts();
    }
    
    /**
     * Creates a new account for a user.
     * 
     * @param userId the user ID
     * @param accountType the account type
     * @param initialBalance the initial balance
     * @return the created account
     */
    public BankAccount createAccount(String userId, BankAccount.AccountType accountType, double initialBalance) {
        try {
            BankAccount account = new BankAccount(userId, accountType, initialBalance);
            
            // Save to database
            boolean success = bankAccountDAO.createAccount(account);
            if (!success) {
                throw new RuntimeException("Failed to save account to database");
            }
            
            logger.info("Account created successfully: {} for user: {}", account.getAccountNumber(), userId);
            return account;
            
        } catch (Exception e) {
            logger.error("Error creating account: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create account: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets all accounts for a user.
     * 
     * @param userId the user ID
     * @return list of accounts
     */
    public List<BankAccount> getAccountsByUserId(String userId) {
        try {
            return bankAccountDAO.getAccountsByUserId(userId);
        } catch (Exception e) {
            logger.error("Error getting accounts for user: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Gets an account by account number.
     * 
     * @param accountNumber the account number
     * @return the account, or null if not found
     */
    public BankAccount getAccountByNumber(String accountNumber) {
        try {
            Optional<BankAccount> accountOpt = bankAccountDAO.getAccountByNumber(accountNumber);
            return accountOpt.orElse(null);
        } catch (Exception e) {
            logger.error("Error getting account by number: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Updates an account.
     * 
     * @param account the account to update
     * @return the updated account
     */
    public BankAccount updateAccount(BankAccount account) {
        try {
            boolean success = bankAccountDAO.updateAccount(account);
            if (!success) {
                throw new RuntimeException("Failed to update account in database");
            }
            
            logger.debug("Account updated: {}", account.getAccountNumber());
            return account;
            
        } catch (Exception e) {
            logger.error("Error updating account: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update account: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets all accounts.
     * 
     * @return list of all accounts
     */
    public List<BankAccount> getAllAccounts() {
        try {
            return bankAccountDAO.getAllAccounts();
        } catch (Exception e) {
            logger.error("Error getting all accounts: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Updates account balance.
     * 
     * @param accountNumber the account number
     * @param newBalance the new balance
     * @return true if successful
     */
    public boolean updateBalance(String accountNumber, double newBalance) {
        try {
            return bankAccountDAO.updateBalance(accountNumber, newBalance);
        } catch (Exception e) {
            logger.error("Error updating balance: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Updates account status.
     * 
     * @param accountNumber the account number
     * @param status the new status
     * @return true if successful
     */
    public boolean updateStatus(String accountNumber, BankAccount.AccountStatus status) {
        try {
            return bankAccountDAO.updateStatus(accountNumber, status);
        } catch (Exception e) {
            logger.error("Error updating status: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Initializes demo accounts for testing.
     */
    private void initializeDemoAccounts() {
        try {
            // Check if demo accounts already exist
            Optional<BankAccount> existingAccount = bankAccountDAO.getAccountByNumber("DEMO001");
            if (existingAccount.isPresent()) {
                logger.info("Demo accounts already exist");
                return;
            }
            
            // Create demo accounts for admin user
            BankAccount adminAccount = new BankAccount("admin-001", BankAccount.AccountType.CHECKING, 10000.0);
            adminAccount.setStatus(BankAccount.AccountStatus.ACTIVE);
            adminAccount.setAccountNumber("DEMO001");
            
            boolean success = bankAccountDAO.createAccount(adminAccount);
            if (success) {
                logger.info("Demo accounts initialized");
            } else {
                logger.warn("Failed to initialize demo accounts");
            }
            
        } catch (Exception e) {
            logger.error("Error initializing demo accounts: {}", e.getMessage(), e);
        }
    }
}
