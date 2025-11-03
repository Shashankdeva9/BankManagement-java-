<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.bankingsystem.model.*" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Banking System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) {
            response.sendRedirect(request.getContextPath() + "/user/dashboard");
            return;
        }
        String username = (String) session.getAttribute("username");
        List<User> users = (List<User>) request.getAttribute("users");
        List<Account> accounts = (List<Account>) request.getAttribute("accounts");
        List<DepositRequest> pendingRequests = (List<DepositRequest>) request.getAttribute("pendingRequests");
        Integer pendingCount = (Integer) request.getAttribute("pendingCount");
    %>
    
    <div class="dashboard">
        <nav class="navbar">
            <h1>Banking System - Admin Panel</h1>
            <div class="nav-right">
                <span>Welcome, <%= username %> (Admin)</span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Logout</a>
            </div>
        </nav>
        
        <div class="dashboard-content">
            <% if (request.getParameter("error") != null) { %>
                <div class="alert alert-error">
                    <%= request.getParameter("error") %>
                </div>
            <% } %>
            
            <% if (request.getParameter("success") != null) { %>
                <div class="alert alert-success">
                    <%= request.getParameter("success") %>
                </div>
            <% } %>
            
            <!-- Statistics -->
            <section class="section">
                <h2>Overview</h2>
                <div class="stats-grid">
                    <div class="stat-card">
                        <h3>Total Users</h3>
                        <p class="stat-number"><%= users != null ? users.size() : 0 %></p>
                    </div>
                    <div class="stat-card">
                        <h3>Total Accounts</h3>
                        <p class="stat-number"><%= accounts != null ? accounts.size() : 0 %></p>
                    </div>
                    <div class="stat-card">
                        <h3>Pending Deposits</h3>
                        <p class="stat-number"><%= pendingCount != null ? pendingCount : 0 %></p>
                    </div>
                </div>
            </section>
            
            <!-- Pending Deposit Requests -->
            <section class="section">
                <h2>Pending Deposit Requests</h2>
                <% if (pendingRequests != null && !pendingRequests.isEmpty()) { %>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Request ID</th>
                                <th>User</th>
                                <th>Account Number</th>
                                <th>Amount</th>
                                <th>Current Balance</th>
                                <th>Request Date</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (DepositRequest depositReq : pendingRequests) { %>
                                <tr>
                                    <td><%= depositReq.getRequestId() %></td>
                                    <td>
                                        <%= depositReq.getFullName() %><br>
                                        <small><%= depositReq.getEmail() %></small>
                                    </td>
                                    <td><%= depositReq.getAccountNumber() %></td>
                                    <td class="amount">₹<%= String.format("%.2f", depositReq.getAmount()) %></td>
                                    <td>₹<%= String.format("%.2f", depositReq.getCurrentBalance()) %></td>
                                    <td><%= depositReq.getRequestDate() %></td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/admin/process-deposit" method="post" style="display: inline;">
                                            <input type="hidden" name="requestId" value="<%= depositReq.getRequestId() %>">
                                            <input type="text" name="adminNotes" placeholder="Notes (optional)" class="inline-input">
                                            <button type="submit" name="action" value="approve" class="btn btn-success btn-sm">Approve</button>
                                            <button type="submit" name="action" value="reject" class="btn btn-danger btn-sm">Reject</button>
                                        </form>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                <% } else { %>
                    <p>No pending deposit requests.</p>
                <% } %>
            </section>
            
            <!-- All Users -->
            <section class="section">
                <h2>All Users</h2>
                <% if (users != null && !users.isEmpty()) { %>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>User ID</th>
                                <th>Username</th>
                                <th>Full Name</th>
                                <th>Email</th>
                                <th>Phone</th>
                                <th>Status</th>
                                <th>Created At</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (User user : users) { %>
                                <tr>
                                    <td><%= user.getUserId() %></td>
                                    <td><%= user.getUsername() %></td>
                                    <td><%= user.getFullName() %></td>
                                    <td><%= user.getEmail() %></td>
                                    <td><%= user.getPhone() %></td>
                                    <td>
                                        <span class="status <%= user.isActive() ? "active" : "inactive" %>">
                                            <%= user.isActive() ? "Active" : "Inactive" %>
                                        </span>
                                    </td>
                                    <td><%= user.getCreatedAt() %></td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                <% } else { %>
                    <p>No users found.</p>
                <% } %>
            </section>
            
            <!-- All Accounts -->
            <section class="section">
                <h2>All Accounts</h2>
                <% if (accounts != null && !accounts.isEmpty()) { %>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Account ID</th>
                                <th>Account Number</th>
                                <th>Account Holder</th>
                                <th>Type</th>
                                <th>Balance</th>
                                <th>Status</th>
                                <th>Created At</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Account account : accounts) { %>
                                <tr>
                                    <td><%= account.getAccountId() %></td>
                                    <td><%= account.getAccountNumber() %></td>
                                    <td><%= account.getFullName() %></td>
                                    <td><%= account.getAccountType() %></td>
                                    <td class="amount">₹<%= String.format("%.2f", account.getBalance()) %></td>
                                    <td>
                                        <span class="status <%= account.isActive() ? "active" : "inactive" %>">
                                            <%= account.isActive() ? "Active" : "Inactive" %>
                                        </span>
                                    </td>
                                    <td><%= account.getCreatedAt() %></td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                <% } else { %>
                    <p>No accounts found.</p>
                <% } %>
            </section>
        </div>
    </div>
</body>
</html>
