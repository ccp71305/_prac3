package com.inttra.mercury.visibility.lambda.module;


import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.lambda.model.VisibilityErrorEmailConfig;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import java.time.Clock;

public class VisibilityErrorEmailModule extends AbstractModule {
    private final VisibilityErrorEmailConfig configuration;

    public VisibilityErrorEmailModule(VisibilityErrorEmailConfig config) {
        this.configuration = config;
    }

    @Override
    protected void configure() {
        bind(VisibilityErrorEmailConfig.class).toInstance(configuration);
        Client client = ClientBuilder.newClient();
        bind(Client.class).toInstance(client);
        bind(Clock.class).toInstance(Clock.systemUTC());

        this.configuration.getServiceDefinitions().forEach(serviceDefinition -> {
            bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(serviceDefinition.getName()))
                    .toInstance(serviceDefinition);
        });
    }

}
