package com.inttra.atlantida.network.geography;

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

public class GeographyModule extends AbstractModule {
    private final NetworkServiceConfig networkServiceConfig;
    private final CachingConfig cachingConfig;

    public GeographyModule(NetworkServiceConfig networkServiceConfig, CachingConfig cachingConfig) {
        this.networkServiceConfig = networkServiceConfig;
        if (cachingConfig == null) {
            this.cachingConfig = DefaultCachingConfigsProvider.DEFAULT_CACHING_CONFIG;
        } else {
            this.cachingConfig = cachingConfig;
        }
    }

    @Override
    protected void configure() {
        bind(GeographyClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerGeographyClient.class);
        bind(GeographyClient.class).to(Key.get(GeographyClient.class, Bindings.Cached.class));
    }

    @Provides
    @Singleton
    @Bindings.Raw
    GeographyClient createRawCountryClient(Client jerseyClient, AuthClient authClient) {
        return new GeographyServiceClient(jerseyClient, authClient, networkServiceConfig);
    }

    @Provides
    @Singleton
    @Bindings.Cached
    GeographyClient createCachedCountryClient(@Bindings.Retryer GeographyClient containerTypeClient, CacheFactory cacheFactory) {
        return new CachedGeographyClient(containerTypeClient, cacheFactory, cachingConfig);
    }
}
