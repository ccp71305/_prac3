package com.inttra.mercury.visibility.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.messaging.config.AwsRetryCondition;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.visibility.logging.EmptyEventPublisher;
import com.inttra.mercury.visibility.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.visibility.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.visibility.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.visibility.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.visibility.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.visibility.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.visibility.networkservices.referencedata.ReferenceDataServiceImpl;
import com.inttra.mercury.visibility.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.visibility.processor.inbound.InboundEdiProcessor;
import com.inttra.mercury.visibility.processor.inbound.mapper.IFTSTAMapper;
import com.inttra.mercury.visibility.processor.inbound.mapper.InboundToSubmissionMapper;
import com.inttra.mercury.visibility.processor.inbound.mapper.T315Mapper;
import com.inttra.mercury.visibility.processor.match.MatchingProcessor;
import com.inttra.mercury.visibility.processor.sqs.SqsMessageHandler;
import io.dropwizard.setup.Environment;

import java.time.Clock;

public class VisibilityApplicationInjector extends AbstractModule {

    private VisibilityApplicationConfig applicationConfig;

    private Environment environment;

    public VisibilityApplicationInjector(VisibilityApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityApplicationInjector generator(VisibilityApplicationConfig bc, Environment environment) {
        return new VisibilityApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        if (applicationConfig.getServiceDefinitions() != null) {
            applicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
        bind(GeographyService.class).to(GeographyServiceImpl.class);
        bind(ReferenceDataService.class).to(ReferenceDataServiceImpl.class);
        bind(NetworkParticipantService.class).to(NetworkParticipantServiceImpl.class);
        bind(SubscriptionService.class).to(SubscriptionServiceImpl.class);
        bind(IntegrationProfileService.class).to(IntegrationProfileServiceImpl.class);
        bind(IntegrationProfileFormatService.class).to(IntegrationProfileFormatServiceImpl.class);

        if (applicationConfig.getFeatures() != null &&
                applicationConfig.getFeatures().isEnableInbound()) {
                if (applicationConfig.getSqsConfigs() != null) {
                    applicationConfig.getSqsConfigs()
                            .forEach(sqsConfig -> bind(SQSConfig.class)
                                    .annotatedWith(Names.named(sqsConfig.getName()))
                                    .toInstance(sqsConfig));
                }
            bind(ThreadPoolConfig.class).toInstance(applicationConfig.getThreadPoolConfig());
            bind(RandomGenerator.class).toInstance(new RandomGenerator());
            bind(Clock.class).toInstance(Clock.systemUTC());

            Multibinder<InboundToSubmissionMapper> actionBinder = Multibinder.newSetBinder(binder(), InboundToSubmissionMapper.class);
            actionBinder.addBinding().to(IFTSTAMapper.class);
            actionBinder.addBinding().to(T315Mapper.class);

            Multibinder<SqsMessageHandler> handlerBinder = Multibinder.newSetBinder(binder(), SqsMessageHandler.class);
            handlerBinder.addBinding().to(InboundEdiProcessor.class);

            if (applicationConfig.getFeatures().isEnableMatching()) {
                install(new JestModule(applicationConfig.getEsConfiguration()));
                handlerBinder.addBinding().to(MatchingProcessor.class);
            }
        }
    }

    @Provides
    AmazonS3 bindS3() {
        RetryPolicy retryPolicy = new RetryPolicy(
                new AwsRetryCondition(),
                new PredefinedBackoffStrategies.ExponentialBackoffStrategy(500, 5000),
                3,
                false);

        ClientConfiguration s3ClientConfig = new ClientConfiguration()
                .withMaxErrorRetry(3)
                .withRetryPolicy(retryPolicy)
                .withConnectionTimeout(1000)
                .withClientExecutionTimeout(10000)
                .withSocketTimeout(5000) //read timeout
                .withMaxConnections(50);

        return AmazonS3ClientBuilder.standard().withClientConfiguration(s3ClientConfig).build();
    }

    @Provides
    @Singleton
    EventPublisher createPublisher(final SNSClient snsClient) {
        return (applicationConfig.getEventLoggingConfig().isEnabled())
                ? new SNSEventPublisher(applicationConfig.getEventLoggingConfig().getSnsEventTopicArn(), snsClient)
                : new EmptyEventPublisher();
    }

}
