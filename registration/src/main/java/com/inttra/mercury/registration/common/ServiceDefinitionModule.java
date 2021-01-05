package com.inttra.mercury.registration.common;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.config.RegistrationConfig;

public class ServiceDefinitionModule extends AbstractModule {

    private final RegistrationConfig registrationConfig;

    public ServiceDefinitionModule(RegistrationConfig registrationConfig) {
        this.registrationConfig = registrationConfig;
    }

    @Override
    protected void configure() {
        if (registrationConfig.getServiceDefinitions() != null) {
            registrationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
    }
}
