package com.paynestsystem.rules;

/**
 * Shared priority and optional provider association for routing rules.
 */
public abstract class AbstractRoutingRule implements RoutingRule {

    protected final int priority;
    private final String providerName;

    protected AbstractRoutingRule(int priority) {
        this(priority, null);
    }

    protected AbstractRoutingRule(int priority, String providerName) {
        this.priority = priority;
        this.providerName = providerName;
    }

    @Override
    public int priority() {
        return priority;
    }

    @Override
    public String providerName() {
        return providerName;
    }
}