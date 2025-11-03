package com.bankingsystem.dao;

import com.bankingsystem.model.Transaction;
import com.bankingsystem.util.DatabaseConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Transaction entity
 */
public class TransactionDAO {
    private static final Logger logger = LogManager.getLogger(TransactionDAO.class);
    
    /**
     * Create a new transaction
     */
    public int createTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (from_account_id, to_account_id, transaction_type, amount, description, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (transaction.getFromAccountId() != null) {
                stmt.setInt(1, transaction.getFromAccountId());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            
            if (transaction.getToAccountId() != null) {
                stmt.setInt(2, transaction.getToAccountId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            
            stmt.setString(3, transaction.getTransactionType());
            stmt.setBigDecimal(4, transaction.getAmount());
            stmt.setString(5, transaction.getDescription());
            stmt.setString(6, transaction.getStatus());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating transaction failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int transactionId = generatedKeys.getInt(1);
                    logger.info("Transaction created: ID {}, Type: {}, Amount: {}", 
                              transactionId, transaction.getTransactionType(), transaction.getAmount());
                    return transactionId;
                } else {
                    throw new SQLException("Creating transaction failed, no ID obtained.");
                }
            }
        }
    }
    
    /**
     * Find transaction by ID
     */
    public Transaction findById(int transactionId) throws SQLException {
        String sql = "SELECT t.*, " +
                     "fa.account_number as from_account_number, fu.full_name as from_user_name, " +
                     "ta.account_number as to_account_number, tu.full_name as to_user_name " +
                     "FROM transactions t " +
                     "LEFT JOIN accounts fa ON t.from_account_id = fa.account_id " +
                     "LEFT JOIN users fu ON fa.user_id = fu.user_id " +
                     "LEFT JOIN accounts ta ON t.to_account_id = ta.account_id " +
                     "LEFT JOIN users tu ON ta.user_id = tu.user_id " +
                     "WHERE t.transaction_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, transactionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractTransactionFromResultSet(rs);
            }
            return null;
        }
    }
    
    /**
     * Get transactions by account ID with pagination
     */
    public List<Transaction> getTransactionsByAccountId(int accountId, int offset, int limit) throws SQLException {
        String sql = "SELECT t.*, " +
                     "fa.account_number as from_account_number, fu.full_name as from_user_name, " +
                     "ta.account_number as to_account_number, tu.full_name as to_user_name " +
                     "FROM transactions t " +
                     "LEFT JOIN accounts fa ON t.from_account_id = fa.account_id " +
                     "LEFT JOIN users fu ON fa.user_id = fu.user_id " +
                     "LEFT JOIN accounts ta ON t.to_account_id = ta.account_id " +
                     "LEFT JOIN users tu ON ta.user_id = tu.user_id " +
                     "WHERE t.from_account_id = ? OR t.to_account_id = ? " +
                     "ORDER BY t.transaction_date DESC LIMIT ? OFFSET ?";
        
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, accountId);
            stmt.setInt(2, accountId);
            stmt.setInt(3, limit);
            stmt.setInt(4, offset);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }
        }
        return transactions;
    }
    
    /**
     * Get all transactions for an account
     */
    public List<Transaction> getAllTransactionsByAccountId(int accountId) throws SQLException {
        String sql = "SELECT t.*, " +
                     "fa.account_number as from_account_number, fu.full_name as from_user_name, " +
                     "ta.account_number as to_account_number, tu.full_name as to_user_name " +
                     "FROM transactions t " +
                     "LEFT JOIN accounts fa ON t.from_account_id = fa.account_id " +
                     "LEFT JOIN users fu ON fa.user_id = fu.user_id " +
                     "LEFT JOIN accounts ta ON t.to_account_id = ta.account_id " +
                     "LEFT JOIN users tu ON ta.user_id = tu.user_id " +
                     "WHERE t.from_account_id = ? OR t.to_account_id = ? " +
                     "ORDER BY t.transaction_date DESC";
        
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, accountId);
            stmt.setInt(2, accountId);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }
        }
        return transactions;
    }
    
    /**
     * Get transaction count for an account
     */
    public int getTransactionCount(int accountId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE from_account_id = ? OR to_account_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, accountId);
            stmt.setInt(2, accountId);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
    
    /**
     * Get all transactions
     */
    public List<Transaction> getAllTransactions() throws SQLException {
        String sql = "SELECT t.*, " +
                     "fa.account_number as from_account_number, fu.full_name as from_user_name, " +
                     "ta.account_number as to_account_number, tu.full_name as to_user_name " +
                     "FROM transactions t " +
                     "LEFT JOIN accounts fa ON t.from_account_id = fa.account_id " +
                     "LEFT JOIN users fu ON fa.user_id = fu.user_id " +
                     "LEFT JOIN accounts ta ON t.to_account_id = ta.account_id " +
                     "LEFT JOIN users tu ON ta.user_id = tu.user_id " +
                     "ORDER BY t.transaction_date DESC LIMIT 100";
        
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }
        }
        return transactions;
    }
    
    /**
     * Update transaction status
     */
    public boolean updateTransactionStatus(int transactionId, String status) throws SQLException {
        String sql = "UPDATE transactions SET status = ? WHERE transaction_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, transactionId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Transaction status updated: ID {}, Status: {}", transactionId, status);
                return true;
            }
            return false;
        }
    }
    
    /**
     * Extract Transaction object from ResultSet
     */
    private Transaction extractTransactionFromResultSet(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getInt("transaction_id"));
        
        int fromAccountId = rs.getInt("from_account_id");
        transaction.setFromAccountId(rs.wasNull() ? null : fromAccountId);
        
        int toAccountId = rs.getInt("to_account_id");
        transaction.setToAccountId(rs.wasNull() ? null : toAccountId);
        
        transaction.setTransactionType(rs.getString("transaction_type"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setDescription(rs.getString("description"));
        transaction.setStatus(rs.getString("status"));
        transaction.setTransactionDate(rs.getTimestamp("transaction_date"));
        
        // Additional fields from JOIN
        try {
            transaction.setFromAccountNumber(rs.getString("from_account_number"));
            transaction.setFromUserName(rs.getString("from_user_name"));
            transaction.setToAccountNumber(rs.getString("to_account_number"));
            transaction.setToUserName(rs.getString("to_user_name"));
        } catch (SQLException e) {
            // These fields may not exist in all queries
        }
        
        return transaction;
    }
}
