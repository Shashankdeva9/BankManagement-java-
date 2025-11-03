package com.bankingsystem.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for PasswordUtil
 */
public class PasswordUtilTest {
    
    @Test
    public void testHashPassword() {
        String plainPassword = "testPassword123";
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        assertNotNull(hashedPassword);
        assertNotEquals(plainPassword, hashedPassword);
        assertTrue(hashedPassword.length() > 0);
    }
    
    @Test
    public void testVerifyPassword_Success() {
        String plainPassword = "testPassword123";
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        boolean isValid = PasswordUtil.verifyPassword(plainPassword, hashedPassword);
        assertTrue(isValid);
    }
    
    @Test
    public void testVerifyPassword_Failure() {
        String plainPassword = "testPassword123";
        String wrongPassword = "wrongPassword456";
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        boolean isValid = PasswordUtil.verifyPassword(wrongPassword, hashedPassword);
        assertFalse(isValid);
    }
}
