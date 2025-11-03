package com.bankingsystem.dao;

import com.bankingsystem.model.Account;
import com.bankingsystem.util.DatabaseConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Account entity
 */
public class AccountDAO {
    private static final Logger logger = LogManager.getLogger(AccountDAO.class);
    
    /**
     * Create a new account
     */
    public int createAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (user_id, account_number, account_type, balance, is_active) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, account.getUserId());
            stmt.setString(2, account.getAccountNumber());
            stmt.setString(3, account.getAccountType());
            stmt.setBigDecimal(4, account.getBalance());
            stmt.setBoolean(5, account.isActive());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating account failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int accountId = generatedKeys.getInt(1);
                    logger.info("Account created successfully: {}", account.getAccountNumber());
                    return accountId;
                } else {
                    throw new SQLException("Creating account failed, no ID obtained.");
                }
            }
        }
    }
    
    /**
     * Find account by ID
     */
    public Account findById(int accountId) throws SQLException {
        String sql = "SELECT a.*, u.username, u.full_name FROM accounts a " +
                     "JOIN users u ON a.user_id = u.user_id WHERE a.account_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, accountId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractAccountFromResultSet(rs);
            }
            return null;
        }
    }
    
    /**
     * Find account by account number
     */
    public Account findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT a.*, u.username, u.full_name FROM accounts a " +
                     "JOIN users u ON a.user_id = u.user_id WHERE a.account_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractAccountFromResultSet(rs);
            }
            return null;
        }
    }
    
    /**
     * Get accounts by user ID
     */
    public List<Account> findByUserId(int userId) throws SQLException {
        String sql = "SELECT a.*, u.username, u.full_name FROM accounts a " +
                     "JOIN users u ON a.user_id = u.user_id WHERE a.user_id = ?";
        List<Account> accounts = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }
        }
        return accounts;
    }
    
    /**
     * Get all accounts
     */
    public List<Account> getAllAccounts() throws SQLException {
        String sql = "SELECT a.*, u.username, u.full_name FROM accounts a " +
                     "JOIN users u ON a.user_id = u.user_id ORDER BY a.created_at DESC";
        List<Account> accounts = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }
        }
        return accounts;
    }
    
    /**
     * Update account balance
     */
    public boolean updateBalance(int accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, newBalance);
            stmt.setInt(2, accountId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Account balance updated: Account ID {}, New Balance: {}", accountId, newBalance);
                return true;
            }
            return false;
        }
    }
    
    /**
     * Update account
     */
    public boolean updateAccount(Account account) throws SQLException {
        String sql = "UPDATE accounts SET account_type = ?, is_active = ? WHERE account_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, account.getAccountType());
            stmt.setBoolean(2, account.isActive());
            stmt.setInt(3, account.getAccountId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Account updated: {}", account.getAccountNumber());
                return true;
            }
            return false;
        }
    }
    
    /**
     * Delete account
     */
    public boolean deleteAccount(int accountId) throws SQLException {
        String sql = "DELETE FROM accounts WHERE account_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, accountId);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Account deleted: {}", accountId);
                return true;
            }
            return false;
        }
    }
    
    /**
     * Check if account number exists
     */
    public boolean accountNumberExists(String accountNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts WHERE account_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    /**
     * Get account balance
     */
    public BigDecimal getBalance(int accountId) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, accountId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getBigDecimal("balance");
            }
            return null;
        }
    }
    
    /**
     * Extract Account object from ResultSet
     */
    private Account extractAccountFromResultSet(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setUserId(rs.getInt("user_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setActive(rs.getBoolean("is_active"));
        account.setCreatedAt(rs.getTimestamp("created_at"));
        account.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        // Additional fields from JOIN
        try {
            account.setUsername(rs.getString("username"));
            account.setFullName(rs.getString("full_name"));
        } catch (SQLException e) {
            // These fields may not exist in all queries
        }
        
        return account;
    }
}
