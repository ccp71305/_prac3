package com.inttra.atlantida.network.geography;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.inttra.atlantida.network.Bindings;

public class GeographyModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(GeographyClient.class).annotatedWith(Bindings.Raw.class).to(GeographyServiceClient.class);
        bind(GeographyClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerGeographyClient.class);
        bind(GeographyClient.class).annotatedWith(Bindings.Cached.class).to(CachedGeographyClient.class);
        bind(GeographyClient.class).to(Key.get(GeographyClient.class, Bindings.Cached.class));
    }
}
