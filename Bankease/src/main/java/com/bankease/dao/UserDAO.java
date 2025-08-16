package com.bankease.dao;

import com.bankease.models.*;
import com.bankease.utils.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * UserDAO class for database operations related to users.
 * Implements Data Access Object pattern for user management.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class UserDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);
    
    private final DatabaseConnection dbConnection;
    
    /**
     * Constructor for UserDAO.
     */
    public UserDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Saves a new customer to the database.
     * 
     * @param customer the customer to save
     * @return the saved customer with generated IDs
     */
    public Customer saveCustomer(Customer customer) {
        Connection connection = null;
        PreparedStatement userStmt = null;
        PreparedStatement customerStmt = null;
        
        try {
            connection = dbConnection.getConnection();
            connection.setAutoCommit(false);
            
            // Generate IDs if not set
            if (customer.getUserId() == null) {
                customer.setUserId(UUID.randomUUID().toString());
            }
            if (customer.getCustomerId() == null) {
                customer.setCustomerId(UUID.randomUUID().toString());
            }
            
            // Insert into users table
            String userSql = "INSERT INTO users (user_id, username, email, hashed_password, first_name, last_name, phone_number, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            userStmt = connection.prepareStatement(userSql);
            userStmt.setString(1, customer.getUserId());
            userStmt.setString(2, customer.getUsername());
            userStmt.setString(3, customer.getEmail());
            userStmt.setString(4, customer.getHashedPassword());
            userStmt.setString(5, customer.getFirstName());
            userStmt.setString(6, customer.getLastName());
            userStmt.setString(7, customer.getPhoneNumber());
            userStmt.setString(8, customer.getRole().toString());
            userStmt.executeUpdate();
            
            // Insert into customers table
            String customerSql = "INSERT INTO customers (customer_id, user_id, customer_type, is_verified, failed_login_attempts) VALUES (?, ?, ?, ?, ?)";
            customerStmt = connection.prepareStatement(customerSql);
            customerStmt.setString(1, customer.getCustomerId());
            customerStmt.setString(2, customer.getUserId());
            customerStmt.setString(3, customer.getCustomerType().toString());
            customerStmt.setBoolean(4, customer.isVerified());
            customerStmt.setInt(5, customer.getFailedLoginAttempts());
            customerStmt.executeUpdate();
            
            connection.commit();
            logger.debug("Customer saved successfully: {}", customer.getUsername());
            return customer;
            
        } catch (SQLException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    logger.error("Error rolling back transaction: {}", ex.getMessage());
                }
            }
            logger.error("Error saving customer: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to save customer: " + e.getMessage(), e);
        } finally {
            closeResources(connection, userStmt, customerStmt);
        }
    }
    
    /**
     * Finds a customer by username.
     * 
     * @param username the username to search for
     * @return the customer, or empty if not found
     */
    public Optional<Customer> findCustomerByUsername(String username) {
        String sql = "SELECT u.*, c.* FROM users u JOIN customers c ON u.user_id = c.user_id WHERE u.username = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Customer customer = mapResultSetToCustomer(rs);
                logger.debug("Customer found by username: {}", username);
                return Optional.of(customer);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding customer by username: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Finds a customer by ID.
     * 
     * @param customerId the customer ID to search for
     * @return the customer, or empty if not found
     */
    public Optional<Customer> findCustomerById(String customerId) {
        String sql = "SELECT u.*, c.* FROM users u JOIN customers c ON u.user_id = c.user_id WHERE c.customer_id = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Customer customer = mapResultSetToCustomer(rs);
                logger.debug("Customer found by ID: {}", customerId);
                return Optional.of(customer);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding customer by ID: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Finds an admin by username.
     * 
     * @param username the username to search for
     * @return the admin, or empty if not found
     */
    public Optional<Admin> findAdminByUsername(String username) {
        String sql = "SELECT u.*, a.* FROM users u JOIN admins a ON u.user_id = a.user_id WHERE u.username = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Admin admin = mapResultSetToAdmin(rs);
                logger.debug("Admin found by username: {}", username);
                return Optional.of(admin);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding admin by username: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Finds an admin by ID.
     * 
     * @param adminId the admin ID to search for
     * @return the admin, or empty if not found
     */
    public Optional<Admin> findAdminById(String adminId) {
        String sql = "SELECT u.*, a.* FROM users u JOIN admins a ON u.user_id = a.user_id WHERE a.admin_id = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, adminId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Admin admin = mapResultSetToAdmin(rs);
                logger.debug("Admin found by ID: {}", adminId);
                return Optional.of(admin);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding admin by ID: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Finds a user by email.
     * 
     * @param email the email to search for
     * @return the user, or empty if not found
     */
    public Optional<User> findUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                logger.debug("User found by email: {}", email);
                return Optional.of(user);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding user by email: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Finds a user by ID.
     * 
     * @param userId the user ID to search for
     * @return the user, or empty if not found
     */
    public Optional<User> findUserById(String userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                logger.debug("User found by ID: {}", userId);
                return Optional.of(user);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding user by ID: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Updates a customer in the database.
     * 
     * @param customer the customer to update
     * @return the updated customer
     */
    public Customer updateCustomer(Customer customer) {
        Connection connection = null;
        PreparedStatement userStmt = null;
        PreparedStatement customerStmt = null;
        
        try {
            connection = dbConnection.getConnection();
            connection.setAutoCommit(false);
            
            // Update users table
            String userSql = "UPDATE users SET last_login = ?, is_active = ? WHERE user_id = ?";
            userStmt = connection.prepareStatement(userSql);
            userStmt.setTimestamp(1, customer.getLastLogin() != null ? Timestamp.valueOf(customer.getLastLogin()) : null);
            userStmt.setBoolean(2, customer.isActive());
            userStmt.setString(3, customer.getUserId());
            userStmt.executeUpdate();
            
            // Update customers table
            String customerSql = "UPDATE customers SET failed_login_attempts = ?, last_failed_login = ? WHERE customer_id = ?";
            customerStmt = connection.prepareStatement(customerSql);
            customerStmt.setInt(1, customer.getFailedLoginAttempts());
            customerStmt.setTimestamp(2, customer.getLastFailedLogin() != null ? Timestamp.valueOf(customer.getLastFailedLogin()) : null);
            customerStmt.setString(3, customer.getCustomerId());
            customerStmt.executeUpdate();
            
            connection.commit();
            logger.debug("Customer updated successfully: {}", customer.getUsername());
            return customer;
            
        } catch (SQLException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    logger.error("Error rolling back transaction: {}", ex.getMessage());
                }
            }
            logger.error("Error updating customer: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update customer: " + e.getMessage(), e);
        } finally {
            closeResources(connection, userStmt, customerStmt);
        }
    }
    
    /**
     * Updates an admin in the database.
     * 
     * @param admin the admin to update
     * @return the updated admin
     */
    public Admin updateAdmin(Admin admin) {
        String sql = "UPDATE users SET last_login = ? WHERE user_id = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, admin.getLastLogin() != null ? Timestamp.valueOf(admin.getLastLogin()) : null);
            stmt.setString(2, admin.getUserId());
            stmt.executeUpdate();
            
            logger.debug("Admin updated successfully: {}", admin.getUsername());
            return admin;
            
        } catch (SQLException e) {
            logger.error("Error updating admin: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update admin: " + e.getMessage(), e);
        }
    }
    
    /**
     * Updates a user in the database.
     * 
     * @param user the user to update
     * @return the updated user
     */
    public User updateUser(User user) {
        String sql = "UPDATE users SET hashed_password = ? WHERE user_id = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, user.getHashedPassword());
            stmt.setString(2, user.getUserId());
            stmt.executeUpdate();
            
            logger.debug("User updated successfully: {}", user.getUsername());
            return user;
            
        } catch (SQLException e) {
            logger.error("Error updating user: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update user: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets all customers.
     * 
     * @return list of all customers
     */
    public List<Customer> findAllCustomers() {
        String sql = "SELECT u.*, c.* FROM users u JOIN customers c ON u.user_id = c.user_id";
        List<Customer> customers = new ArrayList<>();
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Customer customer = mapResultSetToCustomer(rs);
                customers.add(customer);
            }
            
            logger.debug("Found {} customers", customers.size());
            return customers;
            
        } catch (SQLException e) {
            logger.error("Error finding all customers: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve customers: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets all admins.
     * 
     * @return list of all admins
     */
    public List<Admin> findAllAdmins() {
        String sql = "SELECT u.*, a.* FROM users u JOIN admins a ON u.user_id = a.user_id";
        List<Admin> admins = new ArrayList<>();
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Admin admin = mapResultSetToAdmin(rs);
                admins.add(admin);
            }
            
            logger.debug("Found {} admins", admins.size());
            return admins;
            
        } catch (SQLException e) {
            logger.error("Error finding all admins: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve admins: " + e.getMessage(), e);
        }
    }
    
    /**
     * Deactivates a user.
     * 
     * @param userId the user ID
     * @return true if successful
     */
    public boolean deactivateUser(String userId) {
        String sql = "UPDATE users SET is_active = FALSE WHERE user_id = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, userId);
            int rowsAffected = stmt.executeUpdate();
            
            logger.debug("Deactivated user: {} (rows affected: {})", userId, rowsAffected);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error deactivating user: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Activates a user.
     * 
     * @param userId the user ID
     * @return true if successful
     */
    public boolean activateUser(String userId) {
        String sql = "UPDATE users SET is_active = TRUE WHERE user_id = ?";
        
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, userId);
            int rowsAffected = stmt.executeUpdate();
            
            logger.debug("Activated user: {} (rows affected: {})", userId, rowsAffected);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error activating user: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Maps a ResultSet to a Customer object.
     * 
     * @param rs the ResultSet
     * @return the Customer object
     * @throws SQLException if mapping fails
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        
        // Map user fields
        customer.setUserId(rs.getString("user_id"));
        customer.setUsername(rs.getString("username"));
        customer.setEmail(rs.getString("email"));
        customer.setHashedPassword(rs.getString("hashed_password"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        customer.setPhoneNumber(rs.getString("phone_number"));
        customer.setRole(User.UserRole.valueOf(rs.getString("role")));
        customer.setDateCreated(rs.getTimestamp("date_created") != null ? rs.getTimestamp("date_created").toLocalDateTime() : null);
        customer.setLastLogin(rs.getTimestamp("last_login") != null ? rs.getTimestamp("last_login").toLocalDateTime() : null);
        customer.setActive(rs.getBoolean("is_active"));
        
        // Map customer fields
        customer.setCustomerId(rs.getString("customer_id"));
        customer.setCustomerType(Customer.CustomerType.valueOf(rs.getString("customer_type")));
        customer.setVerified(rs.getBoolean("is_verified"));
        customer.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));
        customer.setLastFailedLogin(rs.getTimestamp("last_failed_login") != null ? rs.getTimestamp("last_failed_login").toLocalDateTime() : null);
        
        return customer;
    }
    
    /**
     * Maps a ResultSet to an Admin object.
     * 
     * @param rs the ResultSet
     * @return the Admin object
     * @throws SQLException if mapping fails
     */
    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        
        // Map user fields
        admin.setUserId(rs.getString("user_id"));
        admin.setUsername(rs.getString("username"));
        admin.setEmail(rs.getString("email"));
        admin.setHashedPassword(rs.getString("hashed_password"));
        admin.setFirstName(rs.getString("first_name"));
        admin.setLastName(rs.getString("last_name"));
        admin.setPhoneNumber(rs.getString("phone_number"));
        admin.setRole(User.UserRole.valueOf(rs.getString("role")));
        admin.setDateCreated(rs.getTimestamp("date_created") != null ? rs.getTimestamp("date_created").toLocalDateTime() : null);
        admin.setLastLogin(rs.getTimestamp("last_login") != null ? rs.getTimestamp("last_login").toLocalDateTime() : null);
        admin.setActive(rs.getBoolean("is_active"));
        
        // Map admin fields
        admin.setAdminId(rs.getString("admin_id"));
        admin.setAdminLevel(Admin.AdminLevel.valueOf(rs.getString("admin_level")));
        admin.setDepartment(rs.getString("department"));
        admin.setHireDate(rs.getDate("hire_date") != null ? rs.getDate("hire_date").toLocalDate().atStartOfDay() : null);
        admin.setSupervisorId(rs.getString("supervisor_id"));
        admin.setTotalActionsPerformed(rs.getInt("total_actions_performed"));
        admin.setLastActionTime(rs.getTimestamp("last_action_time") != null ? rs.getTimestamp("last_action_time").toLocalDateTime() : null);
        
        return admin;
    }
    
    /**
     * Maps a ResultSet to a User object.
     * 
     * @param rs the ResultSet
     * @return the User object
     * @throws SQLException if mapping fails
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        // Create a simple user object (this is a simplified version)
        User user = new User() {
            @Override
            public String getUserType() {
                return "User";
            }
            
            @Override
            public String getCapabilities() {
                return "Basic user capabilities";
            }
        };
        
        user.setUserId(rs.getString("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setHashedPassword(rs.getString("hashed_password"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setRole(User.UserRole.valueOf(rs.getString("role")));
        user.setDateCreated(rs.getTimestamp("date_created") != null ? rs.getTimestamp("date_created").toLocalDateTime() : null);
        user.setLastLogin(rs.getTimestamp("last_login") != null ? rs.getTimestamp("last_login").toLocalDateTime() : null);
        user.setActive(rs.getBoolean("is_active"));
        
        return user;
    }
    
    /**
     * Closes database resources.
     * 
     * @param connection the database connection
     * @param statements the prepared statements
     */
    private void closeResources(Connection connection, PreparedStatement... statements) {
        for (PreparedStatement stmt : statements) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    logger.error("Error closing statement: {}", e.getMessage());
                }
            }
        }
        
        if (connection != null) {
            dbConnection.releaseConnection(connection);
        }
    }
}
