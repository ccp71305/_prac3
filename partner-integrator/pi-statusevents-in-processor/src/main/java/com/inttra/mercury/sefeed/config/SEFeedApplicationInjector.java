package com.inttra.mercury.sefeed.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.listener.sqs.ListenerManager;
import com.inttra.mercury.common.listener.sqs.SQSListener;
import com.inttra.mercury.common.messaging.SQSListenerClient;
import com.inttra.mercury.common.networkservices.GuavaCacheMetrics;
import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantServiceCacheImpl;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.common.task.TaskFactory;
import com.inttra.mercury.common.threaddispatcher.AsyncDispatcher;
import com.inttra.mercury.common.threaddispatcher.Dispatcher;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.sefeed.listener.StatusEventFeedTask;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static com.inttra.mercury.common.dynamodb.DynamoSupport.newMapper;
import static com.inttra.mercury.common.networkservices.LocalCacheModule.PARTICIPANT_CACHE;

@Slf4j
public class SEFeedApplicationInjector extends AbstractModule {

    private SEFeedApplicationConfig sePIApplicationConfig;

    private Environment environment;

    private final int EXPIRE_DURATION = 5;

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

        if (sePIApplicationConfig.getServiceDefinitions() != null) {
            sePIApplicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
        bind(NetworkParticipantService.class).to(NetworkParticipantServiceCacheImpl.class);
        install(new JestModule(sePIApplicationConfig.getBlElasticSearch()));
    }

    public DynamoDBMapperConfig newDynamoDBMapperConfig(DynamoDbConfig dynamoDbConfig) {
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
    @Named(PARTICIPANT_CACHE)
    @Singleton
    public ServiceCache<String, NetworkParticipant> provideCompanyIdToParticipantCache(NetworkParticipantServiceImpl networkParticipantService) {
        CacheLoader<String, Optional<NetworkParticipant>> cacheLoader = new CacheLoader<String, Optional<NetworkParticipant>>() {
            @Override
            public Optional<NetworkParticipant> load(final String inttraCompanyId) throws Exception {
                log.debug("Loading {} with key {}", PARTICIPANT_CACHE, inttraCompanyId);
                return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            }
        };

        ServiceCache<String, NetworkParticipant> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                PARTICIPANT_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

}
