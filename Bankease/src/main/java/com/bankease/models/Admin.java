package com.bankease.models;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Admin class representing a banking system administrator.
 * Extends User class and provides administrative functionality.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class Admin extends User {
    
    private String adminId;
    private AdminLevel adminLevel;
    private String department;
    private LocalDateTime hireDate;
    private String supervisorId;
    private List<String> permissions;
    private int totalActionsPerformed;
    private LocalDateTime lastActionTime;
    
    /**
     * Enumeration of admin levels.
     */
    public enum AdminLevel {
        JUNIOR_ADMIN,
        SENIOR_ADMIN,
        SYSTEM_ADMIN,
        SUPER_ADMIN
    }
    
    /**
     * Default constructor for Admin.
     */
    public Admin() {
        super();
        setRole(UserRole.ADMIN);
        this.adminLevel = AdminLevel.JUNIOR_ADMIN;
        this.permissions = new java.util.ArrayList<>();
        this.totalActionsPerformed = 0;
    }
    
    /**
     * Constructor with basic admin information.
     * 
     * @param username the username for login
     * @param email the admin's email address
     * @param firstName the admin's first name
     * @param lastName the admin's last name
     * @param adminLevel the level of admin privileges
     * @param department the department the admin works in
     */
    public Admin(String username, String email, String firstName, String lastName, 
                AdminLevel adminLevel, String department) {
        super(username, email, firstName, lastName, UserRole.ADMIN);
        this.adminLevel = adminLevel;
        this.department = department;
        this.permissions = new java.util.ArrayList<>();
        this.totalActionsPerformed = 0;
        initializePermissions();
    }
    
    /**
     * Full constructor with all admin details.
     * 
     * @param userId the unique user identifier
     * @param username the username for login
     * @param email the admin's email address
     * @param hashedPassword the hashed password
     * @param firstName the admin's first name
     * @param lastName the admin's last name
     * @param phoneNumber the admin's phone number
     * @param adminLevel the level of admin privileges
     * @param department the department the admin works in
     * @param hireDate the date the admin was hired
     */
    public Admin(String userId, String username, String email, String hashedPassword,
                String firstName, String lastName, String phoneNumber, AdminLevel adminLevel,
                String department, LocalDateTime hireDate) {
        super(userId, username, email, hashedPassword, firstName, lastName, phoneNumber, UserRole.ADMIN);
        this.adminLevel = adminLevel;
        this.department = department;
        this.hireDate = hireDate;
        this.permissions = new java.util.ArrayList<>();
        this.totalActionsPerformed = 0;
        initializePermissions();
    }
    
    // Getters and Setters
    
    /**
     * Gets the unique admin identifier.
     * 
     * @return the admin ID
     */
    public String getAdminId() {
        return adminId;
    }
    
    /**
     * Sets the unique admin identifier.
     * 
     * @param adminId the admin ID to set
     */
    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }
    
    /**
     * Gets the admin level.
     * 
     * @return the admin level
     */
    public AdminLevel getAdminLevel() {
        return adminLevel;
    }
    
    /**
     * Sets the admin level.
     * 
     * @param adminLevel the admin level to set
     */
    public void setAdminLevel(AdminLevel adminLevel) {
        this.adminLevel = adminLevel;
        initializePermissions(); // Reinitialize permissions when level changes
    }
    
    /**
     * Gets the department the admin works in.
     * 
     * @return the department
     */
    public String getDepartment() {
        return department;
    }
    
    /**
     * Sets the department the admin works in.
     * 
     * @param department the department to set
     */
    public void setDepartment(String department) {
        this.department = department;
    }
    
    /**
     * Gets the date the admin was hired.
     * 
     * @return the hire date
     */
    public LocalDateTime getHireDate() {
        return hireDate;
    }
    
    /**
     * Sets the date the admin was hired.
     * 
     * @param hireDate the hire date to set
     */
    public void setHireDate(LocalDateTime hireDate) {
        this.hireDate = hireDate;
    }
    
    /**
     * Gets the supervisor's ID.
     * 
     * @return the supervisor ID
     */
    public String getSupervisorId() {
        return supervisorId;
    }
    
    /**
     * Sets the supervisor's ID.
     * 
     * @param supervisorId the supervisor ID to set
     */
    public void setSupervisorId(String supervisorId) {
        this.supervisorId = supervisorId;
    }
    
    /**
     * Gets the list of permissions granted to this admin.
     * 
     * @return the list of permissions
     */
    public List<String> getPermissions() {
        return new java.util.ArrayList<>(permissions); // Return a copy for encapsulation
    }
    
    /**
     * Sets the list of permissions for this admin.
     * 
     * @param permissions the list of permissions to set
     */
    public void setPermissions(List<String> permissions) {
        this.permissions = new java.util.ArrayList<>(permissions);
    }
    
    /**
     * Gets the total number of actions performed by this admin.
     * 
     * @return the total actions performed
     */
    public int getTotalActionsPerformed() {
        return totalActionsPerformed;
    }
    
    /**
     * Sets the total number of actions performed by this admin.
     * 
     * @param totalActionsPerformed the total actions performed to set
     */
    public void setTotalActionsPerformed(int totalActionsPerformed) {
        this.totalActionsPerformed = totalActionsPerformed;
    }
    
    /**
     * Gets the timestamp of the last action performed.
     * 
     * @return the last action timestamp
     */
    public LocalDateTime getLastActionTime() {
        return lastActionTime;
    }
    
    /**
     * Sets the timestamp of the last action performed.
     * 
     * @param lastActionTime the last action timestamp to set
     */
    public void setLastActionTime(LocalDateTime lastActionTime) {
        this.lastActionTime = lastActionTime;
    }
    
    /**
     * Adds a permission to the admin's permission list.
     * 
     * @param permission the permission to add
     */
    public void addPermission(String permission) {
        if (permission != null && !permissions.contains(permission)) {
            permissions.add(permission);
        }
    }
    
    /**
     * Removes a permission from the admin's permission list.
     * 
     * @param permission the permission to remove
     * @return true if the permission was removed
     */
    public boolean removePermission(String permission) {
        return permissions.remove(permission);
    }
    
    /**
     * Checks if the admin has a specific permission.
     * 
     * @param permission the permission to check
     * @return true if the admin has the permission
     */
    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }
    
    /**
     * Increments the action counter and updates the last action time.
     */
    public void recordAction() {
        this.totalActionsPerformed++;
        this.lastActionTime = LocalDateTime.now();
    }
    
    /**
     * Gets the admin's tenure in years.
     * 
     * @return the tenure in years, or -1 if hire date is not set
     */
    public int getTenureYears() {
        if (hireDate == null) {
            return -1;
        }
        LocalDateTime now = LocalDateTime.now();
        int years = now.getYear() - hireDate.getYear();
        if (now.getMonthValue() < hireDate.getMonthValue() || 
            (now.getMonthValue() == hireDate.getMonthValue() && 
             now.getDayOfMonth() < hireDate.getDayOfMonth())) {
            years--;
        }
        return years;
    }
    
    /**
     * Checks if the admin is a senior level admin.
     * 
     * @return true if the admin is senior level or higher
     */
    public boolean isSeniorAdmin() {
        return adminLevel == AdminLevel.SENIOR_ADMIN || 
               adminLevel == AdminLevel.SYSTEM_ADMIN || 
               adminLevel == AdminLevel.SUPER_ADMIN;
    }
    
    /**
     * Checks if the admin is a super admin with highest privileges.
     * 
     * @return true if the admin is a super admin
     */
    public boolean isSuperAdmin() {
        return adminLevel == AdminLevel.SUPER_ADMIN;
    }
    
    /**
     * Gets the maximum daily transaction limit for this admin level.
     * 
     * @return the maximum daily transaction limit
     */
    public double getMaxDailyTransactionLimit() {
        switch (adminLevel) {
            case SUPER_ADMIN:
                return Double.MAX_VALUE;
            case SYSTEM_ADMIN:
                return 1000000.0;
            case SENIOR_ADMIN:
                return 100000.0;
            case JUNIOR_ADMIN:
            default:
                return 10000.0;
        }
    }
    
    /**
     * Initializes permissions based on admin level.
     */
    private void initializePermissions() {
        permissions.clear();
        
        // Base permissions for all admins
        permissions.add("VIEW_USERS");
        permissions.add("VIEW_ACCOUNTS");
        permissions.add("VIEW_TRANSACTIONS");
        
        switch (adminLevel) {
            case SUPER_ADMIN:
                permissions.add("MANAGE_ADMINS");
                permissions.add("SYSTEM_CONFIGURATION");
                permissions.add("DELETE_USERS");
                permissions.add("DELETE_ACCOUNTS");
                // Fall through to SYSTEM_ADMIN permissions
            case SYSTEM_ADMIN:
                permissions.add("MANAGE_SYSTEM");
                permissions.add("FREEZE_ACCOUNTS");
                permissions.add("UNFREEZE_ACCOUNTS");
                permissions.add("VIEW_AUDIT_LOGS");
                permissions.add("MANAGE_PERMISSIONS");
                // Fall through to SENIOR_ADMIN permissions
            case SENIOR_ADMIN:
                permissions.add("APPROVE_LARGE_TRANSACTIONS");
                permissions.add("MANAGE_CUSTOMERS");
                permissions.add("VIEW_FINANCIAL_REPORTS");
                permissions.add("MANAGE_LOANS");
                // Fall through to JUNIOR_ADMIN permissions
            case JUNIOR_ADMIN:
                permissions.add("CREATE_ACCOUNTS");
                permissions.add("UPDATE_USER_INFO");
                permissions.add("VIEW_BASIC_REPORTS");
                break;
        }
    }
    
    @Override
    public String getUserType() {
        return "Administrator";
    }
    
    @Override
    public String getCapabilities() {
        StringBuilder capabilities = new StringBuilder();
        capabilities.append("Administrative operations: User management, Account management, System monitoring");
        
        if (isSuperAdmin()) {
            capabilities.append(", Super admin: Full system access, Admin management, System configuration");
        } else if (adminLevel == AdminLevel.SYSTEM_ADMIN) {
            capabilities.append(", System admin: System management, Security controls, Audit access");
        } else if (adminLevel == AdminLevel.SENIOR_ADMIN) {
            capabilities.append(", Senior admin: Customer management, Financial reports, Loan management");
        } else {
            capabilities.append(", Junior admin: Basic operations, User support, Account creation");
        }
        
        return capabilities.toString();
    }
    
    @Override
    public String toString() {
        return String.format("Admin{adminId='%s', username='%s', fullName='%s', level=%s, department='%s', actions=%d}",
                           adminId, getUsername(), getFullName(), adminLevel, department, totalActionsPerformed);
    }
}
