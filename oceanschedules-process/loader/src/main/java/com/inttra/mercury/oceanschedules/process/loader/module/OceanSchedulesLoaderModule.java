package com.inttra.mercury.oceanschedules.process.loader.module;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;

/**
 * Manage binding for injection
 */
public class OceanSchedulesLoaderModule extends AbstractModule {
    private final OceanSchedulesLoaderConfig configuration;

    public OceanSchedulesLoaderModule(OceanSchedulesLoaderConfig config) {
        this.configuration = config;
    }

    @Override
    protected void configure() {
        ClientConfiguration noRetriesConfig = new ClientConfiguration().withMaxErrorRetry(0);

        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());
        bind(OceanSchedulesLoaderConfig.class).toInstance(configuration);

    }

}
