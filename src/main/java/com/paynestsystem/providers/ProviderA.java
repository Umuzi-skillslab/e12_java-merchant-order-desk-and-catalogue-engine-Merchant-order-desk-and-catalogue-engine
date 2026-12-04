package com.paynestsystem.providers;

import com.paynestsystem.domain.Transaction;

/**
 * Simulated Provider A.
 * A payment succeeds when the provider is available and a transaction is supplied.
 */
public class ProviderA extends BasePaymentProvider {

    private boolean available = true;

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public boolean process(Transaction transaction) {
        return available && transaction != null;
    }
}