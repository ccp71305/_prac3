package com.inttra.mercury.rates.api.infrastructure.external;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.api.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.api.infrastructure.GeographyClient;
import com.inttra.mercury.rates.api.infrastructure.NetworkParticipantClient;

public class NetworkServicesModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(GeographyClient.class).to(GeographyServiceClient.class);
        bind(NetworkParticipantClient.class).to(NetworkParticipantServiceClient.class);
        bind(ContainerTypeClient.class).to(ContainerTypeServiceClient.class);
    }
}
