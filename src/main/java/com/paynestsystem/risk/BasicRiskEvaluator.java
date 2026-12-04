package com.paynestsystem.risk;

import com.paynestsystem.domain.Transaction;

import java.math.BigDecimal;

public class BasicRiskEvaluator implements RiskEvaluator {

    private static final BigDecimal MEDIUM_RISK_THRESHOLD =
            new BigDecimal("5000.00");

    private static final BigDecimal HIGH_RISK_THRESHOLD =
            new BigDecimal("10000.00");

    @Override
    public RiskLevel evaluate(Transaction transaction) {
        if (transaction == null || transaction.getAmount() == null) {
            throw new IllegalArgumentException(
                    "Transaction and transaction amount must not be null"
            );
        }

        BigDecimal amount = transaction.getAmount();

        if (amount.compareTo(MEDIUM_RISK_THRESHOLD) < 0) {
            return RiskLevel.LOW;
        }

        if (amount.compareTo(HIGH_RISK_THRESHOLD) < 0) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.HIGH;
    }
}