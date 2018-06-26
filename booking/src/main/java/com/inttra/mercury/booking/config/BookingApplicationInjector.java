package com.inttra.mercury.booking.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.common.event.DummyEventPublisher;
import com.inttra.mercury.booking.common.event.EventPublisher;
import com.inttra.mercury.booking.common.event.SNSEventPublisher;
import com.inttra.mercury.booking.common.listener.Listener;
import com.inttra.mercury.booking.common.listener.SQSListener;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.booking.externalwrapper.guice.ExternalWrapperModule;
import com.inttra.mercury.booking.inbound.BookingProcessorTask;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.services.DummyOutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.module.JestModule;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;

import io.dropwizard.setup.Environment;

public class BookingApplicationInjector extends AbstractModule {

    private BookingConfig bookingConfig;
    
    private Environment environment;

    public BookingApplicationInjector(BookingConfig bookingConfig, Environment environment) {
        this.bookingConfig = bookingConfig;
        this.environment = environment;
    }

    public static BookingApplicationInjector generator(BookingConfig bc, Environment environment) {
        return new BookingApplicationInjector(bc, environment);
    }
    
    @Provides
    @Singleton
    public SQSListener sqsListener( final SQSClient sqsClient, final BookingProcessorTask processorTask) {
        AppianWayConfig awConfig = bookingConfig.getAppianWayConfig();
        return new SQSListener(
            sqsClient,
            awConfig.getWaitTimeSeconds(),
            awConfig.getMaxNumberOfMessages(),
            awConfig.getInQueueUrl(),
            processorTask::process
        );
    }

    @Override
    public void configure() {

        install(MetricsInstrumentationModule.builder().withMetricRegistry(environment.metrics()).build());

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(bookingConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        if (bookingConfig.getServiceDefinitions() != null) {
            bookingConfig.getServiceDefinitions()
                .forEach(sd -> bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(sd.getName()))
                    .toInstance(sd));
        }

        install(new JestModule(bookingConfig.getElasticsearchConfig()));

        ClientConfiguration noRetriesConfig = new ClientConfiguration().withMaxErrorRetry(0);

        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());

        bind(Listener.class).to(SQSListener.class);

        bind(ElasticsearchConfig.class).toInstance(bookingConfig.getElasticsearchConfig());
        bind(EmailSenderConfig.class).toInstance(bookingConfig.getEmailSenderConfig());
        
        AppianWayConfig appianWayConfig = bookingConfig.getAppianWayConfig();
        bind(AppianWayConfig.class).toInstance(appianWayConfig);
        if (appianWayConfig.isOutboundEnabled()) {
        	bind(OutboundService.class).to(OutboundServiceImpl.class);
        	bind(EventPublisher.class).to(SNSEventPublisher.class);
        } else {
        	bind(OutboundService.class).to(DummyOutboundService.class);
            bind(EventPublisher.class).to(DummyEventPublisher.class);
        }
        
        bind(NetworkParticipantService.class).to(NetworkParticipantServiceImpl.class);
        
        install(new ExternalWrapperModule());
    }


}
