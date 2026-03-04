package com.inttra.mercury.webbl.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.webbl.dao.BLDao;
import com.inttra.mercury.webbl.model.BLVersion;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk DynamoDB configuration and repository setup for WebBL service.
 * Provides repository for BLVersion.
 */
@Slf4j
public class WebBLDynamoModule extends AbstractModule {
    private final WebBLConfig config;
    private final Environment environment;

    public WebBLDynamoModule(WebBLConfig config, Environment environment) {
        if (config == null) {
            throw new IllegalArgumentException("config must not be null");
        }
        if (environment == null) {
            throw new IllegalArgumentException("environment must not be null");
        }
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        log.info("Configuring WebBL DynamoDB module ...");
        bind(WebBLConfig.class).toInstance(config);
        bind(Environment.class).toInstance(environment);
    }

    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(WebBLConfig config) {
        final BaseDynamoDbConfig dynamoConfig = config.getDynamoDbConfig();
        return dynamoConfig.toClientConfigBuilder()
                .consistentRead(false)
                .build();
    }

    @Provides
    @Singleton
    public BLDao provideBLDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<BLVersion, DefaultCompositeKey<String, String>> repository =
                createCompositeKeyRepository(clientConfig, BLVersion.class, false);
        return new BLDao(repository);
    }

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
}
