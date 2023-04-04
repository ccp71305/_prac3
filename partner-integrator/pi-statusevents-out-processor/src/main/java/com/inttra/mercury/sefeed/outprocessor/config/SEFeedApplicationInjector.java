package com.inttra.mercury.sefeed.outprocessor.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.BookingService;
import com.inttra.mercury.booking.BookingServiceImpl;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.listener.sqs.ListenerManager;
import com.inttra.mercury.common.listener.sqs.SQSListener;
import com.inttra.mercury.common.messaging.SQSListenerClient;
import com.inttra.mercury.common.networkservices.auth.AuthClient;
import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.common.task.TaskFactory;
import com.inttra.mercury.common.threaddispatcher.AsyncDispatcher;
import com.inttra.mercury.common.threaddispatcher.Dispatcher;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import com.inttra.mercury.common.workspace.WorkspaceService;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.sefeed.outprocessor.processor.OutboundProcessor;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.Optional;

import static com.inttra.mercury.common.dynamodb.DynamoSupport.newMapper;

@Slf4j
public class SEFeedApplicationInjector extends AbstractModule {

    private final SEFeedApplicationConfig sePIApplicationConfig;

    private final Environment environment;

    SEFeedApplicationInjector(SEFeedApplicationConfig sePIApplicationConfig, Environment environment) {
        this.sePIApplicationConfig = sePIApplicationConfig;
        this.environment = environment;
    }

    public static SEFeedApplicationInjector generator(SEFeedApplicationConfig bc, Environment environment) {
        return new SEFeedApplicationInjector(bc, environment);
    }

    @Provides
    @Singleton
    public ListenerManager listenerManager(final SQSListener sqsListener) {
        return new ListenerManager(sqsListener);
    }

    @Provides
    @Singleton
    public SQSListener getSQSListener(final Dispatcher dispatcher, final SQSListenerClient sqsClient) {
        final SQSConfig pickupSqsConfig = sePIApplicationConfig.getSqsPickupConfig();
        return new SQSListener(
                sqsClient,
                pickupSqsConfig.getWaitTimeSeconds(),
                pickupSqsConfig.getMaxNumberOfMessages(),
                pickupSqsConfig.getQueueUrl(),
                dispatcher
        );
    }


    @Override
    public void configure() {
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForListener"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForSender"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        bind(AmazonS3.class)
                .toInstance(AmazonS3ClientBuilder.standard().build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().build());
        bind(AuthClient.class).asEagerSingleton();
        bind(IntegrationProfileFormatService.class).to(IntegrationProfileFormatServiceImpl.class);
        bind(IntegrationProfileService.class).to(IntegrationProfileServiceImpl.class);

        if (sePIApplicationConfig.getServiceDefinitions() != null) {
            sePIApplicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        final Provider<OutboundProcessor> taskProvider = getProvider(OutboundProcessor.class);
        final SQSConfig pickupSqsConfig = sePIApplicationConfig.getSqsPickupConfig();
        final TaskFactory taskFactory = message -> taskProvider.get();
        bind(Dispatcher.class).toInstance(new AsyncDispatcher(taskFactory, pickupSqsConfig.getMaxNumberOfMessages()));
        bind(WorkspaceService.class).to(S3WorkspaceService.class);
        bind(BookingService.class).to(BookingServiceImpl.class);

        AmazonDynamoDB client = DynamoSupport.newClient(sePIApplicationConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = getNewDynamoDBMapperConfig(sePIApplicationConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = newMapper(client, sePIApplicationConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);
    }


    public DynamoDBMapperConfig getNewDynamoDBMapperConfig(DynamoDbConfig dynamoDbConfig) {
        String prefix = (dynamoDbConfig.getEnvironment() != null)
                ? dynamoDbConfig.getEnvironment() : "";
        return DynamoDBMapperConfig.builder()
                .withTableNameResolver((Class<?> arg0, DynamoDBMapperConfig arg1) -> {

                    if (BookingDetail.class.equals(arg0)) {
                        String prefixStr = prefix + "_booking";
                        return String.format("%s_%s", prefixStr, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(x -> x.tableName()).orElse(arg0.getSimpleName()));
                    } else {
                        return String.format("%s_%s", prefix, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(x -> x.tableName()).orElse(arg0.getSimpleName()));
                    }

                })
                .build();
    }

    @Provides
    @Singleton
    protected EventPublisher createEventPublisher(SEFeedApplicationConfig config, final SNSClient snsClient) {
        return new SNSEventPublisher(config.getTxTrackingEventTopicArn(), snsClient);
    }
}