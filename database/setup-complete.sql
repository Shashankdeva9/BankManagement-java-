-- =====================================================
-- Banking Management System - Complete Database Setup
-- =====================================================
-- This script creates the entire database structure and
-- initializes it with an admin account.
--
-- Run this script using:
-- mysql -u root -p < database/setup-complete.sql
--
-- OR from MySQL command line:
-- mysql> source database/setup-complete.sql
-- =====================================================

-- Create database
CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;

-- =====================================================
-- TABLE DEFINITIONS
-- =====================================================

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    is_admin BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
);

-- Accounts table
CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    account_type VARCHAR(20) DEFAULT 'SAVINGS',
    balance DECIMAL(15, 2) DEFAULT 0.00,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_account_number (account_number),
    INDEX idx_user_id (user_id),
    CONSTRAINT chk_balance CHECK (balance >= 0)
);

-- Transactions table
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT PRIMARY KEY AUTO_INCREMENT,
    from_account_id INT,
    to_account_id INT,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    description VARCHAR(255),
    status VARCHAR(20) DEFAULT 'COMPLETED',
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account_id) REFERENCES accounts(account_id),
    FOREIGN KEY (to_account_id) REFERENCES accounts(account_id),
    INDEX idx_from_account (from_account_id),
    INDEX idx_to_account (to_account_id),
    INDEX idx_transaction_date (transaction_date),
    INDEX idx_status (status),
    CONSTRAINT chk_amount CHECK (amount > 0)
);

-- Deposit Requests table
CREATE TABLE IF NOT EXISTS deposit_requests (
    request_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    account_id INT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_date TIMESTAMP NULL,
    processed_by INT NULL,
    admin_notes VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
    FOREIGN KEY (processed_by) REFERENCES users(user_id),
    INDEX idx_status (status),
    INDEX idx_user_id (user_id),
    INDEX idx_request_date (request_date),
    CONSTRAINT chk_deposit_amount CHECK (amount > 0)
);

-- Audit log table for tracking all activities
CREATE TABLE IF NOT EXISTS audit_logs (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id INT,
    details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at),
    INDEX idx_action (action)
);

-- =====================================================
-- TRIGGERS
-- =====================================================

DELIMITER //

-- Trigger for transaction insert
DROP TRIGGER IF EXISTS after_transaction_insert//
CREATE TRIGGER after_transaction_insert
AFTER INSERT ON transactions
FOR EACH ROW
BEGIN
    INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details)
    SELECT user_id, 'TRANSACTION_CREATED', 'TRANSACTION', NEW.transaction_id,
           CONCAT('Amount: ', NEW.amount, ', Type: ', NEW.transaction_type)
    FROM accounts WHERE account_id = NEW.from_account_id;
END//

-- Trigger for deposit request status update
DROP TRIGGER IF EXISTS after_deposit_request_update//
CREATE TRIGGER after_deposit_request_update
AFTER UPDATE ON deposit_requests
FOR EACH ROW
BEGIN
    IF NEW.status != OLD.status THEN
        INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details)
        VALUES (NEW.processed_by, 'DEPOSIT_REQUEST_UPDATED', 'DEPOSIT_REQUEST', NEW.request_id,
                CONCAT('Status changed from ', OLD.status, ' to ', NEW.status));
    END IF;
END//

DELIMITER ;

-- =====================================================
-- VIEWS
-- =====================================================

-- View for account summary
CREATE OR REPLACE VIEW account_summary AS
SELECT 
    a.account_id,
    a.account_number,
    u.user_id,
    u.username,
    u.full_name,
    u.email,
    a.balance,
    a.account_type,
    a.is_active,
    (SELECT COUNT(*) FROM transactions WHERE from_account_id = a.account_id OR to_account_id = a.account_id) as transaction_count
FROM accounts a
JOIN users u ON a.user_id = u.user_id;

-- View for pending deposit requests
CREATE OR REPLACE VIEW pending_deposit_requests AS
SELECT 
    dr.request_id,
    dr.amount,
    dr.request_date,
    u.user_id,
    u.username,
    u.full_name,
    u.email,
    a.account_number,
    a.balance
FROM deposit_requests dr
JOIN users u ON dr.user_id = u.user_id
JOIN accounts a ON dr.account_id = a.account_id
WHERE dr.status = 'PENDING'
ORDER BY dr.request_date ASC;

-- View for transaction history
CREATE OR REPLACE VIEW transaction_history AS
SELECT 
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.description,
    t.status,
    t.transaction_date,
    fa.account_number as from_account,
    fu.full_name as from_user,
    ta.account_number as to_account,
    tu.full_name as to_user
FROM transactions t
LEFT JOIN accounts fa ON t.from_account_id = fa.account_id
LEFT JOIN users fu ON fa.user_id = fu.user_id
LEFT JOIN accounts ta ON t.to_account_id = ta.account_id
LEFT JOIN users tu ON ta.user_id = tu.user_id
ORDER BY t.transaction_date DESC;

-- =====================================================
-- INITIAL DATA: ADMIN ACCOUNT
-- =====================================================

-- Delete existing admin if present (for clean setup)
DELETE FROM users WHERE username = 'admin';

-- Insert admin user
-- Username: admin
-- Password: virtusa@123 (BCrypt hashed)
INSERT INTO users (username, password_hash, email, full_name, phone, is_admin, is_active) 
VALUES (
    'admin',
    '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW',
    'admin@bankingsystem.com',
    'System Administrator',
    '9999999999',
    1,
    1
);

-- Get the admin user_id
SET @admin_user_id = LAST_INSERT_ID();

-- Create admin account with initial balance of ₹100,000
INSERT INTO accounts (user_id, account_number, balance, account_type, is_active)
VALUES (
    @admin_user_id,
    CONCAT('ACC', LPAD(@admin_user_id, 10, '0')),
    100000.00,
    'SAVINGS',
    1
);

-- =====================================================
-- VERIFICATION & SUCCESS MESSAGE
-- =====================================================

SELECT '========================================' AS '';
SELECT 'DATABASE SETUP COMPLETED SUCCESSFULLY!' AS '';
SELECT '========================================' AS '';
SELECT '' AS '';
SELECT 'Database: banking_system' AS '';
SELECT 'Tables: 5 (users, accounts, transactions, deposit_requests, audit_logs)' AS '';
SELECT 'Views: 3 (account_summary, pending_deposit_requests, transaction_history)' AS '';
SELECT 'Triggers: 2 (transaction audit, deposit request audit)' AS '';
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT 'ADMIN ACCOUNT CREATED' AS '';
SELECT '========================================' AS '';
SELECT 'Username: admin' AS '';
SELECT 'Password: virtusa@123' AS '';
SELECT 'Email: admin@bankingsystem.com' AS '';
SELECT CONCAT('Initial Balance: ₹100,000.00') AS '';
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT 'NEXT STEPS' AS '';
SELECT '========================================' AS '';
SELECT '1. Update database credentials in:' AS '';
SELECT '   src/main/resources/db.properties' AS '';
SELECT '' AS '';
SELECT '2. Build the project:' AS '';
SELECT '   mvn clean package' AS '';
SELECT '' AS '';
SELECT '3. Run the application:' AS '';
SELECT '   .\\run-embedded.bat (Windows)' AS '';
SELECT '   OR' AS '';
SELECT '   mvn exec:java' AS '';
SELECT '' AS '';
SELECT '4. Access the application:' AS '';
SELECT '   http://localhost:8080/banking-system' AS '';
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT 'SECURITY NOTE' AS '';
SELECT '========================================' AS '';
SELECT 'Please change the admin password after' AS '';
SELECT 'first login for security purposes.' AS '';
SELECT '========================================' AS '';

-- Display admin account details
SELECT 
    u.user_id AS 'User ID',
    u.username AS 'Username',
    u.full_name AS 'Full Name',
    u.email AS 'Email',
    u.is_admin AS 'Admin?',
    a.account_number AS 'Account Number',
    CONCAT('₹', FORMAT(a.balance, 2)) AS 'Balance'
FROM users u
LEFT JOIN accounts a ON u.user_id = a.user_id
WHERE u.username = 'admin';
