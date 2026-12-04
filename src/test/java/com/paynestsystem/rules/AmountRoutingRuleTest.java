package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AmountRoutingRuleTest {

    private final AmountRoutingRule rule =
            new AmountRoutingRule(1, new BigDecimal("5000.00"));

    @Test
    void matchesTransactionAtThreshold() {
        Transaction transaction =
                new Transaction(new BigDecimal("5000.00"), "BankA", Instant.now());

        assertTrue(rule.matches(transaction));
    }

    @Test
    void matchesTransactionAboveThreshold() {
        Transaction transaction =
                new Transaction(new BigDecimal("5000.01"), "BankA", Instant.now());

        assertTrue(rule.matches(transaction));
    }

    @Test
    void doesNotMatchTransactionBelowThreshold() {
        Transaction transaction =
                new Transaction(new BigDecimal("4999.99"), "BankA", Instant.now());

        assertFalse(rule.matches(transaction));
    }

    @Test
    void doesNotMatchNullTransaction() {
        assertFalse(rule.matches(null));
    }
}