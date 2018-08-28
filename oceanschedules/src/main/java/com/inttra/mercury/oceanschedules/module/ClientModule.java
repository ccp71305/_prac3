package com.inttra.mercury.oceanschedules.module;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.util.ResourceType;
import io.dropwizard.setup.Environment;

public class ClientModule  extends AbstractModule {
    private final OceanSchedulesConfig configuration;
    private final Environment environment;

    private ClientModule(OceanSchedulesConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }

    public static ClientModule generator(OceanSchedulesConfig configuration, Environment environment) {
        return new ClientModule(configuration, environment);
    }

    @Override
    protected void configure() {
        this.configuration.getServiceDiscovery().getInttraResources().stream()
                .filter(serviceDiscoveryConfig -> ResourceType.INTTRA_OAUTH.getType().equalsIgnoreCase(serviceDiscoveryConfig.getType()))
                .forEach(serviceDiscoveryConfig -> {
                    bind(ServiceDiscoveryConfig.class)
                        .annotatedWith(Names.named(serviceDiscoveryConfig.getType()))
                        .toInstance(serviceDiscoveryConfig);
                });
    }

}
