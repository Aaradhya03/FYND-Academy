package com.bankease.services;

import com.bankease.models.*;
import com.bankease.dao.UserDAO;
import com.bankease.exceptions.*;
import com.bankease.utils.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * UserService class for user management operations.
 * Handles authentication, registration, and user-related business logic.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    private final UserDAO userDAO;
    
    /**
     * Constructor for UserService.
     */
    public UserService() {
        this.userDAO = new UserDAO();
    }
    
    /**
     * Authenticates a customer user.
     * 
     * @param username the username
     * @param password the password
     * @return the authenticated customer
     * @throws AuthenticationException if authentication fails
     */
    public Customer authenticateCustomer(String username, String password) throws AuthenticationException {
        try {
            logger.debug("Attempting to authenticate customer: {}", username);
            
            // Validate input
            if (username == null || username.trim().isEmpty()) {
                throw new AuthenticationException("Username cannot be empty", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_USERNAME);
            }
            
            if (password == null || password.trim().isEmpty()) {
                throw new AuthenticationException("Password cannot be empty", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_PASSWORD);
            }
            
            // Find customer by username
            Optional<Customer> customerOpt = userDAO.findCustomerByUsername(username);
            if (customerOpt.isEmpty()) {
                logger.warn("Customer not found: {}", username);
                throw new AuthenticationException("Invalid username or password", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_USERNAME);
            }
            
            Customer customer = customerOpt.get();
            
            // Check if account is active
            if (!customer.isActive()) {
                logger.warn("Inactive customer account: {}", username);
                throw new AuthenticationException("Account is inactive", username, 
                    AuthenticationException.AuthenticationErrorType.ACCOUNT_LOCKED);
            }
            
            // Check if account is locked due to failed attempts
            if (customer.isAccountLocked()) {
                logger.warn("Locked customer account: {}", username);
                throw new AuthenticationException("Account is locked due to multiple failed login attempts", username, 
                    AuthenticationException.AuthenticationErrorType.ACCOUNT_LOCKED);
            }
            
            // Verify password
            if (!PasswordUtil.verifyPassword(password, customer.getHashedPassword())) {
                customer.incrementFailedLoginAttempts();
                userDAO.updateCustomer(customer);
                logger.warn("Failed login attempt for customer: {}", username);
                throw new AuthenticationException("Invalid username or password", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_PASSWORD);
            }
            
            // Reset failed login attempts on successful login
            customer.resetFailedLoginAttempts();
            customer.updateLastLogin();
            userDAO.updateCustomer(customer);
            
            logger.info("Customer authenticated successfully: {}", username);
            return customer;
            
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error during customer authentication: {}", e.getMessage(), e);
            throw new AuthenticationException("Authentication failed due to system error", username, 
                AuthenticationException.AuthenticationErrorType.SYSTEM_ERROR);
        }
    }
    
    /**
     * Authenticates an admin user.
     * 
     * @param username the username
     * @param password the password
     * @return the authenticated admin
     * @throws AuthenticationException if authentication fails
     */
    public Admin authenticateAdmin(String username, String password) throws AuthenticationException {
        try {
            logger.debug("Attempting to authenticate admin: {}", username);
            
            // Validate input
            if (username == null || username.trim().isEmpty()) {
                throw new AuthenticationException("Username cannot be empty", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_USERNAME);
            }
            
            if (password == null || password.trim().isEmpty()) {
                throw new AuthenticationException("Password cannot be empty", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_PASSWORD);
            }
            
            // Find admin by username
            Optional<Admin> adminOpt = userDAO.findAdminByUsername(username);
            if (adminOpt.isEmpty()) {
                logger.warn("Admin not found: {}", username);
                throw new AuthenticationException("Invalid username or password", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_USERNAME);
            }
            
            Admin admin = adminOpt.get();
            
            // Check if account is active
            if (!admin.isActive()) {
                logger.warn("Inactive admin account: {}", username);
                throw new AuthenticationException("Account is inactive", username, 
                    AuthenticationException.AuthenticationErrorType.ACCOUNT_LOCKED);
            }
            
            // Verify password
            if (!PasswordUtil.verifyPassword(password, admin.getHashedPassword())) {
                logger.warn("Failed login attempt for admin: {}", username);
                throw new AuthenticationException("Invalid username or password", username, 
                    AuthenticationException.AuthenticationErrorType.INVALID_PASSWORD);
            }
            
            // Update last login
            admin.updateLastLogin();
            userDAO.updateAdmin(admin);
            
            logger.info("Admin authenticated successfully: {}", username);
            return admin;
            
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error during admin authentication: {}", e.getMessage(), e);
            throw new AuthenticationException("Authentication failed due to system error", username, 
                AuthenticationException.AuthenticationErrorType.SYSTEM_ERROR);
        }
    }
    
    /**
     * Registers a new customer.
     * 
     * @param username the username
     * @param email the email
     * @param firstName the first name
     * @param lastName the last name
     * @param phoneNumber the phone number
     * @param customerType the customer type
     * @param password the password
     * @return the registered customer
     * @throws IllegalArgumentException if validation fails
     */
    public Customer registerCustomer(String username, String email, String firstName, String lastName, 
                                   String phoneNumber, Customer.CustomerType customerType, String password) {
        try {
            logger.debug("Attempting to register customer: {}", username);
            
            // Validate input
            validateRegistrationInput(username, email, firstName, lastName, password);
            
            // Check if username already exists
            if (userDAO.findCustomerByUsername(username).isPresent()) {
                throw new IllegalArgumentException("Username already exists: " + username);
            }
            
            // Check if email already exists
            if (userDAO.findUserByEmail(email).isPresent()) {
                throw new IllegalArgumentException("Email already exists: " + email);
            }
            
            // Hash password
            String hashedPassword = PasswordUtil.hashPassword(password);
            
            // Create customer
            Customer customer = new Customer();
            customer.setUsername(username);
            customer.setEmail(email);
            customer.setFirstName(firstName);
            customer.setLastName(lastName);
            customer.setPhoneNumber(phoneNumber);
            customer.setCustomerType(customerType);
            customer.setHashedPassword(hashedPassword);
            customer.setVerified(false);
            
            // Save customer
            Customer savedCustomer = userDAO.saveCustomer(customer);
            
            logger.info("Customer registered successfully: {}", username);
            return savedCustomer;
            
        } catch (Exception e) {
            logger.error("Error during customer registration: {}", e.getMessage(), e);
            throw new RuntimeException("Customer registration failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Updates customer information.
     * 
     * @param customer the customer to update
     * @return the updated customer
     */
    public Customer updateCustomer(Customer customer) {
        try {
            logger.debug("Updating customer: {}", customer.getUsername());
            
            Customer updatedCustomer = userDAO.updateCustomer(customer);
            logger.info("Customer updated successfully: {}", customer.getUsername());
            return updatedCustomer;
            
        } catch (Exception e) {
            logger.error("Error updating customer: {}", e.getMessage(), e);
            throw new RuntimeException("Customer update failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets a customer by ID.
     * 
     * @param customerId the customer ID
     * @return the customer, or empty if not found
     */
    public Optional<Customer> getCustomerById(String customerId) {
        try {
            return userDAO.findCustomerById(customerId);
        } catch (Exception e) {
            logger.error("Error getting customer by ID: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Gets a customer by username.
     * 
     * @param username the username
     * @return the customer, or empty if not found
     */
    public Optional<Customer> getCustomerByUsername(String username) {
        try {
            return userDAO.findCustomerByUsername(username);
        } catch (Exception e) {
            logger.error("Error getting customer by username: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Gets all customers.
     * 
     * @return list of all customers
     */
    public List<Customer> getAllCustomers() {
        try {
            return userDAO.findAllCustomers();
        } catch (Exception e) {
            logger.error("Error getting all customers: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve customers: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets an admin by ID.
     * 
     * @param adminId the admin ID
     * @return the admin, or empty if not found
     */
    public Optional<Admin> getAdminById(String adminId) {
        try {
            return userDAO.findAdminById(adminId);
        } catch (Exception e) {
            logger.error("Error getting admin by ID: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Gets all admins.
     * 
     * @return list of all admins
     */
    public List<Admin> getAllAdmins() {
        try {
            return userDAO.findAllAdmins();
        } catch (Exception e) {
            logger.error("Error getting all admins: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve admins: " + e.getMessage(), e);
        }
    }
    
    /**
     * Deactivates a user account.
     * 
     * @param userId the user ID
     * @return true if successful
     */
    public boolean deactivateUser(String userId) {
        try {
            logger.debug("Deactivating user: {}", userId);
            
            boolean result = userDAO.deactivateUser(userId);
            if (result) {
                logger.info("User deactivated successfully: {}", userId);
            } else {
                logger.warn("Failed to deactivate user: {}", userId);
            }
            return result;
            
        } catch (Exception e) {
            logger.error("Error deactivating user: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Activates a user account.
     * 
     * @param userId the user ID
     * @return true if successful
     */
    public boolean activateUser(String userId) {
        try {
            logger.debug("Activating user: {}", userId);
            
            boolean result = userDAO.activateUser(userId);
            if (result) {
                logger.info("User activated successfully: {}", userId);
            } else {
                logger.warn("Failed to activate user: {}", userId);
            }
            return result;
            
        } catch (Exception e) {
            logger.error("Error activating user: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Changes a user's password.
     * 
     * @param userId the user ID
     * @param currentPassword the current password
     * @param newPassword the new password
     * @return true if successful
     * @throws AuthenticationException if current password is incorrect
     */
    public boolean changePassword(String userId, String currentPassword, String newPassword) throws AuthenticationException {
        try {
            logger.debug("Changing password for user: {}", userId);
            
            // Validate new password
            if (!PasswordUtil.isValidPassword(newPassword)) {
                throw new IllegalArgumentException("New password does not meet security requirements");
            }
            
            // Get user
            Optional<User> userOpt = userDAO.findUserById(userId);
            if (userOpt.isEmpty()) {
                throw new IllegalArgumentException("User not found: " + userId);
            }
            
            User user = userOpt.get();
            
            // Verify current password
            if (!PasswordUtil.verifyPassword(currentPassword, user.getHashedPassword())) {
                throw new AuthenticationException("Current password is incorrect", user.getUsername(), 
                    AuthenticationException.AuthenticationErrorType.INVALID_PASSWORD);
            }
            
            // Hash new password
            String hashedNewPassword = PasswordUtil.hashPassword(newPassword);
            user.setHashedPassword(hashedNewPassword);
            
            // Update user
            userDAO.updateUser(user);
            
            logger.info("Password changed successfully for user: {}", userId);
            return true;
            
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error changing password: {}", e.getMessage(), e);
            throw new RuntimeException("Password change failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Resets a user's password (admin function).
     * 
     * @param userId the user ID
     * @param newPassword the new password
     * @return true if successful
     */
    public boolean resetPassword(String userId, String newPassword) {
        try {
            logger.debug("Resetting password for user: {}", userId);
            
            // Validate new password
            if (!PasswordUtil.isValidPassword(newPassword)) {
                throw new IllegalArgumentException("New password does not meet security requirements");
            }
            
            // Get user
            Optional<User> userOpt = userDAO.findUserById(userId);
            if (userOpt.isEmpty()) {
                throw new IllegalArgumentException("User not found: " + userId);
            }
            
            User user = userOpt.get();
            
            // Hash new password
            String hashedNewPassword = PasswordUtil.hashPassword(newPassword);
            user.setHashedPassword(hashedNewPassword);
            
            // Update user
            userDAO.updateUser(user);
            
            logger.info("Password reset successfully for user: {}", userId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error resetting password: {}", e.getMessage(), e);
            throw new RuntimeException("Password reset failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Validates registration input.
     * 
     * @param username the username
     * @param email the email
     * @param firstName the first name
     * @param lastName the last name
     * @param password the password
     * @throws IllegalArgumentException if validation fails
     */
    private void validateRegistrationInput(String username, String email, String firstName, String lastName, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        
        if (!PasswordUtil.isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 3-20 characters long and contain only letters, numbers, and underscores");
        }
        
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        
        if (!PasswordUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }
        
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        
        if (!PasswordUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 4 characters long");
        }
        
        // Skip common password check for demo purposes
        // if (PasswordUtil.isCommonPassword(password)) {
        //     throw new IllegalArgumentException("Password is too common. Please choose a more secure password");
        // }
    }
}
