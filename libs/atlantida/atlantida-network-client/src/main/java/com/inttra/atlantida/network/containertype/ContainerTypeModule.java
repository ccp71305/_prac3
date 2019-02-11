package com.inttra.atlantida.network.containertype;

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

import javax.ws.rs.client.Client;

public class ContainerTypeModule extends AbstractModule {
    private final NetworkServiceConfig networkServiceConfig;
    private final CachingConfig cachingConfig;

    public ContainerTypeModule(NetworkServiceConfig networkServiceConfig, CachingConfig cachingConfig) {
        this.networkServiceConfig = networkServiceConfig;
        if (cachingConfig == null) {
            this.cachingConfig = DefaultCachingConfigsProvider.DEFAULT_CACHING_CONFIG;
        } else {
            this.cachingConfig = cachingConfig;
        }
    }

    @Override
    protected void configure() {
        bind(ContainerTypeClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerContainerTypeClient.class);
        bind(ContainerTypeClient.class).to(Key.get(ContainerTypeClient.class, Bindings.Cached.class));
    }

    @Provides
    @Singleton
    @Bindings.Raw
    ContainerTypeClient createRawAuthClient(Client jerseyClient, AuthClient authClient) {
        return new ContainerTypeServiceClient(jerseyClient, authClient, networkServiceConfig);
    }

    @Provides
    @Singleton
    @Bindings.Cached
    ContainerTypeClient createCachedAuthClient(@Bindings.Retryer ContainerTypeClient containerTypeClient, CacheFactory cacheFactory) {
        return new CachedContainerTypeClient(containerTypeClient, cacheFactory, cachingConfig);
    }
}
