package com.bankease.models;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Customer class representing a banking customer.
 * Extends User class and provides customer-specific functionality.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class Customer extends User {
    
    private String customerId;
    private CustomerType customerType;
    private LocalDateTime dateOfBirth;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private boolean isVerified;
    private int failedLoginAttempts;
    private LocalDateTime lastFailedLogin;
    
    /**
     * Enumeration of customer types.
     */
    public enum CustomerType {
        INDIVIDUAL,
        BUSINESS,
        PREMIUM,
        STUDENT
    }
    
    /**
     * Default constructor for Customer.
     */
    public Customer() {
        super();
        setRole(UserRole.CUSTOMER);
        this.customerType = CustomerType.INDIVIDUAL;
        this.isVerified = false;
        this.failedLoginAttempts = 0;
    }
    
    /**
     * Constructor with basic customer information.
     * 
     * @param username the username for login
     * @param email the customer's email address
     * @param firstName the customer's first name
     * @param lastName the customer's last name
     * @param customerType the type of customer
     */
    public Customer(String username, String email, String firstName, String lastName, CustomerType customerType) {
        super(username, email, firstName, lastName, UserRole.CUSTOMER);
        this.customerType = customerType;
        this.isVerified = false;
        this.failedLoginAttempts = 0;
    }
    
    /**
     * Full constructor with all customer details.
     * 
     * @param userId the unique user identifier
     * @param username the username for login
     * @param email the customer's email address
     * @param hashedPassword the hashed password
     * @param firstName the customer's first name
     * @param lastName the customer's last name
     * @param phoneNumber the customer's phone number
     * @param customerType the type of customer
     * @param dateOfBirth the customer's date of birth
     * @param address the customer's address
     */
    public Customer(String userId, String username, String email, String hashedPassword,
                   String firstName, String lastName, String phoneNumber, CustomerType customerType,
                   LocalDateTime dateOfBirth, String address) {
        super(userId, username, email, hashedPassword, firstName, lastName, phoneNumber, UserRole.CUSTOMER);
        this.customerType = customerType;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.isVerified = false;
        this.failedLoginAttempts = 0;
    }
    
    // Getters and Setters
    
    /**
     * Gets the unique customer identifier.
     * 
     * @return the customer ID
     */
    public String getCustomerId() {
        return customerId;
    }
    
    /**
     * Sets the unique customer identifier.
     * 
     * @param customerId the customer ID to set
     */
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    
    /**
     * Gets the customer type.
     * 
     * @return the customer type
     */
    public CustomerType getCustomerType() {
        return customerType;
    }
    
    /**
     * Sets the customer type.
     * 
     * @param customerType the customer type to set
     */
    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }
    
    /**
     * Gets the customer's date of birth.
     * 
     * @return the date of birth
     */
    public LocalDateTime getDateOfBirth() {
        return dateOfBirth;
    }
    
    /**
     * Sets the customer's date of birth.
     * 
     * @param dateOfBirth the date of birth to set
     */
    public void setDateOfBirth(LocalDateTime dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    /**
     * Gets the customer's address.
     * 
     * @return the address
     */
    public String getAddress() {
        return address;
    }
    
    /**
     * Sets the customer's address.
     * 
     * @param address the address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }
    
    /**
     * Gets the customer's city.
     * 
     * @return the city
     */
    public String getCity() {
        return city;
    }
    
    /**
     * Sets the customer's city.
     * 
     * @param city the city to set
     */
    public void setCity(String city) {
        this.city = city;
    }
    
    /**
     * Gets the customer's state.
     * 
     * @return the state
     */
    public String getState() {
        return state;
    }
    
    /**
     * Sets the customer's state.
     * 
     * @param state the state to set
     */
    public void setState(String state) {
        this.state = state;
    }
    
    /**
     * Gets the customer's zip code.
     * 
     * @return the zip code
     */
    public String getZipCode() {
        return zipCode;
    }
    
    /**
     * Sets the customer's zip code.
     * 
     * @param zipCode the zip code to set
     */
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
    
    /**
     * Gets the customer's country.
     * 
     * @return the country
     */
    public String getCountry() {
        return country;
    }
    
    /**
     * Sets the customer's country.
     * 
     * @param country the country to set
     */
    public void setCountry(String country) {
        this.country = country;
    }
    
    /**
     * Gets the full address of the customer.
     * 
     * @return the full address
     */
    public String getFullAddress() {
        StringBuilder fullAddress = new StringBuilder();
        if (address != null && !address.isEmpty()) {
            fullAddress.append(address);
        }
        if (city != null && !city.isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(", ");
            fullAddress.append(city);
        }
        if (state != null && !state.isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(", ");
            fullAddress.append(state);
        }
        if (zipCode != null && !zipCode.isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(" ");
            fullAddress.append(zipCode);
        }
        if (country != null && !country.isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(", ");
            fullAddress.append(country);
        }
        return fullAddress.toString();
    }
    
    /**
     * Checks if the customer account is verified.
     * 
     * @return true if the account is verified
     */
    public boolean isVerified() {
        return isVerified;
    }
    
    /**
     * Sets the verification status of the customer account.
     * 
     * @param verified the verification status to set
     */
    public void setVerified(boolean verified) {
        isVerified = verified;
    }
    
    /**
     * Gets the number of failed login attempts.
     * 
     * @return the number of failed login attempts
     */
    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }
    
    /**
     * Sets the number of failed login attempts.
     * 
     * @param failedLoginAttempts the number of failed login attempts to set
     */
    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }
    
    /**
     * Gets the timestamp of the last failed login.
     * 
     * @return the last failed login timestamp
     */
    public LocalDateTime getLastFailedLogin() {
        return lastFailedLogin;
    }
    
    /**
     * Sets the timestamp of the last failed login.
     * 
     * @param lastFailedLogin the last failed login timestamp to set
     */
    public void setLastFailedLogin(LocalDateTime lastFailedLogin) {
        this.lastFailedLogin = lastFailedLogin;
    }
    
    /**
     * Increments the failed login attempts counter.
     */
    public void incrementFailedLoginAttempts() {
        this.failedLoginAttempts++;
        this.lastFailedLogin = LocalDateTime.now();
    }
    
    /**
     * Resets the failed login attempts counter.
     */
    public void resetFailedLoginAttempts() {
        this.failedLoginAttempts = 0;
        this.lastFailedLogin = null;
    }
    
    /**
     * Checks if the customer account is locked due to too many failed login attempts.
     * 
     * @return true if the account is locked
     */
    public boolean isAccountLocked() {
        return failedLoginAttempts >= 5;
    }
    
    /**
     * Gets the customer's age based on date of birth.
     * 
     * @return the customer's age, or -1 if date of birth is not set
     */
    public int getAge() {
        if (dateOfBirth == null) {
            return -1;
        }
        LocalDateTime now = LocalDateTime.now();
        int age = now.getYear() - dateOfBirth.getYear();
        if (now.getMonthValue() < dateOfBirth.getMonthValue() || 
            (now.getMonthValue() == dateOfBirth.getMonthValue() && 
             now.getDayOfMonth() < dateOfBirth.getDayOfMonth())) {
            age--;
        }
        return age;
    }
    
    /**
     * Checks if the customer is eligible for premium services.
     * 
     * @return true if the customer is eligible for premium services
     */
    public boolean isEligibleForPremium() {
        return getTotalBalance() >= 10000.0 && isVerified();
    }
    
    /**
     * Gets the maximum number of accounts allowed for this customer type.
     * 
     * @return the maximum number of accounts
     */
    public int getMaxAccountsAllowed() {
        switch (customerType) {
            case PREMIUM:
                return 10;
            case BUSINESS:
                return 5;
            case STUDENT:
                return 2;
            case INDIVIDUAL:
            default:
                return 3;
        }
    }
    
    /**
     * Checks if the customer can open a new account.
     * 
     * @return true if the customer can open a new account
     */
    public boolean canOpenNewAccount() {
        return getAccountCount() < getMaxAccountsAllowed();
    }
    
    @Override
    public String getUserType() {
        return "Customer";
    }
    
    @Override
    public String getCapabilities() {
        StringBuilder capabilities = new StringBuilder();
        capabilities.append("Banking operations: Deposit, Withdraw, Transfer, View Balance, Transaction History");
        
        if (customerType == CustomerType.PREMIUM) {
            capabilities.append(", Premium services: Priority support, Higher limits, Investment options");
        } else if (customerType == CustomerType.BUSINESS) {
            capabilities.append(", Business services: Multiple accounts, Business loans, Merchant services");
        }
        
        return capabilities.toString();
    }
    
    @Override
    public String toString() {
        return String.format("Customer{customerId='%s', username='%s', fullName='%s', type=%s, verified=%s, accountCount=%d}",
                           customerId, getUsername(), getFullName(), customerType, isVerified, getAccountCount());
    }
}
