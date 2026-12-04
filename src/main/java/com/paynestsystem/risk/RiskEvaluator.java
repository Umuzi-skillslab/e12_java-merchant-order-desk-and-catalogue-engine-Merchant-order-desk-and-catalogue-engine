package com.paynestsystem.risk;

import com.paynestsystem.domain.Transaction;

public interface RiskEvaluator {

    RiskLevel evaluate(Transaction transaction);
}