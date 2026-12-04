package com.paynestsystem.routing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.rules.AmountRoutingRule;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;

class DefaultRoutingEngineTest {

    private final PaymentProvider randRoute = new TestProvider("RandRoute", true);
    private final PaymentProvider clearRoute = new TestProvider("ClearRoute", true);

    @Test
    void routesAmountBelowCutoffToRandRoute() {
        RouteDecision decision = createEngine(clearRoute)
                .route(transaction("999.99", "Capitec"));

        assertSame(randRoute, decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
    }

    @Test
    void routesAmountAtCutoffToClearRoute() {
        RouteDecision decision = createEngine(clearRoute)
                .route(transaction("1000.00", "Capitec"));

        assertSame(clearRoute, decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
    }

    @Test
    void fallsBackWhenClearRouteDoesNotSupportNedbank() {
        RouteDecision decision = createEngine(clearRoute)
                .route(transaction("1000.00", "Nedbank"));

        assertSame(randRoute, decision.getSelectedProvider());
        assertTrue(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("Provider ClearRoute does not support Nedbank"));
        assertTrue(decision.getAppliedRules().contains("FallbackRule"));
    }

    @Test
    void returnsNoProviderForUnsupportedBank() {
        RouteDecision decision = createEngine(clearRoute)
                .route(transaction("1000.00", "FNB"));

        assertNull(decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("Unsupported bank: FNB"));
        assertEquals(List.of("BankSupportRule"), decision.getAppliedRules());
    }

    @Test
    void fallsBackWhenClearRouteIsUnavailable() {
        PaymentProvider unavailableClearRoute = new TestProvider("ClearRoute", false);

        RouteDecision decision = createEngine(unavailableClearRoute)
                .route(transaction("1000.00", "Capitec"));

        assertSame(randRoute, decision.getSelectedProvider());
        assertTrue(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("Provider ClearRoute is unavailable"));
    }

    @Test
    void routesAtSummitRouteCutoffWithoutOverlappingAmountRules() {
        PaymentProvider summitRoute = new TestProvider("SummitRoute", true);
        BigDecimal clearRouteMinimum = providerCutoff();
        BigDecimal summitRouteMinimum = new BigDecimal("20000.00");

        AmountRoutingRule randRouteRule = new AmountRoutingRule(1, randRoute.id(), null, clearRouteMinimum);
        AmountRoutingRule clearRouteRule = new AmountRoutingRule(2, clearRoute.id(), clearRouteMinimum,
                summitRouteMinimum);
        AmountRoutingRule summitRouteRule = new AmountRoutingRule(3, summitRoute.id(), summitRouteMinimum, null);

        BankSupportRule bankSupportRule = new BankSupportRule(20, Map.of(
                randRoute.id(), Set.of("Capitec", "Nedbank"),
                clearRoute.id(), Set.of("Capitec"),
                summitRoute.id(), Set.of("Capitec")));

        FallbackRule fallbackRule = new FallbackRule(
                30, bankSupportRule, Map.of(summitRoute.id(), clearRoute.id()));

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                List.of(randRouteRule, clearRouteRule, summitRouteRule, bankSupportRule, fallbackRule),
                List.of(randRoute, clearRoute, summitRoute));

        Transaction belowCutoff = transaction("19999.99", "Capitec");
        assertFalse(summitRouteRule.matches(belowCutoff));

        RouteDecision belowDecision = engine.route(belowCutoff);
        assertSame(clearRoute, belowDecision.getSelectedProvider());
        assertFalse(belowDecision.isFallbackUsed());

        Transaction atCutoff = transaction("20000.00", "Capitec");
        assertFalse(clearRouteRule.matches(atCutoff));

        RouteDecision atDecision = engine.route(atCutoff);
        assertSame(summitRoute, atDecision.getSelectedProvider());
        assertFalse(atDecision.isFallbackUsed());
    }

    @Test
    void triesLowerPriorityNumberFirstWhenBothAmountRulesMatch() {
        BigDecimal cutoff = providerCutoff();
        AmountRoutingRule clearRouteRule = new AmountRoutingRule(2, clearRoute.id(), cutoff, null);
        AmountRoutingRule randRouteRule = new AmountRoutingRule(1, randRoute.id(), cutoff, null);

        RouteDecision decision = createEngine(
                randRoute, clearRoute, clearRouteRule, randRouteRule)
                .route(transaction("1000.00", "Capitec"));

        assertSame(randRoute, decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("amount-rule priority 1"));
    }

    @Test
    void usesRegistrationOrderWhenMatchingAmountRulesHaveEqualPriority() {
        BigDecimal cutoff = providerCutoff();
        AmountRoutingRule clearRouteRule = new AmountRoutingRule(1, clearRoute.id(), cutoff, null);
        AmountRoutingRule randRouteRule = new AmountRoutingRule(1, randRoute.id(), cutoff, null);

        Transaction payment = transaction("1000.00", "Capitec");

        RouteDecision clearRouteFirst = createEngine(
                randRoute, clearRoute, clearRouteRule, randRouteRule).route(payment);
        RouteDecision randRouteFirst = createEngine(
                randRoute, clearRoute, randRouteRule, clearRouteRule).route(payment);

        assertSame(clearRoute, clearRouteFirst.getSelectedProvider());
        assertSame(randRoute, randRouteFirst.getSelectedProvider());
        assertFalse(clearRouteFirst.isFallbackUsed());
        assertFalse(randRouteFirst.isFallbackUsed());
        assertTrue(clearRouteFirst.getReason().contains("Equal priorities follow registration order."));
    }

    @Test
    void returnsNoProviderWhenPrimaryAndBackupAreUnavailable() {
        PaymentProvider unavailableRandRoute = new TestProvider(randRoute.id(), false);
        PaymentProvider unavailableClearRoute = new TestProvider(clearRoute.id(), false);

        BigDecimal cutoff = providerCutoff();
        AmountRoutingRule randRouteRule = new AmountRoutingRule(1, unavailableRandRoute.id(), null, cutoff);
        AmountRoutingRule clearRouteRule = new AmountRoutingRule(2, unavailableClearRoute.id(), cutoff, null);

        RouteDecision decision = createEngine(
                unavailableRandRoute, unavailableClearRoute, randRouteRule, clearRouteRule)
                .route(transaction("1000.00", "Capitec"));

        assertNull(decision.getSelectedProvider());
        assertTrue(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("Provider ClearRoute is unavailable"));
        assertTrue(decision.getReason().contains("No eligible fallback provider for Capitec"));
        assertTrue(decision.getAppliedRules().contains("FallbackRule"));
    }

    private DefaultRoutingEngine createEngine(PaymentProvider clearRouteProvider) {
        BigDecimal cutoff = providerCutoff();

        AmountRoutingRule randRouteRule = new AmountRoutingRule(1, randRoute.id(), null, cutoff);
        AmountRoutingRule clearRouteRule = new AmountRoutingRule(2, clearRouteProvider.id(), cutoff, null);

        return createEngine(randRoute, clearRouteProvider, randRouteRule, clearRouteRule);
    }

    private DefaultRoutingEngine createEngine(
            PaymentProvider randRouteProvider,
            PaymentProvider clearRouteProvider,
            AmountRoutingRule firstAmountRule,
            AmountRoutingRule secondAmountRule) {
        BankSupportRule bankSupportRule = new BankSupportRule(20, Map.of(
                randRouteProvider.id(), Set.of("Capitec", "Nedbank"),
                clearRouteProvider.id(), Set.of("Capitec")));

        FallbackRule fallbackRule = new FallbackRule(30, bankSupportRule, Map.of(
                randRouteProvider.id(), clearRouteProvider.id(),
                clearRouteProvider.id(), randRouteProvider.id()));

        return new DefaultRoutingEngine(
                List.of(firstAmountRule, secondAmountRule, bankSupportRule, fallbackRule),
                List.of(randRouteProvider, clearRouteProvider));
    }

    private BigDecimal providerCutoff() {
        return new RoutingConfig().getThresholds().get("providerBMinimumAmount");
    }

    private Transaction transaction(String amount, String bank) {
        return new Transaction(new BigDecimal(amount), bank, Instant.EPOCH);
    }

    private record TestProvider(String id, boolean available) implements PaymentProvider {

        @Override
        public boolean isAvailable() {
            return available;
        }

        @Override
        public boolean process(Transaction transaction) {
            throw new AssertionError("Routing should only select a provider");
        }
    }
}