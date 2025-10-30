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
     * This performs a partial update by merging the provided metadata with existing data.
     *
     * @param metadata the metadata to update (only non-null fields are updated)
     * @return the updated SAMLMetadata
     */
    public SAMLMetadata update(SAMLMetadata metadata) {
        if (metadata == null) {
            throw new IllegalArgumentException("metadata must not be null");
        }
        if (metadata.getEntityId() == null || metadata.getEntityId().trim().isEmpty()) {
            throw new IllegalArgumentException("entityId must not be null or empty");
        }
        
        // Fetch existing metadata
        final Optional<SAMLMetadata> existingMetadata = findOne(metadata.getEntityId());
        if (!existingMetadata.isPresent()) {
            throw new IllegalArgumentException("Metadata not found for entityId: " + metadata.getEntityId());
        }
        
        // Merge with existing data (only update non-null fields from input)
        final SAMLMetadata existing = existingMetadata.get();
        
        if (metadata.getEntityDescriptor() != null) {
            existing.setEntityDescriptor(metadata.getEntityDescriptor());
        }
        if (metadata.getEntityDescriptorType() != null) {
            existing.setEntityDescriptorType(metadata.getEntityDescriptorType());
        }
        if (metadata.getIdpProviderName() != null) {
            existing.setIdpProviderName(metadata.getIdpProviderName());
        }
        if (metadata.getReferrerHostList() != null) {
            existing.setReferrerHostList(metadata.getReferrerHostList());
        }
        if (metadata.getAudit() != null) {
            existing.setAudit(metadata.getAudit());
        }
        // Update activeFlag regardless (boolean can't be null)
        existing.setActiveFlag(metadata.isActive());
        
        return repository.save(existing);
    }

    public List<SAMLMetadata> findAll() {
        return repository.findAll();
    }
}
