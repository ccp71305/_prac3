package com.inttra.mercury.connections.paymentproviders;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class PaymentProviderFactoryService {

    private final Set<PaymentProvider> paymentProviders;

    @Inject
    public PaymentProviderFactoryService(Set<PaymentProvider> paymentProviders) {
        this.paymentProviders = paymentProviders;
    }

    public void registerAtProviders(NetworkParticipant networkParticipant) {

        // Todo: Make the following calls Async
        paymentProviders.forEach(provider -> provider.registerForPayment(networkParticipant));
    }

}
