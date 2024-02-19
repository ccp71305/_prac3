package com.inttra.mercury.booking.cargoscreen.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.booking.cargoscreen.logging.EmptyEventPublisher;
import com.inttra.mercury.booking.cargoscreen.processor.CargoScreenEventProcessor;
import com.inttra.mercury.booking.cargoscreen.processor.Processor;
import com.inttra.mercury.messaging.config.AwsRetryCondition;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;

import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.module.JestModule;
import io.dropwizard.core.setup.Environment;

import java.time.Clock;


public class BookingCargoScreenApplicationInjector extends AbstractModule {


    private final BookingCargoScreenApplicationConfig applicationConfig;
    private final Environment environment;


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

    public BookingCargoScreenApplicationInjector(BookingCargoScreenApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static BookingCargoScreenApplicationInjector generator(BookingCargoScreenApplicationConfig bc, Environment environment) {
        return new BookingCargoScreenApplicationInjector(bc, environment);
    }


    @Override
    public void configure() {
        bind(RandomGenerator.class).toInstance(new RandomGenerator());
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(EventLoggingConfig.class).toInstance(applicationConfig.getEventLoggingConfig());
        bind(BookingCargoScreenProcessorConfig.class).toInstance(this.applicationConfig.getCargoScreenProcessorConfig());
        bindJestClient(applicationConfig.getEsConfiguration());
        Multibinder<Processor> processorBinder = Multibinder.newSetBinder(binder(), Processor.class);
        processorBinder.addBinding().to(CargoScreenEventProcessor.class);



    }
}
