package com.inttra.mercury.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.NetworkServicesConfig;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.connections.persistence.ConnectionsAuditTrailDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.persistence.BlacklistEmailDao;
import com.inttra.mercury.messageRegister.dao.MessageRegisterDao;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

/**
 * Guice module for cloud-sdk DynamoDB configuration and repository setup for Network service.
 * Provides repositories for: BlacklistEmail, OptionalValidation, MessageRegister, ConnectionsAuditTrail, Subscription
 * <p>
 * This module follows the same pattern as AuthDynamoModule and RegistrationDynamoModule,
 * migrated from AWS SDK 1.x to AWS SDK 2.x.
 * </p>
 *
 */
@Slf4j
public class NetworkDynamoModule extends AbstractModule {
    private final NetworkServicesConfig config;
    private final Environment environment;

    public NetworkDynamoModule(NetworkServicesConfig config, Environment environment) {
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
     * Configures the Network Dynamo DB module by binding required configurations and environment setup.
     */
    @Override
    protected void configure() {
        log.info("Configuring Network DynamoDB module ...");
        bind(NetworkServicesConfig.class).toInstance(config);
        bind(Environment.class).toInstance(environment);
    }

    /**
     * Provides a configured instance of {@link DynamoDbClientConfig} for use in DynamoDB operations.
     *
     * @param config the network service configuration that contains the parameters needed
     *               to build the DynamoDB client configuration
     * @return a {@link DynamoDbClientConfig} instance configured using the settings from the
     *         provided {@code NetworkServicesConfig}
     */
    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(NetworkServicesConfig config) {
        final BaseDynamoDbConfig dynamoConfig = config.getDynamoDbConfig();
        if (dynamoConfig == null) {
            throw new IllegalStateException("dynamoDbConfig is not configured in NetworkServicesConfig");
        }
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
     * Creates a DynamoDB repository for a domain type with a composite key (partition + sort key).
     *
     * @param clientConfig the DynamoDB client configuration
     * @param domainType the domain class type
     * @param enableUnpaginatedScan whether to enable unpaginated findAll scan operations
     * @param <T> the domain type
     * @return the configured repository with DefaultCompositeKey
     */
    private <T> DatabaseRepository<T, DefaultCompositeKey<String, String>> createCompositeKeyRepository(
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
     * Provides DynamoDbClient for advanced DynamoDB operations (e.g., PartiQL queries).
     *
     * @param clientConfig the DynamoDB client configuration
     * @return DynamoDbClient instance
     */
    @Provides
    @Singleton
    public DynamoDbClient provideDynamoDbClient(final DynamoDbClientConfig clientConfig) {
        return DynamoRepositoryFactory.createDynamoDbClient(clientConfig);
    }

    /**
     * Provides BlacklistEmailDao for email blacklist operations.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return BlacklistEmailDao instance
     */
    @Provides
    @Singleton
    public BlacklistEmailDao provideBlacklistEmailDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<BlacklistEmail, DefaultPartitionKey<String>> repository =
            createPartitionKeyRepository(clientConfig, BlacklistEmail.class, false);
        return new BlacklistEmailDao(repository);
    }

    /**
     * Provides OptionalValidationsDao for optional validation operations.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return OptionalValidationsDao instance
     */
    @Provides
    @Singleton
    public OptionalValidationsDao provideOptionalValidationsDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<OptionalValidation, DefaultPartitionKey<String>> repository =
            createPartitionKeyRepository(clientConfig, OptionalValidation.class, false);
        return new OptionalValidationsDao(repository);
    }

    /**
     * Provides MessageRegisterDao for message register operations.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return MessageRegisterDao instance
     */
    @Provides
    @Singleton
    public MessageRegisterDao provideMessageRegisterDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<MessageRegister, DefaultPartitionKey<String>> repository =
            createPartitionKeyRepository(clientConfig, MessageRegister.class, true);
        return new MessageRegisterDao(repository);
    }

    /**
     * Provides ConnectionsAuditTrailDao for connections audit trail operations.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return ConnectionsAuditTrailDao instance
     */
    @Provides
    @Singleton
    public ConnectionsAuditTrailDao provideConnectionsAuditTrailDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<ConnectionsAuditTrail, DefaultCompositeKey<String, String>> repository =
            createCompositeKeyRepository(clientConfig, ConnectionsAuditTrail.class, false);
        return new ConnectionsAuditTrailDao(repository);
    }

    /**
     * Provides SubscriptionsDao for subscription operations with encryption/decryption support.
     *
     * @param clientConfig the DynamoDB client configuration
     * @param config the network service configuration
     * @param parameterStoreLookup parameter store lookup for encryption keys
     * @return SubscriptionsDao instance
     */
    @Provides
    @Singleton
    public SubscriptionsDao provideSubscriptionsDao(final DynamoDbClientConfig clientConfig,
                                                     final NetworkServicesConfig config,
                                                     final ParameterStoreLookup parameterStoreLookup) {
        final DatabaseRepository<Subscription, DefaultPartitionKey<String>> repository =
            createPartitionKeyRepository(clientConfig, Subscription.class, false);
        return new SubscriptionsDao(repository, config.getSubscriptionConfig(), parameterStoreLookup);
    }
}
