

USE banking_system;

-- Insert admin user (password: admin123)
INSERT INTO users (username, password_hash, email, full_name, phone, is_admin, is_active) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@bankingsystem.com', 'System Administrator', '1234567890', TRUE, TRUE);

-- Insert sample users (password: user123 for all)
INSERT INTO users (username, password_hash, email, full_name, phone, is_admin, is_active) VALUES
('john_doe', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'john.doe@email.com', 'John Doe', '1234567891', FALSE, TRUE),
('jane_smith', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'jane.smith@email.com', 'Jane Smith', '1234567892', FALSE, TRUE),
('bob_johnson', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'bob.johnson@email.com', 'Bob Johnson', '1234567893', FALSE, TRUE),
('alice_williams', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'alice.williams@email.com', 'Alice Williams', '1234567894', FALSE, TRUE);

-- Insert sample accounts
INSERT INTO accounts (user_id, account_number, account_type, balance, is_active) VALUES
(2, 'ACC1001234567', 'SAVINGS', 5000.00, TRUE),
(3, 'ACC1001234568', 'SAVINGS', 7500.00, TRUE),
(4, 'ACC1001234569', 'CURRENT', 3000.00, TRUE),
(5, 'ACC1001234570', 'SAVINGS', 10000.00, TRUE);

-- Insert sample transactions
INSERT INTO transactions (from_account_id, to_account_id, transaction_type, amount, description, status) VALUES
(1, 2, 'TRANSFER', 500.00, 'Payment for services', 'COMPLETED'),
(2, 1, 'TRANSFER', 200.00, 'Refund', 'COMPLETED'),
(3, 2, 'TRANSFER', 1000.00, 'Loan repayment', 'COMPLETED'),
(1, 4, 'TRANSFER', 750.00, 'Gift', 'COMPLETED'),
(4, 3, 'TRANSFER', 300.00, 'Bill payment', 'COMPLETED');

-- Insert sample deposit requests (some pending, some approved)
INSERT INTO deposit_requests (user_id, account_id, amount, status, processed_by, processed_date) VALUES
(2, 1, 1000.00, 'APPROVED', 1, NOW()),
(3, 2, 2000.00, 'APPROVED', 1, NOW()),
(4, 3, 500.00, 'PENDING', NULL, NULL),
(5, 4, 1500.00, 'PENDING', NULL, NULL);

-- Note: To generate the BCrypt hash for passwords, you can use an online tool or Java code:
-- BCrypt.hashpw("admin123", BCrypt.gensalt())
-- The hash used above corresponds to "user123" for testing purposes
