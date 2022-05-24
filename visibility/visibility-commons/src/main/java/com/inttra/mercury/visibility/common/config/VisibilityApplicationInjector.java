package com.inttra.mercury.visibility.common.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.messaging.config.AwsRetryCondition;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.visibility.common.logging.EmptyEventPublisher;

import java.time.Clock;
import java.util.List;

public abstract class VisibilityApplicationInjector extends AbstractModule {

    @Override
    public void configure() {
        bind(RandomGenerator.class).toInstance(new RandomGenerator());
        bind(Clock.class).toInstance(Clock.systemUTC());
    }

    protected void bindNetworkServices(List<ServiceDefinition> networkServices) {
        if (networkServices != null) {
            networkServices
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
    }

    protected void bindJestClient(ESConfiguration esConfiguration) {
        install(new JestModule(esConfiguration));
    }


    @Provides
    protected AmazonS3 bindS3() {
        RetryPolicy retryPolicy = new RetryPolicy(
                new AwsRetryCondition(),
                new PredefinedBackoffStrategies.FullJitterBackoffStrategy(500, 5000),
                3,
                false);

        ClientConfiguration s3ClientConfig = new ClientConfiguration()
                .withMaxErrorRetry(3)
                .withRetryPolicy(retryPolicy)
                .withConnectionTimeout(1000)
                //.withClientExecutionTimeout(10000)
                .withSocketTimeout(5000) //read timeout
                .withMaxConnections(50);

        return AmazonS3ClientBuilder.standard().withClientConfiguration(s3ClientConfig).build();
    }

    @Provides
    @Singleton
    protected EventPublisher createEventLoggingPublisher(final SNSClient snsClient, EventLoggingConfig eventLoggingConfig) {
        return (eventLoggingConfig.isEnabled())
                ? new SNSEventPublisher(eventLoggingConfig.getSnsEventTopicArn(), snsClient)
                : new EmptyEventPublisher();
    }

}
