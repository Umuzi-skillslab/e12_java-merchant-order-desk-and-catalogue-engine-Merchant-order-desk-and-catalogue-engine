package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;

/**
 * Fallback rule used when no primary provider qualifies.
 */
public class FallbackRule extends AbstractRoutingRule {

    public FallbackRule(int priority) {
        this(priority, null);
    }

    public FallbackRule(int priority, String providerName) {
        super(priority, providerName);
    }

    @Override
    public boolean matches(Transaction transaction) {
        return transaction != null;
    }
}