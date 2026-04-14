package com.inttra.mercury.booking.carrierspotrates.dao;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object for {@link SpotRatesDetail} entities.
 * Migrated to cloud-sdk's DatabaseRepository using AWS SDK 2.x.
 */
@Slf4j
public class SpotRatesDao {

    private static final int DAYS_TO_EXPIRE = 400;

    private final DatabaseRepository<SpotRatesDetail, DefaultPartitionKey<String>> repository;

    @Inject
    public SpotRatesDao(DatabaseRepository<SpotRatesDetail, DefaultPartitionKey<String>> repository) {
        this.repository = repository;
    }

    /**
     * Finds SpotRatesDetails by offer key (partition key) with consistent read.
     *
     * @param offerKey the offer key (partition key)
     * @return list of matching SpotRatesDetail entities
     */
    public List<SpotRatesDetail> findByOfferKey(String offerKey) {
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(offerKey))
            .consistentRead(true)
            .build();
        return repository.query(querySpec);
    }

    /**
     * Finds SpotRatesDetails by spot rate ID using the GSI.
     * If found, returns all details for the same offer key.
     *
     * @param spotRateId the spot rate ID
     * @return list of matching SpotRatesDetail entities
     */
    public List<SpotRatesDetail> findBySpotRateId(String spotRateId) {
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(SpotRatesDetail.SPOT_RATE_ID_INDEX)
            .partitionKeyValue(CloudAttributeValue.ofString(spotRateId))
            .build();
        
        List<SpotRatesDetail> spotRatesDetails = repository.query(querySpec);
        
        // Take key from first matching offers detail and get all by offer key
        if (!spotRatesDetails.isEmpty()) {
            return findByOfferKey(spotRatesDetails.get(0).getSpotRateKey());
        } else {
            return new ArrayList<>();
        }
    }

    /**
     * Saves a new spot rates record.
     *
     * @param inttraCompanyId the company ID
     * @param audit audit information
     * @param carrierResponse the carrier response
     * @param spotRates the spot rates data
     * @param spotRateId the spot rate ID
     */
    public void saveSpotRates(String inttraCompanyId, Audit audit, String carrierResponse, SpotRates spotRates, String spotRateId) {
        SpotRatesDetail spotRatesDetail = new SpotRatesDetail(
            calcRandomUUID(),
            spotRateId,
            calcExpiresOn(audit.getCreatedDateUtc())
        );
        spotRatesDetail.setAudit(audit);
        spotRatesDetail.setCarrierId(inttraCompanyId);
        spotRatesDetail.setSpotRates(spotRates);
        spotRatesDetail.setCarrierResponse(carrierResponse);
        repository.save(spotRatesDetail);
    }

    /**
     * Saves a SpotRatesDetail entity directly.
     *
     * @param spotRatesDetail the entity to save
     * @return the saved entity
     */
    public SpotRatesDetail save(SpotRatesDetail spotRatesDetail) {
        return repository.save(spotRatesDetail);
    }

    private String calcRandomUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    private Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(DAYS_TO_EXPIRE);
        return Date.from(expiresOn.toInstant());
    }
}
