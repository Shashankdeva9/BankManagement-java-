package com.bankingsystem.servlet;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.DepositRequest;
import com.bankingsystem.model.User;
import com.bankingsystem.service.AdminService;
import com.bankingsystem.service.DepositRequestService;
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

/**
 * Servlet for admin dashboard
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(AdminDashboardServlet.class);
    private AdminService adminService;
    private DepositRequestService depositRequestService;
    
    @Override
    public void init() throws ServletException {
        adminService = new AdminService();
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
        
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) {
            response.sendRedirect(request.getContextPath() + "/user/dashboard");
            return;
        }
        
        try {
            // Get all users
            List<User> users = adminService.getAllNonAdminUsers();
            request.setAttribute("users", users);
            
            // Get all accounts
            List<Account> accounts = adminService.getAllAccounts();
            request.setAttribute("accounts", accounts);
            
            // Get pending deposit requests
            List<DepositRequest> pendingRequests = depositRequestService.getPendingRequests();
            request.setAttribute("pendingRequests", pendingRequests);
            
            int pendingCount = depositRequestService.getPendingCount();
            request.setAttribute("pendingCount", pendingCount);
            
            request.getRequestDispatcher("/admin-dashboard.jsp").forward(request, response);
            
        } catch (SQLException e) {
            logger.error("Error loading admin dashboard", e);
            request.setAttribute("error", "Error loading dashboard data");
            request.getRequestDispatcher("/admin-dashboard.jsp").forward(request, response);
        }
    }
}
