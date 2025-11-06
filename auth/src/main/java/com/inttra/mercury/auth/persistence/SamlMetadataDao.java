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
        
        // Merge with existing data (only update non-null / non-empty fields from input)
        final SAMLMetadata existing = existingMetadata.get();

        // Update simple fields only when provided (and non-empty for strings)
        if (metadata.getEntityDescriptor() != null && !metadata.getEntityDescriptor().trim().isEmpty()) {
            existing.setEntityDescriptor(metadata.getEntityDescriptor());
            log.debug("Updated entityDescriptor for entityId={}", metadata.getEntityId());
        }

        if (metadata.getEntityDescriptorType() != null) {
            existing.setEntityDescriptorType(metadata.getEntityDescriptorType());
            log.debug("Updated entityDescriptorType for entityId={}", metadata.getEntityId());
        }

        if (metadata.getIdpProviderName() != null && !metadata.getIdpProviderName().trim().isEmpty()) {
            existing.setIdpProviderName(metadata.getIdpProviderName());
            log.debug("Updated idpProviderName for entityId={}", metadata.getEntityId());
        }

        // Defensive copy for collections to avoid accidental external mutation
        if (metadata.getReferrerHostList() != null) {
            existing.setReferrerHostList(metadata.getReferrerHostList());
            log.debug("Updated referrerHostList (size={}) for entityId={}",
                metadata.getReferrerHostList().size(), metadata.getEntityId());
        }

        if (metadata.getAudit() != null) {
            existing.setAudit(metadata.getAudit());
            log.debug("Updated audit for entityId={}", metadata.getEntityId());
        }

        // activeFlag is a nullable Boolean on the model; only update when the caller explicitly provided it
        if (metadata.getActiveFlag() != null) {
            final boolean newActive = metadata.isActive();
            if (existing.isActive() != newActive) {
                existing.setActiveFlag(Boolean.valueOf(newActive));
                log.debug("Updated activeFlag to {} for entityId={}", newActive, metadata.getEntityId());
            }
        }

        // Persist merged entity
        SAMLMetadata saved = repository.save(existing);
        log.info("SAMLMetadata updated for entityId={}", metadata.getEntityId());
        return saved;
    }

    public List<SAMLMetadata> findAll() {
        return repository.findAll();
    }
}
