package com.inttra.mercury.oceanschedules.process.osInitialLoad.module;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesReporterConfig;

public class OceanSchedulesReporterModule extends AbstractModule {

    private final OceanSchedulesReporterConfig oceanSchedulesReporterConfig;

    public OceanSchedulesReporterModule(OceanSchedulesReporterConfig oceanSchedulesReporterConfig) {
        this.oceanSchedulesReporterConfig = oceanSchedulesReporterConfig;
    }

    @Override
    protected void configure() {
        bind(OceanSchedulesReporterConfig.class).toInstance(oceanSchedulesReporterConfig);
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(
                new ClientConfiguration().withMaxErrorRetry(2)).build());
    }
}
