package com.bankingsystem.servlet;

import com.bankingsystem.exception.BankingException;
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


@WebServlet("/admin/process-deposit")
public class ProcessDepositServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(ProcessDepositServlet.class);
    private DepositRequestService depositRequestService;
    
    @Override
    public void init() throws ServletException {
        depositRequestService = new DepositRequestService();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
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
        
        int adminId = (int) session.getAttribute("userId");
        
        try {
            int requestId = Integer.parseInt(request.getParameter("requestId"));
            String action = request.getParameter("action");
            String adminNotes = request.getParameter("adminNotes");
            
            if ("approve".equals(action)) {
                depositRequestService.approveRequest(requestId, adminId, adminNotes);
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?success=Deposit request approved");
            } else if ("reject".equals(action)) {
                depositRequestService.rejectRequest(requestId, adminId, adminNotes);
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?success=Deposit request rejected");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=Invalid action");
            }
            
        } catch (BankingException e) {
            logger.error("Error processing deposit request", e);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=" + e.getMessage());
        } catch (NumberFormatException e) {
            logger.error("Invalid request ID", e);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=Invalid request");
        }
    }
}
