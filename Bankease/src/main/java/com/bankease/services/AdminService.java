package com.bankease.services;

import com.bankease.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AdminService class for administrative operations.
 * Simplified version for demonstration purposes.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class AdminService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
    
    private final UserService userService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    
    // In-memory storage for admin logs (in real app, this would use DAO)
    private static final List<AdminLog> adminLogs = new ArrayList<>();
    
    /**
     * Constructor for AdminService.
     */
    public AdminService() {
        this.userService = new UserService();
        this.accountService = new AccountService();
        this.transactionService = new TransactionService();
    }
    
    /**
     * Gets all users.
     * 
     * @return list of all users
     */
    public List<User> getAllUsers() {
        try {
            List<User> users = new ArrayList<>();
            users.addAll(userService.getAllCustomers());
            users.addAll(userService.getAllAdmins());
            return users;
        } catch (Exception e) {
            logger.error("Error getting all users: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Gets all accounts.
     * 
     * @return list of all accounts
     */
    public List<BankAccount> getAllAccounts() {
        try {
            return accountService.getAllAccounts();
        } catch (Exception e) {
            logger.error("Error getting all accounts: {}", e.getMessage(), e);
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
            return transactionService.getAllTransactions();
        } catch (Exception e) {
            logger.error("Error getting all transactions: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Freezes an account.
     * 
     * @param accountNumber the account number to freeze
     */
    public void freezeAccount(String accountNumber) {
        try {
            BankAccount account = accountService.getAccountByNumber(accountNumber);
            if (account == null) {
                throw new RuntimeException("Account not found: " + accountNumber);
            }
            
            account.setStatus(BankAccount.AccountStatus.FROZEN);
            accountService.updateAccount(account);
            
            // Log admin action
            logAdminAction("FREEZE_ACCOUNT", "Account frozen: " + accountNumber, null, accountNumber);
            
            logger.info("Account frozen: {}", accountNumber);
        } catch (Exception e) {
            logger.error("Error freezing account: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to freeze account: " + e.getMessage(), e);
        }
    }
    
    /**
     * Unfreezes an account.
     * 
     * @param accountNumber the account number to unfreeze
     */
    public void unfreezeAccount(String accountNumber) {
        try {
            BankAccount account = accountService.getAccountByNumber(accountNumber);
            if (account == null) {
                throw new RuntimeException("Account not found: " + accountNumber);
            }
            
            account.setStatus(BankAccount.AccountStatus.ACTIVE);
            accountService.updateAccount(account);
            
            // Log admin action
            logAdminAction("UNFREEZE_ACCOUNT", "Account unfrozen: " + accountNumber, null, accountNumber);
            
            logger.info("Account unfrozen: {}", accountNumber);
        } catch (Exception e) {
            logger.error("Error unfreezing account: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to unfreeze account: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets system statistics.
     * 
     * @return map of system statistics
     */
    public Map<String, Object> getSystemStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            List<User> users = getAllUsers();
            List<BankAccount> accounts = getAllAccounts();
            List<Transaction> transactions = getAllTransactions();
            
            stats.put("totalUsers", users.size());
            stats.put("totalAccounts", accounts.size());
            stats.put("totalTransactions", transactions.size());
            
            // Calculate total balance
            double totalBalance = accounts.stream()
                .mapToDouble(BankAccount::getBalance)
                .sum();
            stats.put("totalBalance", totalBalance);
            
            // Count active users
            long activeUsers = users.stream()
                .filter(User::isActive)
                .count();
            stats.put("activeUsers", activeUsers);
            
            // Count frozen accounts
            long frozenAccounts = accounts.stream()
                .filter(account -> account.getStatus() == BankAccount.AccountStatus.FROZEN)
                .count();
            stats.put("frozenAccounts", frozenAccounts);
            
            logger.debug("System statistics calculated: {}", stats);
            return stats;
            
        } catch (Exception e) {
            logger.error("Error getting system statistics: {}", e.getMessage(), e);
            return new HashMap<>();
        }
    }
    
    /**
     * Creates a new customer (admin function).
     * 
     * @param username the username
     * @param email the email
     * @param firstName the first name
     * @param lastName the last name
     * @param phoneNumber the phone number
     * @param password the password
     * @return the created customer
     */
    public Customer createCustomer(String username, String email, String firstName, String lastName, String phoneNumber, String password) {
        try {
            Customer customer = userService.registerCustomer(username, email, firstName, lastName, phoneNumber, 
                Customer.CustomerType.INDIVIDUAL, password);
            
            // Log admin action
            logAdminAction("CREATE_CUSTOMER", "Customer created: " + username, customer.getUserId(), null);
            
            logger.info("Customer created by admin: {}", username);
            return customer;
            
        } catch (Exception e) {
            logger.error("Error creating customer: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create customer: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets admin logs.
     * 
     * @return list of admin logs
     */
    public List<AdminLog> getAdminLogs() {
        return new ArrayList<>(adminLogs);
    }
    
    /**
     * Logs an admin action.
     * 
     * @param actionType the action type
     * @param description the action description
     * @param targetUserId the target user ID
     * @param targetAccountNumber the target account number
     */
    private void logAdminAction(String actionType, String description, String targetUserId, String targetAccountNumber) {
        try {
            AdminLog log = new AdminLog();
            log.setLogId(java.util.UUID.randomUUID().toString());
            log.setAdminId("admin-001"); // Default admin ID for demo
            log.setActionType(actionType);
            log.setActionDescription(description);
            log.setTargetUserId(targetUserId);
            log.setTargetAccountNumber(targetAccountNumber);
            log.setTimestamp(java.time.LocalDateTime.now());
            
            adminLogs.add(log);
            logger.debug("Admin action logged: {} - {}", actionType, description);
            
        } catch (Exception e) {
            logger.error("Error logging admin action: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Simple AdminLog class for demonstration.
     */
    public static class AdminLog {
        private String logId;
        private String adminId;
        private String actionType;
        private String actionDescription;
        private String targetUserId;
        private String targetAccountNumber;
        private java.time.LocalDateTime timestamp;
        
        // Getters and setters
        public String getLogId() { return logId; }
        public void setLogId(String logId) { this.logId = logId; }
        
        public String getAdminId() { return adminId; }
        public void setAdminId(String adminId) { this.adminId = adminId; }
        
        public String getActionType() { return actionType; }
        public void setActionType(String actionType) { this.actionType = actionType; }
        
        public String getActionDescription() { return actionDescription; }
        public void setActionDescription(String actionDescription) { this.actionDescription = actionDescription; }
        
        public String getTargetUserId() { return targetUserId; }
        public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
        
        public String getTargetAccountNumber() { return targetAccountNumber; }
        public void setTargetAccountNumber(String targetAccountNumber) { this.targetAccountNumber = targetAccountNumber; }
        
        public java.time.LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(java.time.LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
}
