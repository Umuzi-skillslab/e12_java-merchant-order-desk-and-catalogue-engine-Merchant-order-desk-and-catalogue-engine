package com.paynestsystem.rules;

import java.util.Map;
import com.paynestsystem.domain.Transaction;

public class FallbackRule extends AbstractRoutingRule {

    private final BankSupportRule bankSupportRule;
    private final Map<String, String> backupProviderByPreferredId;

    public FallbackRule(
            int priority,
            BankSupportRule bankSupportRule,
            Map<String, String> backupProviderByPreferredId) {
        super(priority);
        this.bankSupportRule = bankSupportRule;
        this.backupProviderByPreferredId = Map.copyOf(backupProviderByPreferredId);
    }

    @Override
    public boolean matches(Transaction transaction) {
        return backupProviderByPreferredId.keySet().stream()
                .anyMatch(preferredId -> backupProviderId(preferredId, transaction) != null);
    }

    public String backupProviderId(String preferredProviderId, Transaction transaction) {
        String backupId = backupProviderByPreferredId.get(preferredProviderId);

        if (backupId == null || !bankSupportRule.supportsBank(backupId, transaction.getBank())) {
            return null;
        }
        return backupId;
    }

}