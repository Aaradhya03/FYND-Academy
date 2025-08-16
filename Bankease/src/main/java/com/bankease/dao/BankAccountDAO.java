package com.bankease.dao;

import com.bankease.models.BankAccount;
import com.bankease.models.Transaction;
import com.bankease.utils.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for BankAccount operations.
 * Handles all database interactions related to bank accounts.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class BankAccountDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(BankAccountDAO.class);
    private final DatabaseConnection dbConnection;
    
    public BankAccountDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Creates a new bank account in the database.
     * 
     * @param account the bank account to create
     * @return true if the account was created successfully
     */
    public boolean createAccount(BankAccount account) {
        String sql = "INSERT INTO bank_accounts (account_id, account_number, user_id, account_type, " +
                    "balance, minimum_balance, daily_transaction_limit, monthly_transaction_limit, " +
                    "date_created, last_transaction_date, status, currency, interest_rate) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, account.getAccountId());
            pstmt.setString(2, account.getAccountNumber());
            pstmt.setString(3, account.getUserId());
            pstmt.setString(4, account.getAccountType().name());
            pstmt.setDouble(5, account.getBalance());
            pstmt.setDouble(6, account.getMinimumBalance());
            pstmt.setDouble(7, account.getDailyTransactionLimit());
            pstmt.setDouble(8, account.getMonthlyTransactionLimit());
            pstmt.setTimestamp(9, Timestamp.valueOf(account.getDateCreated()));
            pstmt.setTimestamp(10, account.getLastTransactionDate() != null ? 
                              Timestamp.valueOf(account.getLastTransactionDate()) : null);
            pstmt.setString(11, account.getStatus().name());
            pstmt.setString(12, account.getCurrency());
            pstmt.setDouble(13, account.getInterestRate());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error creating bank account: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Retrieves a bank account by its account number.
     * 
     * @param accountNumber the account number to search for
     * @return Optional containing the bank account if found
     */
    public Optional<BankAccount> getAccountByNumber(String accountNumber) {
        String sql = "SELECT * FROM bank_accounts WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountNumber);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                BankAccount account = mapResultSetToBankAccount(rs);
                return Optional.of(account);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving bank account by number: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Retrieves a bank account by its account ID.
     * 
     * @param accountId the account ID to search for
     * @return Optional containing the bank account if found
     */
    public Optional<BankAccount> getAccountById(String accountId) {
        String sql = "SELECT * FROM bank_accounts WHERE account_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                BankAccount account = mapResultSetToBankAccount(rs);
                return Optional.of(account);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving bank account by ID: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Retrieves all bank accounts for a specific user.
     * 
     * @param userId the user ID to search for
     * @return list of bank accounts for the user
     */
    public List<BankAccount> getAccountsByUserId(String userId) {
        String sql = "SELECT * FROM bank_accounts WHERE user_id = ?";
        List<BankAccount> accounts = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, userId);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                BankAccount account = mapResultSetToBankAccount(rs);
                accounts.add(account);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving accounts for user: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return accounts;
    }
    
    /**
     * Updates a bank account in the database.
     * 
     * @param account the bank account to update
     * @return true if the account was updated successfully
     */
    public boolean updateAccount(BankAccount account) {
        String sql = "UPDATE bank_accounts SET account_type = ?, balance = ?, minimum_balance = ?, " +
                    "daily_transaction_limit = ?, monthly_transaction_limit = ?, last_transaction_date = ?, " +
                    "status = ?, currency = ?, interest_rate = ? WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, account.getAccountType().name());
            pstmt.setDouble(2, account.getBalance());
            pstmt.setDouble(3, account.getMinimumBalance());
            pstmt.setDouble(4, account.getDailyTransactionLimit());
            pstmt.setDouble(5, account.getMonthlyTransactionLimit());
            pstmt.setTimestamp(6, account.getLastTransactionDate() != null ? 
                              Timestamp.valueOf(account.getLastTransactionDate()) : null);
            pstmt.setString(7, account.getStatus().name());
            pstmt.setString(8, account.getCurrency());
            pstmt.setDouble(9, account.getInterestRate());
            pstmt.setString(10, account.getAccountNumber());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating bank account: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Updates the balance of a bank account.
     * 
     * @param accountNumber the account number to update
     * @param newBalance the new balance
     * @return true if the balance was updated successfully
     */
    public boolean updateBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE bank_accounts SET balance = ?, last_transaction_date = ? WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setDouble(1, newBalance);
            pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setString(3, accountNumber);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating account balance: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Updates the status of a bank account.
     * 
     * @param accountNumber the account number to update
     * @param status the new status
     * @return true if the status was updated successfully
     */
    public boolean updateStatus(String accountNumber, BankAccount.AccountStatus status) {
        String sql = "UPDATE bank_accounts SET status = ? WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, status.name());
            pstmt.setString(2, accountNumber);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating account status: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Deletes a bank account from the database.
     * 
     * @param accountNumber the account number to delete
     * @return true if the account was deleted successfully
     */
    public boolean deleteAccount(String accountNumber) {
        String sql = "DELETE FROM bank_accounts WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountNumber);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error deleting bank account: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Retrieves all bank accounts.
     * 
     * @return list of all bank accounts
     */
    public List<BankAccount> getAllAccounts() {
        String sql = "SELECT * FROM bank_accounts ORDER BY date_created DESC";
        List<BankAccount> accounts = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                BankAccount account = mapResultSetToBankAccount(rs);
                accounts.add(account);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving all accounts: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return accounts;
    }
    
    /**
     * Retrieves accounts by status.
     * 
     * @param status the account status to filter by
     * @return list of accounts with the specified status
     */
    public List<BankAccount> getAccountsByStatus(BankAccount.AccountStatus status) {
        String sql = "SELECT * FROM bank_accounts WHERE status = ? ORDER BY date_created DESC";
        List<BankAccount> accounts = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, status.name());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                BankAccount account = mapResultSetToBankAccount(rs);
                accounts.add(account);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving accounts by status: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return accounts;
    }
    
    /**
     * Retrieves accounts by type.
     * 
     * @param accountType the account type to filter by
     * @return list of accounts with the specified type
     */
    public List<BankAccount> getAccountsByType(BankAccount.AccountType accountType) {
        String sql = "SELECT * FROM bank_accounts WHERE account_type = ? ORDER BY date_created DESC";
        List<BankAccount> accounts = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountType.name());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                BankAccount account = mapResultSetToBankAccount(rs);
                accounts.add(account);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving accounts by type: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return accounts;
    }
    
    /**
     * Checks if an account number already exists.
     * 
     * @param accountNumber the account number to check
     * @return true if the account number exists
     */
    public boolean accountNumberExists(String accountNumber) {
        String sql = "SELECT COUNT(*) FROM bank_accounts WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountNumber);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            logger.error("Error checking account number existence: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return false;
    }
    
    /**
     * Gets the total number of accounts in the system.
     * 
     * @return the total number of accounts
     */
    public int getTotalAccountCount() {
        String sql = "SELECT COUNT(*) FROM bank_accounts";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            logger.error("Error getting total account count: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return 0;
    }
    
    /**
     * Gets the total balance across all accounts.
     * 
     * @return the total balance
     */
    public double getTotalSystemBalance() {
        String sql = "SELECT SUM(balance) FROM bank_accounts WHERE status = 'ACTIVE'";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            
        } catch (SQLException e) {
            logger.error("Error getting total system balance: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return 0.0;
    }
    
    /**
     * Maps a ResultSet to a BankAccount object.
     * 
     * @param rs the ResultSet to map
     * @return the mapped BankAccount object
     * @throws SQLException if mapping fails
     */
    private BankAccount mapResultSetToBankAccount(ResultSet rs) throws SQLException {
        BankAccount account = new BankAccount();
        account.setAccountId(rs.getString("account_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setUserId(rs.getString("user_id"));
        account.setAccountType(BankAccount.AccountType.valueOf(rs.getString("account_type")));
        account.setBalance(rs.getDouble("balance"));
        account.setMinimumBalance(rs.getDouble("minimum_balance"));
        account.setDailyTransactionLimit(rs.getDouble("daily_transaction_limit"));
        account.setMonthlyTransactionLimit(rs.getDouble("monthly_transaction_limit"));
        account.setDateCreated(rs.getTimestamp("date_created").toLocalDateTime());
        
        Timestamp lastTransactionDate = rs.getTimestamp("last_transaction_date");
        if (lastTransactionDate != null) {
            account.setLastTransactionDate(lastTransactionDate.toLocalDateTime());
        }
        
        account.setStatus(BankAccount.AccountStatus.valueOf(rs.getString("status")));
        account.setCurrency(rs.getString("currency"));
        account.setInterestRate(rs.getDouble("interest_rate"));
        
        return account;
    }
}
