package com.inttra.mercury.oceanschedulesloader.config;

import com.google.inject.AbstractModule;

public class GuiceModule extends AbstractModule {

    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    public GuiceModule(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
    }

    @Override
    protected void configure() {
        bind(OceanSchedulesLoaderConfig.class).toInstance(oceanSchedulesLoaderConfig);
    }
}
