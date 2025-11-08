package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.sso.saml.model.SAMLMetadata.IDENTITY_PROVIDER_NAME_INDEX;

/**
 * DAO for SAML Metadata operations using cloud-sdk DatabaseRepository.
 *
 */
@Slf4j
public class SamlMetadataDao {

    private final DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> repository;

    @Inject
    public SamlMetadataDao(DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> repository) {
        this.repository = repository;
    }

    public Optional<SAMLMetadata> findOne(String entityId) {
        return repository.findById(new DefaultPartitionKey<>(entityId));
    }

    public Optional<SAMLMetadata> findByIDPProviderName(String idpProviderName) {
        final QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(IDENTITY_PROVIDER_NAME_INDEX)
            .partitionKeyValue(CloudAttributeValue.ofString(idpProviderName))
            .build();
        
        final List<SAMLMetadata> samlMetadataList = repository.query(querySpec);
        return (samlMetadataList != null && !samlMetadataList.isEmpty()) ?
                samlMetadataList.stream().findFirst() : Optional.empty();
    }

    public SAMLMetadata save(SAMLMetadata metadata) {
        return repository.save(metadata);
    }
    
    /**
     * Updates an existing SAML metadata entry.
     * This performs a partial update where only non-null scalar fields are updated.
     * The underlying repository handles null field skipping automatically.
     *
     * @param metadata the metadata to update (only non-null fields are updated)
     * @return the updated SAMLMetadata
     * @throws IllegalArgumentException if metadata is null, entityId is null/empty, or metadata not found
     */
    public SAMLMetadata update(SAMLMetadata metadata) {
        if (metadata == null) {
            throw new IllegalArgumentException("metadata must not be null");
        }
        if (metadata.getEntityId() == null || metadata.getEntityId().trim().isEmpty()) {
            throw new IllegalArgumentException("entityId must not be null or empty");
        }
        
        // Verify entity exists before attempting update
        if (!repository.exists(new DefaultPartitionKey<>(metadata.getEntityId()))) {
            throw new IllegalArgumentException("Metadata not found for entityId: " + metadata.getEntityId());
        }
        
        // Delegate to repository's update method which handles partial updates
        final SAMLMetadata updated = repository.update(metadata);
        log.info("SAMLMetadata updated for entityId={}", metadata.getEntityId());
        return updated;
    }

    public List<SAMLMetadata> findAll() {
        return repository.findAll();
    }
}
