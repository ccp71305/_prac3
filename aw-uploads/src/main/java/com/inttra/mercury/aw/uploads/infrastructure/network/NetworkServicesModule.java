package com.inttra.mercury.aw.uploads.infrastructure.network;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.aw.uploads.infrastructure.caching.CacheMetrics;
import com.inttra.mercury.aw.uploads.infrastructure.caching.CachingConfig;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.companyid.CachedNPByCompanyIdClient;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.companyid.NetworkParticipantByCompanyIdServiceClient;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.companyid.RetryerNPByCompanyIdClient;
import com.inttra.mercury.aw.uploads.infrastructure.retrying.RetryerFactory;

public class NetworkServicesModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(NetworkParticipantByCompanyIdClient.class).annotatedWith(Bindings.Raw.class)
                .to(NetworkParticipantByCompanyIdServiceClient.class);
    }

    @Provides
    @Singleton
    @Bindings.Retryer
    NetworkParticipantByCompanyIdClient getRetryerNPByCompanyIdClient(
            @Bindings.Raw NetworkParticipantByCompanyIdClient npByContryIdClient, RetryerFactory retryerFactory) {
        return new RetryerNPByCompanyIdClient(npByContryIdClient, retryerFactory);
    }

    @Provides
    @Singleton
    NetworkParticipantByCompanyIdClient getCachedNPByCompanyIdClient(
            @Bindings.Retryer NetworkParticipantByCompanyIdClient npByCountryIdClient,
            @Named("NPByCompanyIdClient") CachingConfig config,
            CacheMetrics metrics) {
        return new CachedNPByCompanyIdClient(metrics, npByCountryIdClient, config);
    }
}
