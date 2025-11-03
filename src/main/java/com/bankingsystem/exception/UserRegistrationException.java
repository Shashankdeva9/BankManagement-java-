package com.bankingsystem.exception;

/**
 * Exception thrown when user registration fails
 */
public class UserRegistrationException extends BankingException {
    
    public UserRegistrationException(String message) {
        super(message);
    }
    
    public UserRegistrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
