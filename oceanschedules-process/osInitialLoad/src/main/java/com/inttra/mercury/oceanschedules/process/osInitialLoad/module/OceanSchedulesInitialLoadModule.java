package com.inttra.mercury.oceanschedules.process.osInitialLoad.module;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.filters.JerseyClientRequestLoggingFilter;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;
import io.dropwizard.client.JerseyClientBuilder;
import org.glassfish.jersey.client.JerseyClient;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;

public class OceanSchedulesInitialLoadModule extends AbstractModule {
    private final OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig;

    public OceanSchedulesInitialLoadModule(OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig) {
        this.oceanSchedulesInitialLoadConfig = oceanSchedulesInitialLoadConfig;
    }

    @Override
    protected void configure() {

        bind(OceanSchedulesInitialLoadConfig.class).toInstance(oceanSchedulesInitialLoadConfig);
        Client client = ClientBuilder.newClient();
        bind(Client.class).toInstance(client);

        this.oceanSchedulesInitialLoadConfig.getServiceDefinitions().forEach(serviceDefinition -> {
            bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(serviceDefinition.getName()))
                    .toInstance(serviceDefinition);
        });

    }
}