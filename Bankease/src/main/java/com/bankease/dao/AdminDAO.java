package com.bankease.dao;

import com.bankease.models.Admin;
import com.bankease.utils.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Admin operations.
 * Handles all database interactions related to admin users.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class AdminDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminDAO.class);
    private final DatabaseConnection dbConnection;
    
    public AdminDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Creates a new admin in the database.
     * 
     * @param admin the admin to create
     * @return true if the admin was created successfully
     */
    public boolean createAdmin(Admin admin) {
        String sql = "INSERT INTO admins (admin_id, user_id, admin_level, department, hire_date, " +
                    "supervisor_id, total_actions_performed, last_action_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, admin.getAdminId());
            pstmt.setString(2, admin.getUserId());
            pstmt.setString(3, admin.getAdminLevel().name());
            pstmt.setString(4, admin.getDepartment());
            pstmt.setTimestamp(5, admin.getHireDate() != null ? 
                              Timestamp.valueOf(admin.getHireDate()) : null);
            pstmt.setString(6, admin.getSupervisorId());
            pstmt.setInt(7, admin.getTotalActionsPerformed());
            pstmt.setTimestamp(8, admin.getLastActionTime() != null ? 
                              Timestamp.valueOf(admin.getLastActionTime()) : null);
            
            int rowsAffected = pstmt.executeUpdate();
            logger.info("Created admin: {}", admin.getAdminId());
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error creating admin: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Retrieves an admin by their admin ID.
     * 
     * @param adminId the admin ID to search for
     * @return Optional containing the admin if found
     */
    public Optional<Admin> getAdminById(String adminId) {
        String sql = "SELECT a.*, u.* FROM admins a " +
                    "JOIN users u ON a.user_id = u.user_id " +
                    "WHERE a.admin_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, adminId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Admin admin = mapResultSetToAdmin(rs);
                    logger.debug("Retrieved admin by ID: {}", adminId);
                    return Optional.of(admin);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving admin by ID: {}", e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Retrieves an admin by their user ID.
     * 
     * @param userId the user ID to search for
     * @return Optional containing the admin if found
     */
    public Optional<Admin> getAdminByUserId(String userId) {
        String sql = "SELECT a.*, u.* FROM admins a " +
                    "JOIN users u ON a.user_id = u.user_id " +
                    "WHERE a.user_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Admin admin = mapResultSetToAdmin(rs);
                    logger.debug("Retrieved admin by user ID: {}", userId);
                    return Optional.of(admin);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving admin by user ID: {}", e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Retrieves an admin by their username.
     * 
     * @param username the username to search for
     * @return Optional containing the admin if found
     */
    public Optional<Admin> getAdminByUsername(String username) {
        String sql = "SELECT a.*, u.* FROM admins a " +
                    "JOIN users u ON a.user_id = u.user_id " +
                    "WHERE u.username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Admin admin = mapResultSetToAdmin(rs);
                    logger.debug("Retrieved admin by username: {}", username);
                    return Optional.of(admin);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving admin by username: {}", e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Retrieves all admins in the system.
     * 
     * @return list of all admins
     */
    public List<Admin> getAllAdmins() {
        String sql = "SELECT a.*, u.* FROM admins a " +
                    "JOIN users u ON a.user_id = u.user_id " +
                    "ORDER BY a.hire_date DESC";
        List<Admin> admins = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Admin admin = mapResultSetToAdmin(rs);
                admins.add(admin);
            }
            
            logger.debug("Retrieved {} total admins", admins.size());
            
        } catch (SQLException e) {
            logger.error("Error retrieving all admins: {}", e.getMessage());
        }
        
        return admins;
    }
    
    /**
     * Retrieves admins by department.
     * 
     * @param department the department to filter by
     * @return list of admins in the specified department
     */
    public List<Admin> getAdminsByDepartment(String department) {
        String sql = "SELECT a.*, u.* FROM admins a " +
                    "JOIN users u ON a.user_id = u.user_id " +
                    "WHERE a.department = ? ORDER BY a.hire_date DESC";
        List<Admin> admins = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, department);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Admin admin = mapResultSetToAdmin(rs);
                    admins.add(admin);
                }
            }
            
            logger.debug("Retrieved {} admins from department: {}", admins.size(), department);
            
        } catch (SQLException e) {
            logger.error("Error retrieving admins by department: {}", e.getMessage());
        }
        
        return admins;
    }
    
    /**
     * Retrieves admins by admin level.
     * 
     * @param adminLevel the admin level to filter by
     * @return list of admins with the specified level
     */
    public List<Admin> getAdminsByLevel(Admin.AdminLevel adminLevel) {
        String sql = "SELECT a.*, u.* FROM admins a " +
                    "JOIN users u ON a.user_id = u.user_id " +
                    "WHERE a.admin_level = ? ORDER BY a.hire_date DESC";
        List<Admin> admins = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, adminLevel.name());
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Admin admin = mapResultSetToAdmin(rs);
                    admins.add(admin);
                }
            }
            
            logger.debug("Retrieved {} admins with level: {}", admins.size(), adminLevel);
            
        } catch (SQLException e) {
            logger.error("Error retrieving admins by level: {}", e.getMessage());
        }
        
        return admins;
    }
    
    /**
     * Updates an admin in the database.
     * 
     * @param admin the admin to update
     * @return true if the admin was updated successfully
     */
    public boolean updateAdmin(Admin admin) {
        String sql = "UPDATE admins SET admin_level = ?, department = ?, supervisor_id = ?, " +
                    "total_actions_performed = ?, last_action_time = ? WHERE admin_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, admin.getAdminLevel().name());
            pstmt.setString(2, admin.getDepartment());
            pstmt.setString(3, admin.getSupervisorId());
            pstmt.setInt(4, admin.getTotalActionsPerformed());
            pstmt.setTimestamp(5, admin.getLastActionTime() != null ? 
                              Timestamp.valueOf(admin.getLastActionTime()) : null);
            pstmt.setString(6, admin.getAdminId());
            
            int rowsAffected = pstmt.executeUpdate();
            logger.info("Updated admin: {}", admin.getAdminId());
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating admin: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Updates the admin level of an admin.
     * 
     * @param adminId the admin ID
     * @param adminLevel the new admin level
     * @return true if the admin level was updated successfully
     */
    public boolean updateAdminLevel(String adminId, Admin.AdminLevel adminLevel) {
        String sql = "UPDATE admins SET admin_level = ? WHERE admin_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, adminLevel.name());
            pstmt.setString(2, adminId);
            
            int rowsAffected = pstmt.executeUpdate();
            logger.info("Updated admin level for {}: {}", adminId, adminLevel);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating admin level: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Updates the department of an admin.
     * 
     * @param adminId the admin ID
     * @param department the new department
     * @return true if the department was updated successfully
     */
    public boolean updateAdminDepartment(String adminId, String department) {
        String sql = "UPDATE admins SET department = ? WHERE admin_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, department);
            pstmt.setString(2, adminId);
            
            int rowsAffected = pstmt.executeUpdate();
            logger.info("Updated department for admin {}: {}", adminId, department);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error updating admin department: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Increments the action counter for an admin.
     * 
     * @param adminId the admin ID
     * @return true if the action counter was updated successfully
     */
    public boolean incrementActionCounter(String adminId) {
        String sql = "UPDATE admins SET total_actions_performed = total_actions_performed + 1, " +
                    "last_action_time = ? WHERE admin_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setString(2, adminId);
            
            int rowsAffected = pstmt.executeUpdate();
            logger.debug("Incremented action counter for admin: {}", adminId);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error incrementing action counter: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Deletes an admin from the database.
     * 
     * @param adminId the admin ID to delete
     * @return true if the admin was deleted successfully
     */
    public boolean deleteAdmin(String adminId) {
        String sql = "DELETE FROM admins WHERE admin_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, adminId);
            
            int rowsAffected = pstmt.executeUpdate();
            logger.info("Deleted admin: {}", adminId);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.error("Error deleting admin: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets the total number of admins in the system.
     * 
     * @return the total number of admins
     */
    public int getTotalAdminCount() {
        String sql = "SELECT COUNT(*) FROM admins";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            logger.error("Error getting total admin count: {}", e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Gets the total number of admins by department.
     * 
     * @param department the department to count
     * @return the number of admins in the department
     */
    public int getAdminCountByDepartment(String department) {
        String sql = "SELECT COUNT(*) FROM admins WHERE department = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, department);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error getting admin count by department: {}", e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Gets the total number of admins by level.
     * 
     * @param adminLevel the admin level to count
     * @return the number of admins with the specified level
     */
    public int getAdminCountByLevel(Admin.AdminLevel adminLevel) {
        String sql = "SELECT COUNT(*) FROM admins WHERE admin_level = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, adminLevel.name());
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error getting admin count by level: {}", e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Gets the most active admin (highest action count).
     * 
     * @return Optional containing the most active admin
     */
    public Optional<Admin> getMostActiveAdmin() {
        String sql = "SELECT a.*, u.* FROM admins a " +
                    "JOIN users u ON a.user_id = u.user_id " +
                    "ORDER BY a.total_actions_performed DESC LIMIT 1";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                Admin admin = mapResultSetToAdmin(rs);
                logger.debug("Retrieved most active admin: {}", admin.getAdminId());
                return Optional.of(admin);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving most active admin: {}", e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Maps a ResultSet to an Admin object.
     * 
     * @param rs the ResultSet to map
     * @return the mapped Admin object
     * @throws SQLException if a database error occurs
     */
    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        
        // Set admin-specific fields
        admin.setAdminId(rs.getString("admin_id"));
        admin.setUserId(rs.getString("user_id"));
        admin.setAdminLevel(Admin.AdminLevel.valueOf(rs.getString("admin_level")));
        admin.setDepartment(rs.getString("department"));
        
        Timestamp hireDate = rs.getTimestamp("hire_date");
        if (hireDate != null) {
            admin.setHireDate(hireDate.toLocalDateTime());
        }
        
        admin.setSupervisorId(rs.getString("supervisor_id"));
        admin.setTotalActionsPerformed(rs.getInt("total_actions_performed"));
        
        Timestamp lastActionTime = rs.getTimestamp("last_action_time");
        if (lastActionTime != null) {
            admin.setLastActionTime(lastActionTime.toLocalDateTime());
        }
        
        // Set user fields
        admin.setUsername(rs.getString("username"));
        admin.setEmail(rs.getString("email"));
        admin.setHashedPassword(rs.getString("hashed_password"));
        admin.setFirstName(rs.getString("first_name"));
        admin.setLastName(rs.getString("last_name"));
        admin.setPhoneNumber(rs.getString("phone_number"));
        
        Timestamp dateCreated = rs.getTimestamp("date_created");
        if (dateCreated != null) {
            admin.setDateCreated(dateCreated.toLocalDateTime());
        }
        
        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            admin.setLastLogin(lastLogin.toLocalDateTime());
        }
        
        admin.setActive(rs.getBoolean("is_active"));
        admin.setRole(Admin.UserRole.valueOf(rs.getString("role")));
        
        return admin;
    }
}
