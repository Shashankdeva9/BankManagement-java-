package com.bankingsystem.servlet;

import java.io.IOException;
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

import com.bankingsystem.model.Account;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.TransactionService;


@WebServlet("/user/dashboard")
public class UserDashboardServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(UserDashboardServlet.class);
    private AccountService accountService;
    private TransactionService transactionService;
    
    @Override
    public void init() throws ServletException {
        accountService = new AccountService();
        transactionService = new TransactionService();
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

            List<Account> accounts = accountService.getUserAccounts(userId);
            request.setAttribute("accounts", accounts);
            
           
            if (!accounts.isEmpty()) {
                int accountId = accounts.get(0).getAccountId();
                int page = 1;
                int pageSize = 10;
                
                String pageParam = request.getParameter("page");
                if (pageParam != null) {
                    try {
                        page = Integer.parseInt(pageParam);
                    } catch (NumberFormatException e) {
                        page = 1;
                    }
                }
                
                List<Transaction> transactions = transactionService.getAccountTransactions(accountId, page, pageSize);
                int totalTransactions = transactionService.getTransactionCount(accountId);
                int totalPages = (int) Math.ceil((double) totalTransactions / pageSize);
                
                request.setAttribute("transactions", transactions);
                request.setAttribute("currentPage", page);
                request.setAttribute("totalPages", totalPages);
                request.setAttribute("selectedAccountId", accountId);
            }
            
            request.getRequestDispatcher("/user-dashboard.jsp").forward(request, response);
            
        } catch (SQLException e) {
            logger.error("Error loading user dashboard", e);
            request.setAttribute("error", "Error loading dashboard data");
            request.getRequestDispatcher("/user-dashboard.jsp").forward(request, response);
        }
    }
}
