package com.bankingsystem.service;

import com.bankingsystem.dao.AccountDAO;
import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.model.Account;
import com.bankingsystem.util.AccountNumberGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Service class for account operations
 */
public class AccountService {
    private static final Logger logger = LogManager.getLogger(AccountService.class);
    private final AccountDAO accountDAO;
    
    public AccountService() {
        this.accountDAO = new AccountDAO();
    }
    
    /**
     * Create a new account for a user
     * @param userId User ID
     * @param accountType Account type (SAVINGS/CURRENT)
     * @return Created account ID
     * @throws SQLException if account creation fails
     */
    public int createAccount(int userId, String accountType) throws SQLException {
        // Generate unique account number
        String accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generateAccountNumber();
        } while (accountDAO.accountNumberExists(accountNumber));
        
        Account account = new Account(userId, accountNumber, accountType, BigDecimal.ZERO);
        int accountId = accountDAO.createAccount(account);
        
        logger.info("Account created: {} for user ID: {}", accountNumber, userId);
        return accountId;
    }
    
    /**
     * Get account by ID
     */
    public Account getAccountById(int accountId) throws AccountNotFoundException, SQLException {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new AccountNotFoundException("Account not found with ID: " + accountId);
        }
        return account;
    }
    
    /**
     * Get account by account number
     */
    public Account getAccountByNumber(String accountNumber) throws AccountNotFoundException, SQLException {
        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return account;
    }
    
    /**
     * Get accounts for a user
     */
    public List<Account> getUserAccounts(int userId) throws SQLException {
        return accountDAO.findByUserId(userId);
    }
    
    /**
     * Get all accounts
     */
    public List<Account> getAllAccounts() throws SQLException {
        return accountDAO.getAllAccounts();
    }
    
    /**
     * Update account status
     */
    public void updateAccountStatus(int accountId, boolean isActive) throws AccountNotFoundException, SQLException {
        Account account = getAccountById(accountId);
        account.setActive(isActive);
        accountDAO.updateAccount(account);
        
        logger.info("Account status updated: {} -> {}", account.getAccountNumber(), isActive ? "ACTIVE" : "INACTIVE");
    }
    
    /**
     * Get account balance
     */
    public BigDecimal getAccountBalance(int accountId) throws AccountNotFoundException, SQLException {
        BigDecimal balance = accountDAO.getBalance(accountId);
        if (balance == null) {
            throw new AccountNotFoundException("Account not found with ID: " + accountId);
        }
        return balance;
    }
}
