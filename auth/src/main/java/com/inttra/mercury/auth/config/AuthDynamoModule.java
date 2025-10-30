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
import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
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
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;

import java.net.URI;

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
    
    @Override
    protected void configure() {
        log.info("Configuring Auth Dynamo DB module ...");
        bind(AuthServiceConfig.class).toInstance(config);
        bind(Environment.class).toInstance(environment);
    }
    
    @Provides
    @Singleton
    public DynamoDbClientConfig provideDynamoDbClientConfig(AuthServiceConfig config) {
        final AuthDynamoConfig dynamoConfig = config.getDynamoDbConfig();
        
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
        
        // Apply endpoint override if configured
        if (dynamoConfig.getEndpointOverride() != null && !dynamoConfig.getEndpointOverride().trim().isEmpty()) {
            try {
                final URI endpointUri = URI.create(dynamoConfig.getEndpointOverride());
                configBuilder.endpointOverride(endpointUri);
                log.info("Using DynamoDB endpoint override: {}", endpointUri);
            } catch (IllegalArgumentException e) {
                log.error("Invalid endpoint override URI: {}. Using default AWS endpoint.",
                    dynamoConfig.getEndpointOverride(), e);
            }
        }
        return configBuilder.build();
    }
    
    // TokenWrapper Repository
    @Provides
    @Singleton
    public DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> provideTokenRepository(
        DynamoDbClientConfig clientConfig) {
        
        final Table tableAnnotation = TokenWrapper.class.getAnnotation(Table.class);
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on TokenWrapper class");
        }
        
        final String tableName = clientConfig.getTablePrefix() + tableAnnotation.name();
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(TokenWrapper.class)
            .isFindAllUnpaginatedScanEnabled(true)
            .build();
        log.info("Creating TokenWrapper repository for table: {}", tableName);
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            TokenWrapper.class,
            repositoryConfig
        );
    }
    
    @Provides
    @Singleton
    public TokenDao provideTokenDao(DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> repository) {
        return new TokenDao(repository);
    }
    
    // SAMLMetadata Repository
    @Provides
    @Singleton
    public DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> provideSAMLMetadataRepository(
        DynamoDbClientConfig clientConfig) {
        
        final Table tableAnnotation = SAMLMetadata.class.getAnnotation(Table.class);
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on SAMLMetadata class");
        }
        
        final String tableName = clientConfig.getTablePrefix() + tableAnnotation.name();
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(SAMLMetadata.class)
            .isFindAllUnpaginatedScanEnabled(true)
            .build();
        log.info("Creating SAMLMetadata repository for table: {}", tableName);
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            SAMLMetadata.class,
            repositoryConfig
        );
    }
    
    @Provides
    @Singleton
    public SamlMetadataDao provideSamlMetadataDao(DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> repository) {
        return new SamlMetadataDao(repository);
    }
    
    // OAuthMetadata Repository
    @Provides
    @Singleton
    public DatabaseRepository<OAuthMetadata, DefaultCompositeKey<String, String>> provideOAuthMetadataRepository(
        DynamoDbClientConfig clientConfig) {
        
        final Table tableAnnotation = OAuthMetadata.class.getAnnotation(Table.class);
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on OAuthMetadata class");
        }
        
        final String tableName = clientConfig.getTablePrefix() + tableAnnotation.name();
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(OAuthMetadata.class)
            .isFindAllUnpaginatedScanEnabled(true)
            .build();
        log.info("Creating OAuthMetadata repository for table: {}", tableName);
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            OAuthMetadata.class,
            repositoryConfig
        );
    }
    
    @Provides
    @Singleton
    public OAuthMetadataDao provideOAuthMetadataDao(DatabaseRepository<OAuthMetadata, DefaultCompositeKey<String, String>> repository) {
        return new OAuthMetadataDao(repository);
    }
    
    // SSOMessageDetail Repository
    @Provides
    @Singleton
    public DatabaseRepository<SSOMessageDetail, DefaultCompositeKey<String, String>> provideSSOMessageDetailRepository(
        DynamoDbClientConfig clientConfig) {
        
        final Table tableAnnotation = SSOMessageDetail.class.getAnnotation(Table.class);
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on SSOMessageDetail class");
        }
        
        final String tableName = clientConfig.getTablePrefix() + tableAnnotation.name();
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(SSOMessageDetail.class)
            .isFindAllUnpaginatedScanEnabled(false)
            .build();
        log.info("Creating SSOMessageDetail repository for table: {}", tableName);
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            SSOMessageDetail.class,
            repositoryConfig
        );
    }
    
    @Provides
    @Singleton
    public SSOMessageDetailDao provideSSOMessageDetailDao(DatabaseRepository<SSOMessageDetail, DefaultCompositeKey<String, String>> repository) {
        return new SSOMessageDetailDao(repository);
    }
    
    // SamlMessageDetail Repository
    @Provides
    @Singleton
    public DatabaseRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> provideSamlMessageDetailRepository(
        DynamoDbClientConfig clientConfig) {
        
        final Table tableAnnotation = SamlMessageDetail.class.getAnnotation(Table.class);
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on SamlMessageDetail class");
        }
        
        final String tableName = clientConfig.getTablePrefix() + tableAnnotation.name();
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(SamlMessageDetail.class)
            .isFindAllUnpaginatedScanEnabled(false)
            .build();
        log.info("Creating SamlMessageDetail repository for table: {}", tableName);
        return DynamoRepositoryFactory.createEnhancedRepository(
            clientConfig,
            tableName,
            SamlMessageDetail.class,
            repositoryConfig
        );
    }
    
    @Provides
    @Singleton
    public SamlMessageDetailDao provideSamlMessageDetailDao(DatabaseRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> repository) {
        return new SamlMessageDetailDao(repository);
    }
}
