package com.inttra.mercury.oceanschedules.module;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import io.dropwizard.setup.Environment;

public class OceanschedulesModule  extends AbstractModule {
    private final OceanSchedulesConfig configuration;
    private final Environment environment;

    public OceanschedulesModule(OceanSchedulesConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        ClientConfiguration sns_publish = new ClientConfiguration()
                .withMaxErrorRetry(0)
                .withConnectionTimeout(1000)
                .withClientExecutionTimeout(10000)
                .withSocketTimeout(5000) //read timeout
                .withMaxConnections(50);

        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(sns_publish).build());

        this.configuration.getServiceDiscovery().getInttraResources()
                .forEach(serviceDiscoveryConfig -> {
                    bind(ServiceDiscoveryConfig.class)
                            .annotatedWith(Names.named(serviceDiscoveryConfig.getType()))
                            .toInstance(serviceDiscoveryConfig);
                });
    }
}
