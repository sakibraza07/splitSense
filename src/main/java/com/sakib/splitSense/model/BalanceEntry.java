package com.sakib.splitSense.model;

import java.math.BigDecimal;

public class BalanceEntry {
    private Long userId;
    private String userName;
    private BigDecimal netBalance;

    public BalanceEntry(Long userId, String userName, BigDecimal netBalance) {
        this.userId = userId;
        this.userName = userName;
        this.netBalance = netBalance;
    }

    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public BigDecimal getNetBalance() { return netBalance; }
}