package com.inttra.mercury.booking.config;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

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
import com.inttra.mercury.booking.common.listener.Listener;
import com.inttra.mercury.booking.common.listener.SQSListener;
import com.inttra.mercury.booking.common.messaging.MessageSender;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.booking.inbound.BookingProcessorTask;
import com.inttra.mercury.booking.outbound.services.DummyOutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;

import io.dropwizard.setup.Environment;

public class BookingApplicationInjector extends AbstractModule {

    private BookingConfig bookingConfig;

    public BookingApplicationInjector(BookingConfig bookingConfig) {
        this.bookingConfig = bookingConfig;
    }

    public static BookingApplicationInjector generator(BookingConfig bc, Environment environment) {
        return new BookingApplicationInjector(bc);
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

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig);
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        String prefix = (bookingConfig.getDynamoDbConfig().getEnvironment() != null)
            ? bookingConfig.getDynamoDbConfig().getEnvironment() : "";
        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
            .withTableNameOverride(withTableNamePrefix(prefix))
            .build();
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);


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

        bind(MessageSender.class).to(SQSClient.class);
        bind(Listener.class).to(SQSListener.class);
        
        bind(ElasticsearchConfig.class).toInstance(bookingConfig.getElasticsearchConfig());
        
        AppianWayConfig appianWayConfig = bookingConfig.getAppianWayConfig();
        if (appianWayConfig.isOutboundEnabled()) {
        	bind(OutboundService.class).to(OutboundServiceImpl.class);
        }
        else {
        	bind(OutboundService.class).to(DummyOutboundService.class);
        }
        
    }


}
