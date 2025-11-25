package com.onlinebank.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Account {
    private int accNo;
    private int userId;
    private BigDecimal balance;
    private Timestamp createdAt;

    public int getAccNo() { return accNo; }
    public void setAccNo(int accNo) { this.accNo = accNo; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}