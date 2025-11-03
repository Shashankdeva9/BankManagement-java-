package com.bankingsystem.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for AccountNumberGenerator
 */
public class AccountNumberGeneratorTest {
    
    @Test
    public void testGenerateAccountNumber() {
        String accountNumber = AccountNumberGenerator.generateAccountNumber();
        
        assertNotNull(accountNumber);
        assertTrue(accountNumber.startsWith("ACC"));
        assertEquals(13, accountNumber.length()); // ACC + 10 digits
    }
    
    @Test
    public void testGenerateAccountNumber_Uniqueness() {
        String accountNumber1 = AccountNumberGenerator.generateAccountNumber();
        String accountNumber2 = AccountNumberGenerator.generateAccountNumber();
        
        assertNotEquals(accountNumber1, accountNumber2);
    }
}
