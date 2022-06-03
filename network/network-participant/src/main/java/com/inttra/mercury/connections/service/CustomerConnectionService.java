package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;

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

        // Todo LoggedIn user validation

        paymentProviderFactoryService.registerAtProviders(networkParticipant);
    }




}
