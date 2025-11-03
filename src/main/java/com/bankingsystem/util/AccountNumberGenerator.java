package com.bankingsystem.util;

import java.security.SecureRandom;
import java.util.Random;

/**
 * Utility class for generating account numbers
 */
public class AccountNumberGenerator {
    private static final String ACCOUNT_PREFIX = "ACC";
    private static final int ACCOUNT_NUMBER_LENGTH = 10;
    private static final Random random = new SecureRandom();
    
    /**
     * Generate a unique account number
     * @return Account number in format ACC1234567890
     */
    public static String generateAccountNumber() {
        StringBuilder accountNumber = new StringBuilder(ACCOUNT_PREFIX);
        for (int i = 0; i < ACCOUNT_NUMBER_LENGTH; i++) {
            accountNumber.append(random.nextInt(10));
        }
        return accountNumber.toString();
    }
}
