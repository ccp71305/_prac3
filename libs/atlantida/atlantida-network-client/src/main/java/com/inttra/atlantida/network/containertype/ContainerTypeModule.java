package com.inttra.atlantida.network.containertype;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.inttra.atlantida.network.Bindings;

public class ContainerTypeModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(ContainerTypeClient.class).annotatedWith(Bindings.Raw.class).to(ContainerTypeServiceClient.class);
        bind(ContainerTypeClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerContainerTypeClient.class);
        bind(ContainerTypeClient.class).annotatedWith(Bindings.Cached.class).to(CachedContainerTypeClient.class);
        bind(ContainerTypeClient.class).to(Key.get(ContainerTypeClient.class, Bindings.Cached.class));
    }
}
