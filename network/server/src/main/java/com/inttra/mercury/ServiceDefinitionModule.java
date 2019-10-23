package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;

public class ServiceDefinitionModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;

    public ServiceDefinitionModule(NetworkServicesConfig networkServicesConfig) {
        this.networkServicesConfig = networkServicesConfig;
    }

    @Override
    protected void configure() {
        if (networkServicesConfig.getServiceDefinitions() != null) {
            networkServicesConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
    }
}
