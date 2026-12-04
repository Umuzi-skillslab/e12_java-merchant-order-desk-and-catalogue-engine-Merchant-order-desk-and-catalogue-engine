package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

import java.math.BigDecimal;
import java.util.Map;

public class AmountRoutingRule extends AbstractRoutingRule {

    private final BigDecimal threshold;

    public AmountRoutingRule(int priority, BigDecimal threshold) {
        this(priority, threshold, null);
    }

    public AmountRoutingRule(
            int priority,
            BigDecimal threshold,
            String providerName) {
        super(priority, providerName);

        this.threshold = validateThreshold(threshold);
    }

    public AmountRoutingRule(
            int priority,
            RoutingConfig config,
            String providerName) {
        super(priority, providerName);

        if (config == null) {
            throw new IllegalArgumentException(
                    "Routing config must not be null");
        }

        Map<String, BigDecimal> thresholds = config.getThresholds();

        if (thresholds == null || providerName == null) {
            throw new IllegalArgumentException(
                    "Threshold config and provider name are required");
        }

        this.threshold = validateThreshold(thresholds.get(providerName));
    }

    private BigDecimal validateThreshold(BigDecimal threshold) {
        if (threshold == null || threshold.signum() < 0) {
            throw new IllegalArgumentException(
                    "Threshold must be configured and zero or greater");
        }

        return threshold;
    }

    @Override
    public boolean matches(Transaction transaction) {
        if (transaction == null || transaction.getAmount() == null) {
            return false;
        }

        return transaction.getAmount().compareTo(threshold) >= 0;
    }
}