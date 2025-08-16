package com.bankease.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Base class representing a user in the banking system.
 * Implements encapsulation and provides foundation for different user types.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public abstract class User {
    
    // Encapsulated fields with private access
    private String userId;
    private String username;
    private String email;
    private String hashedPassword;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private LocalDateTime dateCreated;
    private LocalDateTime lastLogin;
    private boolean isActive;
    private UserRole role;
    private List<BankAccount> accounts;
    
    /**
     * Enumeration of user roles in the system.
     */
    public enum UserRole {
        CUSTOMER,
        ADMIN,
        MANAGER
    }
    
    /**
     * Default constructor for User.
     */
    public User() {
        this.dateCreated = LocalDateTime.now();
        this.isActive = true;
        this.accounts = new ArrayList<>();
    }
    
    /**
     * Constructor with basic user information.
     * 
     * @param username the username for login
     * @param email the user's email address
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param role the user's role in the system
     */
    public User(String username, String email, String firstName, String lastName, UserRole role) {
        this();
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }
    
    /**
     * Full constructor with all user details.
     * 
     * @param userId the unique user identifier
     * @param username the username for login
     * @param email the user's email address
     * @param hashedPassword the hashed password
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param phoneNumber the user's phone number
     * @param role the user's role in the system
     */
    public User(String userId, String username, String email, String hashedPassword,
                String firstName, String lastName, String phoneNumber, UserRole role) {
        this(username, email, firstName, lastName, role);
        this.userId = userId;
        this.hashedPassword = hashedPassword;
        this.phoneNumber = phoneNumber;
    }
    
    // Getters and Setters with proper encapsulation
    
    /**
     * Gets the unique user identifier.
     * 
     * @return the user ID
     */
    public String getUserId() {
        return userId;
    }
    
    /**
     * Sets the unique user identifier.
     * 
     * @param userId the user ID to set
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    /**
     * Gets the username for login.
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Sets the username for login.
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Gets the user's email address.
     * 
     * @return the email address
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Sets the user's email address.
     * 
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Gets the hashed password.
     * 
     * @return the hashed password
     */
    public String getHashedPassword() {
        return hashedPassword;
    }
    
    /**
     * Sets the hashed password.
     * 
     * @param hashedPassword the hashed password to set
     */
    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
    
    /**
     * Gets the user's first name.
     * 
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * Sets the user's first name.
     * 
     * @param firstName the first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    /**
     * Gets the user's last name.
     * 
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * Sets the user's last name.
     * 
     * @param lastName the last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    /**
     * Gets the user's full name.
     * 
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Gets the user's phone number.
     * 
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    /**
     * Sets the user's phone number.
     * 
     * @param phoneNumber the phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    /**
     * Gets the date when the user was created.
     * 
     * @return the creation date
     */
    public LocalDateTime getDateCreated() {
        return dateCreated;
    }
    
    /**
     * Sets the date when the user was created.
     * 
     * @param dateCreated the creation date to set
     */
    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }
    
    /**
     * Gets the last login timestamp.
     * 
     * @return the last login time
     */
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
    
    /**
     * Sets the last login timestamp.
     * 
     * @param lastLogin the last login time to set
     */
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    /**
     * Checks if the user account is active.
     * 
     * @return true if the account is active
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Sets the active status of the user account.
     * 
     * @param active the active status to set
     */
    public void setActive(boolean active) {
        isActive = active;
    }
    
    /**
     * Gets the user's role in the system.
     * 
     * @return the user role
     */
    public UserRole getRole() {
        return role;
    }
    
    /**
     * Sets the user's role in the system.
     * 
     * @param role the role to set
     */
    public void setRole(UserRole role) {
        this.role = role;
    }
    
    /**
     * Gets the list of bank accounts associated with this user.
     * 
     * @return the list of bank accounts
     */
    public List<BankAccount> getAccounts() {
        return new ArrayList<>(accounts); // Return a copy for encapsulation
    }
    
    /**
     * Sets the list of bank accounts for this user.
     * 
     * @param accounts the list of bank accounts to set
     */
    public void setAccounts(List<BankAccount> accounts) {
        this.accounts = new ArrayList<>(accounts);
    }
    
    /**
     * Adds a bank account to the user's account list.
     * 
     * @param account the account to add
     */
    public void addAccount(BankAccount account) {
        if (account != null && !accounts.contains(account)) {
            accounts.add(account);
        }
    }
    
    /**
     * Removes a bank account from the user's account list.
     * 
     * @param account the account to remove
     * @return true if the account was removed
     */
    public boolean removeAccount(BankAccount account) {
        return accounts.remove(account);
    }
    
    /**
     * Gets the total balance across all user accounts.
     * 
     * @return the total balance
     */
    public double getTotalBalance() {
        return accounts.stream()
                      .mapToDouble(BankAccount::getBalance)
                      .sum();
    }
    
    /**
     * Gets the number of accounts owned by this user.
     * 
     * @return the number of accounts
     */
    public int getAccountCount() {
        return accounts.size();
    }
    
    /**
     * Checks if the user has admin privileges.
     * 
     * @return true if the user is an admin
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN || role == UserRole.MANAGER;
    }
    
    /**
     * Updates the last login timestamp to current time.
     */
    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }
    
    /**
     * Abstract method that must be implemented by subclasses.
     * Defines the specific behavior for each user type.
     * 
     * @return a string describing the user type
     */
    public abstract String getUserType();
    
    /**
     * Abstract method for user-specific operations.
     * 
     * @return a string describing user capabilities
     */
    public abstract String getCapabilities();
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return Objects.equals(userId, user.userId) && 
               Objects.equals(username, user.username) &&
               Objects.equals(email, user.email);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId, username, email);
    }
    
    @Override
    public String toString() {
        return String.format("User{userId='%s', username='%s', fullName='%s', role=%s, active=%s, accountCount=%d}",
                           userId, username, getFullName(), role, isActive, getAccountCount());
    }
}
