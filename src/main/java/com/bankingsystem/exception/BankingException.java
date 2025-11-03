package com.bankingsystem.exception;

/**
 * Base exception for all banking system exceptions
 */
public class BankingException extends Exception {
    
    public BankingException(String message) {
        super(message);
    }
    
    public BankingException(String message, Throwable cause) {
        super(message, cause);
    }
}
