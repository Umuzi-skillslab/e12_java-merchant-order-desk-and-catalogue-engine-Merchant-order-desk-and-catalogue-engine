package com.paynestsystem.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoutingConfig {

    // Provider names in the order the routing policy should consider them.
    private List<String> providerPriority;

    // Named monetary thresholds used by routing rules.
    private Map<String, BigDecimal> thresholds;

    // Banks that PayNest supports.
    private Set<String> supportedBanks;

    public RoutingConfig() {
        this.providerPriority = new ArrayList<>();
        this.thresholds = new HashMap<>();
        this.supportedBanks = new HashSet<>();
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
        this.thresholds = thresholds;
    }

    public Set<String> getSupportedBanks() {
        return supportedBanks;
    }

    public void setSupportedBanks(Set<String> supportedBanks) {
        this.supportedBanks = supportedBanks;
    }
}