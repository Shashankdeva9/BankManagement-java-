package com.bankingsystem.exception;

/**
 * Exception thrown when account is not found
 */
public class AccountNotFoundException extends BankingException {
    
    public AccountNotFoundException(String message) {
        super(message);
    }
}
