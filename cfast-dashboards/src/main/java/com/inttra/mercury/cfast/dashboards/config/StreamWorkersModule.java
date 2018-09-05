package com.inttra.mercury.cfast.dashboards.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.streamsadapter.AmazonDynamoDBStreamsAdapterClient;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.InitialPositionInStream;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.KinesisClientLibConfiguration;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.amazonaws.services.kinesis.metrics.interfaces.IMetricsFactory;
import com.codahale.metrics.MetricRegistry;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.cfast.dashboards.core.IRateLimiterFactory;
import com.inttra.mercury.cfast.dashboards.core.ItemConvertingConsumer;
import com.inttra.mercury.cfast.dashboards.core.LeaseManagerDynamoClientStub;
import com.inttra.mercury.cfast.dashboards.core.RateLimiterFactory;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.core.RecordProcessorFactory;
import com.inttra.mercury.cfast.dashboards.core.StreamingStarter;
import com.inttra.mercury.cfast.dashboards.core.TableReader;
import com.inttra.mercury.cfast.dashboards.core.TimedRunnable;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.TypedEntityConvertingConsumer;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractEventHandler;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractsToReactorStreamer;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastEventHandler;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyEventHandler;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyToReactorStreamer;
import com.inttra.mercury.cfast.dashboards.health.AsyncTasksHealthCheck;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import io.dropwizard.lifecycle.ExecutorServiceManager;
import io.dropwizard.setup.Environment;
import io.dropwizard.util.Duration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.apache.commons.lang.StringUtils.isBlank;

public class StreamWorkersModule extends AbstractModule {

    private static final String STREAM_PROCESSING_POOL = "event-handler-%d";
    public static final String STREAM_PROCESSING_EXECUTOR = "streamProcessingExecutor";
    public static final String KINESIS_APP_NAME_SUFFIX = "_worker_lock";
    private static final int IDLE_TIME_BETWEEN_READS_IN_MILLIS = 1000;
    private static final int MAX_RECORDS = 100;

    private final Environment environment;

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    public StreamWorkersModule(Environment environment) {
        this.environment = environment;
    }

    @Override
    protected void configure() {
        environment.lifecycle()
                .manage(new ExecutorServiceManager(executorService, Duration.seconds(5), STREAM_PROCESSING_POOL));
        bind(ExecutorService.class).annotatedWith(Names.named(STREAM_PROCESSING_EXECUTOR)).toInstance(executorService);
        bind(StreamingStarter.class).asEagerSingleton();
        bind(IRateLimiterFactory.class).toInstance(new RateLimiterFactory());

        environment.healthChecks().register("Async Workers", new AsyncTasksHealthCheck(getProvider(StreamingStarter.class)));
    }

    @Provides
    @Singleton
    Reactor createReactor(CfastDashboardsConfig config,
                          ContractEventHandler contractEventHandler,
                          SupplyEventHandler supplyEventHandler,
                          AllocationEventHandler allocationEventHandler,
                          ForecastEventHandler forecastEventHandler,
                          MetricRegistry metricRegistry) {
        Reactor reactor = new Reactor(new ArrayBlockingQueue<>(config.getReactorQueueSize()),
                contractEventHandler, supplyEventHandler, allocationEventHandler, forecastEventHandler);
        metricRegistry.gauge(MetricRegistry.name("reactor", "queueSize"), () -> reactor::getQueueSize);
        metricRegistry.gauge(MetricRegistry.name("reactor", "processedEventsCount"), () -> reactor::getProcessedEventsCount);
        return reactor;
    }

    @Provides
    @Singleton
    @Named("contractTableReader")
    Runnable contractTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                                 ContractsToReactorStreamer contractsToReactorStreamer,
                                 DynamoDBMapperTableModel<Contract> tableModel,
                                 MetricRegistry metricRegistry,
                                 IRateLimiterFactory rateLimiterFactory) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Contract.class, mapperConfig);
        TableReader tableReader = new TableReader(dynamoDbClient, tableName,
                new ItemConvertingConsumer<>(contractsToReactorStreamer, tableModel), rateLimiterFactory);
        return collectMetrics(metricRegistry, tableReader, "contractTableReader");
    }

    @Provides
    @Singleton
    @Named("supplyTableReader")
    Runnable supplyTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                               SupplyToReactorStreamer supplyToReactorStreamer,
                               DynamoDBMapperTableModel<Supply> tableModel,
                               MetricRegistry metricRegistry,
                               IRateLimiterFactory rateLimiterFactory) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Supply.class, mapperConfig);
        TableReader tableReader = new TableReader(dynamoDbClient, tableName,
                new ItemConvertingConsumer<>(supplyToReactorStreamer, tableModel), rateLimiterFactory);
        return collectMetrics(metricRegistry, tableReader, "supplyTableReader");
    }

    @Provides
    @Singleton
    @Named("typedEntityTableReader")
    Runnable typedEntityTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                                    TypedEntityConvertingConsumer typedEntityConvertingConsumer,
                                    MetricRegistry metricRegistry,
                                    IRateLimiterFactory rateLimiterFactory) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Forecast.class, mapperConfig);
        TableReader tableReader = new TableReader(dynamoDbClient, tableName, typedEntityConvertingConsumer, rateLimiterFactory);
        return collectMetrics(metricRegistry, tableReader, "typedEntityTableReader");
    }

    private Runnable collectMetrics(MetricRegistry metricRegistry, TableReader tableReader, String tableReaderName) {
        metricRegistry.gauge(MetricRegistry.name(tableReaderName, "provisionedRCU"), () -> tableReader::getProvisionedRCU);
        metricRegistry.gauge(MetricRegistry.name(tableReaderName, "currentPageLimit"), () -> tableReader::getCurrentPageLimit);
        metricRegistry.gauge(MetricRegistry.name(tableReaderName, "processedItems"), () -> tableReader::getCurrentItemCount);
        return new TimedRunnable(tableReader, metricRegistry.timer(MetricRegistry.name(tableReaderName, "recovered")));
    }

    @Provides
    @Singleton
    @Named("contractStreamWorker")
    Worker contractStreamWorker(AmazonDynamoDB dynamoDbClient, DynamoDBMapperConfig dynamoDBMapperConfig,
                                @Named("contractRecordProcessorFactory") RecordProcessorFactory recordProcessorFactory,
                                @Named(STREAM_PROCESSING_EXECUTOR) ExecutorService executorService,
                                AmazonDynamoDBStreamsAdapterClient streamsAdapterClient,
                                IMetricsFactory metricsFactory) {

        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Contract.class, dynamoDBMapperConfig);

        String latestStreamArn = dynamoDbClient.describeTable(tableName)
                .getTable().getLatestStreamArn();

        if (isBlank(latestStreamArn)) {
            throw new RuntimeException("Unable to start application without stream enabled: " + tableName);
        }

        KinesisClientLibConfiguration kinesisClientConfig = createKinesisClientLibConfig(latestStreamArn, tableName, Contract.TABLE_NAME);

        return new Worker.Builder()
                .recordProcessorFactory(recordProcessorFactory)
                .config(kinesisClientConfig)
                .kinesisClient(streamsAdapterClient)
                .dynamoDBClient(new LeaseManagerDynamoClientStub())
                .metricsFactory(metricsFactory)
                .execService(executorService)
                .build();
    }

    @Provides
    @Singleton
    @Named("supplyStreamWorker")
    Worker supplyStreamWorker(AmazonDynamoDB dynamoDbClient, DynamoDBMapperConfig dynamoDBMapperConfig,
                              @Named("supplyRecordProcessorProvider") RecordProcessorFactory recordProcessorFactory,
                              @Named(STREAM_PROCESSING_EXECUTOR) ExecutorService executorService,
                              AmazonDynamoDBStreamsAdapterClient streamsAdapterClient,
                              IMetricsFactory metricsFactory) {

        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Supply.class, dynamoDBMapperConfig);

        String latestStreamArn = dynamoDbClient.describeTable(tableName)
                .getTable().getLatestStreamArn();

        if (isBlank(latestStreamArn)) {
            throw new RuntimeException("Unable to start application without stream enabled: " + tableName);
        }

        KinesisClientLibConfiguration kinesisClientConfig = createKinesisClientLibConfig(latestStreamArn, tableName, Supply.TABLE_NAME);

        return new Worker.Builder()
                .recordProcessorFactory(recordProcessorFactory)
                .config(kinesisClientConfig)
                .kinesisClient(streamsAdapterClient)
                .dynamoDBClient(new LeaseManagerDynamoClientStub())
                .metricsFactory(metricsFactory)
                .execService(executorService)
                .build();
    }

    @Provides
    @Singleton
    @Named("typedEntityStreamWorker")
    Worker typedEntityStreamWorker(AmazonDynamoDB dynamoDbClient, DynamoDBMapperConfig dynamoDBMapperConfig,
                                   @Named("typedEntityRecordProcessorProvider") RecordProcessorFactory recordProcessorFactory,
                                   @Named(STREAM_PROCESSING_EXECUTOR) ExecutorService executorService,
                                   AmazonDynamoDBStreamsAdapterClient streamsAdapterClient,
                                   IMetricsFactory metricsFactory) {

        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Forecast.class, dynamoDBMapperConfig);

        String latestStreamArn = dynamoDbClient.describeTable(tableName)
                .getTable().getLatestStreamArn();

        if (isBlank(latestStreamArn)) {
            throw new RuntimeException("Unable to start application without stream enabled: " + tableName);
        }

        KinesisClientLibConfiguration kinesisClientConfig = createKinesisClientLibConfig(latestStreamArn, tableName, Forecast.TABLE_NAME);

        return new Worker.Builder()
                .recordProcessorFactory(recordProcessorFactory)
                .config(kinesisClientConfig)
                .kinesisClient(streamsAdapterClient)
                .dynamoDBClient(new LeaseManagerDynamoClientStub())
                .metricsFactory(metricsFactory)
                .execService(executorService)
                .build();
    }

    @Provides
    @Singleton
    @Named("contractRecordProcessorFactory")
    RecordProcessorFactory contractRecordProcessorProvider(ContractsToReactorStreamer contractsToReactorStreamer, DynamoDBMapperTableModel<Contract> tableModel) {
        return new RecordProcessorFactory(new ItemConvertingConsumer<>(contractsToReactorStreamer, tableModel));
    }

    @Provides
    @Singleton
    @Named("supplyRecordProcessorProvider")
    RecordProcessorFactory supplyRecordProcessorProvider(SupplyToReactorStreamer supplyToReactorStreamer, DynamoDBMapperTableModel<Supply> tableModel) {
        return new RecordProcessorFactory(new ItemConvertingConsumer<>(supplyToReactorStreamer, tableModel));
    }

    @Provides
    @Singleton
    @Named("typedEntityRecordProcessorProvider")
    RecordProcessorFactory typedEntityRecordProcessorProvider(TypedEntityConvertingConsumer consumer) {
        return new RecordProcessorFactory(consumer);
    }

    private KinesisClientLibConfiguration createKinesisClientLibConfig(String latestStreamArn, String tableName, String workerId) {
        return new KinesisClientLibConfiguration(tableName + KINESIS_APP_NAME_SUFFIX, latestStreamArn,
                new DefaultAWSCredentialsProviderChain(), workerId)
                .withMaxRecords(MAX_RECORDS)
                .withIdleTimeBetweenReadsInMillis(IDLE_TIME_BETWEEN_READS_IN_MILLIS)
                .withInitialPositionInStream(InitialPositionInStream.TRIM_HORIZON);
    }

}
