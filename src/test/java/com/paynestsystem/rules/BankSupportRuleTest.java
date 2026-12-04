package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BankSupportRuleTest {

    private final RoutingConfig config = createConfig();
    private final BankSupportRule rule = new BankSupportRule(1, config);

    private RoutingConfig createConfig() {
        RoutingConfig routingConfig = new RoutingConfig();
        routingConfig.setSupportedBanks(Set.of("BankA", "BankB"));
        return routingConfig;
    }

    @Test
    void matchesSupportedBank() {
        Transaction transaction =
                new Transaction(new BigDecimal("100.00"), "BankA", Instant.now());

        assertTrue(rule.matches(transaction));
    }

    @Test
    void matchesSupportedBankIgnoringLetterCase() {
        Transaction transaction =
                new Transaction(new BigDecimal("100.00"), "banka", Instant.now());

        assertTrue(rule.matches(transaction));
    }

    @Test
    void doesNotMatchUnsupportedBank() {
        Transaction transaction =
                new Transaction(new BigDecimal("100.00"), "BankC", Instant.now());

        assertFalse(rule.matches(transaction));
    }

    @Test
    void doesNotMatchNullTransaction() {
        assertFalse(rule.matches(null));
    }

    @Test
    void doesNotMatchTransactionWithNullBank() {
        Transaction transaction =
                new Transaction(new BigDecimal("100.00"), null, Instant.now());

        assertFalse(rule.matches(transaction));
    }
}