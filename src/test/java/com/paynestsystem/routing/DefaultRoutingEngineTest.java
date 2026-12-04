package com.paynestsystem.routing;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.ProviderA;
import com.paynestsystem.providers.ProviderB;
import com.paynestsystem.rules.AmountRoutingRule;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;
import com.paynestsystem.rules.RoutingRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultRoutingEngineTest {

    @Test
    void selectsProviderAWhenAmountMeetsThresholdAndBankIsSupported() {
        RoutingConfig config = new RoutingConfig();
        config.setProviderPriority(List.of("ProviderA", "ProviderB"));
        config.setThresholds(Map.of("ProviderA", new BigDecimal("5000")));
        config.setSupportedBanks(Set.of("Capitec"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new AmountRoutingRule(
                        2,
                        config,
                        "ProviderA"),
                new FallbackRule(3, "ProviderB")
        );

        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                rules,
                List.of(providerA, providerB),
                config);

        Transaction transaction = new Transaction(
                new BigDecimal("6000"),
                "Capitec",
                Instant.now());

        RouteDecision decision = engine.route(transaction);

        assertSame(providerA, decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
    }

    @Test
    void selectsProviderBAsFallbackWhenAmountIsBelowProviderAThreshold() {
        RoutingConfig config = new RoutingConfig();
        config.setProviderPriority(List.of("ProviderA", "ProviderB"));
        config.setThresholds(Map.of("ProviderA", new BigDecimal("5000")));
        config.setSupportedBanks(Set.of("Capitec"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new AmountRoutingRule(
                        2,
                        config,
                        "ProviderA"),
                new FallbackRule(3, "ProviderB")
        );

        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                rules,
                List.of(providerA, providerB),
                config);

        Transaction transaction = new Transaction(
                new BigDecimal("4000"),
                "Capitec",
                Instant.now());

        RouteDecision decision = engine.route(transaction);

        assertSame(providerB, decision.getSelectedProvider());
        assertTrue(decision.isFallbackUsed());
    }

    @Test
    void returnsNoProviderWhenBankIsUnsupported() {
        RoutingConfig config = new RoutingConfig();
        config.setProviderPriority(List.of("ProviderA", "ProviderB"));
        config.setThresholds(Map.of("ProviderA", new BigDecimal("5000")));
        config.setSupportedBanks(Set.of("Capitec"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new AmountRoutingRule(
                        2,
                        config,
                        "ProviderA"),
                new FallbackRule(3, "ProviderB")
        );

        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                rules,
                List.of(providerA, providerB),
                config);

        Transaction transaction = new Transaction(
                new BigDecimal("6000"),
                "UnsupportedBank",
                Instant.now());

        RouteDecision decision = engine.route(transaction);

        assertNull(decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
    }
}