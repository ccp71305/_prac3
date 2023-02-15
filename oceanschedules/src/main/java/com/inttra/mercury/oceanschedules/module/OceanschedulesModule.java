package com.inttra.mercury.oceanschedules.module;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.client.external.cma.CmaClient;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.HamburgSudClient;
import com.inttra.mercury.oceanschedules.client.external.maersk.MaerskClient;
import com.inttra.mercury.oceanschedules.client.external.marfret.MarfretClient;
import com.inttra.mercury.oceanschedules.client.external.msc.MscClient;
import com.inttra.mercury.oceanschedules.client.external.one.OneClient;
import com.inttra.mercury.oceanschedules.client.external.spil.SpilClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthUtil;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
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

        Multibinder<ExternalClient> externalClientBinder = Multibinder.newSetBinder(binder(), ExternalClient.class);
        externalClientBinder.addBinding().to(CmaClient.class);
        externalClientBinder.addBinding().to(HamburgSudClient.class);
        externalClientBinder.addBinding().to(MarfretClient.class);
        externalClientBinder.addBinding().to(MscClient.class);
        externalClientBinder.addBinding().to(OneClient.class);
        externalClientBinder.addBinding().to(SpilClient.class);
        // NOTE: MaerskClient not added to list as it will not be used for runtime API calls.

        Multibinder<PortPairRequestBuilder> requestBuilderBinder = Multibinder.newSetBinder(binder(), PortPairRequestBuilder.class);
        requestBuilderBinder.addBinding().to(MaerskClient.class);
    }
}
