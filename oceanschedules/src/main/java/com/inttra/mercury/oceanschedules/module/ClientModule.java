package com.inttra.mercury.oceanschedules.module;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import io.dropwizard.setup.Environment;

public class ClientModule  extends AbstractModule {
    private final OceanSchedulesConfig configuration;
    private final Environment environment;

    public ClientModule(OceanSchedulesConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        this.configuration.getServiceDiscovery().getInttraResources()
                .forEach(serviceDiscoveryConfig -> {
                    bind(ServiceDiscoveryConfig.class)
                            .annotatedWith(Names.named(serviceDiscoveryConfig.getType()))
                            .toInstance(serviceDiscoveryConfig);
                });
    }
}
