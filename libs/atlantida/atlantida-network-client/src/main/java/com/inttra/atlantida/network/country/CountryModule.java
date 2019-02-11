package com.inttra.atlantida.network.country;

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

public class CountryModule extends AbstractModule {
    private final NetworkServiceConfig networkServiceConfig;
    private final CachingConfig cachingConfig;

    public CountryModule(NetworkServiceConfig networkServiceConfig, CachingConfig cachingConfig) {
        this.networkServiceConfig = networkServiceConfig;
        if (cachingConfig == null) {
            this.cachingConfig = DefaultCachingConfigsProvider.DEFAULT_CACHING_CONFIG;
        } else {
            this.cachingConfig = cachingConfig;
        }
    }

    @Override
    protected void configure() {
        bind(CountryClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerCountryClient.class);
        bind(CountryClient.class).to(Key.get(CountryClient.class, Bindings.Cached.class));
    }

    @Provides
    @Singleton
    @Bindings.Raw
    CountryClient createRawCountryClient(Client jerseyClient, AuthClient authClient) {
        return new CountryServiceClient(jerseyClient, authClient, networkServiceConfig);
    }

    @Provides
    @Singleton
    @Bindings.Cached
    CountryClient createCachedCountryClient(@Bindings.Retryer CountryClient containerTypeClient, CacheFactory cacheFactory) {
        return new CachedCountryClient(containerTypeClient, cacheFactory, cachingConfig);
    }
}
