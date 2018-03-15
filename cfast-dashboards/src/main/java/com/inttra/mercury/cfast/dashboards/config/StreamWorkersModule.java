package com.inttra.mercury.cfast.dashboards.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.codahale.metrics.MetricRegistry;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.cfast.dashboards.core.ItemConvertingConsumer;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.core.StreamingStarter;
import com.inttra.mercury.cfast.dashboards.core.TimedRunnable;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.TypedEntityConvertingConsumer;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractEventHandler;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractsToReactorStreamer;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyEventHandler;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyToReactorStreamer;
import com.inttra.mercury.cfast.dashboards.input.TableReader;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import io.dropwizard.setup.Environment;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;

public class StreamWorkersModule extends AbstractModule {
    private static final String STREAM_PROCESSING_POOL = "event-handler-%d";
    private static final int MAX_JOBS = 10;

    private final Environment environment;

    StreamWorkersModule(Environment environment) {
        this.environment = environment;
    }

    @Override
    protected void configure() {
        ExecutorService streamProcessingExecutor = environment.lifecycle().executorService(STREAM_PROCESSING_POOL)
                .maxThreads(MAX_JOBS)
                .minThreads(MAX_JOBS)
                .workQueue(new LinkedBlockingQueue<>(MAX_JOBS))
                .build();
        bind(ExecutorService.class).annotatedWith(Names.named("streamProcessingExecutor"))
                .toInstance(streamProcessingExecutor);
        bind(StreamingStarter.class).asEagerSingleton();
    }

    @Provides
    @Singleton
    Reactor createReactor(CfastDashboardsConfig config,
                          ContractEventHandler contractEventHandler,
                          SupplyEventHandler supplyEventHandler,
                          AllocationEventHandler allocationEventHandler,
                          MetricRegistry metricRegistry) {
        Reactor reactor = new Reactor(new ArrayBlockingQueue<>(config.getReactorQueueSize()),
                contractEventHandler, supplyEventHandler, allocationEventHandler);
        metricRegistry.gauge(MetricRegistry.name("reactor", "queueSize"), () -> reactor::getQueueSize);
        return reactor;
    }

    @Provides
    @Singleton
    @Named("contractTableReader")
    Runnable contractTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                                 ContractsToReactorStreamer contractsToReactorStreamer,
                                 DynamoDBMapperTableModel<Contract> tableModel,
                                 MetricRegistry metricRegistry) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Contract.class, mapperConfig);
        TableReader tableReader = new TableReader(dynamoDbClient, tableName, new ItemConvertingConsumer<>(contractsToReactorStreamer, tableModel));
        return collectMetrics(metricRegistry, tableReader, "contractTableReader");
    }

    @Provides
    @Singleton
    @Named("supplyTableReader")
    Runnable supplyTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                               SupplyToReactorStreamer supplyToReactorStreamer,
                               DynamoDBMapperTableModel<Supply> tableModel,
                               MetricRegistry metricRegistry) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Supply.class, mapperConfig);
        TableReader tableReader = new TableReader(dynamoDbClient, tableName, new ItemConvertingConsumer<>(supplyToReactorStreamer, tableModel));
        return collectMetrics(metricRegistry, tableReader, "supplyTableReader");
    }

    @Provides
    @Singleton
    @Named("typedEntityTableReader")
    Runnable typedEntityTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                                    TypedEntityConvertingConsumer typedEntityConvertingConsumer,
                                    MetricRegistry metricRegistry) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Forecast.class, mapperConfig);
        TableReader tableReader = new TableReader(dynamoDbClient, tableName, typedEntityConvertingConsumer);
        return collectMetrics(metricRegistry, tableReader, "typedEntityTableReader");
    }

    private Runnable collectMetrics(MetricRegistry metricRegistry, TableReader tableReader, String tableReaderName) {
        metricRegistry.gauge(MetricRegistry.name(tableReaderName, "provisionedRCU"), () -> tableReader::getProvisionedRCU);
        metricRegistry.gauge(MetricRegistry.name(tableReaderName, "currentPageLimit"), () -> tableReader::getCurrentPageLimit);
        metricRegistry.gauge(MetricRegistry.name(tableReaderName, "currentItemCount"), () -> tableReader::getCurrentItemCount);
        return new TimedRunnable(tableReader, metricRegistry.timer(MetricRegistry.name(tableReaderName, "run")));
    }
}
