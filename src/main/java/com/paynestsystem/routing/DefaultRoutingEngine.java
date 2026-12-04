package com.paynestsystem.routing;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.rules.FallbackRule;
import com.paynestsystem.rules.RoutingRule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DefaultRoutingEngine implements RoutingEngine {

    private final List<RoutingRule> rules;
    private final List<PaymentProvider> providers;
    private final RoutingConfig config;

    public DefaultRoutingEngine(
            List<RoutingRule> rules,
            List<PaymentProvider> providers,
            RoutingConfig config) {
        this.rules = new ArrayList<>(rules);
        this.providers = new ArrayList<>(providers);
        this.config = Objects.requireNonNull(config, "RoutingConfig must not be null");
    }

    @Override
    public RouteDecision route(Transaction transaction) {
        if (transaction == null) {
            return new RouteDecision(
                    null,
                    "Transaction is missing.",
                    List.of(),
                    false);
        }

        List<RoutingRule> orderedRules = new ArrayList<>(rules);
        orderedRules.sort(Comparator.comparingInt(RoutingRule::priority));

        List<String> appliedRules = new ArrayList<>();

        // Global rules must pass before any provider can be selected.
        for (RoutingRule rule : orderedRules) {
            if (rule.providerName() == null && !(rule instanceof FallbackRule)) {
                if (!rule.matches(transaction)) {
                    return new RouteDecision(
                            null,
                            "Transaction did not pass a global routing rule: "
                                    + rule.getClass().getSimpleName(),
                            appliedRules,
                            false);
                }

                appliedRules.add(rule.getClass().getSimpleName());
            }
        }

        // Try primary providers in configured preference order.
        for (String providerName : config.getProviderPriority()) {
            PaymentProvider provider = findProvider(providerName);

            if (provider == null || !provider.isAvailable()) {
                continue;
            }

            List<RoutingRule> providerRules = new ArrayList<>();
            for (RoutingRule rule : orderedRules) {
                if (providerName.equalsIgnoreCase(rule.providerName())
                        && !(rule instanceof FallbackRule)) {
                    providerRules.add(rule);
                }
            }

            // A primary provider needs at least one associated rule.
            if (providerRules.isEmpty()) {
                continue;
            }

            List<String> candidateAppliedRules = new ArrayList<>(appliedRules);
            boolean allRulesMatch = true;

            for (RoutingRule rule : providerRules) {
                if (!rule.matches(transaction)) {
                    allRulesMatch = false;
                    break;
                }

                candidateAppliedRules.add(rule.getClass().getSimpleName());
            }

            if (allRulesMatch) {
                return new RouteDecision(
                        provider,
                        "Selected " + providerName
                                + " because all applicable routing rules matched.",
                        candidateAppliedRules,
                        false);
            }
        }

        // If no primary provider qualifies, try a configured fallback provider.
        for (String providerName : config.getProviderPriority()) {
            PaymentProvider provider = findProvider(providerName);

            if (provider == null || !provider.isAvailable()) {
                continue;
            }

            for (RoutingRule rule : orderedRules) {
                if (rule instanceof FallbackRule
                        && providerName.equalsIgnoreCase(rule.providerName())
                        && rule.matches(transaction)) {

                    List<String> fallbackAppliedRules =
                            new ArrayList<>(appliedRules);
                    fallbackAppliedRules.add(rule.getClass().getSimpleName());

                    return new RouteDecision(
                            provider,
                            "Selected " + providerName
                                    + " as fallback because no primary provider qualified.",
                            fallbackAppliedRules,
                            true);
                }
            }
        }

        return new RouteDecision(
                null,
                "No eligible payment provider was found.",
                appliedRules,
                false);
    }

    private PaymentProvider findProvider(String providerName) {
        for (PaymentProvider provider : providers) {
            if (provider.providerName().equalsIgnoreCase(providerName)) {
                return provider;
            }
        }

        return null;
    }
}