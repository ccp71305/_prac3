package com.inttra.mercury.auth.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.persistence.SSOMessageDetailDao;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk DynamoDB configuration and repository setup for Auth service.
 * Provides repositories for: TokenWrapper, SAMLMetadata, OAuthMetadata, SSOMessageDetail
 * and SamlMessageDetail
 *
 */
@Slf4j
public class AuthDynamoModule extends AbstractModule {
    private final AuthServiceConfig config;
    private final Environment environment;
    
    public AuthDynamoModule(AuthServiceConfig config, Environment environment) {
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
     * Configures the Auth Dynamo DB module by binding required configurations and environment setup.
     *
     * This method binds the {@link AuthServiceConfig} instance to the injection context,
     * making it available wherever it is required as a dependency. It also binds the
     * {@link Environment} instance, which provides runtime environment information.
     *
     * During configuration, a log message is recorded to indicate the initialization of
     * the Auth Dynamo DB module.
     */
    @Override
    protected void configure() {
        log.info("Configuring Auth Dynamo DB module ...");
        bind(AuthServiceConfig.class).toInstance(config);
        bind(Environment.class).toInstance(environment);
    }
    
    /**
     * Provides a configured instance of {@link DynamoDbClientConfig} for use in DynamoDB operations.
     *
     * @param config the authentication service configuration that contains the parameters needed
     *               to build the DynamoDB client configuration
     * @return a {@link DynamoDbClientConfig} instance configured using the settings from the
     *         provided {@code AuthServiceConfig}
     */
    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(AuthServiceConfig config) {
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
     * Creates a DynamoDB repository for a domain type with a composite key.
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
    
    @Provides
    @Singleton
    public TokenDao provideTokenDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> repository = 
            createPartitionKeyRepository(clientConfig, TokenWrapper.class, true);
        return new TokenDao(repository);
    }
    
    @Provides
    @Singleton
    public SamlMetadataDao provideSamlMetadataDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> repository = 
            createPartitionKeyRepository(clientConfig, SAMLMetadata.class, true);
        return new SamlMetadataDao(repository);
    }
    
    @Provides
    @Singleton
    public OAuthMetadataDao provideOAuthMetadataDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<OAuthMetadata, DefaultCompositeKey<String, String>> repository = 
            createCompositeKeyRepository(clientConfig, OAuthMetadata.class, true);
        return new OAuthMetadataDao(repository);
    }
    
    @Provides
    @Singleton
    public SSOMessageDetailDao provideSSOMessageDetailDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<SSOMessageDetail, DefaultCompositeKey<String, String>> repository = 
            createCompositeKeyRepository(clientConfig, SSOMessageDetail.class, false);
        return new SSOMessageDetailDao(repository);
    }
    
    @Provides
    @Singleton
    public SamlMessageDetailDao provideSamlMessageDetailDao(final DynamoDbClientConfig clientConfig) {
        final DatabaseRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> repository = 
            createCompositeKeyRepository(clientConfig, SamlMessageDetail.class, false);
        return new SamlMessageDetailDao(repository);
    }
}
