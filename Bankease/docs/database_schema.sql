-- BankEase Database Schema
-- MySQL 8.0+ compatible
-- Author: Aaradhya

-- Create database
CREATE DATABASE IF NOT EXISTS bankease;
USE bankease;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS admin_logs;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS bank_accounts;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS admins;
DROP TABLE IF EXISTS users;

-- Users table (base table for all users)
CREATE TABLE users (
    user_id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone_number VARCHAR(20),
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    role ENUM('CUSTOMER', 'ADMIN', 'MANAGER') NOT NULL,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_active (is_active)
);

-- Customers table (extends users)
CREATE TABLE customers (
    customer_id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    customer_type ENUM('INDIVIDUAL', 'BUSINESS', 'PREMIUM', 'STUDENT') DEFAULT 'INDIVIDUAL',
    date_of_birth DATE,
    address TEXT,
    city VARCHAR(50),
    state VARCHAR(50),
    zip_code VARCHAR(20),
    country VARCHAR(50) DEFAULT 'USA',
    is_verified BOOLEAN DEFAULT FALSE,
    failed_login_attempts INT DEFAULT 0,
    last_failed_login TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_customer_type (customer_type),
    INDEX idx_verified (is_verified),
    INDEX idx_user_id (user_id)
);

-- Admins table (extends users)
CREATE TABLE admins (
    admin_id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    admin_level ENUM('JUNIOR_ADMIN', 'SENIOR_ADMIN', 'SYSTEM_ADMIN', 'SUPER_ADMIN') DEFAULT 'JUNIOR_ADMIN',
    department VARCHAR(100),
    hire_date DATE,
    supervisor_id VARCHAR(36),
    total_actions_performed INT DEFAULT 0,
    last_action_time TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (supervisor_id) REFERENCES admins(admin_id) ON DELETE SET NULL,
    INDEX idx_admin_level (admin_level),
    INDEX idx_department (department),
    INDEX idx_user_id (user_id)
);

-- Bank accounts table
CREATE TABLE bank_accounts (
    account_id VARCHAR(36) PRIMARY KEY,
    account_number VARCHAR(50) UNIQUE NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    account_type ENUM('SAVINGS', 'CHECKING', 'FIXED_DEPOSIT', 'CURRENT', 'BUSINESS') NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    minimum_balance DECIMAL(15,2) DEFAULT 0.00,
    daily_transaction_limit DECIMAL(15,2) DEFAULT 10000.00,
    monthly_transaction_limit DECIMAL(15,2) DEFAULT 100000.00,
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_transaction_date TIMESTAMP NULL,
    status ENUM('ACTIVE', 'FROZEN', 'CLOSED', 'SUSPENDED', 'PENDING_VERIFICATION') DEFAULT 'PENDING_VERIFICATION',
    currency VARCHAR(3) DEFAULT 'USD',
    interest_rate DECIMAL(5,2) DEFAULT 0.00,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_account_number (account_number),
    INDEX idx_user_id (user_id),
    INDEX idx_account_type (account_type),
    INDEX idx_status (status),
    INDEX idx_balance (balance)
);

-- Transactions table
CREATE TABLE transactions (
    transaction_id VARCHAR(36) PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT', 'INTEREST', 'FEE', 'REFUND', 'PAYMENT') NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    description TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED', 'REVERSED') DEFAULT 'PENDING',
    reference_number VARCHAR(50) UNIQUE NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    balance_after_transaction DECIMAL(15,2),
    FOREIGN KEY (account_number) REFERENCES bank_accounts(account_number) ON DELETE CASCADE,
    INDEX idx_account_number (account_number),
    INDEX idx_transaction_type (transaction_type),
    INDEX idx_timestamp (timestamp),
    INDEX idx_status (status),
    INDEX idx_reference_number (reference_number),
    INDEX idx_amount (amount)
);

-- Admin logs table
CREATE TABLE admin_logs (
    log_id VARCHAR(36) PRIMARY KEY,
    admin_id VARCHAR(36) NOT NULL,
    action_type VARCHAR(100) NOT NULL,
    action_description TEXT,
    target_user_id VARCHAR(36),
    target_account_number VARCHAR(50),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent TEXT,
    FOREIGN KEY (admin_id) REFERENCES admins(admin_id) ON DELETE CASCADE,
    FOREIGN KEY (target_user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (target_account_number) REFERENCES bank_accounts(account_number) ON DELETE SET NULL,
    INDEX idx_admin_id (admin_id),
    INDEX idx_action_type (action_type),
    INDEX idx_timestamp (timestamp),
    INDEX idx_target_user (target_user_id)
);

-- Insert default admin user
INSERT INTO users (user_id, username, email, hashed_password, first_name, last_name, phone_number, role) 
VALUES (
    'admin-001',
    'admin',
    'admin@bankease.com',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj/RK.s5u.Ge', -- password: Admin@123
    'System',
    'Administrator',
    '+1-555-0001',
    'ADMIN'
);

INSERT INTO admins (admin_id, user_id, admin_level, department, hire_date) 
VALUES (
    'admin-001',
    'admin-001',
    'SUPER_ADMIN',
    'IT Department',
    CURDATE()
);

-- Create views for common queries

-- View for user account summary
CREATE VIEW user_account_summary AS
SELECT 
    u.user_id,
    u.username,
    u.first_name,
    u.last_name,
    u.email,
    u.role,
    COUNT(ba.account_id) as account_count,
    SUM(ba.balance) as total_balance,
    u.is_active,
    u.date_created
FROM users u
LEFT JOIN bank_accounts ba ON u.user_id = ba.user_id
GROUP BY u.user_id, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active, u.date_created;

-- View for transaction summary
CREATE VIEW transaction_summary AS
SELECT 
    t.transaction_id,
    t.account_number,
    t.transaction_type,
    t.amount,
    t.currency,
    t.timestamp,
    t.status,
    ba.account_type,
    u.username as account_owner
FROM transactions t
JOIN bank_accounts ba ON t.account_number = ba.account_number
JOIN users u ON ba.user_id = u.user_id;

-- View for admin activity summary
CREATE VIEW admin_activity_summary AS
SELECT 
    a.admin_id,
    u.username,
    u.first_name,
    u.last_name,
    a.admin_level,
    a.department,
    a.total_actions_performed,
    a.last_action_time,
    COUNT(al.log_id) as recent_actions
FROM admins a
JOIN users u ON a.user_id = u.user_id
LEFT JOIN admin_logs al ON a.admin_id = al.admin_id 
    AND al.timestamp >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
GROUP BY a.admin_id, u.username, u.first_name, u.last_name, a.admin_level, a.department, a.total_actions_performed, a.last_action_time;

-- Create stored procedures

-- Procedure to create a new customer account
DELIMITER //
CREATE PROCEDURE CreateCustomerAccount(
    IN p_username VARCHAR(50),
    IN p_email VARCHAR(100),
    IN p_password VARCHAR(255),
    IN p_first_name VARCHAR(50),
    IN p_last_name VARCHAR(50),
    IN p_phone_number VARCHAR(20),
    IN p_customer_type ENUM('INDIVIDUAL', 'BUSINESS', 'PREMIUM', 'STUDENT'),
    IN p_initial_balance DECIMAL(15,2)
)
BEGIN
    DECLARE v_user_id VARCHAR(36);
    DECLARE v_customer_id VARCHAR(36);
    DECLARE v_account_id VARCHAR(36);
    DECLARE v_account_number VARCHAR(50);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    
    START TRANSACTION;
    
    -- Generate UUIDs
    SET v_user_id = UUID();
    SET v_customer_id = UUID();
    SET v_account_id = UUID();
    SET v_account_number = CONCAT('ACC', UNIX_TIMESTAMP(), FLOOR(RAND() * 10000));
    
    -- Insert user
    INSERT INTO users (user_id, username, email, hashed_password, first_name, last_name, phone_number, role)
    VALUES (v_user_id, p_username, p_email, p_password, p_first_name, p_last_name, p_phone_number, 'CUSTOMER');
    
    -- Insert customer
    INSERT INTO customers (customer_id, user_id, customer_type)
    VALUES (v_customer_id, v_user_id, p_customer_type);
    
    -- Insert bank account
    INSERT INTO bank_accounts (account_id, account_number, user_id, account_type, balance, status)
    VALUES (v_account_id, v_account_number, v_user_id, 'SAVINGS', p_initial_balance, 'ACTIVE');
    
    -- If initial balance > 0, create initial deposit transaction
    IF p_initial_balance > 0 THEN
        INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, description, status, reference_number, balance_after_transaction)
        VALUES (UUID(), v_account_number, 'DEPOSIT', p_initial_balance, 'Initial account deposit', 'COMPLETED', 
                CONCAT('REF', UNIX_TIMESTAMP(), FLOOR(RAND() * 1000000)), p_initial_balance);
    END IF;
    
    COMMIT;
    
    SELECT v_user_id as user_id, v_customer_id as customer_id, v_account_id as account_id, v_account_number as account_number;
END //
DELIMITER ;

-- Procedure to process a transaction
DELIMITER //
CREATE PROCEDURE ProcessTransaction(
    IN p_account_number VARCHAR(50),
    IN p_transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT', 'INTEREST', 'FEE', 'REFUND', 'PAYMENT'),
    IN p_amount DECIMAL(15,2),
    IN p_description TEXT
)
BEGIN
    DECLARE v_current_balance DECIMAL(15,2);
    DECLARE v_new_balance DECIMAL(15,2);
    DECLARE v_minimum_balance DECIMAL(15,2);
    DECLARE v_transaction_id VARCHAR(36);
    DECLARE v_reference_number VARCHAR(50);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    
    START TRANSACTION;
    
    -- Get current account information
    SELECT balance, minimum_balance INTO v_current_balance, v_minimum_balance
    FROM bank_accounts 
    WHERE account_number = p_account_number AND status = 'ACTIVE'
    FOR UPDATE;
    
    IF v_current_balance IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Account not found or not active';
    END IF;
    
    -- Calculate new balance
    IF p_transaction_type IN ('DEPOSIT', 'TRANSFER_IN', 'INTEREST', 'REFUND') THEN
        SET v_new_balance = v_current_balance + p_amount;
    ELSE
        SET v_new_balance = v_current_balance - p_amount;
        
        -- Check minimum balance requirement
        IF v_new_balance < v_minimum_balance THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient funds';
        END IF;
    END IF;
    
    -- Generate transaction details
    SET v_transaction_id = UUID();
    SET v_reference_number = CONCAT('REF', UNIX_TIMESTAMP(), FLOOR(RAND() * 1000000));
    
    -- Update account balance
    UPDATE bank_accounts 
    SET balance = v_new_balance, last_transaction_date = NOW()
    WHERE account_number = p_account_number;
    
    -- Insert transaction record
    INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, description, status, reference_number, balance_after_transaction)
    VALUES (v_transaction_id, p_account_number, p_transaction_type, p_amount, p_description, 'COMPLETED', v_reference_number, v_new_balance);
    
    COMMIT;
    
    SELECT v_transaction_id as transaction_id, v_reference_number as reference_number, v_new_balance as new_balance;
END //
DELIMITER ;

-- Create indexes for better performance
CREATE INDEX idx_transactions_date_range ON transactions(timestamp, account_number);
CREATE INDEX idx_bank_accounts_user_status ON bank_accounts(user_id, status);
CREATE INDEX idx_users_created_date ON users(date_created);
CREATE INDEX idx_admin_logs_admin_date ON admin_logs(admin_id, timestamp);

-- Grant permissions (adjust as needed for your environment)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON bankease.* TO 'bankease_user'@'localhost';
-- FLUSH PRIVILEGES;

-- Show table creation status
SHOW TABLES;
SELECT 'Database schema created successfully!' as status;
