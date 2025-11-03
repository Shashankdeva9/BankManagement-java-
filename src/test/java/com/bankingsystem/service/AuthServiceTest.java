package com.bankingsystem.service;

import com.bankingsystem.dao.UserDAO;
import com.bankingsystem.exception.AuthenticationException;
import com.bankingsystem.exception.UserRegistrationException;
import com.bankingsystem.model.User;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.SQLException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService
 */
public class AuthServiceTest {
    
    private AuthService authService;
    
    @Mock
    private UserDAO userDAO;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        authService = new AuthService();
    }
    
    @Test
    public void testRegisterUser_Success() {
        try {
            int userId = authService.register("testuser", "password123", 
                "test@email.com", "Test User", "1234567890");
            assertTrue(userId > 0);
        } catch (UserRegistrationException e) {
            fail("Registration should succeed");
        }
    }
    
    @Test(expected = UserRegistrationException.class)
    public void testRegisterUser_ShortPassword() throws UserRegistrationException {
        authService.register("testuser", "pass", 
            "test@email.com", "Test User", "1234567890");
    }
    
    @Test(expected = UserRegistrationException.class)
    public void testRegisterUser_InvalidEmail() throws UserRegistrationException {
        authService.register("testuser", "password123", 
            "invalid-email", "Test User", "1234567890");
    }
    
    @Test(expected = UserRegistrationException.class)
    public void testRegisterUser_ShortUsername() throws UserRegistrationException {
        authService.register("ab", "password123", 
            "test@email.com", "Test User", "1234567890");
    }
}
