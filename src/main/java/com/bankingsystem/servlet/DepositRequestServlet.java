package com.bankingsystem.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.bankingsystem.exception.BankingException;
import com.bankingsystem.model.DepositRequest;
import com.bankingsystem.service.DepositRequestService;

@WebServlet("/user/deposit-request")
public class DepositRequestServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(DepositRequestServlet.class);
    private DepositRequestService depositRequestService;
    
    @Override
    public void init() throws ServletException {
        depositRequestService = new DepositRequestService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        int userId = (int) session.getAttribute("userId");
        
        try {
            List<DepositRequest> requests = depositRequestService.getUserRequests(userId);
            request.setAttribute("depositRequests", requests);
            request.getRequestDispatcher("/user-deposit-requests.jsp").forward(request, response);
        } catch (SQLException e) {
            logger.error("Error loading deposit requests", e);
            request.setAttribute("error", "Error loading deposit requests");
            request.getRequestDispatcher("/user-deposit-requests.jsp").forward(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        int userId = (int) session.getAttribute("userId");
        
        try {
            int accountId = Integer.parseInt(request.getParameter("accountId"));
            BigDecimal amount = new BigDecimal(request.getParameter("amount"));
            
            depositRequestService.createDepositRequest(userId, accountId, amount);
            
            response.sendRedirect(request.getContextPath() + "/user/dashboard?success=Deposit request submitted successfully");
            
        } catch (BankingException e) {
            logger.warn("Deposit request failed: {}", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/user/dashboard?error=" + e.getMessage());
        } catch (NumberFormatException e) {
            logger.error("Invalid deposit request parameters", e);
            response.sendRedirect(request.getContextPath() + "/user/dashboard?error=Invalid amount");
        }
    }
}
