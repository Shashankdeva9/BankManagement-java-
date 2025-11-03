package com.bankingsystem.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * DepositRequest entity representing a user's request to deposit money
 */
public class DepositRequest {
    private int requestId;
    private int userId;
    private int accountId;
    private BigDecimal amount;
    private String status;
    private Timestamp requestDate;
    private Timestamp processedDate;
    private Integer processedBy;
    private String adminNotes;

    // For joined queries
    private String username;
    private String fullName;
    private String email;
    private String accountNumber;
    private BigDecimal currentBalance;
    private String processedByUsername;

    // Constructors
    public DepositRequest() {
    }

    public DepositRequest(int userId, int accountId, BigDecimal amount) {
        this.userId = userId;
        this.accountId = accountId;
        this.amount = amount;
        this.status = "PENDING";
    }

    // Getters and Setters
    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Timestamp requestDate) {
        this.requestDate = requestDate;
    }

    public Timestamp getProcessedDate() {
        return processedDate;
    }

    public void setProcessedDate(Timestamp processedDate) {
        this.processedDate = processedDate;
    }

    public Integer getProcessedBy() {
        return processedBy;
    }

    public void setProcessedBy(Integer processedBy) {
        this.processedBy = processedBy;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    public String getProcessedByUsername() {
        return processedByUsername;
    }

    public void setProcessedByUsername(String processedByUsername) {
        this.processedByUsername = processedByUsername;
    }

    @Override
    public String toString() {
        return "DepositRequest{" +
                "requestId=" + requestId +
                ", userId=" + userId +
                ", accountId=" + accountId +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", requestDate=" + requestDate +
                '}';
    }
}
