package com.inttra.mercury.booking.rapidreservation.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class RapidReservationDao extends DynamoDBCrudRepository<RapidReservation, DynamoHashAndSortKey<String, String>> {

    private DynamoDBMapperConfig dynamoDBMapperConfigForUpdate;

    @Inject
    public RapidReservationDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig,
            DynamoRepositoryConfig.builder().domainType(RapidReservation.class)
                .build());

        dynamoDBMapperConfigForUpdate = getClonedDynamoDBMapperConfigBuilder()
                .withSaveBehavior(DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES).build();
    }

    public List<RapidReservation> findByInttraCompanyId(String inttraCompanyId) {
        List<RapidReservation> resultList = this.query(inttraCompanyId, "inttraCompanyId = :hashKeyValue");
        return resultList != null ? resultList : Collections.emptyList();
    }

    public Optional<RapidReservation> findByInttraCompanyId_Name(String inttraCompanyId, String name) {
        return this.findOne(RapidReservation.builder().inttraCompanyId(inttraCompanyId).name(name).build());
    }

    public RapidReservation updateRapidReservation(RapidReservation rapidReservation) {
        return save(rapidReservation, dynamoDBMapperConfigForUpdate);
    }
}
