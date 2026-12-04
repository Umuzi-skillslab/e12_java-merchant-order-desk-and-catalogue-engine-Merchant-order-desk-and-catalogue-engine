package com.paynestsystem.risk;

import com.paynestsystem.domain.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BasicRiskEvaluatorTest {

    private final BasicRiskEvaluator evaluator = new BasicRiskEvaluator();

    @Test
    void amountJustBelow5000IsLowRisk() {
        assertEquals(RiskLevel.LOW, evaluator.evaluate(createTransaction("4999.99")));
    }

    @Test
    void amountExactly5000IsMediumRisk() {
        assertEquals(RiskLevel.MEDIUM, evaluator.evaluate(createTransaction("5000.00")));
    }

    @Test
    void amountJustAbove5000IsMediumRisk() {
        assertEquals(RiskLevel.MEDIUM, evaluator.evaluate(createTransaction("5000.01")));
    }

    @Test
    void amountJustBelow10000IsMediumRisk() {
        assertEquals(RiskLevel.MEDIUM, evaluator.evaluate(createTransaction("9999.99")));
    }

    @Test
    void amountExactly10000IsHighRisk() {
        assertEquals(RiskLevel.HIGH, evaluator.evaluate(createTransaction("10000.00")));
    }

    @Test
    void amountJustAbove10000IsHighRisk() {
        assertEquals(RiskLevel.HIGH, evaluator.evaluate(createTransaction("10000.01")));
    }

    private Transaction createTransaction(String amount) {
        return new Transaction(
                new BigDecimal(amount),
                "TEST_BANK",
                Instant.now()
        );
    }
}