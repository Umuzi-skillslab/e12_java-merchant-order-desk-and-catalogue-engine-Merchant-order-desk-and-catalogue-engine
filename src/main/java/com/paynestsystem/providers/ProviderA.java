package com.paynestsystem.providers;

public class ProviderA extends BasePaymentProvider {

    public ProviderA() {
        super();
    }

    public ProviderA(boolean available) {
        super(available);
    }

    @Override
    public String id() {
        return "RandRoute";
    }

}
