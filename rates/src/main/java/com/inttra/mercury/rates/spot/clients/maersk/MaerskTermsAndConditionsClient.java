package com.inttra.mercury.rates.spot.clients.maersk;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;

public class MaerskTermsAndConditionsClient {
    private final static String SERVICE_NAME = "maersk-terms-and-conditions";
    private final ExternalServiceDefinition termsDefinition;

    @Inject
    public MaerskTermsAndConditionsClient(@Named(SERVICE_NAME) final ExternalServiceDefinition termsDefinition) {
        this.termsDefinition = termsDefinition;
    }

    public String getUrl() {
        return termsDefinition.getUri();
    }

}
