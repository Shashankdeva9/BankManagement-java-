package com.bankingsystem.dao;

import com.bankingsystem.model.DepositRequest;
import com.bankingsystem.util.DatabaseConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for DepositRequest entity
 */
public class DepositRequestDAO {
    private static final Logger logger = LogManager.getLogger(DepositRequestDAO.class);
    
    /**
     * Create a new deposit request
     */
    public int createDepositRequest(DepositRequest request) throws SQLException {
        String sql = "INSERT INTO deposit_requests (user_id, account_id, amount, status) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, request.getUserId());
            stmt.setInt(2, request.getAccountId());
            stmt.setBigDecimal(3, request.getAmount());
            stmt.setString(4, request.getStatus());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating deposit request failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int requestId = generatedKeys.getInt(1);
                    logger.info("Deposit request created: ID {}, User ID: {}, Amount: {}", 
                              requestId, request.getUserId(), request.getAmount());
                    return requestId;
                } else {
                    throw new SQLException("Creating deposit request failed, no ID obtained.");
                }
            }
        }
    }
    
    /**
     * Find deposit request by ID
     */
    public DepositRequest findById(int requestId) throws SQLException {
        String sql = "SELECT dr.*, u.username, u.full_name, u.email, a.account_number, a.balance " +
                     "FROM deposit_requests dr " +
                     "JOIN users u ON dr.user_id = u.user_id " +
                     "JOIN accounts a ON dr.account_id = a.account_id " +
                     "WHERE dr.request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, requestId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractDepositRequestFromResultSet(rs);
            }
            return null;
        }
    }
    
    /**
     * Get all pending deposit requests
     */
    public List<DepositRequest> getPendingRequests() throws SQLException {
        String sql = "SELECT dr.*, u.username, u.full_name, u.email, a.account_number, a.balance " +
                     "FROM deposit_requests dr " +
                     "JOIN users u ON dr.user_id = u.user_id " +
                     "JOIN accounts a ON dr.account_id = a.account_id " +
                     "WHERE dr.status = 'PENDING' " +
                     "ORDER BY dr.request_date ASC";
        
        List<DepositRequest> requests = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                requests.add(extractDepositRequestFromResultSet(rs));
            }
        }
        return requests;
    }
    
    /**
     * Get deposit requests by user ID
     */
    public List<DepositRequest> getRequestsByUserId(int userId) throws SQLException {
        String sql = "SELECT dr.*, u.username, u.full_name, u.email, a.account_number, a.balance " +
                     "FROM deposit_requests dr " +
                     "JOIN users u ON dr.user_id = u.user_id " +
                     "JOIN accounts a ON dr.account_id = a.account_id " +
                     "WHERE dr.user_id = ? " +
                     "ORDER BY dr.request_date DESC";
        
        List<DepositRequest> requests = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                requests.add(extractDepositRequestFromResultSet(rs));
            }
        }
        return requests;
    }
    
    /**
     * Get all deposit requests
     */
    public List<DepositRequest> getAllRequests() throws SQLException {
        String sql = "SELECT dr.*, u.username, u.full_name, u.email, a.account_number, a.balance " +
                     "FROM deposit_requests dr " +
                     "JOIN users u ON dr.user_id = u.user_id " +
                     "JOIN accounts a ON dr.account_id = a.account_id " +
                     "ORDER BY dr.request_date DESC";
        
        List<DepositRequest> requests = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                requests.add(extractDepositRequestFromResultSet(rs));
            }
        }
        return requests;
    }
    
    /**
     * Update deposit request status
     */
    public boolean updateRequestStatus(int requestId, String status, int processedBy, String adminNotes) throws SQLException {
        String sql = "UPDATE deposit_requests SET status = ?, processed_by = ?, processed_date = CURRENT_TIMESTAMP, " +
                     "admin_notes = ? WHERE request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, processedBy);
            stmt.setString(3, adminNotes);
            stmt.setInt(4, requestId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Deposit request status updated: ID {}, Status: {}, Processed by: {}", 
                          requestId, status, processedBy);
                return true;
            }
            return false;
        }
    }
    
    /**
     * Delete deposit request
     */
    public boolean deleteRequest(int requestId) throws SQLException {
        String sql = "DELETE FROM deposit_requests WHERE request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, requestId);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Deposit request deleted: {}", requestId);
                return true;
            }
            return false;
        }
    }
    
    /**
     * Get pending request count
     */
    public int getPendingRequestCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM deposit_requests WHERE status = 'PENDING'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
    
    /**
     * Extract DepositRequest object from ResultSet
     */
    private DepositRequest extractDepositRequestFromResultSet(ResultSet rs) throws SQLException {
        DepositRequest request = new DepositRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setUserId(rs.getInt("user_id"));
        request.setAccountId(rs.getInt("account_id"));
        request.setAmount(rs.getBigDecimal("amount"));
        request.setStatus(rs.getString("status"));
        request.setRequestDate(rs.getTimestamp("request_date"));
        request.setProcessedDate(rs.getTimestamp("processed_date"));
        
        int processedBy = rs.getInt("processed_by");
        request.setProcessedBy(rs.wasNull() ? null : processedBy);
        
        request.setAdminNotes(rs.getString("admin_notes"));
        
        // Additional fields from JOIN
        try {
            request.setUsername(rs.getString("username"));
            request.setFullName(rs.getString("full_name"));
            request.setEmail(rs.getString("email"));
            request.setAccountNumber(rs.getString("account_number"));
            request.setCurrentBalance(rs.getBigDecimal("balance"));
        } catch (SQLException e) {
            // These fields may not exist in all queries
        }
        
        return request;
    }
}
