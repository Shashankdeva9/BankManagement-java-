package com.bankingsystem.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification
 */
public class PasswordUtil {
    
    /**
     * Hash a plain text password
     * @param plainTextPassword Plain text password
     * @return Hashed password
     */
    public static String hashPassword(String plainTextPassword) {
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt(10));
    }
    
    /**
     * Verify a password against a hash
     * @param plainTextPassword Plain text password
     * @param hashedPassword Hashed password
     * @return true if password matches
     */
    public static boolean verifyPassword(String plainTextPassword, String hashedPassword) {
        return BCrypt.checkpw(plainTextPassword, hashedPassword);
    }
}
