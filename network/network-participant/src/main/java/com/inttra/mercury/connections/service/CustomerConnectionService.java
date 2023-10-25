package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.validator.AccountValidator;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotFoundException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Slf4j
public class CustomerConnectionService {

    private PaymentProviderFactoryService paymentProviderFactoryService;
    private NetworkParticipantService networkParticipantService;

    @Inject
    public CustomerConnectionService(PaymentProviderFactoryService paymentProviderFactoryService, NetworkParticipantService networkParticipantService) {
        this.paymentProviderFactoryService = paymentProviderFactoryService;
        this.networkParticipantService = networkParticipantService;
    }

    public void registerForPayments(InttraPrincipal loggedInUser, PaymentRegistrationRequest request) {
        validateLoggedInUser(loggedInUser, request);
        Collection<PaymentProvider> paymentProviders = paymentProviderFactoryService.getAllPaymentProviders();
        if (paymentProviders != null && !paymentProviders.isEmpty()) {
            for (PaymentProvider paymentProvider: paymentProviders) {
                log.info(String.format("Payment Registration for request: %s with ProviderName: %s - Started", JsonSupport.toJson(request), paymentProvider.getProviderName()));
                paymentProvider.registerForPayment(request); // Todo: Make the registration calls Async
                log.info(String.format("Payment Registration for request: %s with ProviderName: %s - Ended", JsonSupport.toJson(request), paymentProvider.getProviderName()));
            }
        }
        else {
            throw new IllegalStateException("No Payment providers found.");
        }
    }

    private void validateLoggedInUser(InttraPrincipal loggedInUser, PaymentRegistrationRequest request) {
        NetworkParticipant networkParticipant = networkParticipantService.getNetworkParticipant(request.getParticipantIdentifier())
                .orElseThrow(() -> new NotFoundException("Participant not found for the identifier: "
                        + JsonSupport.toJson(request.getParticipantIdentifier())));
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, networkParticipant.getInttraCompanyId().toString());
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

}
