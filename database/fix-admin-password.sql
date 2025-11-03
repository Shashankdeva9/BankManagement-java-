

UPDATE users 
SET password_hash = '$2a$10$udkhXtUGyoe/iyzQkdUvgugxnfzs8tfO5Jt8jRFGF8fKcPoOrHuSW' 
WHERE username = 'admin';


SELECT user_id, username, email, is_admin, 
       SUBSTRING(password_hash, 1, 20) as password_hash_preview
FROM users 
WHERE username = 'admin';

SELECT 'Admin password updated successfully!' AS Status,
       'Username: admin' AS Login_Username,
       'Password: virtusa@123' AS Login_Password;
