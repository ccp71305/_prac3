package com.inttra.mercury.rates.infrastructure.tenancy;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.infrastructure.RateOwnerContextFactory;

public class TenancyContextModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(RateOwnerContextFactory.class).to(NetworkRateOwnerContextFactory.class);
    }
}
