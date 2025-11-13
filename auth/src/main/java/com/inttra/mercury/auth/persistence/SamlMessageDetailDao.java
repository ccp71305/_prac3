package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DAO for SAML message details with a composite key (hashKey + entityId).
 * Provides operations for storing and retrieving SAML message state with TTL support.
 */
@Slf4j
public class SamlMessageDetailDao {

    private static final int SAML_MESSAGE_DETAIL_TTL_IN_SEC = 60 * 60;
    
    private final DatabaseRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> repository;

    @Inject
    public SamlMessageDetailDao(DatabaseRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Saves a new SAML message detail with automatic TTL calculation.
     *
     * @param messageId the message ID (partition key)
     * @param entityId the entity ID (sort key)
     * @param messageType the message type
     * @param elements the message details
     * @return the saved SamlMessageDetail
     */
    public SamlMessageDetail saveSamlMessage(String messageId, String entityId, String messageType, Map<String, String> elements) {
        if (messageId == null || messageId.trim().isEmpty()) {
            throw new IllegalArgumentException("messageId must not be null or empty");
        }
        if (entityId == null || entityId.trim().isEmpty()) {
            throw new IllegalArgumentException("entityId must not be null or empty");
        }
        
        final SamlMessageDetail samlMessageDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(elements)
                .ttlInEpochSeconds(getTTLTimeInEpochSeconds(new Date().toInstant().plusSeconds(SAML_MESSAGE_DETAIL_TTL_IN_SEC)))
                .build();
        
        return repository.save(samlMessageDetail);
    }

    /**
     * Gets SAML message detail for given messageId and entityId.
     *
     * @param messageId the message ID (partition key)
     * @param entityId the entity ID (sort key)
     * @return the SamlMessageDetail if found, null otherwise
     */
    public SamlMessageDetail getSamlMessageDetail(String messageId, String entityId) {
        if (messageId == null || messageId.trim().isEmpty()) {
            throw new IllegalArgumentException("messageId must not be null or empty");
        }
        if (entityId == null || entityId.trim().isEmpty()) {
            throw new IllegalArgumentException("entityId must not be null or empty");
        }
        
        final Optional<SamlMessageDetail> result = repository.findById(new DefaultCompositeKey<>(messageId, entityId), true);
        return result.orElse(null);
    }

    /**
     * Gets all SAML message details for a given messageId.
     *
     * @param messageId the message ID (partition key)
     * @return list of SamlMessageDetail, empty list if none found
     */
    public List<SamlMessageDetail> getAllSamlMessageDetailForMessageId(String messageId) {
        if (messageId == null || messageId.trim().isEmpty()) {
            throw new IllegalArgumentException("messageId must not be null or empty");
        }
        
        final QuerySpec querySpec = DefaultQuerySpec.builder()
                .partitionKeyValue(CloudAttributeValue.ofString(messageId))
                .consistentRead(true)
                .build();
        
        return repository.query(querySpec);
    }

    /**
     * Saves or updates a SAML message detail.
     *
     * @param samlMessageDetail the SAML message detail to save
     * @return the saved SamlMessageDetail
     */
    public SamlMessageDetail save(SamlMessageDetail samlMessageDetail) {
        if (samlMessageDetail == null) {
            throw new IllegalArgumentException("samlMessageDetail must not be null");
        }
        return repository.save(samlMessageDetail);
    }

    /**
     * Deletes a SAML message detail by composite key.
     *
     * @param messageId the message ID (partition key)
     * @param entityId the entity ID (sort key)
     */
    public void delete(String messageId, String entityId) {
        if (messageId == null || messageId.trim().isEmpty()) {
            throw new IllegalArgumentException("messageId must not be null or empty");
        }
        if (entityId == null || entityId.trim().isEmpty()) {
            throw new IllegalArgumentException("entityId must not be null or empty");
        }
        
        repository.deleteById(new DefaultCompositeKey<>(messageId, entityId));
    }

    private Long getTTLTimeInEpochSeconds(Instant dateTimeInstant) {
        return ZonedDateTime.ofInstant(dateTimeInstant, ZoneOffset.UTC).toEpochSecond();
    }
}
