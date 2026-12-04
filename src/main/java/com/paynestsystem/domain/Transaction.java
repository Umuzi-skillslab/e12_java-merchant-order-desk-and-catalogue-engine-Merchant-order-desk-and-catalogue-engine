package com.paynestsystem.domain;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction {

    private final BigDecimal amount;
    private final String bank;
    private final Instant timestamp;

    public Transaction(BigDecimal amount, String bank, Instant timestamp) {
        this.amount = amount;
        this.bank = bank;
        this.timestamp = timestamp;
    }

    // Keeps compatibility with existing code that passes a double.
    public Transaction(double amount, String bank, Instant timestamp) {
        this(BigDecimal.valueOf(amount), bank, timestamp);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getBank() {
        return bank;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}