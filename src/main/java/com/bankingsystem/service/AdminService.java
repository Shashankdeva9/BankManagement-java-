package com.bankingsystem.service;

import java.sql.SQLException;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.bankingsystem.dao.AccountDAO;
import com.bankingsystem.dao.UserDAO;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.User;


public class AdminService {
    private static final Logger logger = LogManager.getLogger(AdminService.class);
    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    
    public AdminService() {
        this.userDAO = new UserDAO();
        this.accountDAO = new AccountDAO();
    }
    
    /**
     * Get all users
     */
    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }
    
    /**
     * Get all non-admin users
     */
    public List<User> getAllNonAdminUsers() throws SQLException {
        return userDAO.getAllNonAdminUsers();
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(int userId) throws SQLException {
        return userDAO.findById(userId);
    }
    
    /**
     * Get all accounts
     */
    public List<Account> getAllAccounts() throws SQLException {
        return accountDAO.getAllAccounts();
    }
    
    /**
     * Get accounts for a specific user
     */
    public List<Account> getUserAccounts(int userId) throws SQLException {
        return accountDAO.findByUserId(userId);
    }
    
    /**
     * Update user status
     */
    public void updateUserStatus(int userId, boolean isActive) throws SQLException {
        User user = userDAO.findById(userId);
        if (user != null) {
            user.setActive(isActive);
            userDAO.updateUser(user);
            logger.info("User status updated: {} -> {}", user.getUsername(), isActive ? "ACTIVE" : "INACTIVE");
        }
    }
    
    /**
     * Update account status
     */
    public void updateAccountStatus(int accountId, boolean isActive) throws SQLException {
        Account account = accountDAO.findById(accountId);
        if (account != null) {
            account.setActive(isActive);
            accountDAO.updateAccount(account);
            logger.info("Account status updated: {} -> {}", account.getAccountNumber(), isActive ? "ACTIVE" : "INACTIVE");
        }
    }
}
