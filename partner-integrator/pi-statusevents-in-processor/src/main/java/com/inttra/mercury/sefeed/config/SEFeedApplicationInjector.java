package com.inttra.mercury.sefeed.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.listener.sqs.ListenerManager;
import com.inttra.mercury.common.listener.sqs.SQSListener;
import com.inttra.mercury.common.messaging.SQSListenerClient;
import com.inttra.mercury.common.task.TaskFactory;
import com.inttra.mercury.common.threaddispatcher.AsyncDispatcher;
import com.inttra.mercury.common.threaddispatcher.Dispatcher;
import com.inttra.mercury.sefeed.listener.StatusEventFeedTask;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import static com.inttra.mercury.common.dynamodb.DynamoSupport.newDynamoDBMapperConfig;
import static com.inttra.mercury.common.dynamodb.DynamoSupport.newMapper;

@Slf4j
public class SEFeedApplicationInjector extends AbstractModule {

    private SEFeedApplicationConfig sePIApplicationConfig;

    private Environment environment;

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
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForListener"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForSender"))
                .toInstance(AmazonSQSClientBuilder.standard().build());

        final Provider<StatusEventFeedTask> taskProvider = getProvider(StatusEventFeedTask.class);
        final SQSConfig pickupSqsConfig = sePIApplicationConfig.getSqsPickupConfig();
        final TaskFactory taskFactory = message -> taskProvider.get();
        bind(Dispatcher.class).toInstance(new AsyncDispatcher(taskFactory, pickupSqsConfig.getMaxNumberOfMessages()));


        AmazonDynamoDB client = DynamoSupport.newClient(sePIApplicationConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = newDynamoDBMapperConfig(sePIApplicationConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = newMapper(client, sePIApplicationConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);
    }
}
