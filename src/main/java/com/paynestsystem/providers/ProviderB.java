package com.paynestsystem.providers;

public class ProviderB extends BasePaymentProvider {

    public ProviderB() {
        super();
    }

    public ProviderB(boolean available) {
        super(available);
    }

    @Override
    public String id() {
        return "ClearRoute";
    }
}
