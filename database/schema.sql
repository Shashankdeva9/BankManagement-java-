
CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;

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



DELIMITER //


CREATE TRIGGER after_transaction_insert
AFTER INSERT ON transactions
FOR EACH ROW
BEGIN
    INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details)
    SELECT user_id, 'TRANSACTION_CREATED', 'TRANSACTION', NEW.transaction_id,
           CONCAT('Amount: ', NEW.amount, ', Type: ', NEW.transaction_type)
    FROM accounts WHERE account_id = NEW.from_account_id;
END//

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
