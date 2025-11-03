package com.bankingsystem.exception;

/**
 * Exception thrown when transaction fails
 */
public class TransactionFailedException extends BankingException {
    
    public TransactionFailedException(String message) {
        super(message);
    }
    
    public TransactionFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
