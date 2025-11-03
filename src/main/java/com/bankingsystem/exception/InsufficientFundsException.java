package com.bankingsystem.exception;

/**
 * Exception thrown when insufficient funds for a transaction
 */
public class InsufficientFundsException extends BankingException {
    
    public InsufficientFundsException(String message) {
        super(message);
    }
}
