package com.inttra.mercury.vas.config;

import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Inject;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.vas.client.ExternalContractPartyClient;
import com.inttra.mercury.vas.client.ExternalRoutingClient;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.client.cma.CmaValueAddedServiceClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapagLloydContractClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapagLloydRoutingClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapaglloydValueAddedServiceClient;
import io.dropwizard.core.setup.Environment;

import java.time.Clock;

public class ValueAddedServiceModule extends AbstractModule {
    private final ValueAddedServiceConfig vasConfig;
    private final Environment environment;

    @Inject
    public ValueAddedServiceModule(ValueAddedServiceConfig vasConfig, Environment environment) {
        this.vasConfig = vasConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(ValueAddedServiceConfig.class).toInstance(vasConfig);
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().build());
        bind(Clock.class).toInstance(Clock.systemUTC());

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
                        bind(ExternalServiceDefinition.class)
                                .annotatedWith(Names.named(externalVasDefintion.getName()))
                                .toInstance(externalVasDefintion);
                    });
        }

        Multibinder<ExternalValueAddedServiceClient> multibinder = Multibinder.newSetBinder(binder(),
                ExternalValueAddedServiceClient.class);
        multibinder.addBinding().to(CmaValueAddedServiceClient.class);
        multibinder.addBinding().to(HapaglloydValueAddedServiceClient.class);

        Multibinder<ExternalContractPartyClient> contractPartyClientBinder = Multibinder.newSetBinder(binder(),
                ExternalContractPartyClient.class);
        contractPartyClientBinder.addBinding().to(HapagLloydContractClient.class);

        Multibinder<ExternalRoutingClient> routingClientBinder = Multibinder.newSetBinder(binder(),
                ExternalRoutingClient.class);
        routingClientBinder.addBinding().to(HapagLloydRoutingClient.class);
    }

    @Provides
    @Singleton
    protected EventPublisher createEventPublisher(ValueAddedServiceConfig config, final SNSClient snsClient) {
        return new SNSEventPublisher(config.getSnsEventTopicArn(), snsClient);
    }
}
