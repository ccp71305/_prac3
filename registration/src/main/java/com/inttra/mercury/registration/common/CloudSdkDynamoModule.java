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
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;

/**
 * Guice module for cloud-sdk DynamoDB configuration and repository setup.
 */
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

    @Provides
    @Singleton
    public DynamoRepositoryConfig provideDynamoRepositoryConfig() {
        return DynamoRepositoryConfig.builder().domainType(RegistrationDetail.class)
            .build();
    }

    @Provides
    @Singleton
    public EnhancedDynamoRepository<RegistrationDetail, RegistrationEntityId> provideEnhancedRepository(
        DynamoDbClientConfig clientConfig,
        DynamoRepositoryConfig repositoryConfig) {
        
        final String tableName = clientConfig.getTablePrefix() + "RegistrationDetail";
        
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            RegistrationDetail.class,
            repositoryConfig
        );
    }

    @Provides
    @Singleton
    public DatabaseRepository<RegistrationDetail, RegistrationEntityId> provideDatabaseRepository(
        EnhancedDynamoRepository<RegistrationDetail, RegistrationEntityId> enhancedRepository) {
        return enhancedRepository;
    }

    @Provides
    @Singleton
    public RegistrationDao provideRegistrationDao(
        DatabaseRepository<RegistrationDetail, RegistrationEntityId> repository) {
        return new RegistrationDao(repository);
    }

    
}