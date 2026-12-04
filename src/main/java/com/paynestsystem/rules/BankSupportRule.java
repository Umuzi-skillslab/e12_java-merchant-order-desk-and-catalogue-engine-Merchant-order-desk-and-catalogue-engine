package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

public class BankSupportRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public BankSupportRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {
        if (transaction == null || transaction.getBank() == null) {
            return false;
        }

        return config.getSupportedBanks().stream()
                .anyMatch(bank -> bank.equalsIgnoreCase(transaction.getBank()));
    }
}