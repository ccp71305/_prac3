package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.config.NetworkServicesConfiguration;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

    private NetworkServicesConfiguration configuration;

    public AppInjector(NetworkServicesConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    protected void configure() {
        bind(NetworkServicesConfiguration.class).toInstance(configuration);
    }

}