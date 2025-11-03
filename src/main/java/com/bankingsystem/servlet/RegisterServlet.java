package com.bankingsystem.servlet;

import com.bankingsystem.exception.UserRegistrationException;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.AuthService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;


@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(RegisterServlet.class);
    private AuthService authService;
    private AccountService accountService;
    
    @Override
    public void init() throws ServletException {
        authService = new AuthService();
        accountService = new AccountService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String email = request.getParameter("email");
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        
        try {
            
            if (!password.equals(confirmPassword)) {
                throw new UserRegistrationException("Passwords do not match");
            }
            
          
            int userId = authService.register(username, password, email, fullName, phone);
            
            
            accountService.createAccount(userId, "SAVINGS");
            
            logger.info("User registered successfully: {}", username);
            
            request.setAttribute("success", "Registration successful! Please login.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            
        } catch (UserRegistrationException e) {
            logger.warn("Registration failed: {}", e.getMessage());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        } catch (SQLException e) {
            logger.error("Error creating account for new user", e);
            request.setAttribute("error", "Registration successful but account creation failed. Please contact support.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
}
