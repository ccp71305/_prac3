package com.inttra.mercury.auth.config;

import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Provider for external SAML metadata operations using cloud-sdk.
 * Creates its own DynamoDB client and repository configuration independent of Guice as in 1.x version
 *
 */
@Slf4j
public class ExternalMetadataProvider {

    private final SamlMetadataDao metadataDao;

    /**
     * Creates ExternalMetadataProvider with cloud-sdk components.
     *
     * @param dbConfig DynamoDB configuration
     */
    public ExternalMetadataProvider(AuthDynamoConfig dbConfig) {
        if (dbConfig == null) {
            throw new IllegalArgumentException("dbConfig must not be null");
        }
        
        // Build DynamoDbClientConfig
        final DynamoDbClientConfig.Builder configBuilder = DynamoDbClientConfig.builder()
            .region(AwsRegionWrapper.of(determineRegion(dbConfig)))
            .credentialsProvider(AwsCredentialsProviderWrapper.of(DefaultCredentialsProvider.create()))
            .tablePrefix(dbConfig.getEnvironment() + "_")
            .readCapacityUnits(dbConfig.getReadCapacityUnits())
            .writeCapacityUnits(dbConfig.getWriteCapacityUnits())
            .consistentRead(false);
        
        // Apply endpoint override if configured
        if (dbConfig.getEndpointOverride() != null && !dbConfig.getEndpointOverride().trim().isEmpty()) {
            try {
                final URI endpointUri = URI.create(dbConfig.getEndpointOverride());
                configBuilder.endpointOverride(endpointUri);
                log.info("Using DynamoDB endpoint override: {}", endpointUri);
            } catch (IllegalArgumentException e) {
                log.error("Invalid endpoint override URI: {}. Using default AWS endpoint.",
                    dbConfig.getEndpointOverride(), e);
            }
        }
        
        final DynamoDbClientConfig clientConfig = configBuilder.build();
        
        // Create repository
        final Table tableAnnotation = SAMLMetadata.class.getAnnotation(Table.class);
        if (tableAnnotation == null) {
            throw new IllegalStateException("@Table annotation not found on SAMLMetadata class");
        }
        
        final String tableName = clientConfig.getTablePrefix() + tableAnnotation.name();
        
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(SAMLMetadata.class)
            .isFindAllUnpaginatedScanEnabled(true)
            .build();
        
        log.info("Creating SAMLMetadata repository for ExternalMetadataProvider, table: {}", tableName);
        
        final EnhancedDynamoRepository<SAMLMetadata, DefaultPartitionKey<String>> enhancedRepository = 
            DynamoRepositoryFactory.createEnhancedRepository(
                clientConfig,
                tableName,
                SAMLMetadata.class,
                repositoryConfig
            );
        
        final DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> repository = enhancedRepository;
        
        this.metadataDao = new SamlMetadataDao(repository);
    }

    /**
     * Retrieves all active SAML metadata entries.
     *
     * @return list of active SAMLMetadata
     */
    public List<SAMLMetadata> getAllMetadata() {
        final List<SAMLMetadata> result = metadataDao.findAll();
        return result.stream()
            .filter(SAMLMetadata::isActive)
            .collect(Collectors.toList());
    }
    
    private String determineRegion(AuthDynamoConfig dbConfig) {
        if (dbConfig.getRegion() != null && !dbConfig.getRegion().trim().isEmpty()) {
            return dbConfig.getRegion();
        }
        
        // Default to us-east-1 if not specified
        log.warn("No region specified in config, defaulting to us-east-1");
        return Region.US_EAST_1.id();
    }
}
