
DELETE FROM users WHERE username = 'admin';


INSERT INTO users (username, password_hash, email, full_name, phone, is_admin, is_active) 
VALUES (
    'admin',
    '$2a$10$udkhXtUGyoe/iyzQkdUvgugxnfzs8tfO5Jt8jRFGF8fKcPoOrHuSW',  
    'System Administrator',
    '9999999999',
    1,
    1
);


SET @admin_user_id = LAST_INSERT_ID();


INSERT INTO accounts (user_id, account_number, balance, account_type, is_active)
VALUES (
    @admin_user_id,
    CONCAT('ACC', LPAD(@admin_user_id, 10, '0')),
    100000.00,
    'SAVINGS',
    1
);


SELECT 
    u.user_id,
    u.username,
    u.full_name,
    u.email,
    u.is_admin,
    a.account_number,
    a.balance,
    a.account_type
FROM users u
LEFT JOIN accounts a ON u.user_id = a.user_id
WHERE u.username = 'admin';

-
SELECT 'Admin account created successfully!' AS Status,
       'Username: admin' AS Username,
       'Password: virtusa@123' AS Password;
