package com.inttra.mercury.booking.bridge.config;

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
import com.inttra.mercury.booking.bridge.common.event.EventPublisher;
import com.inttra.mercury.booking.bridge.common.event.SNSEventPublisher;
import com.inttra.mercury.booking.bridge.common.listener.Listener;
import com.inttra.mercury.booking.bridge.common.listener.SQSListener;
import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import com.inttra.mercury.booking.bridge.dynamo.DynamoSupport;
import com.inttra.mercury.booking.bridge.inbound.BookingBridgeProcessorTask;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.booking.bridge.mq.MQService;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingBridgeApplicationInjector extends AbstractModule {

    private final BookingBridgeConfig bookingBridgeConfig;

    private final Environment environment;

    public BookingBridgeApplicationInjector(BookingBridgeConfig bookingConfig, Environment environment) {
        this.bookingBridgeConfig = bookingConfig;
        this.environment = environment;
    }

    public static BookingBridgeApplicationInjector generator(BookingBridgeConfig bc, Environment environment) {
        log.info("BookingBridgeApplicationInjector generator");
        return new BookingBridgeApplicationInjector(bc, environment);
    }

    @Provides
    @Singleton
    public SQSListener sqsListener(final SQSClient sqsClient, final BookingBridgeProcessorTask processorTask) {
        return new SQSListener(
                sqsClient,
                bookingBridgeConfig.getWaitTimeSeconds(),
                bookingBridgeConfig.getMaxNumberOfMessages(),
                bookingBridgeConfig.getInQueueUrl(),
                processorTask::process
        );
    }

    @Override
    public void configure() {
        log.info("BookingBridgeApplicationInjector configure - binding");
        /*MQConfig mqConfig = bookingBridgeConfig.getMqConfig();
        try {
            bind(MQService.class).toInstance(new MQService(mqConfig));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }*/

        AmazonDynamoDB client = DynamoSupport.newClient(bookingBridgeConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(bookingBridgeConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingBridgeConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        AmazonS3 s3 = AmazonS3ClientBuilder.defaultClient();
        bind(AmazonS3.class).toInstance(s3);
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.defaultClient());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.defaultClient());

        bind(Listener.class).to(SQSListener.class);

        bind(EventPublisher.class).to(SNSEventPublisher.class);

        if (bookingBridgeConfig.getServiceDefinitions() != null) {
            bookingBridgeConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }


    }

    @Provides
    @Singleton
    MQService provideMQService() throws Exception {
        MQConfig mqConfig = bookingBridgeConfig.getMqConfig();
        return new MQService(mqConfig);
    }

}
