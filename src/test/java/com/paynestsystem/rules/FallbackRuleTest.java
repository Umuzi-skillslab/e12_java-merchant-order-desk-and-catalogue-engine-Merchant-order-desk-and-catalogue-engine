package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class FallbackRuleTest {

    private final FallbackRule rule = new FallbackRule(99);

    @Test
    void matchesNonNullTransaction() {
        Transaction transaction =
                new Transaction(new BigDecimal("100.00"), "BankA", Instant.now());

        assertTrue(rule.matches(transaction));
    }

    @Test
    void doesNotMatchNullTransaction() {
        assertFalse(rule.matches(null));
    }
}