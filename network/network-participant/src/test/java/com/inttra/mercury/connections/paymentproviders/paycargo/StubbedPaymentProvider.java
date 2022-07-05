package com.inttra.mercury.connections.paymentproviders.paycargo;

import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.user.service.UserService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class StubbedPaymentProvider extends PaymentProvider {

    private static final String PROVIDER_NAME = "TEST_PROVIDER";
    public StubbedPaymentProvider(NetworkParticipantService networkParticipantService, UserService userService) {
        super(networkParticipantService, userService);
    }

    @Override
    protected boolean register(PaymentRegistrationRequest request) {
      log.info("Do Nothing. Mock class for testing");
      return true;
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }
}
