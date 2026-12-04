package com.paynestsystem.providers;

import com.paynestsystem.domain.Transaction;

public interface PaymentProvider {

    String id();

    boolean process(Transaction transaction);

    boolean isAvailable();
}