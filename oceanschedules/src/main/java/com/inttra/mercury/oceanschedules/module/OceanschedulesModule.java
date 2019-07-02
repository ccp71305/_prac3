package com.inttra.mercury.oceanschedules.module;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthUtil;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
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
        try {
            AuthUtil.setClientIdAndClientSecret(configuration.getMercuryServiceDefinitions(), "auth");
        } catch (Exception e) {
            throw new RuntimeException("Could not substitute auth clientID/clientSecret from AWS", e);
        }

        bind(OceanSchedulesConfig.class).toInstance(configuration);
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build());
        install(new JestModule(configuration.getElasticSearchConfig()));

        this.configuration.getMercuryServiceDefinitions().
                forEach(serviceDefinition ->{
                    bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(serviceDefinition.getName()))
                            .toInstance(serviceDefinition);
                });

        this.configuration.getExternalServiceDefinitions().
                forEach(externalServiceDefinition ->{
                    bind(ExternalServiceDefinition.class)
                            .annotatedWith(Names.named(externalServiceDefinition.getName()))
                            .toInstance(externalServiceDefinition);
                });

        //TODO: Remove code once refactoring is complete
        this.configuration.getServiceDiscovery().getInttraResources()
                .forEach(serviceDiscoveryConfig -> {
                    bind(ServiceDiscoveryConfig.class)
                            .annotatedWith(Names.named(serviceDiscoveryConfig.getType()))
                            .toInstance(serviceDiscoveryConfig);
                });
    }
}
