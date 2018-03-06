package com.inttra.mercury.cfast.dashboards.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.cfast.dashboards.core.ItemConvertingConsumer;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.core.StreamingStarter;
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
                          AllocationEventHandler allocationEventHandler) {
        return new Reactor(new ArrayBlockingQueue<>(config.getReactorQueueSize()),
                contractEventHandler, supplyEventHandler, allocationEventHandler);
    }

    @Provides
    @Singleton
    @Named("contractTableReader")
    TableReader contractTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                                    ContractsToReactorStreamer contractsToReactorStreamer,
                                    DynamoDBMapperTableModel<Contract> tableModel) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Contract.class, mapperConfig);
        return new TableReader(dynamoDbClient, tableName, new ItemConvertingConsumer<>(contractsToReactorStreamer, tableModel));
    }

    @Provides
    @Singleton
    @Named("supplyTableReader")
    TableReader supplyTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                                  SupplyToReactorStreamer supplyToReactorStreamer,
                                  DynamoDBMapperTableModel<Supply> tableModel) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Supply.class, mapperConfig);
        return new TableReader(dynamoDbClient, tableName, new ItemConvertingConsumer<>(supplyToReactorStreamer, tableModel));
    }

    @Provides
    @Singleton
    @Named("typedEntityTableReader")
    TableReader typedEntityTableReader(DynamoDBMapperConfig mapperConfig, AmazonDynamoDB dynamoDbClient,
                                       TypedEntityConvertingConsumer typedEntityConvertingConsumer) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(Forecast.class, mapperConfig);
        return new TableReader(dynamoDbClient, tableName, typedEntityConvertingConsumer);
    }
}
