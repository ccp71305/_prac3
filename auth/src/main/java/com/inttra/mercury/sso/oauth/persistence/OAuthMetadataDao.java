package com.inttra.mercury.sso.oauth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.sso.oauth.model.OAuthMetadata.AUTHENTICATION_PROVIDER_NAME_INDEX;

/**
 * DAO for OAuth Metadata operations using cloud-sdk DatabaseRepository.
 */
@Slf4j
public class OAuthMetadataDao {

    private final DatabaseRepository<OAuthMetadata, DefaultCompositeKey<String, String>> repository;

    @Inject
    public OAuthMetadataDao(DatabaseRepository<OAuthMetadata, DefaultCompositeKey<String, String>> repository) {
        this.repository = repository;
    }

    public Optional<OAuthMetadata> findByAuthenticationProviderName(String authenticationProviderName) {
        final QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(AUTHENTICATION_PROVIDER_NAME_INDEX)
            .partitionKeyValue(CloudAttributeValue.ofString(authenticationProviderName))
            .build();
        
        final List<OAuthMetadata> oAuthMetadataList = repository.query(querySpec);
        return (oAuthMetadataList != null && !oAuthMetadataList.isEmpty()) ?
                oAuthMetadataList.stream().findFirst() : Optional.empty();
    }

    public OAuthMetadata save(OAuthMetadata metadata) {
        return repository.save(metadata);
    }

    public Optional<OAuthMetadata> findById(String id, String metadataType) {
        return repository.findById(new DefaultCompositeKey<>(id, metadataType));
    }

    public List<OAuthMetadata> findAll() {
        return repository.findAll();
    }

    public void delete(OAuthMetadata metadata) {
        repository.delete(metadata);
    }

    /**
     * Updates an OAuthMetadata entity with partial field values.
     * Only non-null fields from the input metadata are updated, preserving existing values for null fields.
     *
     * @param metadata the metadata object containing the fields to update (id and metadataType required)
     * @throws IllegalArgumentException if metadata, id, or metadataType is null
     */
    public void update(OAuthMetadata metadata) {
        if (metadata == null) {
            throw new IllegalArgumentException("metadata cannot be null");
        }
        if (metadata.getId() == null || metadata.getMetadataType() == null) {
            throw new IllegalArgumentException("id and metadataType must not be null for update operation");
        }

        // Fetch existing entity
        final Optional<OAuthMetadata> existingOpt = findById(metadata.getId(), metadata.getMetadataType());
        if (existingOpt.isEmpty()) {
            throw new IllegalArgumentException(
                    String.format("No OAuthMetadata found with id: %s and metadataType: %s",
                            metadata.getId(), metadata.getMetadataType()));
        }

        final OAuthMetadata existing = existingOpt.get();

        // Merge non-null fields from input into existing entity
        if (metadata.getOidcMetadata() != null) {
            existing.setOidcMetadata(metadata.getOidcMetadata());
        }
        if (metadata.getActiveFlag() != null) {
            existing.setActiveFlag(metadata.getActiveFlag());
        }
        if (metadata.getIsDynamic() != null) {
            existing.setIsDynamic(metadata.getIsDynamic());
        }
        if (metadata.getReferrerHostList() != null) {
            existing.setReferrerHostList(metadata.getReferrerHostList());
        }
        if (metadata.getAuthenticationProviderName() != null) {
            existing.setAuthenticationProviderName(metadata.getAuthenticationProviderName());
        }
        if (metadata.getClientInfo() != null) {
            existing.setClientInfo(metadata.getClientInfo());
        }
        if (metadata.getAudit() != null) {
            existing.setAudit(metadata.getAudit());
        }

        // Save the merged entity
        repository.save(existing);
    }
}
