package com.paynestsystem.routing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.ProviderA;
import com.paynestsystem.providers.ProviderB;
import com.paynestsystem.risk.BasicRiskEvaluator;
import com.paynestsystem.rules.AmountRoutingRule;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;

public class RoutingDemo {

    public static void main(String[] args) {
        RoutingConfig config = new RoutingConfig();
        BigDecimal cutoff = config.getThresholds().get("providerBMinimumAmount");

        ProviderA randRoute = new ProviderA();
        ProviderB clearRoute = new ProviderB(false);

        AmountRoutingRule randRouteRule = new AmountRoutingRule(1, randRoute.id(), null, cutoff);
        AmountRoutingRule clearRouteRule = new AmountRoutingRule(2, clearRoute.id(), cutoff, null);

        BankSupportRule bankSupportRule = new BankSupportRule(20, Map.of(
                randRoute.id(), Set.of("Capitec", "Nedbank"),
                clearRoute.id(), Set.of("Capitec")));

        FallbackRule fallbackRule = new FallbackRule(30, bankSupportRule, Map.of(
                randRoute.id(), clearRoute.id(),
                clearRoute.id(), randRoute.id()));

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                List.of(randRouteRule, clearRouteRule, bankSupportRule, fallbackRule),
                List.of(randRoute, clearRoute));

        BasicRiskEvaluator riskEvaluator = new BasicRiskEvaluator(config);

        printDecision(
                "Low amount from Capitec",
                new Transaction(new BigDecimal("999.99"), "Capitec", Instant.now()),
                engine,
                riskEvaluator);

        printDecision(
                "Unsupported bank (FNB)",
                new Transaction(new BigDecimal("1000.00"), "FNB", Instant.now()),
                engine,
                riskEvaluator);

        printDecision(
                "ClearRoute outage",
                new Transaction(new BigDecimal("1000.00"), "Capitec", Instant.now()),
                engine,
                riskEvaluator);

        printDecision(
                "High-risk payment from Nedbank",
                new Transaction(new BigDecimal("10000.00"), "Nedbank", Instant.now()),
                engine,
                riskEvaluator);
    }

    private static void printDecision(
            String scenario,
            Transaction transaction,
            RoutingEngine engine,
            BasicRiskEvaluator riskEvaluator) {
        System.out.println("\n" + scenario);
        System.out.println("Risk level: " + riskEvaluator.evaluate(transaction));
        new DecisionLogger().log(engine.route(transaction));
    }
}