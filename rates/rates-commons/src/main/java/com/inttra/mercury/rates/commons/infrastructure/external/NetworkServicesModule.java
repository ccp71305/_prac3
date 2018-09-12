package com.inttra.mercury.rates.commons.infrastructure.external;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantClient;

public class NetworkServicesModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(GeographyClient.class).to(GeographyServiceClient.class);
        bind(CountryClient.class).to(CountryServiceClient.class);
        bind(NetworkParticipantClient.class).to(NetworkParticipantServiceClient.class);
        bind(ContainerTypeClient.class).to(ContainerTypeServiceClient.class);
    }
}
