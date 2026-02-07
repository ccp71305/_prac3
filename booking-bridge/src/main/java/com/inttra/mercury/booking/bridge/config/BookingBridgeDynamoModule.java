package com.inttra.mercury.booking.bridge.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk DynamoDB configuration and repository setup for BookingBridge service.
 * Provides repository for XlogDetail.
 */
@Slf4j
public class BookingBridgeDynamoModule extends AbstractModule {
    private final BookingBridgeConfig config;
    private final Environment environment;

    public BookingBridgeDynamoModule(BookingBridgeConfig config, Environment environment) {
        if (config == null) {
            throw new IllegalArgumentException("config must not be null");
        }
        if (environment == null) {
            throw new IllegalArgumentException("environment must not be null");
        }
        this.config = config;
        this.environment = environment;
    }

    /**
     * Configures the BookingBridge Dynamo DB module by binding required configurations and environment setup.
     */
    @Override
    protected void configure() {
        log.info("Configuring BookingBridge Dynamo DB module ...");
        bind(BookingBridgeConfig.class).toInstance(config);
        bind(Environment.class).toInstance(environment);
    }

    /**
     * Provides a configured instance of {@link DynamoDbClientConfig} for use in DynamoDB operations.
     *
     * @param config the booking bridge service configuration that contains the parameters needed
     *               to build the DynamoDB client configuration
     * @return a {@link DynamoDbClientConfig} instance configured using the settings from the
     *         provided {@code BookingBridgeConfig}
     */
    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(BookingBridgeConfig config) {
        final BaseDynamoDbConfig dynamoConfig = config.getDynamoDbConfig();
        return dynamoConfig.toClientConfigBuilder()
                .consistentRead(false)
                .build();
    }

    /**
     * Creates a DynamoDB repository for a domain type with a partition key.
     *
     * @param clientConfig the DynamoDB client configuration
     * @param domainType the domain class type
     * @param enableUnpaginatedScan whether to enable unpaginated findAll scan operations
     * @param <T> the domain type
     * @return the configured repository with DefaultPartitionKey
     */
    private <T> DatabaseRepository<T, DefaultPartitionKey<String>> createPartitionKeyRepository(
            final DynamoDbClientConfig clientConfig,
            final Class<T> domainType,
            final boolean enableUnpaginatedScan) {
        
        final Table tableAnnotation = domainType.getAnnotation(Table.class);
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on " + domainType.getSimpleName() + " class");
        }
        
        final String tableName = clientConfig.getTablePrefix() + tableAnnotation.name();
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(domainType)
            .isFindAllUnpaginatedScanEnabled(enableUnpaginatedScan)
            .build();
        
        log.info("Creating {} repository for table: {}", domainType.getSimpleName(), tableName);
        
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            domainType,
            repositoryConfig
        );
    }

    /**
     * Provides the XlogDetailDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured XlogDetailDao
     */
    @Provides
    @Singleton
    public XlogDetailDao provideXlogDetailDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<XlogDetail, DefaultPartitionKey<String>> repository = 
            createPartitionKeyRepository(clientConfig, XlogDetail.class, false);
        return new XlogDetailDao(repository);
    }
}
