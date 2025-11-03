package com.bankingsystem.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility to generate BCrypt password hash for admin
 */
public class GenerateAdminPassword {
    public static void main(String[] args) {
        String password = "virtusa@123";
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        System.out.println("Hashed password for 'virtusa@123':");
        System.out.println(hashedPassword);
    }
}
