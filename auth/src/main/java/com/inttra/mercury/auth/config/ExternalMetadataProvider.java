package com.inttra.mercury.auth.config;

import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Provider for external SAML metadata operations using cloud-sdk.
 * Reuses the DynamoDbClientConfig from AuthDynamoModule to avoid duplicate initialization.
 */
@Slf4j
public class ExternalMetadataProvider {

    private final SamlMetadataDao metadataDao;

    /**
     * Creates ExternalMetadataProvider using the provided DynamoDbClientConfig.
     * This reuses the shared client configuration from AuthDynamoModule.
     *
     * @param clientConfig the DynamoDB client configuration
     */
    public ExternalMetadataProvider(DynamoDbClientConfig clientConfig) {
        if (clientConfig == null) {
            throw new IllegalArgumentException("clientConfig must not be null");
        }
        
        // Create repository using the shared client config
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
        
        final DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> repository = 
            DynamoRepositoryFactory.createEnhancedRepository(
                clientConfig,
                tableName,
                SAMLMetadata.class,
                repositoryConfig
            );
        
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
}
