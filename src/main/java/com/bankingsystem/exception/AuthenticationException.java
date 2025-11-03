package com.bankingsystem.exception;

/**
 * Exception thrown when authentication fails
 */
public class AuthenticationException extends BankingException {
    
    public AuthenticationException(String message) {
        super(message);
    }
}
