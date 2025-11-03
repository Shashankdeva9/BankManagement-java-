package com.bankingsystem.servlet;

import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.exception.InsufficientFundsException;
import com.bankingsystem.exception.TransactionFailedException;
import com.bankingsystem.service.TransactionService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;


@WebServlet("/user/transfer")
public class TransferServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(TransferServlet.class);
    private TransactionService transactionService;
    
    @Override
    public void init() throws ServletException {
        transactionService = new TransactionService();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        try {
            int fromAccountId = Integer.parseInt(request.getParameter("fromAccountId"));
            String toAccountNumber = request.getParameter("toAccountNumber");
            BigDecimal amount = new BigDecimal(request.getParameter("amount"));
            String description = request.getParameter("description");
            
            transactionService.transferMoney(fromAccountId, toAccountNumber, amount, description);
            
            response.sendRedirect(request.getContextPath() + "/user/dashboard?success=Transfer successful");
            
        } catch (AccountNotFoundException | InsufficientFundsException | TransactionFailedException e) {
            logger.warn("Transfer failed: {}", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/user/dashboard?error=" + e.getMessage());
        } catch (NumberFormatException e) {
            logger.error("Invalid transfer parameters", e);
            response.sendRedirect(request.getContextPath() + "/user/dashboard?error=Invalid amount");
        }
    }
}
