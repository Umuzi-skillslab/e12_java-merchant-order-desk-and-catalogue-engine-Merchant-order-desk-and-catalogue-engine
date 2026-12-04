package com.paynestsystem.routing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.rules.AmountRoutingRule;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;
import com.paynestsystem.rules.RoutingRule;

public class DefaultRoutingEngine implements RoutingEngine {

    private final List<RoutingRule> rules;
    private final List<PaymentProvider> providers;

    public DefaultRoutingEngine(List<RoutingRule> rules, List<PaymentProvider> providers) {
        this.rules = new ArrayList<>(rules);
        this.rules.sort(Comparator.comparingInt(RoutingRule::priority));
        this.providers = new ArrayList<>(providers);
    }

    @Override
    public RouteDecision route(Transaction transaction) {
        BankSupportRule bankSupportRule = rules.stream()
                .filter(BankSupportRule.class::isInstance)
                .map(BankSupportRule.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Bank support rule is missing"));

        String bank = transaction.getBank();
        boolean bankSupported = providers.stream()
                .anyMatch(provider -> bankSupportRule.supportsBank(provider.id(), bank));

        if (!bankSupported) {
            return new RouteDecision(
                    null,
                    "Unsupported bank: " + bank,
                    List.of("BankSupportRule"),
                    false);
        }

        List<String> appliedRules = List.of("BankSupportRule", "AmountRoutingRule");
        List<String> rejectedProviders = new ArrayList<>();
        String firstPreferredId = null;

        for (RoutingRule rule : rules) {
            if (!(rule instanceof AmountRoutingRule amountRule)
                    || !amountRule.matches(transaction)) {
                continue;
            }

            String providerId = amountRule.providerId();
            if (firstPreferredId == null) {
                firstPreferredId = providerId;
            }

            PaymentProvider provider = findProvider(providerId);

            if (provider == null) {
                rejectedProviders.add("Provider " + providerId + " is not registered");
            } else if (!bankSupportRule.supportsBank(providerId, bank)) {
                rejectedProviders.add("Provider " + providerId + " does not support " + bank);
            } else if (!provider.isAvailable()) {
                rejectedProviders.add("Provider " + providerId + " is unavailable");
            } else {
                String reason = "Selected Provider " + providerId
                        + " as the first eligible match for " + bank
                        + " (amount-rule priority " + amountRule.priority() + "). "
                        + "Lower priority numbers are tried first. "
                        + "Equal priorities follow registration order.";

                if (!rejectedProviders.isEmpty()) {
                    reason = String.join(". ", rejectedProviders) + ". " + reason;
                }

                return new RouteDecision(provider, reason, appliedRules, false);
            }
        }

        if (firstPreferredId == null) {
            return new RouteDecision(
                    null,
                    "No amount rule matched. No backup could be looked up.",
                    appliedRules,
                    true);
        }

        FallbackRule fallbackRule = rules.stream()
                .filter(FallbackRule.class::isInstance)
                .map(FallbackRule.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Fallback rule is missing"));

        List<String> fallbackRules = List.of("BankSupportRule", "AmountRoutingRule", "FallbackRule");
        String fallbackReason = String.join(". ", rejectedProviders);

        String backupId = fallbackRule.backupProviderId(firstPreferredId, transaction);
        PaymentProvider backup = backupId == null ? null : findProvider(backupId);

        if (backup != null && backup.isAvailable()) {
            return new RouteDecision(
                    backup,
                    fallbackReason + ". Using Provider " + backupId + " as fallback.",
                    fallbackRules,
                    true);
        }

        return new RouteDecision(
                null,
                fallbackReason + ". No eligible fallback provider for " + bank,
                fallbackRules,
                true);
    }

    private PaymentProvider findProvider(String providerId) {
        for (PaymentProvider provider : providers) {
            if (providerId.equals(provider.id())) {
                return provider;
            }
        }
        return null;
    }
}