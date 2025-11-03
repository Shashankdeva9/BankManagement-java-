<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.bankingsystem.model.*" %>
<%@ page import="java.math.BigDecimal" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Dashboard - Banking System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        String username = (String) session.getAttribute("username");
        List<Account> accounts = (List<Account>) request.getAttribute("accounts");
        List<Transaction> transactions = (List<Transaction>) request.getAttribute("transactions");
        Integer currentPage = (Integer) request.getAttribute("currentPage");
        Integer totalPages = (Integer) request.getAttribute("totalPages");
        Integer selectedAccountId = (Integer) request.getAttribute("selectedAccountId");
    %>
    
    <div class="dashboard">
        <nav class="navbar">
            <h1>Banking System</h1>
            <div class="nav-right">
                <span>Welcome, <%= username %></span>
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
            
            <!-- Accounts Section -->
            <section class="section">
                <h2>My Accounts</h2>
                <div class="accounts-grid">
                    <% if (accounts != null && !accounts.isEmpty()) {
                        for (Account account : accounts) { %>
                            <div class="account-card">
                                <h3><%= account.getAccountType() %> Account</h3>
                                <p class="account-number"><%= account.getAccountNumber() %></p>
                                <p class="balance">₹<%= String.format("%.2f", account.getBalance()) %></p>
                                <span class="status <%= account.isActive() ? "active" : "inactive" %>">
                                    <%= account.isActive() ? "Active" : "Inactive" %>
                                </span>
                            </div>
                    <%  }
                    } else { %>
                        <p>No accounts found.</p>
                    <% } %>
                </div>
            </section>
            
            <!-- Quick Actions -->
            <section class="section">
                <h2>Quick Actions</h2>
                <div class="actions-grid">
                    <div class="action-card">
                        <h3>Request Deposit</h3>
                        <form action="${pageContext.request.contextPath}/user/deposit-request" method="post">
                            <div class="form-group">
                                <label for="depositAccountId">Select Account:</label>
                                <select id="depositAccountId" name="accountId" required>
                                    <% if (accounts != null) {
                                        for (Account account : accounts) { %>
                                            <option value="<%= account.getAccountId() %>">
                                                <%= account.getAccountNumber() %> - <%= account.getAccountType() %>
                                            </option>
                                    <%  }
                                    } %>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="depositAmount">Amount:</label>
                                <input type="number" id="depositAmount" name="amount" step="0.01" min="0.01" required>
                            </div>
                            <button type="submit" class="btn btn-success">Submit Request</button>
                        </form>
                    </div>
                    
                    <div class="action-card">
                        <h3>Transfer Money</h3>
                        <form action="${pageContext.request.contextPath}/user/transfer" method="post">
                            <div class="form-group">
                                <label for="fromAccountId">From Account:</label>
                                <select id="fromAccountId" name="fromAccountId" required>
                                    <% if (accounts != null) {
                                        for (Account account : accounts) { %>
                                            <option value="<%= account.getAccountId() %>">
                                                <%= account.getAccountNumber() %> - ₹<%= String.format("%.2f", account.getBalance()) %>
                                            </option>
                                    <%  }
                                    } %>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="toAccountNumber">To Account Number:</label>
                                <input type="text" id="toAccountNumber" name="toAccountNumber" required>
                            </div>
                            <div class="form-group">
                                <label for="transferAmount">Amount:</label>
                                <input type="number" id="transferAmount" name="amount" step="0.01" min="0.01" required>
                            </div>
                            <div class="form-group">
                                <label for="description">Description:</label>
                                <input type="text" id="description" name="description" required>
                            </div>
                            <button type="submit" class="btn btn-primary">Transfer</button>
                        </form>
                    </div>
                </div>
            </section>
            
            <!-- Recent Transactions -->
            <section class="section">
                <h2>Recent Transactions</h2>
                <% if (transactions != null && !transactions.isEmpty()) { %>
                    <table class="transactions-table">
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Type</th>
                                <th>From/To</th>
                                <th>Description</th>
                                <th>Amount</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Transaction transaction : transactions) {
                                boolean isIncoming = transaction.getToAccountId() != null && 
                                                    transaction.getToAccountId().equals(selectedAccountId);
                                String rowClass = isIncoming ? "incoming" : "outgoing";
                                String amountSign = isIncoming ? "+" : "-";
                            %>
                                <tr class="<%= rowClass %>">
                                    <td><%= transaction.getTransactionDate() %></td>
                                    <td><%= transaction.getTransactionType() %></td>
                                    <td>
                                        <% if (isIncoming) { %>
                                            From: <%= transaction.getFromAccountNumber() != null ? transaction.getFromAccountNumber() : "External" %>
                                        <% } else { %>
                                            To: <%= transaction.getToAccountNumber() != null ? transaction.getToAccountNumber() : "External" %>
                                        <% } %>
                                    </td>
                                    <td><%= transaction.getDescription() %></td>
                                    <td class="amount"><%= amountSign %>₹<%= String.format("%.2f", transaction.getAmount()) %></td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                    
                    <!-- Pagination -->
                    <% if (totalPages != null && totalPages > 1) { %>
                        <div class="pagination">
                            <% if (currentPage > 1) { %>
                                <a href="?page=<%= currentPage - 1 %>" class="btn btn-secondary">Previous</a>
                            <% } %>
                            
                            <span>Page <%= currentPage %> of <%= totalPages %></span>
                            
                            <% if (currentPage < totalPages) { %>
                                <a href="?page=<%= currentPage + 1 %>" class="btn btn-secondary">Next</a>
                            <% } %>
                        </div>
                    <% } %>
                <% } else { %>
                    <p>No transactions found.</p>
                <% } %>
            </section>
        </div>
    </div>
</body>
</html>
