package com.inttra.mercury.registration.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationEntityId;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;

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
 * | provideDynamoDbClientConfig |       | provideDynamoRepositoryConfig |
 * | → DynamoDbClientConfig      |       | → DynamoRepositoryConfig      |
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
 * This setup ensures modularity, testability, and environment-aware configuration
 */
@Slf4j
public class CloudSdkDynamoModule extends AbstractModule {

    private final RegistrationConfig config;
    private final Environment environment;

    public CloudSdkDynamoModule(RegistrationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        // Bind configuration
        bind(RegistrationConfig.class).toInstance(config);
    }

    /**
     * Provides the configuration for the DynamoDB client used in handling database operations.
     * The configuration includes settings such as the AWS region, credential provider, table prefix,
     * read and write capacity units, and read consistency mode.
     *
     * @param registrationConfig the configuration object containing settings specific to the registration
     *                           application, including DynamoDB-related configurations such as the environment,
     *                           read capacity units, and write capacity units.
     * @return a configured {@link DynamoDbClientConfig} instance with the specified settings including region,
     *         credential provider, and table-specific configurations.
     */
    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(RegistrationConfig registrationConfig) {
        return DynamoDbClientConfig.builder()
            .region(AwsRegionWrapper.of(String.valueOf(Region.US_EAST_1)))
            .credentialsProvider(AwsCredentialsProviderWrapper.of(DefaultCredentialsProvider.create()))
            .tablePrefix(registrationConfig.getDynamoDbConfig().getEnvironment() + "_")
            .readCapacityUnits(registrationConfig.getDynamoDbConfig().getReadCapacityUnits())
            .writeCapacityUnits(registrationConfig.getDynamoDbConfig().getWriteCapacityUnits())
            .consistentRead(false) // Default to eventual consistency
            .build();
    }

    /**
     * Provides a configuration object for the DynamoDB repository that defines settings
     * specific to operations involving the RegistrationDetail domain entity.
     * <p>
     * The configuration sets the domain type of the repository to RegistrationDetail and
     * enables unpaginated scan functionality in alignment with prior version behavior.
     *
     * @return a DynamoRepositoryConfig instance configured for the RegistrationDetail domain entity
     *         with unpaginated scan functionality enabled
     */
    @Provides
    @Singleton
    public DynamoRepositoryConfig provideDynamoRepositoryConfig() {
        return DynamoRepositoryConfig.builder()
            .domainType(RegistrationDetail.class)
            .isFindAllUnpaginatedScanEnabled(true) // align with 1.x behavior
            .build();
    }

    /**
     * Provides an instance of an EnhancedDynamoRepository for managing DynamoDB operations
     * related to the RegistrationDetail domain entity. Configures the repository with the
     * specified DynamoDbClientConfig and DynamoRepositoryConfig.
     *
     * @param clientConfig the configuration for the DynamoDB client, including table prefix, region,
     *                     and other client-specific settings
     * @param repositoryConfig the configuration for the DynamoDB repository, including a domain type
     *                         and other repository-specific settings
     * @return an EnhancedDynamoRepository instance configured for the RegistrationDetail entity and the
     *         corresponding table
     */
    @Provides
    @Singleton
    public EnhancedDynamoRepository<RegistrationDetail, RegistrationEntityId> provideEnhancedRepository(
        DynamoDbClientConfig clientConfig,
        DynamoRepositoryConfig repositoryConfig) {
        
        final String tableName = clientConfig.getTablePrefix() + "RegistrationDetail";
        
        log.info("Creating enhanced repository for table: {}", tableName);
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
    public DatabaseRepository<RegistrationDetail, RegistrationEntityId> provideDatabaseRepository(
        EnhancedDynamoRepository<RegistrationDetail, RegistrationEntityId> enhancedRepository) {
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
        DatabaseRepository<RegistrationDetail, RegistrationEntityId> repository) {
        log.info("Creating RegistrationDao ..");
        return new RegistrationDao(repository);
    }

    
}