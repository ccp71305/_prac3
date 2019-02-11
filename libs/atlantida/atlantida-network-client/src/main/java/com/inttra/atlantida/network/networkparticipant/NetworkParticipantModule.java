package com.inttra.atlantida.network.networkparticipant;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.cache.CacheFactory;
import com.inttra.atlantida.network.cache.CachingConfig;
import com.inttra.atlantida.network.cache.DefaultCachingConfigsProvider;
import com.inttra.atlantida.network.networkparticipant.companyid.CachedNPByCompanyIdClient;
import com.inttra.atlantida.network.networkparticipant.companyid.NetworkParticipantByCompanyIdServiceClient;
import com.inttra.atlantida.network.networkparticipant.companyid.RetryerNPByCompanyIdClient;
import com.inttra.atlantida.network.networkparticipant.scac.CachedNPByScacClient;
import com.inttra.atlantida.network.networkparticipant.scac.NetworkParticipantByScacServiceClient;
import com.inttra.atlantida.network.networkparticipant.scac.RetryerNPByScacClient;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantByScacClient;

import javax.ws.rs.client.Client;

public class NetworkParticipantModule extends AbstractModule {
    private final NetworkServiceConfig networkServiceConfig;
    private final CachingConfig byCompanyIdCachingConfig;
    private final CachingConfig byScacCachingConfig;

    public NetworkParticipantModule(
            NetworkServiceConfig networkServiceConfig,
            CachingConfig byCompanyIdCachingConfig,
            CachingConfig byScacCachingConfig) {
        this.networkServiceConfig = networkServiceConfig;
        if (byCompanyIdCachingConfig == null) {
            this.byCompanyIdCachingConfig = DefaultCachingConfigsProvider.DEFAULT_CACHING_CONFIG;
        } else {
            this.byCompanyIdCachingConfig = byCompanyIdCachingConfig;
        }
        if (byScacCachingConfig == null) {
            this.byScacCachingConfig = DefaultCachingConfigsProvider.DEFAULT_CACHING_CONFIG;
        } else {
            this.byScacCachingConfig = byScacCachingConfig;
        }
    }

    @Override
    protected void configure() {
        bind(NetworkParticipantByCompanyIdClient.class)
                .annotatedWith(Bindings.Retryer.class).to(RetryerNPByCompanyIdClient.class);
        bind(NetworkParticipantByCompanyIdClient.class)
                .to(Key.get(NetworkParticipantByCompanyIdClient.class, Bindings.Cached.class));

        bind(NetworkParticipantByScacClient.class)
                .annotatedWith(Bindings.Retryer.class).to(RetryerNPByScacClient.class);
        bind(NetworkParticipantByScacClient.class)
                .to(Key.get(NetworkParticipantByScacClient.class, Bindings.Cached.class));
    }

    @Provides
    @Singleton
    @Bindings.Cached
    NetworkParticipantByCompanyIdClient createCachedNetworkParticipantByCompanyIdClient(
            @Bindings.Retryer NetworkParticipantByCompanyIdClient client,
            CacheFactory cacheFactory) {
        return new CachedNPByCompanyIdClient(client, cacheFactory, byCompanyIdCachingConfig);
    }

    @Provides
    @Singleton
    @Bindings.Cached
    NetworkParticipantByScacClient createCachedNetworkParticipantByCompanyIdClient(
            @Bindings.Retryer NetworkParticipantByScacClient client,
            CacheFactory cacheFactory) {
        return new CachedNPByScacClient(client, cacheFactory, byScacCachingConfig);
    }

    @Provides
    @Singleton
    @Bindings.Raw
    NetworkParticipantByCompanyIdClient createRawNetworkParticipantByCompanyIdClient(
            Client jerseyClient,
            AuthClient authClient) {
        return new NetworkParticipantByCompanyIdServiceClient(jerseyClient, authClient, networkServiceConfig);
    }

    @Provides
    @Singleton
    @Bindings.Raw
    NetworkParticipantByScacClient createRawNetworkParticipantByScacClient(
            Client jerseyClient,
            AuthClient authClient) {
        return new NetworkParticipantByScacServiceClient(jerseyClient, authClient, networkServiceConfig);
    }
}
