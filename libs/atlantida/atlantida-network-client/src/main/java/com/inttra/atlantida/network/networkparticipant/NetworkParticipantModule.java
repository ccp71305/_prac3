package com.inttra.atlantida.network.networkparticipant;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.networkparticipant.companyid.CachedNPByCompanyIdClient;
import com.inttra.atlantida.network.networkparticipant.companyid.NetworkParticipantByCompanyIdServiceClient;
import com.inttra.atlantida.network.networkparticipant.companyid.RetryerNPByCompanyIdClient;
import com.inttra.atlantida.network.networkparticipant.scac.CachedNPByScacClient;
import com.inttra.atlantida.network.networkparticipant.scac.NetworkParticipantByScacServiceClient;
import com.inttra.atlantida.network.networkparticipant.scac.RetryerNPByScacClient;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantByScacClient;

public class NetworkParticipantModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(NetworkParticipantByCompanyIdClient.class).annotatedWith(Bindings.Raw.class)
                .to(NetworkParticipantByCompanyIdServiceClient.class);
        bind(NetworkParticipantByCompanyIdClient.class)
                .annotatedWith(Bindings.Retryer.class).to(RetryerNPByCompanyIdClient.class);
        bind(NetworkParticipantByCompanyIdClient.class)
                .annotatedWith(Bindings.Cached.class).to(CachedNPByCompanyIdClient.class);
        bind(NetworkParticipantByCompanyIdClient.class)
                .to(Key.get(NetworkParticipantByCompanyIdClient.class, Bindings.Cached.class));


        bind(NetworkParticipantByScacClient.class).annotatedWith(Bindings.Raw.class)
                .to(NetworkParticipantByScacServiceClient.class);
        bind(NetworkParticipantByScacClient.class)
                .annotatedWith(Bindings.Retryer.class).to(RetryerNPByScacClient.class);
        bind(NetworkParticipantByScacClient.class)
                .annotatedWith(Bindings.Cached.class).to(CachedNPByScacClient.class);
        bind(NetworkParticipantByScacClient.class)
                .to(Key.get(NetworkParticipantByScacClient.class, Bindings.Cached.class));
    }
}
