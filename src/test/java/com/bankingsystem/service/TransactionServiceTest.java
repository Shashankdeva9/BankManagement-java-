package com.bankingsystem.service;

import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.exception.InsufficientFundsException;
import com.bankingsystem.exception.TransactionFailedException;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

/**
 * Unit tests for TransactionService
 */
public class TransactionServiceTest {
    
    private TransactionService transactionService;
    
    @Before
    public void setUp() {
        transactionService = new TransactionService();
    }
    
    @Test(expected = TransactionFailedException.class)
    public void testTransferMoney_NegativeAmount() 
            throws AccountNotFoundException, InsufficientFundsException, TransactionFailedException {
        transactionService.transferMoney(1, "ACC1234567890", 
            new BigDecimal("-100.00"), "Test transfer");
    }
    
    @Test(expected = TransactionFailedException.class)
    public void testTransferMoney_ZeroAmount() 
            throws AccountNotFoundException, InsufficientFundsException, TransactionFailedException {
        transactionService.transferMoney(1, "ACC1234567890", 
            BigDecimal.ZERO, "Test transfer");
    }
    
    @Test(expected = TransactionFailedException.class)
    public void testDepositMoney_NegativeAmount() 
            throws AccountNotFoundException, TransactionFailedException {
        transactionService.depositMoney(1, new BigDecimal("-100.00"), "Test deposit");
    }
}
