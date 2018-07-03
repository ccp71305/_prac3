package com.inttra.mercury.oceanschedules.process.osInitialLoad.module;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;

public class OceanSchedulesInitialLoadModule extends AbstractModule {
    private final OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig;

    public OceanSchedulesInitialLoadModule(OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig) {
        this.oceanSchedulesInitialLoadConfig = oceanSchedulesInitialLoadConfig;
    }

    @Override
    protected void configure() {

        bind(OceanSchedulesInitialLoadConfig.class).toInstance(oceanSchedulesInitialLoadConfig);

        this.oceanSchedulesInitialLoadConfig.getServiceDefinitions().forEach(serviceDefinition -> {
            bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(serviceDefinition.getName()))
                    .toInstance(serviceDefinition);
        });

    }
}