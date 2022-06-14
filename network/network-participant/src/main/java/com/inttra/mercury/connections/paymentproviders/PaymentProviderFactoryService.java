package com.inttra.mercury.connections.paymentproviders;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Set;

@Slf4j
public class PaymentProviderFactoryService {

    private final Set<PaymentProvider> paymentProviders;

    @Inject
    public PaymentProviderFactoryService(Set<PaymentProvider> paymentProviders) {
        this.paymentProviders = paymentProviders;
    }

    public Collection<PaymentProvider> getAllPaymentProviders() {
        return paymentProviders;
    }

}
