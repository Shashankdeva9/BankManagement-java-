package com.bankingsystem.service;

import com.bankingsystem.dao.UserDAO;
import com.bankingsystem.exception.AuthenticationException;
import com.bankingsystem.exception.UserRegistrationException;
import com.bankingsystem.model.User;
import com.bankingsystem.util.PasswordUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.SQLException;

/**
 * Service class for authentication operations
 */
public class AuthService {
    private static final Logger logger = LogManager.getLogger(AuthService.class);
    private final UserDAO userDAO;
    
    public AuthService() {
        this.userDAO = new UserDAO();
    }
    
    /**
     * Authenticate a user
     * @param username Username
     * @param password Plain text password
     * @return User object if authentication successful
     * @throws AuthenticationException if authentication fails
     */
    public User login(String username, String password) throws AuthenticationException {
        try {
            User user = userDAO.findByUsername(username);
            
            if (user == null) {
                logger.warn("Login attempt with non-existent username: {}", username);
                throw new AuthenticationException("Invalid username or password");
            }
            
            if (!user.isActive()) {
                logger.warn("Login attempt for inactive user: {}", username);
                throw new AuthenticationException("Account is inactive. Please contact administrator.");
            }
            
            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                logger.warn("Invalid password attempt for user: {}", username);
                throw new AuthenticationException("Invalid username or password");
            }
            
            logger.info("User logged in successfully: {}", username);
            return user;
            
        } catch (SQLException e) {
            logger.error("Database error during authentication", e);
            throw new AuthenticationException("Authentication failed due to system error");
        }
    }
    
    /**
     * Register a new user
     * @param username Username
     * @param password Plain text password
     * @param email Email
     * @param fullName Full name
     * @param phone Phone number
     * @return Created user ID
     * @throws UserRegistrationException if registration fails
     */
    public int register(String username, String password, String email, String fullName, String phone) 
            throws UserRegistrationException {
        try {
            // Validate input
            validateRegistrationData(username, password, email, fullName);
            
            // Check if username already exists
            if (userDAO.usernameExists(username)) {
                throw new UserRegistrationException("Username already exists");
            }
            
            // Check if email already exists
            if (userDAO.emailExists(email)) {
                throw new UserRegistrationException("Email already exists");
            }
            
            // Hash password
            String passwordHash = PasswordUtil.hashPassword(password);
            
            // Create user
            User user = new User(username, passwordHash, email, fullName, phone, false);
            int userId = userDAO.createUser(user);
            
            logger.info("New user registered: {} (ID: {})", username, userId);
            return userId;
            
        } catch (SQLException e) {
            logger.error("Database error during registration", e);
            throw new UserRegistrationException("Registration failed due to system error", e);
        }
    }
    
    /**
     * Validate registration data
     */
    private void validateRegistrationData(String username, String password, String email, String fullName) 
            throws UserRegistrationException {
        if (username == null || username.trim().isEmpty() || username.length() < 3) {
            throw new UserRegistrationException("Username must be at least 3 characters long");
        }
        
        if (password == null || password.length() < 6) {
            throw new UserRegistrationException("Password must be at least 6 characters long");
        }
        
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new UserRegistrationException("Invalid email format");
        }
        
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new UserRegistrationException("Full name is required");
        }
    }
    
    /**
     * Change user password
     * @param userId User ID
     * @param oldPassword Old password
     * @param newPassword New password
     * @throws AuthenticationException if password change fails
     */
    public void changePassword(int userId, String oldPassword, String newPassword) 
            throws AuthenticationException {
        try {
            User user = userDAO.findById(userId);
            
            if (user == null) {
                throw new AuthenticationException("User not found");
            }
            
            if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
                throw new AuthenticationException("Current password is incorrect");
            }
            
            if (newPassword == null || newPassword.length() < 6) {
                throw new AuthenticationException("New password must be at least 6 characters long");
            }
            
            String newPasswordHash = PasswordUtil.hashPassword(newPassword);
            userDAO.updatePassword(userId, newPasswordHash);
            
            logger.info("Password changed for user ID: {}", userId);
            
        } catch (SQLException e) {
            logger.error("Database error during password change", e);
            throw new AuthenticationException("Password change failed due to system error");
        }
    }
}
