package com.paynestsystem.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

/**
 * Placeholder for routing configuration (Capstone 3 — load from env/file
 * later).
 */
public class RoutingConfig {

    private List<String> providerPriority;
    private Map<String, BigDecimal> thresholds;

    public RoutingConfig() {
        this.thresholds = new HashMap<>();
        this.thresholds.put("providerBMinimumAmount", new BigDecimal("1000.00"));
        this.thresholds.put("mediumRiskMinimumAmount", new BigDecimal("5000.00"));
        this.thresholds.put("highRiskMinimumAmount", new BigDecimal("10000.00"));
    }

    public List<String> getProviderPriority() {
        return providerPriority;
    }

    public void setProviderPriority(List<String> providerPriority) {
        this.providerPriority = providerPriority;
    }

    public Map<String, BigDecimal> getThresholds() {
        return thresholds;
    }

    public void setThresholds(Map<String, BigDecimal> thresholds) {
        this.thresholds = thresholds != null ? new HashMap<>(thresholds) : new HashMap<>();
    }
}
