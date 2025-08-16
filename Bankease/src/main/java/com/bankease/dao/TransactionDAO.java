package com.bankease.dao;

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
 * Data Access Object for Transaction operations.
 * Handles all database interactions related to transactions.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class TransactionDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionDAO.class);
    private final DatabaseConnection dbConnection;
    
    public TransactionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Creates a new transaction in the database.
     * 
     * @param transaction the transaction to create
     * @return true if the transaction was created successfully
     */
    public boolean createTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (transaction_id, account_number, transaction_type, " +
                    "amount, description, timestamp, status, reference_number, currency, " +
                    "balance_after_transaction) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, transaction.getTransactionId());
            pstmt.setString(2, transaction.getAccountNumber());
            pstmt.setString(3, transaction.getTransactionType().name());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setString(5, transaction.getDescription());
            pstmt.setTimestamp(6, Timestamp.valueOf(transaction.getTimestamp()));
            pstmt.setString(7, transaction.getStatus().name());
            pstmt.setString(8, transaction.getReferenceNumber());
            pstmt.setString(9, transaction.getCurrency());
            pstmt.setDouble(10, transaction.getBalanceAfterTransaction());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error creating transaction: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Retrieves a transaction by its ID.
     * 
     * @param transactionId the transaction ID to search for
     * @return Optional containing the transaction if found
     */
    public Optional<Transaction> getTransactionById(String transactionId) {
        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, transactionId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                return Optional.of(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving transaction by ID: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Retrieves all transactions for a specific account.
     * 
     * @param accountNumber the account number to get transactions for
     * @return list of transactions for the account
     */
    public List<Transaction> getTransactionsByAccount(String accountNumber) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountNumber);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving transactions for account: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Retrieves all transactions in the system.
     * 
     * @return list of all transactions
     */
    public List<Transaction> getAllTransactions() {
        String sql = "SELECT * FROM transactions ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving all transactions: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Updates a transaction in the database.
     * 
     * @param transaction the transaction to update
     * @return true if the transaction was updated successfully
     */
    public boolean updateTransaction(Transaction transaction) {
        String sql = "UPDATE transactions SET transaction_type = ?, amount = ?, description = ?, " +
                    "timestamp = ?, status = ?, reference_number = ?, currency = ?, " +
                    "balance_after_transaction = ? WHERE transaction_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, transaction.getTransactionType().name());
            pstmt.setDouble(2, transaction.getAmount());
            pstmt.setString(3, transaction.getDescription());
            pstmt.setTimestamp(4, Timestamp.valueOf(transaction.getTimestamp()));
            pstmt.setString(5, transaction.getStatus().name());
            pstmt.setString(6, transaction.getReferenceNumber());
            pstmt.setString(7, transaction.getCurrency());
            pstmt.setDouble(8, transaction.getBalanceAfterTransaction());
            pstmt.setString(9, transaction.getTransactionId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating transaction: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Updates the status of a transaction.
     * 
     * @param transactionId the transaction ID to update
     * @param status the new status
     * @return true if the status was updated successfully
     */
    public boolean updateTransactionStatus(String transactionId, Transaction.TransactionStatus status) {
        String sql = "UPDATE transactions SET status = ? WHERE transaction_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, status.name());
            pstmt.setString(2, transactionId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating transaction status: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Deletes a transaction from the database.
     * 
     * @param transactionId the transaction ID to delete
     * @return true if the transaction was deleted successfully
     */
    public boolean deleteTransaction(String transactionId) {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, transactionId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error deleting transaction: {}", e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
    }
    
    /**
     * Retrieves transactions by type.
     * 
     * @param transactionType the transaction type to filter by
     * @return list of transactions of the specified type
     */
    public List<Transaction> getTransactionsByType(Transaction.TransactionType transactionType) {
        String sql = "SELECT * FROM transactions WHERE transaction_type = ? ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, transactionType.name());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving transactions by type: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Retrieves transactions by status.
     * 
     * @param status the transaction status to filter by
     * @return list of transactions with the specified status
     */
    public List<Transaction> getTransactionsByStatus(Transaction.TransactionStatus status) {
        String sql = "SELECT * FROM transactions WHERE status = ? ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, status.name());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving transactions by status: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Retrieves transactions within a date range.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of transactions within the date range
     */
    public List<Transaction> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = "SELECT * FROM transactions WHERE timestamp BETWEEN ? AND ? ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setTimestamp(1, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving transactions by date range: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Gets the total number of transactions.
     * 
     * @return the total number of transactions
     */
    public int getTotalTransactionCount() {
        String sql = "SELECT COUNT(*) FROM transactions";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            logger.error("Error getting total transaction count: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return 0;
    }
    
    /**
     * Gets the total transaction amount for a specific account.
     * 
     * @param accountNumber the account number
     * @return the total transaction amount
     */
    public double getTotalTransactionAmount(String accountNumber) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountNumber);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            
        } catch (SQLException e) {
            logger.error("Error getting total transaction amount: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return 0.0;
    }
    
    /**
     * Gets the total transaction amount for a specific account within a date range.
     * 
     * @param accountNumber the account number
     * @param startDate the start date
     * @param endDate the end date
     * @return the total transaction amount
     */
    public double getTotalTransactionAmountByDateRange(String accountNumber, 
                                                      LocalDateTime startDate, 
                                                      LocalDateTime endDate) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE account_number = ? " +
                    "AND timestamp BETWEEN ? AND ? AND status = 'COMPLETED'";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, accountNumber);
            pstmt.setTimestamp(2, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(3, Timestamp.valueOf(endDate));
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            
        } catch (SQLException e) {
            logger.error("Error getting total transaction amount by date range: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return 0.0;
    }
    
    /**
     * Gets the total system transaction volume.
     * 
     * @return the total system transaction volume
     */
    public double getTotalSystemTransactionVolume() {
        String sql = "SELECT SUM(amount) FROM transactions WHERE status = 'COMPLETED'";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            
        } catch (SQLException e) {
            logger.error("Error getting total system transaction volume: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return 0.0;
    }
    
    /**
     * Gets recent transactions (within the last 24 hours).
     * 
     * @return list of recent transactions
     */
    public List<Transaction> getRecentTransactions() {
        String sql = "SELECT * FROM transactions WHERE timestamp >= ? ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            LocalDateTime yesterday = LocalDateTime.now().minusHours(24);
            pstmt.setTimestamp(1, Timestamp.valueOf(yesterday));
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving recent transactions: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Gets transactions for today.
     * 
     * @return list of today's transactions
     */
    public List<Transaction> getTodayTransactions() {
        String sql = "SELECT * FROM transactions WHERE DATE(timestamp) = CURDATE() ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving today's transactions: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Gets transactions for this month.
     * 
     * @return list of this month's transactions
     */
    public List<Transaction> getThisMonthTransactions() {
        String sql = "SELECT * FROM transactions WHERE YEAR(timestamp) = YEAR(CURDATE()) " +
                    "AND MONTH(timestamp) = MONTH(CURDATE()) ORDER BY timestamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                transactions.add(transaction);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving this month's transactions: {}", e.getMessage());
        } finally {
            if (conn != null) {
                dbConnection.releaseConnection(conn);
            }
        }
        
        return transactions;
    }
    
    /**
     * Maps a ResultSet to a Transaction object.
     * 
     * @param rs the ResultSet to map
     * @return the mapped Transaction object
     * @throws SQLException if mapping fails
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getString("transaction_id"));
        transaction.setAccountNumber(rs.getString("account_number"));
        transaction.setTransactionType(Transaction.TransactionType.valueOf(rs.getString("transaction_type")));
        transaction.setAmount(rs.getDouble("amount"));
        transaction.setDescription(rs.getString("description"));
        transaction.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        transaction.setStatus(Transaction.TransactionStatus.valueOf(rs.getString("status")));
        transaction.setReferenceNumber(rs.getString("reference_number"));
        transaction.setCurrency(rs.getString("currency"));
        transaction.setBalanceAfterTransaction(rs.getDouble("balance_after_transaction"));
        
        return transaction;
    }
}
