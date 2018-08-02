package com.inttra.mercury.rates.infrastructure.aliases.location;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.infrastructure.LocationAliasProvider;

public class LocationAliasModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(LocationAliasProvider.class).to(StubLocationAliasProvider.class);
    }
}
