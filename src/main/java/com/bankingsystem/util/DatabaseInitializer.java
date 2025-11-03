package com.bankingsystem.util;

import com.bankingsystem.exception.BankingException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Utility class for initializing the database with essential data.
 * Automatically creates admin account if it doesn't exist.
 */
public class DatabaseInitializer {
    private static final Logger logger = LogManager.getLogger(DatabaseInitializer.class);

    // Admin credentials - change these if needed
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "virtusa@123";
    private static final String ADMIN_EMAIL = "admin@bankingsystem.com";
    private static final String ADMIN_FULL_NAME = "System Administrator";
    private static final String ADMIN_PHONE = "9999999999";
    private static final double INITIAL_BALANCE = 100000.00;

    /**
     * Initializes the database by ensuring admin account exists.
     * This method is safe to call multiple times - it won't create duplicates.
     */
    public static void initialize() {
        logger.info("Checking database initialization status...");
        
        try {
            if (!adminExists()) {
                logger.warn("Admin account not found. Creating default admin account...");
                createAdminAccount();
                logger.info("Admin account created successfully!");
                logger.info("Default credentials - Username: {}, Password: {}", ADMIN_USERNAME, ADMIN_PASSWORD);
            } else {
                logger.info("Admin account already exists. Skipping initialization.");
            }
        } catch (Exception e) {
            logger.error("Error during database initialization: {}", e.getMessage(), e);
            // Don't throw exception - allow app to continue even if init fails
        }
    }

    /**
     * Checks if admin account exists in the database.
     * @return true if admin exists, false otherwise
     */
    private static boolean adminExists() {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? AND is_admin = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ADMIN_USERNAME);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking admin existence: {}", e.getMessage(), e);
            return true; // Assume exists to prevent duplicate creation attempts
        }
    }

    /**
     * Creates the admin account with default credentials.
     * @throws BankingException if account creation fails
     */
    private static void createAdminAccount() throws BankingException {
        Connection conn = null;
        PreparedStatement pstmtUser = null;
        PreparedStatement pstmtAccount = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Hash the password
            String passwordHash = BCrypt.hashpw(ADMIN_PASSWORD, BCrypt.gensalt());
            
            // Insert admin user
            String sqlUser = "INSERT INTO users (username, password_hash, email, full_name, phone, is_admin, is_active) " +
                           "VALUES (?, ?, ?, ?, ?, 1, 1)";
            pstmtUser = conn.prepareStatement(sqlUser, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmtUser.setString(1, ADMIN_USERNAME);
            pstmtUser.setString(2, passwordHash);
            pstmtUser.setString(3, ADMIN_EMAIL);
            pstmtUser.setString(4, ADMIN_FULL_NAME);
            pstmtUser.setString(5, ADMIN_PHONE);
            
            int rowsAffected = pstmtUser.executeUpdate();
            if (rowsAffected == 0) {
                throw new BankingException("Failed to create admin user");
            }
            
            // Get generated user ID
            ResultSet rs = pstmtUser.getGeneratedKeys();
            if (!rs.next()) {
                throw new BankingException("Failed to retrieve admin user ID");
            }
            int userId = rs.getInt(1);
            
            // Generate account number
            String accountNumber = "ACC" + String.format("%010d", userId);
            
            // Create admin account
            String sqlAccount = "INSERT INTO accounts (user_id, account_number, balance, account_type, is_active) " +
                              "VALUES (?, ?, ?, 'SAVINGS', 1)";
            pstmtAccount = conn.prepareStatement(sqlAccount);
            pstmtAccount.setInt(1, userId);
            pstmtAccount.setString(2, accountNumber);
            pstmtAccount.setDouble(3, INITIAL_BALANCE);
            
            rowsAffected = pstmtAccount.executeUpdate();
            if (rowsAffected == 0) {
                throw new BankingException("Failed to create admin account");
            }
            
            conn.commit(); // Commit transaction
            logger.info("Admin user created with ID: {}, Account: {}, Balance: ₹{}", 
                       userId, accountNumber, String.format("%.2f", INITIAL_BALANCE));
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("Error rolling back transaction: {}", ex.getMessage(), ex);
                }
            }
            logger.error("Database error creating admin account: {}", e.getMessage(), e);
            throw new BankingException("Failed to create admin account: " + e.getMessage(), e);
        } finally {
            try {
                if (pstmtUser != null) pstmtUser.close();
                if (pstmtAccount != null) pstmtAccount.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                logger.error("Error closing resources: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * Displays initialization status and credentials (for development/setup).
     */
    public static void displayInitInfo() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("DATABASE INITIALIZATION STATUS");
        System.out.println("=".repeat(50));
        
        if (adminExists()) {
            System.out.println("✅ Admin account: EXISTS");
            System.out.println("\nDefault Admin Credentials:");
            System.out.println("  Username: " + ADMIN_USERNAME);
            System.out.println("  Password: " + ADMIN_PASSWORD);
        } else {
            System.out.println("❌ Admin account: NOT FOUND");
            System.out.println("\n⚠️  Please run database setup script:");
            System.out.println("   mysql -u root -p < database\\setup-complete.sql");
        }
        
        System.out.println("=".repeat(50) + "\n");
    }
}
