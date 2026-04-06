package com.inttra.mercury.booking.carrierspotrates.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
public class SpotRatesDao extends DynamoDBCrudRepository<SpotRatesDetail, DynamoHashAndSortKey<String, String>> {

    private static final int DAYS_TO_EXPIRE = 400;

    @Inject
    public SpotRatesDao(DynamoDBMapper dynamoDBMapper,
                        DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(SpotRatesDetail.class)
                        .build()
        );
    }

    // find using hashkey
    public List<SpotRatesDetail> findByOfferKey(String offerKey) {
        return query(offerKey, "spotRateKey = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    // find by offer Id from external API
    public List<SpotRatesDetail> findBySpotRateId(String spotRateId) {
        List<SpotRatesDetail> spotRatesDetails = query(SpotRatesDetail.SPOT_RATE_ID_INDEX, spotRateId,
                null, "spotRateId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        // take key from first matching offers detail
        if (!spotRatesDetails.isEmpty()) {
            return findByOfferKey(spotRatesDetails.get(0).getSpotRateKey());
        } else {
            return new ArrayList<>();
        }
    }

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
        this.save(spotRatesDetail);
    }

    private String calcRandomUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    private Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(DAYS_TO_EXPIRE);
        return Date.from(expiresOn.toInstant());
    }

}
