package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;

public class SubscriptionModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;

    public SubscriptionModule(NetworkServicesConfig networkServicesConfig) {
        this.networkServicesConfig = networkServicesConfig;
    }

    @Override
    protected void configure() {
        bind(SubscriptionConfig.class).toInstance(networkServicesConfig.getSubscriptionConfig());
    }
}
