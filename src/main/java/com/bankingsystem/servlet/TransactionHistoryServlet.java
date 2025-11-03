package com.bankingsystem.servlet;

import com.bankingsystem.model.Transaction;
import com.bankingsystem.service.TransactionService;
import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


@WebServlet("/user/transactions")
public class TransactionHistoryServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(TransactionHistoryServlet.class);
    private TransactionService transactionService;
    
    @Override
    public void init() throws ServletException {
        transactionService = new TransactionService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        try {
            int accountId = Integer.parseInt(request.getParameter("accountId"));
            int page = request.getParameter("page") != null ? 
                      Integer.parseInt(request.getParameter("page")) : 1;
            int pageSize = 10;
            
            List<Transaction> transactions = transactionService.getAccountTransactions(
                accountId, page, pageSize);
            int totalTransactions = transactionService.getTransactionCount(accountId);
            
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            
            Gson gson = new Gson();
            String json = gson.toJson(new TransactionResponse(
                transactions, page, totalTransactions, pageSize));
            
            response.getWriter().write(json);
            
        } catch (SQLException e) {
            logger.error("Error fetching transactions", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } catch (NumberFormatException e) {
            logger.error("Invalid parameters", e);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
    
    private static class TransactionResponse {
        private List<Transaction> transactions;
        private int currentPage;
        private int totalPages;
        private int totalTransactions;
        
        public TransactionResponse(List<Transaction> transactions, int currentPage, 
                                  int totalTransactions, int pageSize) {
            this.transactions = transactions;
            this.currentPage = currentPage;
            this.totalTransactions = totalTransactions;
            this.totalPages = (int) Math.ceil((double) totalTransactions / pageSize);
        }
    }
}
