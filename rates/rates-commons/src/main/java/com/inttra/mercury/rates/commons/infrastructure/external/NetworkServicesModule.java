package com.inttra.mercury.rates.commons.infrastructure.external;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;

public class NetworkServicesModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(GeographyClient.class).to(GeographyServiceClient.class);
        bind(CountryClient.class).to(CountryServiceClient.class);
        bind(NetworkParticipantByScacClient.class).to(NetworkParticipantByScacServiceClient.class);
        bind(NetworkParticipantByCompanyIdClient.class).to(NetworkParticipantByCompanyIdServiceClient.class);
        bind(ContainerTypeClient.class).to(ContainerTypeServiceClient.class);
    }
}
