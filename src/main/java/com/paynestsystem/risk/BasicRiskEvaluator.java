package com.paynestsystem.risk;

import java.math.BigDecimal;
import java.util.Objects;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

public class BasicRiskEvaluator implements RiskEvaluator {

    private final BigDecimal mediumRiskMinimumAmount;
    private final BigDecimal highRiskMinimumAmount;

    public BasicRiskEvaluator(RoutingConfig config) {
        this.mediumRiskMinimumAmount = Objects.requireNonNull(
                config.getThresholds().get("mediumRiskMinimumAmount"),
                "Configure mediumRiskMinimumAmount");

        this.highRiskMinimumAmount = Objects.requireNonNull(
                config.getThresholds().get("highRiskMinimumAmount"),
                "Configure highRiskMinimumAmount");

        if (mediumRiskMinimumAmount.compareTo(highRiskMinimumAmount) >= 0) {
            throw new IllegalArgumentException(
                    "The medium risk threshold must be below the high risk threshold");
        }
    }

    @Override
    public RiskLevel evaluate(Transaction transaction) {
        BigDecimal amount = transaction.getAmount();

        if (amount.compareTo(highRiskMinimumAmount) >= 0) {
            return RiskLevel.HIGH;
        }

        if (amount.compareTo(mediumRiskMinimumAmount) >= 0) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.LOW;
    }
}