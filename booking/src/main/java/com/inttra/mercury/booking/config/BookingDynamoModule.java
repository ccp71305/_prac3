package com.inttra.mercury.booking.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesToInttraRefDao;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.persistence.TemplateDao;
import com.inttra.mercury.booking.template.persistence.TemplateSummaryDao;
import com.inttra.mercury.booking.util.SequenceId;
import com.inttra.mercury.booking.util.SequenceIdDao;
import com.inttra.mercury.booking.util.UniqueId;
import com.inttra.mercury.booking.util.UniqueIdDao;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk DynamoDB configuration and repository setup for Booking service.
 * Provides repositories for all DynamoDB entities using AWS SDK 2.x Enhanced Client.
 * <p>
 * This module follows the same pattern as NetworkDynamoModule and BookingBridgeDynamoModule,
 * migrated from AWS SDK 1.x to AWS SDK 2.x.
 * </p>
 */
@Slf4j
public class BookingDynamoModule extends AbstractModule {
    
    private final BookingConfig config;
    private final Environment environment;

    public BookingDynamoModule(BookingConfig config, Environment environment) {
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
     * Configures the Booking Dynamo DB module by binding required configurations and environment setup.
     */
    @Override
    protected void configure() {
        log.info("Configuring Booking DynamoDB module ...");
        bind(BookingConfig.class).toInstance(config);
        bind(Environment.class).toInstance(environment);
    }

    /**
     * Provides a configured instance of {@link DynamoDbClientConfig} for use in DynamoDB operations.
     *
     * @param config the booking service configuration that contains the parameters needed
     *               to build the DynamoDB client configuration
     * @return a {@link DynamoDbClientConfig} instance configured using the settings from the
     *         provided {@code BookingConfig}
     */
    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(BookingConfig config) {
        final BaseDynamoDbConfig dynamoConfig = config.getDynamoDbConfig();
        if (dynamoConfig == null) {
            throw new IllegalStateException("dynamoDbConfig is not configured in BookingConfig");
        }
        return dynamoConfig.toClientConfigBuilder()
                .consistentRead(false)
                .build();
    }

    // ========================================
    // Composite Key Repository Factory Methods
    // ========================================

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

        log.info("Creating {} composite-key repository for table: {}", domainType.getSimpleName(), tableName);

        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            domainType,
            repositoryConfig
        );
    }

    // ========================================
    // Partition Key Repository Factory Methods
    // ========================================

    /**
     * Creates a DynamoDB repository for a domain type with only a partition key (no sort key).
     *
     * @param clientConfig the DynamoDB client configuration
     * @param domainType the domain class type
     * @param enableUnpaginatedScan whether to enable unpaginated findAll scan operations
     * @param <T> the domain type
     * @param <K> the partition key type
     * @return the configured repository with DefaultPartitionKey
     */
    private <T, K> DatabaseRepository<T, DefaultPartitionKey<K>> createPartitionKeyRepository(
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

        log.info("Creating {} partition-key repository for table: {}", domainType.getSimpleName(), tableName);

        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            domainType,
            repositoryConfig
        );
    }

    // ========================================
    // BookingDetail (Composite Key)
    // ========================================

    /**
     * Provides the BookingDetailDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured BookingDetailDao
     */
    @Provides
    @Singleton
    public BookingDetailDao provideBookingDetailDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<BookingDetail, DefaultCompositeKey<String, String>> repository = 
            createCompositeKeyRepository(clientConfig, BookingDetail.class, false);
        return new BookingDetailDao(repository);
    }

    // ========================================
    // UniqueId (Partition Key - Long)
    // ========================================

    /**
     * Provides the UniqueIdDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured UniqueIdDao
     */
    @Provides
    @Singleton
    public UniqueIdDao provideUniqueIdDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<UniqueId, DefaultPartitionKey<Long>> repository = 
            createPartitionKeyRepository(clientConfig, UniqueId.class, true);
        return new UniqueIdDao(repository);
    }

    // ========================================
    // SequenceId (Partition Key - String)
    // ========================================

    /**
     * Provides the SequenceIdDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured SequenceIdDao
     */
    @Provides
    @Singleton
    public SequenceIdDao provideSequenceIdDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<SequenceId, DefaultPartitionKey<String>> repository = 
            createPartitionKeyRepository(clientConfig, SequenceId.class, true);
        return new SequenceIdDao(repository);
    }

    // ========================================
    // RapidReservation (Composite Key)
    // ========================================

    /**
     * Provides the RapidReservationDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured RapidReservationDao
     */
    @Provides
    @Singleton
    public RapidReservationDao provideRapidReservationDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<RapidReservation, DefaultCompositeKey<String, String>> repository = 
            createCompositeKeyRepository(clientConfig, RapidReservation.class, false);
        return new RapidReservationDao(repository);
    }

    // ========================================
    // Template (Composite Key)
    // ========================================

    /**
     * Provides the TemplateDao with cloud-sdk DynamoDB repository integration.
     * Migrated from AWS SDK 1.x DynamoDBMapper to SDK 2.x Enhanced Client.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured TemplateDao
     */
    @Provides
    @Singleton
    public TemplateDao provideTemplateDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<Template, DefaultCompositeKey<String, String>> repository = 
            createCompositeKeyRepository(clientConfig, Template.class, false);
        return new TemplateDao(repository);
    }

    // ========================================
    // TemplateSummary (Composite Key)
    // ========================================

    /**
     * Provides the TemplateSummaryDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured TemplateSummaryDao
     */
    @Provides
    @Singleton
    public TemplateSummaryDao provideTemplateSummaryDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<TemplateSummary, DefaultCompositeKey<String, String>> repository = 
            createCompositeKeyRepository(clientConfig, TemplateSummary.class, false);
        return new TemplateSummaryDao(repository);
    }

    // ========================================
    // SpotRatesDetail (Partition Key with GSI)
    // ========================================

    /**
     * Provides the SpotRatesDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured SpotRatesDao
     */
    @Provides
    @Singleton
    public SpotRatesDao provideSpotRatesDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<SpotRatesDetail, DefaultPartitionKey<String>> repository = 
            createPartitionKeyRepository(clientConfig, SpotRatesDetail.class, false);
        return new SpotRatesDao(repository);
    }

    // ========================================
    // SpotRatesToInttraRefDetail (Partition Key with GSIs)
    // ========================================

    /**
     * Provides the SpotRatesToInttraRefDao with cloud-sdk DynamoDB repository integration.
     *
     * @param clientConfig the DynamoDB client configuration
     * @return the configured SpotRatesToInttraRefDao
     */
    @Provides
    @Singleton
    public SpotRatesToInttraRefDao provideSpotRatesToInttraRefDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<SpotRatesToInttraRefDetail, DefaultPartitionKey<String>> repository = 
            createPartitionKeyRepository(clientConfig, SpotRatesToInttraRefDetail.class, false);
        return new SpotRatesToInttraRefDao(repository);
    }
}
