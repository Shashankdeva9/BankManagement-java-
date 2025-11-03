package com.bankingsystem.service;

import com.bankingsystem.dao.DepositRequestDAO;
import com.bankingsystem.exception.BankingException;
import com.bankingsystem.exception.TransactionFailedException;
import com.bankingsystem.model.DepositRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Service class for deposit request operations
 */
public class DepositRequestService {
    private static final Logger logger = LogManager.getLogger(DepositRequestService.class);
    private final DepositRequestDAO depositRequestDAO;
    private final TransactionService transactionService;
    
    public DepositRequestService() {
        this.depositRequestDAO = new DepositRequestDAO();
        this.transactionService = new TransactionService();
    }
    
    /**
     * Create a new deposit request
     * @param userId User ID
     * @param accountId Account ID
     * @param amount Amount to deposit
     * @return Created request ID
     * @throws BankingException if request creation fails
     */
    public int createDepositRequest(int userId, int accountId, BigDecimal amount) throws BankingException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Deposit amount must be greater than zero");
        }
        
        try {
            DepositRequest request = new DepositRequest(userId, accountId, amount);
            int requestId = depositRequestDAO.createDepositRequest(request);
            
            logger.info("Deposit request created: ID {}, User: {}, Amount: {}", requestId, userId, amount);
            return requestId;
            
        } catch (SQLException e) {
            logger.error("Error creating deposit request", e);
            throw new BankingException("Failed to create deposit request", e);
        }
    }
    
    /**
     * Get all pending deposit requests
     */
    public List<DepositRequest> getPendingRequests() throws SQLException {
        return depositRequestDAO.getPendingRequests();
    }
    
    /**
     * Get deposit requests for a user
     */
    public List<DepositRequest> getUserRequests(int userId) throws SQLException {
        return depositRequestDAO.getRequestsByUserId(userId);
    }
    
    /**
     * Get all deposit requests
     */
    public List<DepositRequest> getAllRequests() throws SQLException {
        return depositRequestDAO.getAllRequests();
    }
    
    /**
     * Approve a deposit request
     * @param requestId Request ID
     * @param adminId Admin user ID
     * @param adminNotes Admin notes
     * @throws BankingException if approval fails
     */
    public void approveRequest(int requestId, int adminId, String adminNotes) throws BankingException {
        try {
            DepositRequest request = depositRequestDAO.findById(requestId);
            
            if (request == null) {
                throw new BankingException("Deposit request not found");
            }
            
            if (!"PENDING".equals(request.getStatus())) {
                throw new BankingException("Request has already been processed");
            }
            
            // Deposit the money
            transactionService.depositMoney(
                request.getAccountId(), 
                request.getAmount(), 
                "Deposit approved by admin - Request #" + requestId
            );
            
            // Update request status
            depositRequestDAO.updateRequestStatus(requestId, "APPROVED", adminId, adminNotes);
            
            logger.info("Deposit request approved: ID {}, Amount: {}, Admin: {}", 
                       requestId, request.getAmount(), adminId);
            
        } catch (SQLException e) {
            logger.error("Error approving deposit request", e);
            throw new BankingException("Failed to approve deposit request", e);
        } catch (TransactionFailedException e) {
            logger.error("Transaction failed during deposit approval", e);
            throw new BankingException("Failed to process deposit", e);
        }
    }
    
    /**
     * Reject a deposit request
     * @param requestId Request ID
     * @param adminId Admin user ID
     * @param adminNotes Admin notes
     * @throws BankingException if rejection fails
     */
    public void rejectRequest(int requestId, int adminId, String adminNotes) throws BankingException {
        try {
            DepositRequest request = depositRequestDAO.findById(requestId);
            
            if (request == null) {
                throw new BankingException("Deposit request not found");
            }
            
            if (!"PENDING".equals(request.getStatus())) {
                throw new BankingException("Request has already been processed");
            }
            
            // Update request status
            depositRequestDAO.updateRequestStatus(requestId, "REJECTED", adminId, adminNotes);
            
            logger.info("Deposit request rejected: ID {}, Admin: {}", requestId, adminId);
            
        } catch (SQLException e) {
            logger.error("Error rejecting deposit request", e);
            throw new BankingException("Failed to reject deposit request", e);
        }
    }
    
    /**
     * Get pending request count
     */
    public int getPendingCount() throws SQLException {
        return depositRequestDAO.getPendingRequestCount();
    }
}
