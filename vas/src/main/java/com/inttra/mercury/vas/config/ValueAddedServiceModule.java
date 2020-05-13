package com.inttra.mercury.vas.config;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.setup.Environment;

public class ValueAddedServiceModule extends AbstractModule {
    private final ValueAddedServiceConfig vasConfig;
    private final Environment environment;

    public ValueAddedServiceModule(ValueAddedServiceConfig vasConfig, Environment environment) {
        this.vasConfig = vasConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(ValueAddedServiceConfig.class).toInstance(vasConfig);
        if (vasConfig.getServiceDefinitions() != null) {
            this.vasConfig.getServiceDefinitions().
                    forEach(serviceDefinition -> {
                        bind(ServiceDefinition.class)
                                .annotatedWith(Names.named(serviceDefinition.getName()))
                                .toInstance(serviceDefinition);
                    });
        }

        if (vasConfig.getExternalVasServices() != null) {
            this.vasConfig.getExternalVasServices().
                    forEach(externalVasDefintion -> {
                        bind(ExternalValueAddedServiceDefinition.class)
                                .annotatedWith(Names.named(externalVasDefintion.getName()))
                                .toInstance(externalVasDefintion);
                    });
        }
    }
}
