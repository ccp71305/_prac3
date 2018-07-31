package com.inttra.mercury.rates.infrastructure.external;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.infrastructure.GeographyClient;
import com.inttra.mercury.rates.infrastructure.NetworkParticipantClient;

public class NetworkServicesModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(GeographyClient.class).to(GeographyServiceClient.class);
        bind(NetworkParticipantClient.class).to(NetworkParticipantServiceClient.class);
    }
}
