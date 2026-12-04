package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;

/**
 * A rule that may influence which payment provider is selected.
 */
public interface RoutingRule {

    boolean matches(Transaction transaction);

    /**
     * Lower numbers run first.
     */
    int priority();

    /**
     * Provider selected by this rule, if the rule chooses one.
     * Non-provider rules may leave this unset.
     */
    default String providerName() {
        return null;
    }
}