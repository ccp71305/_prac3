package com.inttra.mercury.booking.carrierspotrates.dao;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object for {@link SpotRatesToInttraRefDetail} entities.
 * Migrated to cloud-sdk's DatabaseRepository using AWS SDK 2.x.
 */
@Slf4j
public class SpotRatesToInttraRefDao {

    private static final int DAYS_TO_EXPIRE = 400;

    private final DatabaseRepository<SpotRatesToInttraRefDetail, DefaultPartitionKey<String>> repository;

    @Inject
    public SpotRatesToInttraRefDao(DatabaseRepository<SpotRatesToInttraRefDetail, DefaultPartitionKey<String>> repository) {
        this.repository = repository;
    }

    /**
     * Saves a new spot rates to INTTRA reference link.
     *
     * @param inttraReferenceNumber the INTTRA reference number
     * @param audit audit information
     * @param spotRateId the spot rate ID
     * @param carrierId the carrier ID
     * @param priceId the price ID
     */
    public void saveSpotRatesToInttraRef(String inttraReferenceNumber, Audit audit, String spotRateId, String carrierId, String priceId) {
        SpotRatesToInttraRefDetail spotRatesToInttraRefDetail = new SpotRatesToInttraRefDetail(
            calcRandomUUID(),
            calcExpiresOn(audit.getCreatedDateUtc())
        );
        spotRatesToInttraRefDetail.setAudit(audit);
        spotRatesToInttraRefDetail.setCarrierId(carrierId);
        spotRatesToInttraRefDetail.setInttraReference(inttraReferenceNumber);
        spotRatesToInttraRefDetail.setSpotRateId(spotRateId);
        spotRatesToInttraRefDetail.setPriceId(priceId);
        repository.save(spotRatesToInttraRefDetail);
    }

    /**
     * Finds SpotRatesToInttraRefDetail by hash key (partition key) with consistent read.
     *
     * @param spotRateLinkKey the spot rate link key (partition key)
     * @return list of matching entities
     */
    public List<SpotRatesToInttraRefDetail> findByHashKey(String spotRateLinkKey) {
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(spotRateLinkKey))
            .consistentRead(true)
            .build();
        return repository.query(querySpec);
    }

    /**
     * Finds by INTTRA reference number using the GSI.
     * If found, returns all details for the same link key.
     *
     * @param inttraReferenceNumber the INTTRA reference number
     * @return list of matching entities
     */
    public List<SpotRatesToInttraRefDetail> findByInttraReference(String inttraReferenceNumber) {
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(SpotRatesToInttraRefDetail.INTTRA_REFERENCE_INDEX)
            .partitionKeyValue(CloudAttributeValue.ofString(inttraReferenceNumber))
            .build();
        
        List<SpotRatesToInttraRefDetail> spotRatesToInttraRefDetailList = repository.query(querySpec);
        
        // Take key from first matching detail and get all by hash key
        if (!spotRatesToInttraRefDetailList.isEmpty()) {
            return findByHashKey(spotRatesToInttraRefDetailList.get(0).getSpotRateLinkKey());
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * Saves a SpotRatesToInttraRefDetail entity directly.
     *
     * @param entity the entity to save
     * @return the saved entity
     */
    public SpotRatesToInttraRefDetail save(SpotRatesToInttraRefDetail entity) {
        return repository.save(entity);
    }

    private String calcRandomUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    private Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(DAYS_TO_EXPIRE);
        return Date.from(expiresOn.toInstant());
    }
}
