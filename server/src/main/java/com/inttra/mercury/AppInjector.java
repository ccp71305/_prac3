package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import org.skife.jdbi.v2.DBI;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

    private NetworkServicesConfiguration configuration;
    private DBI dbi;

    public AppInjector(NetworkServicesConfiguration configuration, DBI dbi) {
        this.configuration = configuration;
        this.dbi = dbi;
    }

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    protected void configure() {
        bind(NetworkServicesConfiguration.class).toInstance(configuration);
    }

    @Provides
    public DBI provideDBI() {
        return dbi;
    }
}