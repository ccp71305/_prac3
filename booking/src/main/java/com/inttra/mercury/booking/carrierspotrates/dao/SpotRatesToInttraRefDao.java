package com.inttra.mercury.booking.carrierspotrates.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
public class SpotRatesToInttraRefDao extends DynamoDBCrudRepository<SpotRatesToInttraRefDetail, DynamoHashAndSortKey<String, String>> {
    private static final int DAYS_TO_EXPIRE = 400;

    @Inject
    public SpotRatesToInttraRefDao(DynamoDBMapper dynamoDBMapper,
                                   DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(SpotRatesToInttraRefDetail.class)
                        .build()
        );

    }

    public void saveSpotRatesToInttraRef(String inttraReferenceNumber, Audit audit, String contractNumber, String carrierId, String priceId) {

        SpotRatesToInttraRefDetail spotRatesToInttraRefDetail = new SpotRatesToInttraRefDetail(
                calcRandomUUID(),
                calcExpiresOn(audit.getCreatedDateUtc())
        );
        spotRatesToInttraRefDetail.setAudit(audit);
        spotRatesToInttraRefDetail.setCarrierId(carrierId);
        spotRatesToInttraRefDetail.setInttraReference(inttraReferenceNumber);
        spotRatesToInttraRefDetail.setSpotRateId(contractNumber);
        spotRatesToInttraRefDetail.setPriceId(priceId);
        this.save(spotRatesToInttraRefDetail);
    }

    // find using hashkey
    public List<SpotRatesToInttraRefDetail> findByHashKey(String spotRateLinkKey) {
        return query(spotRateLinkKey, "spotRateLinkKey = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    // find by offer Id from external API
    public List<SpotRatesToInttraRefDetail> findByInttraReference(String inttraReferenceNumber) {
        List<SpotRatesToInttraRefDetail> spotRatesToInttraRefDetailList = query(SpotRatesToInttraRefDetail.INTTRA_REFERENCE_INDEX, inttraReferenceNumber,
                null, "inttraReference = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        // take key from first matching offers detail
        if (!spotRatesToInttraRefDetailList.isEmpty()) {
            return findByHashKey(spotRatesToInttraRefDetailList.get(0).getSpotRateLinkKey());
        } else {
            return ImmutableList.of();
        }
    }

    private String calcRandomUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    private Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(DAYS_TO_EXPIRE);
        return Date.from(expiresOn.toInstant());
    }
}
