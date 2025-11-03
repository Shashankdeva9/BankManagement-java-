package com.bankingsystem.service;

import com.bankingsystem.dao.AccountDAO;
import com.bankingsystem.dao.TransactionDAO;
import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.exception.InsufficientFundsException;
import com.bankingsystem.exception.TransactionFailedException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Transaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Service class for transaction operations
 */
public class TransactionService {
    private static final Logger logger = LogManager.getLogger(TransactionService.class);
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    
    public TransactionService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }
    
    /**
     * Transfer money between accounts
     * @param fromAccountId Source account ID
     * @param toAccountNumber Destination account number
     * @param amount Amount to transfer
     * @param description Transaction description
     * @throws AccountNotFoundException if account not found
     * @throws InsufficientFundsException if insufficient funds
     * @throws TransactionFailedException if transaction fails
     */
    public synchronized void transferMoney(int fromAccountId, String toAccountNumber, BigDecimal amount, String description) 
            throws AccountNotFoundException, InsufficientFundsException, TransactionFailedException {
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransactionFailedException("Transfer amount must be greater than zero");
        }
        
        try {
            // Get source account
            Account fromAccount = accountDAO.findById(fromAccountId);
            if (fromAccount == null) {
                throw new AccountNotFoundException("Source account not found");
            }
            
            // Get destination account
            Account toAccount = accountDAO.findByAccountNumber(toAccountNumber);
            if (toAccount == null) {
                throw new AccountNotFoundException("Destination account not found: " + toAccountNumber);
            }
            
            // Check if trying to transfer to same account
            if (fromAccount.getAccountId() == toAccount.getAccountId()) {
                throw new TransactionFailedException("Cannot transfer to the same account");
            }
            
            // Check if accounts are active
            if (!fromAccount.isActive() || !toAccount.isActive()) {
                throw new TransactionFailedException("One or both accounts are inactive");
            }
            
            // Check sufficient funds
            if (fromAccount.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds. Available balance: " + fromAccount.getBalance());
            }
            
            // Perform transfer
            BigDecimal newFromBalance = fromAccount.getBalance().subtract(amount);
            BigDecimal newToBalance = toAccount.getBalance().add(amount);
            
            // Update balances
            accountDAO.updateBalance(fromAccountId, newFromBalance);
            accountDAO.updateBalance(toAccount.getAccountId(), newToBalance);
            
            // Create transaction record
            Transaction transaction = new Transaction(
                fromAccountId, 
                toAccount.getAccountId(), 
                "TRANSFER", 
                amount, 
                description, 
                "COMPLETED"
            );
            transactionDAO.createTransaction(transaction);
            
            logger.info("Transfer successful: {} -> {} Amount: {}", 
                       fromAccount.getAccountNumber(), toAccountNumber, amount);
            
        } catch (SQLException e) {
            logger.error("Database error during transfer", e);
            throw new TransactionFailedException("Transfer failed due to system error", e);
        }
    }
    
    /**
     * Deposit money to an account
     * @param accountId Account ID
     * @param amount Amount to deposit
     * @param description Transaction description
     * @throws AccountNotFoundException if account not found
     * @throws TransactionFailedException if transaction fails
     */
    public synchronized void depositMoney(int accountId, BigDecimal amount, String description) 
            throws AccountNotFoundException, TransactionFailedException {
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransactionFailedException("Deposit amount must be greater than zero");
        }
        
        try {
            Account account = accountDAO.findById(accountId);
            if (account == null) {
                throw new AccountNotFoundException("Account not found");
            }
            
            if (!account.isActive()) {
                throw new TransactionFailedException("Account is inactive");
            }
            
            // Update balance
            BigDecimal newBalance = account.getBalance().add(amount);
            accountDAO.updateBalance(accountId, newBalance);
            
            // Create transaction record
            Transaction transaction = new Transaction(
                null, 
                accountId, 
                "DEPOSIT", 
                amount, 
                description, 
                "COMPLETED"
            );
            transactionDAO.createTransaction(transaction);
            
            logger.info("Deposit successful: Account {} Amount: {}", account.getAccountNumber(), amount);
            
        } catch (SQLException e) {
            logger.error("Database error during deposit", e);
            throw new TransactionFailedException("Deposit failed due to system error", e);
        }
    }
    
    /**
     * Withdraw money from an account
     * @param accountId Account ID
     * @param amount Amount to withdraw
     * @param description Transaction description
     * @throws AccountNotFoundException if account not found
     * @throws InsufficientFundsException if insufficient funds
     * @throws TransactionFailedException if transaction fails
     */
    public synchronized void withdrawMoney(int accountId, BigDecimal amount, String description) 
            throws AccountNotFoundException, InsufficientFundsException, TransactionFailedException {
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransactionFailedException("Withdrawal amount must be greater than zero");
        }
        
        try {
            Account account = accountDAO.findById(accountId);
            if (account == null) {
                throw new AccountNotFoundException("Account not found");
            }
            
            if (!account.isActive()) {
                throw new TransactionFailedException("Account is inactive");
            }
            
            // Check sufficient funds
            if (account.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds. Available balance: " + account.getBalance());
            }
            
            // Update balance
            BigDecimal newBalance = account.getBalance().subtract(amount);
            accountDAO.updateBalance(accountId, newBalance);
            
            // Create transaction record
            Transaction transaction = new Transaction(
                accountId, 
                null, 
                "WITHDRAWAL", 
                amount, 
                description, 
                "COMPLETED"
            );
            transactionDAO.createTransaction(transaction);
            
            logger.info("Withdrawal successful: Account {} Amount: {}", account.getAccountNumber(), amount);
            
        } catch (SQLException e) {
            logger.error("Database error during withdrawal", e);
            throw new TransactionFailedException("Withdrawal failed due to system error", e);
        }
    }
    
    /**
     * Get transactions for an account with pagination
     * @param accountId Account ID
     * @param page Page number (starting from 1)
     * @param pageSize Number of transactions per page
     * @return List of transactions
     */
    public List<Transaction> getAccountTransactions(int accountId, int page, int pageSize) throws SQLException {
        int offset = (page - 1) * pageSize;
        return transactionDAO.getTransactionsByAccountId(accountId, offset, pageSize);
    }
    
    /**
     * Get total transaction count for an account
     */
    public int getTransactionCount(int accountId) throws SQLException {
        return transactionDAO.getTransactionCount(accountId);
    }
    
    /**
     * Get transaction by ID
     */
    public Transaction getTransactionById(int transactionId) throws SQLException {
        return transactionDAO.findById(transactionId);
    }
    
    /**
     * Get all transactions
     */
    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.getAllTransactions();
    }
}
