package com.inttra.mercury.oceanschedules.process.osInitialLoad.module;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;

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

        ClientConfiguration noRetriesConfig = new ClientConfiguration().withMaxErrorRetry(0);

        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());

        this.oceanSchedulesInitialLoadConfig.getServiceDefinitions().forEach(serviceDefinition -> {
            bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(serviceDefinition.getName()))
                    .toInstance(serviceDefinition);
        });

    }
}