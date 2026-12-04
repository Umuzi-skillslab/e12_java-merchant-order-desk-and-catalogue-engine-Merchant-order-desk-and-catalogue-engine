package com.paynestsystem.risk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

class BasicRiskEvaluatorTest {

    private final BasicRiskEvaluator evaluator = new BasicRiskEvaluator(new RoutingConfig());

    @Test
    void returnsLowJustBelowMediumThreshold() {
        assertEquals(RiskLevel.LOW, evaluateAmount("4999.99"));
    }

    @Test
    void returnsMediumAtMediumThreshold() {
        assertEquals(RiskLevel.MEDIUM, evaluateAmount("5000.00"));
    }

    @Test
    void returnsMediumJustBelowHighThreshold() {
        assertEquals(RiskLevel.MEDIUM, evaluateAmount("9999.99"));
    }

    @Test
    void returnsHighAtHighThreshold() {
        assertEquals(RiskLevel.HIGH, evaluateAmount("10000.00"));
    }

    private RiskLevel evaluateAmount(String amount) {
        Transaction transaction = new Transaction(new BigDecimal(amount), "Capitec", Instant.EPOCH);
        return evaluator.evaluate(transaction);
    }
}