package com.inttra.atlantida.network;

import com.google.inject.AbstractModule;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.auth.RetryerAuthClient;
import com.inttra.atlantida.network.auth.SimpleAuthClient;
import com.inttra.atlantida.network.containertype.ContainerTypeModule;
import com.inttra.atlantida.network.country.CountryModule;
import com.inttra.atlantida.network.geography.GeographyModule;
import com.inttra.atlantida.network.networkparticipant.NetworkParticipantModule;

public class NetworkServicesModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(AuthClient.class).annotatedWith(Bindings.Raw.class).to(SimpleAuthClient.class);
        bind(AuthClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerAuthClient.class);

        install(new ContainerTypeModule());
        install(new CountryModule());
        install(new GeographyModule());
        install(new NetworkParticipantModule());
    }
}
