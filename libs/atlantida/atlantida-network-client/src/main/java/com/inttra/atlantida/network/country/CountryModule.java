package com.inttra.atlantida.network.country;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.inttra.atlantida.network.Bindings;

public class CountryModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(CountryClient.class).annotatedWith(Bindings.Raw.class).to(CountryServiceClient.class);
        bind(CountryClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerCountryClient.class);
        bind(CountryClient.class).annotatedWith(Bindings.Cached.class).to(CachedCountryClient.class);
        bind(CountryClient.class).to(Key.get(CountryClient.class, Bindings.Cached.class));
    }
}
