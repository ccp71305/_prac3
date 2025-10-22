package com.inttra.mercury.registration.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import com.inttra.mercury.registration.config.RegistrationDynamoConfig;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;

/**
 * Guice module for cloud-sdk DynamoDB configuration and repository setup.
 * Summary of dependency flow -->
 * <p>
 *
 * +-----------------------------+
 * | RegistrationConfig          |
 * | Environment                 |
 * +-----------------------------+
 *             ↓
 * +-----------------------------+       +-----------------------------+
 * | provideDynamoDbClientConfig |       | DynamoRepositoryConfig      |
 * | → DynamoDbClientConfig      |       | (direct binding)            |
 * +-----------------------------+       +-----------------------------+
 *             ↓                              ↓
 *             +-------------------------------+
 *             | provideEnhancedRepository     |
 *             | → EnhancedDynamoRepository    |
 *             +-------------------------------+
 *                         ↓
 *             +-------------------------------+
 *             | provideDatabaseRepository     |
 *             | → DatabaseRepository          |
 *             +-------------------------------+
 *                         ↓
 *             +-------------------------------+
 *             | provideRegistrationDao        |
 *             | → RegistrationDao             |
 *             +-------------------------------+
 *
 * Each arrow represents a dependency injected into the next layer.
 * DynamoRepositoryConfig uses direct binding as it has no dependencies and static values.
 * DynamoDbClientConfig uses @Provides as it has dependencies and runtime configuration.
 * This setup ensures modularity, testability, and environment-aware configuration.
 */
@Slf4j
public class RegistrationDynamoModule extends AbstractModule {

    private final RegistrationConfig config;
    private final Environment environment;

    public RegistrationDynamoModule(RegistrationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        // Bind configuration
        bind(RegistrationConfig.class).toInstance(config);
        
        // Direct binding for DynamoRepositoryConfig (no dependencies, static values)
        bind(DynamoRepositoryConfig.class).toInstance(
            DynamoRepositoryConfig.builder()
                .domainType(RegistrationDetail.class)
                .isFindAllUnpaginatedScanEnabled(true) // align with 1.x behavior
                .build()
        );
    }

    /**
     * Provides the configuration for the DynamoDB client used in handling database operations.
     * The configuration includes settings such as the AWS region, credential provider, table prefix,
     * read and write capacity units, and read consistency mode.
     * 
     * <p>Configuration precedence:
     * <ul>
     *   <li><b>Region</b>: Uses config value if present, otherwise defaults to US_EAST_1</li>
     *   <li><b>Endpoint</b>: Uses config value if present, otherwise uses AWS default</li>
     * </ul>
     *
     * @param registrationConfig the configuration object containing settings specific to the registration
     *                           application, including DynamoDB-related configurations such as the environment,
     *                           read capacity units, write capacity units, and optional region/endpoint overrides.
     * @return a configured {@link DynamoDbClientConfig} instance with the specified settings including region,
     *         credential provider, and table-specific configurations.
     */
    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(RegistrationConfig registrationConfig) {
        final RegistrationDynamoConfig dynamoConfig = registrationConfig.getDynamoDbConfig();

        // Determine region: use config value, else AWS default provider chain, else us-east-1
        String regionValue = null;
        if (dynamoConfig.getRegion() != null && !dynamoConfig.getRegion().trim().isEmpty()) {
            regionValue = dynamoConfig.getRegion();
        } else {
            try {
                DefaultAwsRegionProviderChain regionProvider = new DefaultAwsRegionProviderChain();
                Region resolved = regionProvider.getRegion();
                if (resolved != null) {
                    regionValue = resolved.id();
                } else {
                    regionValue = Region.US_EAST_1.id();
                }
            } catch (Exception e) {
                log.warn("Could not resolve AWS region from default provider chain, defaulting to us-east-1", e);
                regionValue = Region.US_EAST_1.id();
            }
        }

        log.info("Configuring DynamoDB client with region: {}", regionValue);

        final DynamoDbClientConfig.Builder configBuilder = DynamoDbClientConfig.builder()
            .region(AwsRegionWrapper.of(regionValue))
            .credentialsProvider(AwsCredentialsProviderWrapper.of(DefaultCredentialsProvider.create()))
            .tablePrefix(dynamoConfig.getEnvironment() + "_")
            .readCapacityUnits(dynamoConfig.getReadCapacityUnits())
            .writeCapacityUnits(dynamoConfig.getWriteCapacityUnits())
            .consistentRead(false); // Default to eventual consistency

        // Apply endpoint override if configured (for local DynamoDB testing)
        if (dynamoConfig.getEndpointOverride() != null && !dynamoConfig.getEndpointOverride().trim().isEmpty()) {
            try {
                final java.net.URI endpointUri = java.net.URI.create(dynamoConfig.getEndpointOverride());
                configBuilder.endpointOverride(endpointUri);
                log.info("Using DynamoDB endpoint override: {}", endpointUri);
            } catch (IllegalArgumentException e) {
                log.error("Invalid endpoint override URI: {}. Using default AWS endpoint.", 
                    dynamoConfig.getEndpointOverride(), e);
            }
        }

        return configBuilder.build();
    }

    /**
     * Provides an instance of an EnhancedDynamoRepository for managing DynamoDB operations
     * related to the RegistrationDetail domain entity. Configures the repository with the
     * specified DynamoDbClientConfig and DynamoRepositoryConfig.
     * <p>
     *
     * The table name is dynamically retrieved from the {@link com.inttra.mercury.cloudsdk.database.annotation.Table}
     * annotation on the {@link RegistrationDetail} class.
     * </p>
     *
     * @param clientConfig the configuration for the DynamoDB client, including table prefix, region,
     *                     and other client-specific settings
     * @param repositoryConfig the configuration for the DynamoDB repository, including a domain type
     *                         and other repository-specific settings
     * @return an EnhancedDynamoRepository instance configured for the RegistrationDetail entity and the
     *         corresponding table
     * @throws IllegalStateException if the @Table annotation is not present on RegistrationDetail class
     */
    @Provides
    @Singleton
    public EnhancedDynamoRepository<RegistrationDetail, DefaultPartitionKey<String>> provideEnhancedRepository(
        DynamoDbClientConfig clientConfig,
        DynamoRepositoryConfig repositoryConfig) {
        
        // Dynamically fetch table name from @Table annotation
        final Table tableAnnotation = RegistrationDetail.class.getAnnotation(Table.class);
        
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on RegistrationDetail class");
        }
        
        final String baseTableName = tableAnnotation.name();
        final String tableName = clientConfig.getTablePrefix() + baseTableName;
        
        log.info("Creating enhanced repository for table: {} (base: {}, prefix: {})", 
            tableName, baseTableName, clientConfig.getTablePrefix());
        
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            RegistrationDetail.class,
            repositoryConfig
        );
    }

    /**
     * Provides an instance of a {@link DatabaseRepository} for managing operations
     * related to the `RegistrationDetail` domain entity. This method wraps the
     * provided {@link EnhancedDynamoRepository} to ensure any specific configurations
     * or additional enhancements required by the application are properly managed.
     *
     * @param enhancedRepository an instance of {@link EnhancedDynamoRepository} configured to handle
     *                           operations for the `RegistrationDetail` domain entity and its ID type.
     * @return a {@link DatabaseRepository} instance configured to use the provided {@link EnhancedDynamoRepository}.
     */
    @Provides
    @Singleton
    public DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> provideDatabaseRepository(
        EnhancedDynamoRepository<RegistrationDetail, DefaultPartitionKey<String>> enhancedRepository) {
        return enhancedRepository;
    }

    /**
     * Provides an instance of {@link RegistrationDao} for managing operations
     * related to the `RegistrationDetail` domain entity. This method uses
     * the provided {@link DatabaseRepository} to create a DAO specific to
     * RegistrationDetail operations.
     *
     * @param repository an instance of {@link DatabaseRepository} configured to handle
     *                   operations for the `RegistrationDetail` domain entity and its ID type.
     * @return an instance of {@link RegistrationDao} configured with the provided {@link DatabaseRepository}.
     */
    @Provides
    @Singleton
    public RegistrationDao provideRegistrationDao(
        DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> repository) {
        log.info("Creating RegistrationDao ..");
        return new RegistrationDao(repository);
    }

    
}