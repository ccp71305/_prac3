package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.validator.AccountValidator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Slf4j
public class CustomerConnectionService {

    private PaymentProviderFactoryService paymentProviderFactoryService;

    @Inject
    public CustomerConnectionService(PaymentProviderFactoryService paymentProviderFactoryService) {
        this.paymentProviderFactoryService = paymentProviderFactoryService;
    }

    public void registerForPayments(InttraPrincipal loggedInUser, PaymentRegistrationRequest paymentRegistrationRequest) {
        Collection<PaymentProvider> paymentProviders = paymentProviderFactoryService.getAllPaymentProviders();
        if(paymentProviders != null && !paymentProviders.isEmpty()) {
            for (PaymentProvider paymentProvider: paymentProviders) {
                log.info(String.format("Payment Registration for CompanyId: %s with ProviderName: %s - Started", inttraCompanyId, paymentProvider.getProviderName()));
                paymentProvider.registerForPayment(loggedInUser, networkParticipant); // Todo: Make the registration calls Async
                log.info(String.format("Payment Registration for CompanyId: %s with ProviderName: %s - Ended", inttraCompanyId, paymentProvider.getProviderName()));
            }
        }
        else {
            throw new IllegalStateException("No Payment providers found.");
        }
    }

    private void validateLoggedInUser(InttraPrincipal loggedInUser, String inttraCompanyId) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, inttraCompanyId);
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

}
