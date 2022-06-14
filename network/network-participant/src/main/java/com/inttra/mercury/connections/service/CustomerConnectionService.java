package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.util.Collection;

@Slf4j
public class CustomerConnectionService {

    private NetworkParticipantService networkParticipantService;
    private PaymentProviderFactoryService paymentProviderFactoryService;

    @Inject
    public CustomerConnectionService(NetworkParticipantService networkParticipantService, PaymentProviderFactoryService paymentProviderFactoryService) {
        this.networkParticipantService = networkParticipantService;
        this.paymentProviderFactoryService = paymentProviderFactoryService;
    }

    public void registerForPayments(InttraPrincipal loggedInUser,  String inttraCompanyId) {
        NetworkParticipant networkParticipant = networkParticipantService.getNetworkParticipant(inttraCompanyId);
        if(networkParticipant == null) {
            throw new NotFoundException("No network participant is found with inttraCompanyId: " + inttraCompanyId);
        }
        Collection<PaymentProvider> paymentProviders = paymentProviderFactoryService.getAllPaymentProviders();
        if(paymentProviders != null && !paymentProviders.isEmpty()) {
            for (PaymentProvider paymentProvider: paymentProviders) {
                log.info(String.format("Payment Registration for CompanyId: %s with ProviderName: %s - Started", inttraCompanyId, paymentProvider.getProviderName()));
                paymentProvider.registerForPayment(networkParticipant); // Todo: Make the registration calls Async
                log.info(String.format("Payment Registration for CompanyId: %s with ProviderName: %s - Ended", inttraCompanyId, paymentProvider.getProviderName()));
            }
        }
        else {
            throw new IllegalStateException("No Payment providers found.");
        }
    }




}
